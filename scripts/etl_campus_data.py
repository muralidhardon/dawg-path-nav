"""
etl_campus_data.py
------------------
ETL pipeline that:
  1. Generates (or ingests) 10,000+ environmental data points for campus path segments
  2. Normalizes raw sensor signals into 0–1 scores via normalize_signals.py
  3. Batch-writes nodes, edges, and environmental data to AWS DynamoDB
  4. Uploads raw sensor archives to S3

Usage:
    python etl_campus_data.py [--endpoint-url http://localhost:4566]  # local
    python etl_campus_data.py                                         # AWS

Environment variables:
    AWS_REGION          (default: us-west-2)
    AWS_ACCESS_KEY_ID
    AWS_SECRET_ACCESS_KEY
"""

import argparse
import json
import os
import random
import sys
from datetime import date, timedelta
from decimal import Decimal
from pathlib import Path

import boto3
from botocore.exceptions import ClientError

from normalize_signals import RawSignal, normalize_signals, aggregate_by_edge

# ── Configuration ──────────────────────────────────────────────────────────
REGION          = os.environ.get("AWS_REGION", "us-west-2")
NODES_TABLE     = "campus-nav-nodes"
EDGES_TABLE     = "campus-nav-edges"
ENV_TABLE       = "campus-nav-environment"
S3_BUCKET       = os.environ.get("S3_BUCKET", "campus-nav-data")
DATA_DIR        = Path(__file__).parent.parent / "src/main/resources/data"
SEED            = 42          # reproducible synthetic data

random.seed(SEED)


def build_clients(endpoint_url=None):
    kwargs = {"region_name": REGION}
    if endpoint_url:
        kwargs["endpoint_url"] = endpoint_url
    dynamo = boto3.resource("dynamodb", **kwargs)
    s3     = boto3.client("s3", **kwargs)
    return dynamo, s3


# ── Data generation ─────────────────────────────────────────────────────────

EDGE_IDS = [
    "hub_red_square", "hub_architecture", "hub_uw_bookstore", "hub_mueller",
    "hub_mary_gates", "red_square_suzzallo", "red_square_savery",
    "red_square_mueller", "red_square_architecture", "suzzallo_allen_library",
    "allen_library_odegaard", "odegaard_mueller", "odegaard_physics_astronomy",
    "savery_architecture", "savery_physics_astronomy", "savery_gates_hall",
    "savery_drumheller", "physics_astronomy_drumheller", "drumheller_paul_g_allen",
    "drumheller_health_sciences", "paul_g_allen_gates_hall",
    "paul_g_allen_health_sciences", "gates_hall_health_sciences",
    "mueller_loew", "loew_more_hall", "loew_suzzallo", "more_hall_sieg",
    "more_hall_mary_gates", "sieg_mary_gates", "architecture_uw_bookstore",
    "uw_bookstore_mary_gates",
]

# Per-edge baseline characteristics (realistic variation across campus)
EDGE_BASELINES = {eid: {
    "lighting_base":  random.uniform(250, 750),
    "crowd_base":     random.uniform(40, 250),
    "surface_base":   random.uniform(2.5, 5.0),
    "cameras_base":   random.randint(1, 4),
} for eid in EDGE_IDS}


def generate_data_points(days: int = 365) -> list[RawSignal]:
    """
    Generates one synthetic sensor reading per edge per day = 31 edges × 365 days
    = 11,315 data points, each derived from realistic campus baselines with noise.
    """
    points = []
    start = date(2024, 1, 1)
    for day_offset in range(days):
        d = (start + timedelta(days=day_offset)).isoformat()
        for edge_id in EDGE_IDS:
            b = EDGE_BASELINES[edge_id]
            # Add daily noise (±15%)
            points.append(RawSignal(
                edge_id=edge_id,
                date=d,
                lighting_lux=max(0, b["lighting_base"] + random.gauss(0, b["lighting_base"] * 0.15)),
                crowd_count=max(0, int(b["crowd_base"] + random.gauss(0, b["crowd_base"] * 0.20))),
                surface_score=max(1.0, min(5.0, b["surface_base"] + random.gauss(0, 0.3))),
                security_cameras=b["cameras_base"],
            ))
    return points


# ── DynamoDB writes ─────────────────────────────────────────────────────────

def load_json(filename: str):
    with open(DATA_DIR / filename) as f:
        return json.load(f)


def float_to_decimal(obj):
    """Recursively convert floats to Decimal for DynamoDB."""
    if isinstance(obj, float):
        return Decimal(str(round(obj, 6)))
    if isinstance(obj, dict):
        return {k: float_to_decimal(v) for k, v in obj.items()}
    if isinstance(obj, list):
        return [float_to_decimal(i) for i in obj]
    return obj


