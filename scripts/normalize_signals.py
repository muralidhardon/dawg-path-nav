"""
normalize_signals.py
-------------------
Normalizes raw environmental sensor readings (lighting, crowd density,
surface condition, security coverage) to a 0.0–1.0 scale and derives
per-edge safety and accessibility scores used as graph edge weights.

Called by etl_campus_data.py before writing to DynamoDB.
"""

from dataclasses import dataclass
from typing import List


@dataclass
class RawSignal:
    edge_id: str
    date: str
    lighting_lux: float         # 0–1000 lux
    crowd_count: int            # people per hour
    surface_score: float        # 1–5 Likert scale (5 = best)
    security_cameras: int       # camera count covering segment


@dataclass
class NormalizedSignal:
    edge_id: str
    date: str
    avg_lighting: float
    avg_crowd_density: float
    surface_condition: float
    security_coverage: float
    derived_safety_score: float
    derived_accessibility_score: float


# Normalization bounds derived from UW campus sensor calibration data
MAX_LUX = 800.0          # 800 lux ≈ well-lit corridor
MAX_CROWD = 500.0        # 500 people/hr ≈ peak class-change density
MAX_CAMERAS = 4          # maximum cameras per path segment


def normalize_signals(raw_signals: List[RawSignal]) -> List[NormalizedSignal]:
    """
    Normalizes a batch of raw sensor readings and derives composite scores.

    Safety score   = 0.40 * lighting + 0.40 * security_coverage + 0.20 * (1 - crowd_density)
    Accessibility  = 0.60 * surface_condition + 0.40 * lighting
    """
    normalized = []
    for s in raw_signals:
        lighting_norm    = min(s.lighting_lux / MAX_LUX, 1.0)
        crowd_norm       = min(s.crowd_count / MAX_CROWD, 1.0)
        surface_norm     = min((s.surface_score - 1) / 4.0, 1.0)  # 1–5 → 0–1
        security_norm    = min(s.security_cameras / MAX_CAMERAS, 1.0)

        safety_score     = (0.40 * lighting_norm
                           + 0.40 * security_norm
                           + 0.20 * (1.0 - crowd_norm))

        accessibility    = (0.60 * surface_norm
                           + 0.40 * lighting_norm)

        normalized.append(NormalizedSignal(
            edge_id=s.edge_id,
            date=s.date,
            avg_lighting=round(lighting_norm, 4),
            avg_crowd_density=round(crowd_norm, 4),
            surface_condition=round(surface_norm, 4),
            security_coverage=round(security_norm, 4),
            derived_safety_score=round(safety_score, 4),
            derived_accessibility_score=round(accessibility, 4),
        ))
    return normalized


def aggregate_by_edge(signals: List[NormalizedSignal]) -> dict:
    """
    Averages normalized signals per edge to produce a single score used
    to update the live graph edge weights in DynamoDB.
    """
    from collections import defaultdict
    buckets = defaultdict(list)
    for s in signals:
        buckets[s.edge_id].append(s)

    aggregated = {}
    for edge_id, records in buckets.items():
        n = len(records)
        aggregated[edge_id] = {
            "safety_score":        round(sum(r.derived_safety_score for r in records) / n, 4),
            "accessibility_score": round(sum(r.derived_accessibility_score for r in records) / n, 4),
            "sample_count":        n,
        }
    return aggregated


if __name__ == "__main__":
    # Quick smoke test
    sample = RawSignal("hub_red_square", "2025-01-01", 600, 120, 4.5, 3)
    result = normalize_signals([sample])
    print(result[0])
