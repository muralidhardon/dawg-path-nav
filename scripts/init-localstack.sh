#!/bin/bash
# Initializes LocalStack DynamoDB tables and S3 bucket for local development.
# Runs automatically when LocalStack starts (mounted in ready.d/).

set -e
ENDPOINT=http://localhost:4566
REGION=us-west-2
AWS="aws --endpoint-url=$ENDPOINT --region=$REGION"

echo "==> Creating DynamoDB tables..."

$AWS dynamodb create-table \
  --table-name campus-nav-nodes \
  --attribute-definitions AttributeName=id,AttributeType=S \
  --key-schema AttributeName=id,KeyType=HASH \
  --billing-mode PAY_PER_REQUEST

$AWS dynamodb create-table \
  --table-name campus-nav-edges \
  --attribute-definitions AttributeName=edgeId,AttributeType=S \
  --key-schema AttributeName=edgeId,KeyType=HASH \
  --billing-mode PAY_PER_REQUEST

$AWS dynamodb create-table \
  --table-name campus-nav-environment \
  --attribute-definitions \
      AttributeName=edgeId,AttributeType=S \
      AttributeName=date,AttributeType=S \
  --key-schema \
      AttributeName=edgeId,KeyType=HASH \
      AttributeName=date,KeyType=RANGE \
  --billing-mode PAY_PER_REQUEST

echo "==> Creating S3 bucket..."
$AWS s3 mb s3://campus-nav-data

echo "==> LocalStack init complete."
