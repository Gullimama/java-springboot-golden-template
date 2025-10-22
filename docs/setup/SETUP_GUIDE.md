# Java Spring Boot Golden Template - Setup & Run Guide

This comprehensive guide will walk you through setting up and running the Java Spring Boot Golden Template project from scratch.

## 📋 Table of Contents

1. [Prerequisites](#prerequisites)
2. [Environment Setup](#environment-setup)
3. [Local Development Setup](#local-development-setup)
4. [Cluster Setup](#cluster-setup)
5. [Deployment](#deployment)
6. [Testing & Validation](#testing--validation)
7. [Monitoring & Observability](#monitoring--observability)
8. [Troubleshooting](#troubleshooting)
9. [Cleanup](#cleanup)

## 🔧 Prerequisites

### Required Tools

| Tool | Version | Purpose |
|------|---------|---------|
| **Java** | 21+ (LTS) | Application runtime |
| **Docker** | 24+ | Container runtime |
| **Docker Compose** | 2.0+ | Local development |
| **kubectl** | 1.28+ | Kubernetes CLI |
| **helm** | 3.12+ | Package manager |
| **Git** | 2.30+ | Version control |
| **curl** | 7.68+ | API testing |
| **jq** | 1.6+ | JSON processing |

### Required Access

- **AKS Cluster**: Running Kubernetes cluster with admin access
- **GitHub Account**: For container registry (GHCR) access
- **Docker Hub**: For base images (optional)

### System Requirements

- **CPU**: 4+ cores
- **RAM**: 8+ GB
- **Storage**: 20+ GB free space
- **Network**: Internet access for image pulls

## 🚀 Environment Setup

### Step 1: Clone the Repository

```bash
# Clone the repository
git clone https://github.com/example/java-springboot-golden-template.git
cd java-springboot-golden-template

# Verify the structure
ls -la
```

### Step 2: Verify Prerequisites

```bash
# Check Java version
java --version
# Should show: openjdk 21.x.x

# Check Docker
docker --version
docker-compose --version

# Check Kubernetes access
kubectl cluster-info
kubectl get nodes

# Check Helm
helm version

# Check Git
git --version
```

### Step 3: Configure Environment Variables

```bash
# Create environment file
cat > .env << EOF
# Project Configuration
PROJECT_NAME=java-springboot-golden-template
NAMESPACE_PREFIX=demo
REGISTRY=ghcr.io
IMAGE_TAG=latest

# Cluster Configuration
CLUSTER_NAME=your-aks-cluster
RESOURCE_GROUP=your-resource-group
LOCATION=your-location

# Database Configuration
POSTGRES_USER=catalog
POSTGRES_PASSWORD=catalog
POSTGRES_DB=catalog

# Redis Configuration
REDIS_PASSWORD=redis

# Kafka Configuration
KAFKA_BROKERS=localhost:9092

# MinIO Configuration
MINIO_ACCESS_KEY=minioadmin
MINIO_SECRET_KEY=minioadmin

# Keycloak Configuration
KEYCLOAK_ADMIN=admin
KEYCLOAK_PASSWORD=admin

# Monitoring Configuration
GRAFANA_ADMIN_PASSWORD=admin
PROMETHEUS_RETENTION=15d
EOF

# Source the environment
source .env
```

## 🏠 Local Development Setup

### Step 1: Start Local Development Environment

```bash
# Start all dependencies locally
make dev-up

# Verify services are running
docker-compose ps

# Check logs
docker-compose logs -f
```

### Step 2: Build and Test Locally

```bash
# Build all services
./gradlew build

# Run tests
./gradlew test

# Run integration tests
./gradlew integrationTest

# Check test coverage
./gradlew jacocoTestReport
```

### Step 3: Start Individual Services

```bash
# Start catalog service
cd services/catalog-service
./gradlew bootRun

# Start order service (in another terminal)
cd services/order-service
./gradlew bootRun

# Start AI service (in another terminal)
cd services/ai-service
./gradlew bootRun

# Start gateway (in another terminal)
cd services/gateway
./gradlew bootRun
```

### Step 4: Verify Local Services

```bash
# Check service health
curl http://localhost:8080/api/v1/gateway/health
curl http://localhost:8081/api/v1/products
curl http://localhost:8082/api/v1/orders
curl http://localhost:8083/api/v1/ai/chat

# Check GraphQL endpoint
curl -X POST http://localhost:8080/graphql \
  -H "Content-Type: application/json" \
  -d '{"query": "{ products { id name price } }"}'
```

## ☸️ Cluster Setup

### Step 1: Prepare AKS Cluster

```bash
# Verify cluster access
kubectl cluster-info
kubectl get nodes

# Check available resources
kubectl top nodes
kubectl describe nodes
```

### Step 2: Install Required Operators

```bash
# Install Argo CD
kubectl create namespace argocd
kubectl apply -n argocd -f https://raw.githubusercontent.com/argoproj/argo-cd/stable/manifests/install.yaml

# Install NGINX Ingress Controller
helm repo add ingress-nginx https://kubernetes.github.io/ingress-nginx
helm repo update
helm install ingress-nginx ingress-nginx/ingress-nginx \
  --namespace ingress-nginx \
  --create-namespace

# Install Prometheus Stack
helm repo add prometheus-community https://prometheus-community.github.io/helm-charts
helm install prometheus prometheus-community/kube-prometheus-stack \
  --namespace monitoring \
  --create-namespace \
  --set grafana.adminPassword=admin

# Install Chaos Mesh
helm repo add chaos-mesh https://charts.chaos-mesh.org
helm install chaos-mesh chaos-mesh/chaos-mesh \
  --namespace chaos-mesh \
  --create-namespace

# Install External Secrets Operator
helm repo add external-secrets https://charts.external-secrets.io
helm install external-secrets external-secrets/external-secrets \
  --namespace external-secrets \
  --create-namespace
```

### Step 3: Create Namespaces

```bash
# Create required namespaces
kubectl create namespace platform
kubectl create namespace services
kubectl create namespace monitoring
kubectl create namespace argocd
kubectl create namespace chaos-mesh
kubectl create namespace external-secrets
kubectl create namespace ingress-nginx

# Verify namespaces
kubectl get namespaces
```

### Step 4: Configure Argo CD

```bash
# Get Argo CD admin password
kubectl -n argocd get secret argocd-initial-admin-secret -o jsonpath="{.data.password}" | base64 -d

# Port forward to access Argo CD UI
kubectl port-forward svc/argocd-server -n argocd 8080:443

# Access Argo CD UI at https://localhost:8080
# Username: admin
# Password: <password from above>
```

## 🚀 Deployment

### Step 1: Bootstrap Dependencies

```bash
# Run the bootstrap script
./platform/bootstrap-cluster.sh

# Or use Makefile
make bootstrap

# Verify dependencies are ready
kubectl get pods -n platform
kubectl get pods -n monitoring
```

### Step 2: Deploy Services

```bash
# Deploy all services via Argo CD
make deploy

# Or manually deploy
kubectl apply -f infra/gitops/app-of-apps.yaml
kubectl apply -f infra/gitops/dependencies.yaml
kubectl apply -f infra/gitops/services.yaml

# Verify services are deployed
kubectl get pods -n services
kubectl get services -n services
```

### Step 3: Configure Ingress

```bash
# Get ingress controller external IP
kubectl get service ingress-nginx-controller -n ingress-nginx

# Update DNS or hosts file
echo "<EXTERNAL_IP> argocd.local grafana.local prometheus.local jaeger.local keycloak.local unleash.local" >> /etc/hosts

# Or use port forwarding for local access
kubectl port-forward svc/ingress-nginx-controller -n ingress-nginx 80:80
```

### Step 4: Verify Deployment

```bash
# Check all pods are running
kubectl get pods -A

# Check services
kubectl get services -A

# Check ingress
kubectl get ingress -A

# Check Argo CD applications
kubectl get applications -n argocd
```

## 🧪 Testing & Validation

### Step 1: Run Demo Data

```bash
# Seed demo data
make demo

# Verify data was created
kubectl logs -n services -l app=catalog-service
kubectl logs -n services -l app=order-service
```

### Step 2: Test API Endpoints

```bash
# Test gateway health
curl http://localhost:8080/api/v1/gateway/health

# Test products API
curl http://localhost:8080/api/v1/products

# Test orders API
curl http://localhost:8080/api/v1/orders

# Test AI endpoints
curl -X POST http://localhost:8080/api/v1/ai/chat \
  -H "Content-Type: application/json" \
  -d '{"messages": [{"role": "user", "content": "Hello"}]}'
```

### Step 3: Run Postman Tests

```bash
# Install Postman CLI
npm install -g newman

# Run Postman collection
cd tests/postman
newman run collection.json -e environment.json

# Run with reports
newman run collection.json -e environment.json --reporters cli,json --reporter-json-export results.json
```

### Step 4: Run Load Tests

```bash
# Install k6
# On macOS: brew install k6
# On Ubuntu: sudo apt-get install k6
# On Windows: choco install k6

# Run load tests
cd tests/k6
k6 run load-test.js

# Run with custom parameters
k6 run --vus 10 --duration 30s load-test.js
```

### Step 5: Run Chaos Experiments

```bash
# Apply chaos experiments
make chaos

# Or manually
kubectl apply -f tests/chaos/

# Monitor chaos experiments
kubectl get podchaos -n chaos-mesh
kubectl get networkchaos -n chaos-mesh

# Clean up chaos experiments
kubectl delete -f tests/chaos/
```

## 📊 Monitoring & Observability

### Step 1: Access Monitoring Dashboards

```bash
# Port forward to access dashboards
kubectl port-forward svc/grafana -n monitoring 3000:80
kubectl port-forward svc/prometheus -n monitoring 9090:80
kubectl port-forward svc/jaeger -n monitoring 16686:80
kubectl port-forward svc/loki -n monitoring 3100:80

# Access URLs:
# Grafana: http://localhost:3000 (admin/admin)
# Prometheus: http://localhost:9090
# Jaeger: http://localhost:16686
# Loki: http://localhost:3100
```

### Step 2: Configure Monitoring

```bash
# Check Prometheus targets
curl http://localhost:9090/api/v1/targets

# Check Grafana datasources
curl http://localhost:3000/api/datasources

# Check Jaeger services
curl http://localhost:16686/api/services
```

### Step 3: View Logs

```bash
# View application logs
kubectl logs -n services -l app=gateway -f
kubectl logs -n services -l app=catalog-service -f
kubectl logs -n services -l app=order-service -f
kubectl logs -n services -l app=ai-service -f

# View system logs
kubectl logs -n monitoring -l app=prometheus -f
kubectl logs -n monitoring -l app=grafana -f
```

### Step 4: Check Metrics

```bash
# Check Prometheus metrics
curl http://localhost:9090/api/v1/query?query=up

# Check custom metrics
curl http://localhost:9090/api/v1/query?query=spring_boot_application_ready

# Check AI service metrics
curl http://localhost:9090/api/v1/query?query=tokens_total
```

## 🔧 Troubleshooting

### Common Issues

#### 1. Pods Not Starting

```bash
# Check pod status
kubectl get pods -A

# Check pod events
kubectl describe pod <pod-name> -n <namespace>

# Check pod logs
kubectl logs <pod-name> -n <namespace>

# Check resource usage
kubectl top pods -A
```

#### 2. Services Not Accessible

```bash
# Check service endpoints
kubectl get endpoints -A

# Check ingress status
kubectl get ingress -A
kubectl describe ingress <ingress-name> -n <namespace>

# Check network policies
kubectl get networkpolicy -A
```

#### 3. Database Connection Issues

```bash
# Check database pods
kubectl get pods -n platform -l app=postgresql

# Check database logs
kubectl logs -n platform -l app=postgresql

# Test database connection
kubectl exec -n platform -it <postgresql-pod> -- psql -U catalog -d catalog
```

#### 4. Kafka Issues

```bash
# Check Kafka pods
kubectl get pods -n platform -l app=kafka

# Check Kafka logs
kubectl logs -n platform -l app=kafka

# Test Kafka connectivity
kubectl exec -n platform -it <kafka-pod> -- kafka-topics --bootstrap-server localhost:9092 --list
```

#### 5. Argo CD Issues

```bash
# Check Argo CD pods
kubectl get pods -n argocd

# Check Argo CD logs
kubectl logs -n argocd -l app.kubernetes.io/name=argocd-server

# Check Argo CD applications
kubectl get applications -n argocd
kubectl describe application <app-name> -n argocd
```

### Debug Commands

```bash
# Check cluster health
./platform/health-check.sh

# Check resource usage
kubectl top nodes
kubectl top pods -A

# Check events
kubectl get events --sort-by='.lastTimestamp' --all-namespaces

# Check persistent volumes
kubectl get pv,pvc -A

# Check secrets
kubectl get secrets -A
```

## 🧹 Cleanup

### Step 1: Clean Up Services

```bash
# Remove Argo CD applications
make clean

# Or manually
kubectl delete -f infra/gitops/app-of-apps.yaml
kubectl delete -f infra/gitops/dependencies.yaml
kubectl delete -f infra/gitops/services.yaml
```

### Step 2: Clean Up Dependencies

```bash
# Remove dependencies
kubectl delete -f infra/gitops/dependencies/

# Remove Helm releases
helm uninstall prometheus -n monitoring
helm uninstall ingress-nginx -n ingress-nginx
helm uninstall chaos-mesh -n chaos-mesh
helm uninstall external-secrets -n external-secrets
helm uninstall argocd -n argocd
```

### Step 3: Clean Up Namespaces

```bash
# Delete namespaces
kubectl delete namespace services
kubectl delete namespace platform
kubectl delete namespace monitoring
kubectl delete namespace argocd
kubectl delete namespace chaos-mesh
kubectl delete namespace external-secrets
kubectl delete namespace ingress-nginx
```

### Step 4: Clean Up Local Environment

```bash
# Stop local development
make dev-down

# Or manually
docker-compose down -v

# Clean up Docker resources
docker system prune -a
```

## 📚 Additional Resources

### Documentation

- [Architecture Guide](docs/architecture/README.md)
- [Operations Guide](docs/operations/README.md)
- [Incident Response](docs/runbooks/incident-response.md)
- [ADRs](docs/adr/)

### Useful Commands

```bash
# Quick health check
make health-check

# View all logs
make logs

# Scale services
kubectl scale deployment gateway -n services --replicas=3

# Update service
kubectl rollout restart deployment gateway -n services

# Check service status
kubectl rollout status deployment gateway -n services
```

### Support

- **Issues**: Create GitHub issues for bugs or feature requests
- **Documentation**: Check the comprehensive docs in `/docs`
- **Contributing**: Follow the guidelines in `CONTRIBUTING.md`
- **Security**: Report security issues via `SECURITY.md`

---

**🎉 Congratulations! You now have a fully functional Java Spring Boot Golden Template running in your cluster!**
