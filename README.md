# Java Spring Boot Golden Template

A comprehensive, production-ready microservices stack built with Spring Boot 3.3+, Java 21, and modern cloud-native technologies.

## Architecture Overview

This repository contains a complete microservices architecture with:
- **API Gateway**: Spring Cloud Gateway with REST and GraphQL routing
- **Catalog Service**: Product management with search capabilities
- **Order Service**: Order processing with event-driven architecture
- **AI Service**: Spring AI integration with RAG and chat capabilities
- **Observability**: Full observability stack with Prometheus, Grafana, Loki, and Jaeger
- **Security**: Keycloak OIDC integration with Spring Security
- **GitOps**: Argo CD deployment with progressive delivery

## 🚀 Quick Start

### Prerequisites
- AKS cluster with `kubectl` and `helm` configured
- Argo CD installed (or use provided manifests)
- GitHub Container Registry authentication

### One-Command Deployment
```bash
make bootstrap && make deploy && make demo
```

### 📚 Comprehensive Guides
- **[Setup Guide](docs/setup/SETUP_GUIDE.md)** - Complete step-by-step setup instructions
- **[Quick Start](docs/setup/QUICK_START.md)** - Essential commands and quick reference
- **[Troubleshooting](docs/setup/TROUBLESHOOTING.md)** - Common issues and solutions
- **[Deployment Checklist](docs/setup/DEPLOYMENT_CHECKLIST.md)** - Pre and post-deployment verification

## Services

### API Gateway (`/services/gateway`)
- Spring Cloud Gateway with path-based routing
- GraphQL federation for unified API
- Rate limiting and authentication
- GraphiQL IDE at `/graphql`

### Catalog Service (`/services/catalog-service`)
- REST API: `/api/v1/products`
- GraphQL schema with queries and mutations
- OpenSearch integration for full-text search
- MinIO integration for asset storage
- Kafka event publishing

### Order Service (`/services/order-service`)
- REST API: `/api/v1/orders`
- Event-driven architecture with Kafka
- Redis caching for performance
- Saga pattern for distributed transactions

### AI Service (`/services/ai-service`)
- Spring AI integration
- RAG (Retrieval-Augmented Generation)
- Chat endpoints with SSE streaming
- Vector embeddings with pgvector
- Model runtime with Ollama/vLLM

## Technology Stack

- **Runtime**: Java 21 (LTS) with virtual threads
- **Framework**: Spring Boot 3.3+
- **Build**: Gradle Kotlin DSL
- **Database**: PostgreSQL with Flyway migrations
- **Cache**: Redis with Spring Cache
- **Search**: OpenSearch with Spring Data
- **Storage**: MinIO for object storage
- **Messaging**: Apache Kafka with Schema Registry
- **AI**: Spring AI with pgvector embeddings
- **Observability**: Micrometer, OpenTelemetry, Prometheus, Grafana
- **Security**: Spring Security with Keycloak OIDC
- **Deployment**: Helm charts with Argo CD GitOps

## Development

### Local Development
```bash
# Start dependencies with Docker Compose
make dev-up

# Run services locally
./gradlew :services:catalog-service:bootRun
./gradlew :services:order-service:bootRun
./gradlew :services:ai-service:bootRun
./gradlew :services:gateway:bootRun
```

### Testing
```bash
# Run all tests
./gradlew test

# Run integration tests
./gradlew integrationTest

# Run load tests
make load

# Run chaos experiments
make chaos
```

## Monitoring and Observability

- **Grafana**: http://localhost:3000 (admin/admin)
- **Jaeger**: http://localhost:16686
- **Loki**: http://localhost:3100
- **Prometheus**: http://localhost:9090

## API Documentation

- **Gateway Swagger**: http://localhost:8080/swagger-ui.html
- **GraphQL Playground**: http://localhost:8080/graphql

## Security

- OIDC authentication via Keycloak
- JWT token validation
- mTLS for internal communication (optional)
- Network policies and security scanning

## GitOps and Progressive Delivery

- Argo CD for GitOps deployment
- Argo Rollouts for progressive delivery
- Feature flags with Unleash
- Chaos engineering with Chaos Mesh

## License

MIT License - see LICENSE file for details.
