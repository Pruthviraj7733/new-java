# Order Service — Java DevOps Hands-on Project

Spring Boot 3 / Java 21 order-management REST API with PostgreSQL, health checks, Prometheus metrics, Maven tests, a multi-stage Dockerfile, Jenkins, GitHub Actions and Kubernetes demo manifests.

**Status:** Application scaffold committed. CI and runtime deployments must be tested in your own environment; this is not a production-hardened service.

## Architecture

```text
Client / curl -> Service / Ingress -> Spring Boot API (2 replicas on K8s)
                                         |
                                      PostgreSQL
                                         |
                              Persistent Volume Claim

Prometheus -> /actuator/prometheus
```

## API reference

| Method | URL | Result |
| --- | --- | --- |
| POST | /api/orders | Create order |
| GET | /api/orders | List orders |
| GET | /api/orders/{id} | View order |
| PATCH | /api/orders/{id}/status?status=SHIPPED | Update status |
| DELETE | /api/orders/{id} | Remove order |
| GET | /actuator/health | App health |
| GET | /actuator/prometheus | Metrics |

Order JSON example: `{"customerName":"Pruthvi","product":"Laptop","quantity":2}`.

## Prerequisites

Docker Engine and Docker Compose v2 for local use. JDK 21 plus Maven 3.9+ for local compilation without Docker. Kubernetes with default StorageClass, kubectl and container registry for cluster deployment.

## Local Docker Compose lab

```bash
git clone https://github.com/Pruthviraj7733/new-java.git
cd new-java
cp .env.example .env
# Set a strong DB_PASSWORD in .env
docker compose up --build -d
docker compose ps
curl -fsS http://localhost:8080/actuator/health
curl -i -X POST http://localhost:8080/api/orders -H 'Content-Type: application/json' -d '{"customerName":"Pruthvi","product":"Laptop","quantity":2}'
curl http://localhost:8080/api/orders
```

PowerShell: `Copy-Item .env.example .env`. Cleanup: `docker compose down`; to **delete database data**, run `docker compose down -v`.

## Unit and integration testing

```bash
mvn -B clean verify
```

Tests use in-memory H2. The resulting JAR is `target/order-service-1.0.0.jar`.

## Kubernetes deployment lab

Publish your Docker image to a container registry and replace `REPLACE_WITH_YOUR_IMAGE:TAG` in `k8s/app.yaml` before deploying. For learning only—PostgreSQL is in-cluster and has one replica.

```bash
kubectl apply -f k8s/namespace.yaml
kubectl -n orders create secret generic orders-db-secret --from-literal=DB_PASSWORD='YOUR_STRONG_PASSWORD'
kubectl -n orders create configmap postgres-init --from-file=001_orders.sql=src/main/resources/db/migration/V1__create_orders.sql
kubectl apply -f k8s/configmap.yaml
kubectl apply -f k8s/postgres.yaml
kubectl -n orders rollout status statefulset/postgres --timeout=180s
kubectl apply -f k8s/app.yaml
kubectl -n orders rollout status deployment/order-service --timeout=180s
kubectl -n orders get pods,svc,pvc
kubectl -n orders port-forward svc/order-service 8080:80
```

From a separate shell: `curl http://localhost:8080/actuator/health`.

## CI/CD design

Git push -> GitHub Actions (Maven verify + Docker build). Separate Jenkins pipeline: checkout -> Maven verify -> Docker build -> Trivy HIGH/CRITICAL scan. Image push to ECR, Helm/Argo CD and EKS rollout are **future lab work**, not implemented in these pipelines.

Jenkins agent prerequisites: JDK 21, Maven, Docker, Trivy, correct daemon permissions. GitHub Actions is build-only; no secrets or registry credentials required.

## Troubleshooting

| Problem | Diagnosis |
| --- | --- |
| DB connection failure | `docker compose logs db app`; inspect DB_URL and DB_PASSWORD |
| ImagePullBackOff | Inspect image tag, registry auth and imagePullSecrets |
| CrashLoopBackOff | `kubectl -n orders logs deploy/order-service --previous` |
| Readiness failure | Check health endpoint, DB and pod events |
| PVC Pending | Inspect `kubectl -n orders describe pvc` and StorageClass |

## Production improvements

Add authentication, authorization, HTTPS, API rate limiting, Flyway migrations, Amazon RDS, backups, image signing, secret management, ECR, IAM least privilege, SLO alerts, tracing, network policies and robust load tests. Kubernetes Secrets are not encrypted by default just because they are base64-encoded.

## Assignments

1. Run locally and create three orders. Verify database persistence after a container restart.
2. Extend the order API and its tests, then verify CI.
3. Build and push an immutable-tagged image to ECR.
4. Deploy the image on EKS and verify rolling update, rollback and pod readiness.
5. Add Prometheus/Grafana and produce an incident RCA for a simulated DB outage.

## Interview questions

1. How are Kubernetes readiness and liveness probes different?
2. How does a multi-stage Dockerfile reduce runtime image size?
3. How does a PVC protect PostgreSQL data during Pod restarts?
4. What is the difference between build-only CI and full CI/CD?
5. How would you migrate this architecture to EKS with RDS and GitOps?

## Official docs

- https://docs.spring.io/spring-boot/reference/
- https://docs.docker.com/compose/
- https://kubernetes.io/docs/concepts/workloads/controllers/deployment/
- https://docs.github.com/en/actions
- https://www.jenkins.io/doc/book/pipeline/
- https://docs.aws.amazon.com/eks/latest/userguide/what-is-eks.html