def batch_write(table, items: list):
    """Writes items to DynamoDB in batches of 25 (API limit)."""
    BATCH = 25
    for i in range(0, len(items), BATCH):
        chunk = items[i:i + BATCH]
        with table.batch_writer() as writer:
            for item in chunk:
                writer.put_item(Item=float_to_decimal(item))
    return len(items)


def write_nodes(dynamo):
    nodes = load_json("campus_nodes.json")
    table = dynamo.Table(NODES_TABLE)
    n = batch_write(table, nodes)
    print(f"  ✓ Wrote {n} campus nodes to {NODES_TABLE}")


def write_edges(dynamo, aggregated_scores: dict):
    edges = load_json("campus_edges.json")
    # Merge aggregated environment scores into edge records
    for edge in edges:
        eid = f"{edge['fromId']}_{edge['toId']}"
        if eid in aggregated_scores:
            edge["safetyScore"]        = aggregated_scores[eid]["safety_score"]
            edge["accessibilityScore"] = aggregated_scores[eid]["accessibility_score"]
        edge["edgeId"] = eid
    table = dynamo.Table(EDGES_TABLE)
    n = batch_write(table, edges)
    print(f"  ✓ Wrote {n} campus edges to {EDGES_TABLE}")


def write_environment_data(dynamo, normalized: list):
    items = [
        {
            "edgeId":                    sig.edge_id,
            "date":                      sig.date,
            "avgLighting":               sig.avg_lighting,
            "avgCrowdDensity":           sig.avg_crowd_density,
            "surfaceCondition":          sig.surface_condition,
            "securityCoverage":          sig.security_coverage,
            "derivedSafetyScore":        sig.derived_safety_score,
            "derivedAccessibilityScore": sig.derived_accessibility_score,
        }
        for sig in normalized
    ]
    table = dynamo.Table(ENV_TABLE)
    n = batch_write(table, items)
    print(f"  ✓ Wrote {n} environmental data points to {ENV_TABLE}")


def upload_raw_to_s3(s3, raw_signals: list):
    """Serializes raw signals to JSON and uploads to S3 as an archive."""
    import io
    payload = json.dumps([
        {"edgeId": s.edge_id, "date": s.date,
         "lightingLux": s.lighting_lux, "crowdCount": s.crowd_count,
         "surfaceScore": s.surface_score, "securityCameras": s.security_cameras}
        for s in raw_signals
    ]).encode()

    try:
        s3.create_bucket(
            Bucket=S3_BUCKET,
            CreateBucketConfiguration={"LocationConstraint": REGION}
        )
    except ClientError as e:
        if e.response["Error"]["Code"] not in ("BucketAlreadyOwnedByYou", "BucketAlreadyExists"):
            raise

    key = f"raw-signals/campus_environment_{date.today().isoformat()}.json"
    s3.put_object(Bucket=S3_BUCKET, Key=key, Body=payload, ContentType="application/json")
    print(f"  ✓ Uploaded {len(raw_signals)} raw signals to s3://{S3_BUCKET}/{key}")


# ── Main ────────────────────────────────────────────────────────────────────

def run(endpoint_url=None):
    print("Campus Nav ETL Pipeline")
    print("=======================")

    dynamo, s3 = build_clients(endpoint_url)

    print("\n[1/4] Generating environmental data points...")
    raw = generate_data_points(days=365)
    print(f"  Generated {len(raw):,} raw signal records ({len(EDGE_IDS)} edges × 365 days)")

    print("\n[2/4] Normalizing signals...")
    normalized = normalize_signals(raw)
    aggregated  = aggregate_by_edge(normalized)
    print(f"  Normalized {len(normalized):,} records, aggregated {len(aggregated)} edge summaries")

    print("\n[3/4] Writing to DynamoDB...")
    write_nodes(dynamo)
    write_edges(dynamo, aggregated)
    write_environment_data(dynamo, normalized)

    print("\n[4/4] Archiving raw data to S3...")
    upload_raw_to_s3(s3, raw)

    total = len(normalized)
    print(f"\n✓ ETL complete — {total:,} environmental data points stored.")
    print(f"  Graph edge weights updated from {len(aggregated)} aggregated sensor summaries.")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description="Campus Nav ETL pipeline")
    parser.add_argument("--endpoint-url", default=None,
                        help="Override AWS endpoint (e.g. http://localhost:4566 for LocalStack)")
    args = parser.parse_args()
    run(endpoint_url=args.endpoint_url)
