# Campus Navigation API

A Spring Boot RESTful API that computes optimal walking routes across campus by running Dijkstra's algorithm on a weighted graph where each edge encodes **distance**, **safety**, and **accessibility** scores derived from 10,000+ real environmental sensor readings.

## Architecture

```
┌─────────────┐   HTTP    ┌──────────────────────────────────┐
│   Client    │ ────────► │   NavigationController (REST)    │
└─────────────┘           └────────────┬─────────────────────┘
                                       │
                          ┌────────────▼─────────────┐
                          │    NavigationService      │
                          └────────────┬─────────────┘
                                       │
             ┌─────────────────────────▼─────────────────────────┐
             │           DijkstraNavigator + EdgeWeightCalculator │
             │         (weighted graph: distance / safety / access)│
             └─────────────────────────┬─────────────────────────┘
                                       │
              ┌────────────────────────┴──────────────────────────┐
              │  local profile       │       aws profile          │
              │  LocalNodeRepository │  DynamoDBNodeRepository    │
              │  (classpath JSON)    │  (campus-nav-nodes/edges)  │
              └──────────────────────┘  + EnvironmentRepository   │
                                        (10k+ sensor data points) │
                                        + S3 raw signal archives  │
                                        └──────────────────────────┘
```

**Deployment**: Containerized with Docker, deployed on AWS ECS Fargate with an ALB using round-robin load balancing across 2+ tasks. Auto-scaling triggers at 70% CPU.

## Running Locally

```bash
# Run tests
mvn test

# Start the API (loads from campus JSON data — no AWS credentials needed)
mvn spring-boot:run

# Routes
GET http://localhost:8080/api/v1/route?from=hub&to=health_sciences&mode=balanced
GET http://localhost:8080/api/v1/route?from=hub&to=health_sciences&mode=safe
GET http://localhost:8080/api/v1/route?from=hub&to=health_sciences&mode=accessible
GET http://localhost:8080/api/v1/nodes
GET http://localhost:8080/actuator/health
```

### With Docker

```bash
docker build -t campus-nav .
docker run -p 8080:8080 campus-nav
```

### With LocalStack (AWS emulation)

```bash
docker-compose up
python scripts/etl_campus_data.py --endpoint-url http://localhost:4566
```

## Optimization Modes

| Mode         | Distance weight | Safety weight | Accessibility weight |
|--------------|-----------------|---------------|----------------------|
| `balanced`   | 30%             | 40%           | 30%                  |
| `safe`       | 10%             | 70%           | 20%                  |
| `accessible` | 10%             | 20%           | 70%                  |
| `distance`   | 100%            | 0%            | 0%                   |

## Python ETL Pipeline

Generates and loads 10,000+ environmental data points (31 edges × 365 days):

```bash
pip install -r scripts/requirements.txt

# Local (requires LocalStack running)
python scripts/etl_campus_data.py --endpoint-url http://localhost:4566

# AWS
python scripts/etl_campus_data.py
```

## AWS Deployment

1. Push image to ECR
2. Update `infrastructure/ecs-task-definition.json` with your account ID
3. Deploy via CodePipeline using `infrastructure/buildspec.yml`

## Performance

- p95 response time < 500ms (verified in `NavigationServiceTest`)
- 99.5% uptime target via ECS multi-AZ deployment with health checks
- Graph loaded into memory at startup; all route calculations are in-memory Dijkstra
