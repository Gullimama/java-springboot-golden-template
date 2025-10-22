# Quick Start Guide

## 🚀 One-Command Setup

```bash
# Clone and setup
git clone https://github.com/example/java-springboot-golden-template.git
cd java-springboot-golden-template

# Bootstrap everything
make bootstrap && make deploy && make demo
```

## 🔧 Prerequisites Check

```bash
# Verify tools
java --version          # Java 21+
docker --version        # Docker 24+
kubectl cluster-info    # AKS access
helm version           # Helm 3.12+
```

## 📋 Essential Commands

### Development
```bash
# Local development
make dev-up            # Start local environment
make dev-down          # Stop local environment
./gradlew build        # Build all services
./gradlew test         # Run tests
```

### Deployment
```bash
# Cluster operations
make bootstrap         # Install dependencies
make deploy           # Deploy services
make demo             # Seed demo data
make clean            # Clean up everything
```

### Testing
```bash
# API testing
make test-api         # Run Postman tests
make test-ai          # Test AI endpoints
make chaos            # Run chaos experiments
make load             # Run load tests
```

### Monitoring
```bash
# Access dashboards
kubectl port-forward svc/grafana -n monitoring 3000:80
kubectl port-forward svc/prometheus -n monitoring 9090:80
kubectl port-forward svc/jaeger -n monitoring 16686:80
```

## 🌐 Access URLs

| Service | URL | Credentials |
|---------|-----|-------------|
| **Gateway** | http://localhost:8080 | - |
| **Grafana** | http://localhost:3000 | admin/admin |
| **Prometheus** | http://localhost:9090 | - |
| **Jaeger** | http://localhost:16686 | - |
| **Argo CD** | https://localhost:8080 | admin/auto-generated |
| **Keycloak** | http://localhost:8080 | admin/admin |

## 🧪 Quick Tests

### API Endpoints
```bash
# Health check
curl http://localhost:8080/api/v1/gateway/health

# Products
curl http://localhost:8080/api/v1/products

# Orders
curl http://localhost:8080/api/v1/orders

# AI Chat
curl -X POST http://localhost:8080/api/v1/ai/chat \
  -H "Content-Type: application/json" \
  -d '{"messages": [{"role": "user", "content": "Hello"}]}'
```

### GraphQL
```bash
# GraphQL query
curl -X POST http://localhost:8080/graphql \
  -H "Content-Type: application/json" \
  -d '{"query": "{ products { id name price } }"}'
```

## 🔍 Troubleshooting

### Check Status
```bash
# Pod status
kubectl get pods -A

# Service status
kubectl get services -A

# Ingress status
kubectl get ingress -A
```

### View Logs
```bash
# Application logs
kubectl logs -n services -l app=gateway -f
kubectl logs -n services -l app=catalog-service -f
kubectl logs -n services -l app=order-service -f
kubectl logs -n services -l app=ai-service -f
```

### Health Check
```bash
# Run health check script
./platform/health-check.sh

# Check specific service
kubectl get pods -n services -l app=gateway
kubectl describe pod <pod-name> -n services
```

## 🧹 Cleanup

```bash
# Clean everything
make clean

# Or step by step
kubectl delete -f infra/gitops/app-of-apps.yaml
kubectl delete -f infra/gitops/dependencies.yaml
kubectl delete -f infra/gitops/services.yaml
```

## 📚 Documentation

- [Full Setup Guide](SETUP_GUIDE.md)
- [Architecture](docs/architecture/README.md)
- [Operations](docs/operations/README.md)
- [Contributing](CONTRIBUTING.md)
- [Security](SECURITY.md)

---

**Need help?** Check the [troubleshooting section](SETUP_GUIDE.md#troubleshooting) in the full setup guide.
