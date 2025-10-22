# Architecture Documentation

This document provides a comprehensive overview of the Java Spring Boot Golden Template architecture.

## System Overview

The Java Spring Boot Golden Template is a production-ready microservices architecture built with modern cloud-native technologies. It demonstrates best practices for building scalable, observable, and maintainable distributed systems.

## Architecture Principles

1. **Microservices Architecture**: Each service has a single responsibility and can be developed, deployed, and scaled independently.
2. **Cloud-Native Design**: Built for Kubernetes with containerization, service mesh, and GitOps.
3. **Observability First**: Comprehensive monitoring, logging, and tracing from day one.
4. **Security by Design**: OAuth2/OIDC authentication, mTLS, and security scanning.
5. **AI-Enabled**: Integrated AI capabilities with Spring AI for modern applications.

## System Components

### Services

#### API Gateway (`gateway`)
- **Technology**: Spring Cloud Gateway
- **Purpose**: Single entry point for all client requests
- **Features**: 
  - Path-based routing
  - Authentication and authorization
  - Rate limiting
  - Circuit breakers
  - GraphQL federation

#### Catalog Service (`catalog-service`)
- **Technology**: Spring Boot 3.3+, JPA, GraphQL
- **Purpose**: Product catalog management
- **Features**:
  - REST and GraphQL APIs
  - Full-text search with OpenSearch
  - Object storage with MinIO
  - Event publishing with Kafka

#### Order Service (`order-service`)
- **Technology**: Spring Boot 3.3+, JPA, Redis
- **Purpose**: Order processing and management
- **Features**:
  - Order lifecycle management
  - Event-driven architecture
  - Redis caching
  - Saga pattern implementation

#### AI Service (`ai-service`)
- **Technology**: Spring AI, pgvector
- **Purpose**: AI capabilities and RAG
- **Features**:
  - Chat endpoints with streaming
  - Vector embeddings
  - Retrieval-Augmented Generation (RAG)
  - Model runtime integration

### Infrastructure

#### Data Layer
- **PostgreSQL**: Primary database with pgvector extension
- **Redis**: Caching and session storage
- **OpenSearch**: Full-text search and analytics
- **MinIO**: Object storage for assets

#### Messaging
- **Apache Kafka**: Event streaming and messaging
- **Schema Registry**: Avro schema management

#### Observability
- **Prometheus**: Metrics collection
- **Grafana**: Dashboards and visualization
- **Loki**: Log aggregation
- **Jaeger/Tempo**: Distributed tracing
- **Pyroscope**: Continuous profiling

#### Security
- **Keycloak**: OIDC identity provider
- **NGINX Ingress**: Load balancing and TLS termination
- **Network Policies**: Micro-segmentation
- **Cosign**: Image signing and verification

## Data Flow

### Request Flow
1. Client request → NGINX Ingress
2. NGINX Ingress → API Gateway
3. API Gateway → Service (with auth/rate limiting)
4. Service → Database/Cache/External APIs
5. Response ← Service ← API Gateway ← NGINX Ingress ← Client

### Event Flow
1. Service publishes event → Kafka
2. Kafka → Event consumers
3. Consumers update caches/databases
4. UI updates via WebSocket/SSE

## Security Architecture

### Authentication & Authorization
- OAuth2/OIDC with Keycloak
- JWT tokens for stateless authentication
- Role-based access control (RBAC)
- Service-to-service authentication

### Network Security
- Network policies for micro-segmentation
- mTLS for internal communication
- TLS termination at ingress
- Firewall rules and security groups

### Data Security
- Encryption at rest and in transit
- Secrets management with External Secrets Operator
- Image signing and verification
- Vulnerability scanning

## Observability Strategy

### Metrics
- Application metrics (Micrometer)
- Infrastructure metrics (Node Exporter)
- Business metrics (custom)
- SLO/SLI tracking

### Logging
- Structured JSON logging
- Centralized log aggregation (Loki)
- Log correlation with traces
- Log retention policies

### Tracing
- Distributed tracing with OpenTelemetry
- Trace correlation across services
- Performance bottleneck identification
- Error tracking and debugging

### Profiling
- Continuous profiling with Pyroscope
- CPU and memory profiling
- JVM profiling
- Performance optimization insights

## Deployment Architecture

### GitOps with Argo CD
- Declarative configuration
- Automated deployments
- Rollback capabilities
- Multi-environment support

### Progressive Delivery
- Canary deployments
- Blue-green deployments
- Feature flags
- A/B testing

### Scaling Strategy
- Horizontal Pod Autoscaling (HPA)
- Vertical Pod Autoscaling (VPA)
- Cluster autoscaling
- Load-based scaling

## Technology Choices

### Runtime
- **Java 21**: LTS version with virtual threads
- **Spring Boot 3.3+**: Latest stable version
- **GraalVM**: Native compilation support

### Build & Deploy
- **Gradle**: Build automation
- **Jib**: Container image building
- **Helm**: Package management
- **Argo CD**: GitOps deployment

### Data & Storage
- **PostgreSQL**: Relational database
- **Redis**: In-memory cache
- **OpenSearch**: Search and analytics
- **MinIO**: Object storage

### AI & ML
- **Spring AI**: AI integration framework
- **pgvector**: Vector database
- **Ollama**: Local model runtime
- **OpenAI**: Cloud AI services

## Performance Characteristics

### Latency Targets
- API Gateway: < 100ms (p95)
- Catalog Service: < 200ms (p95)
- Order Service: < 300ms (p95)
- AI Service: < 2s (p95)

### Throughput Targets
- API Gateway: 1000 RPS
- Catalog Service: 500 RPS
- Order Service: 300 RPS
- AI Service: 100 RPS

### Availability Targets
- Overall system: 99.9% uptime
- Critical services: 99.95% uptime
- Data consistency: 99.99%

## Disaster Recovery

### Backup Strategy
- Database backups (daily)
- Configuration backups (Git)
- Image registry backups
- Disaster recovery procedures

### Recovery Procedures
- RTO: 4 hours
- RPO: 1 hour
- Multi-region deployment
- Failover procedures

## Cost Optimization

### Resource Management
- Right-sizing containers
- Spot instances for non-critical workloads
- Auto-scaling policies
- Resource quotas

### Monitoring & Alerting
- Cost monitoring dashboards
- Resource utilization alerts
- Budget alerts
- Optimization recommendations
