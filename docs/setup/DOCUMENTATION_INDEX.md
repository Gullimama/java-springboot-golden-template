# Documentation Index

## 📚 Complete Documentation Suite

This repository contains comprehensive documentation for the Java Spring Boot Golden Template project. Below is a complete index of all available documentation.

## 🚀 Getting Started

### Essential Guides
- **[README.md](../../README.md)** - Project overview and quick start
- **[QUICK_START.md](QUICK_START.md)** - Essential commands and quick reference
- **[SETUP_GUIDE.md](SETUP_GUIDE.md)** - Complete step-by-step setup instructions
- **[PROJECT_SUMMARY.md](PROJECT_SUMMARY.md)** - Comprehensive project overview and completion status

### Deployment & Operations
- **[DEPLOYMENT_CHECKLIST.md](DEPLOYMENT_CHECKLIST.md)** - Pre and post-deployment verification checklist
- **[TROUBLESHOOTING.md](TROUBLESHOOTING.md)** - Common issues and solutions
- **[DOCUMENTATION_INDEX.md](DOCUMENTATION_INDEX.md)** - This file - complete documentation index

## 🏗️ Architecture & Design

### Architecture Documentation
- **[../architecture/README.md](../architecture/README.md)** - System architecture overview
- **[../adr/001-microservices-architecture.md](../adr/001-microservices-architecture.md)** - Microservices architecture decision
- **[../adr/002-spring-ai-integration.md](../adr/002-spring-ai-integration.md)** - Spring AI integration decision
- **[../adr/003-gitops-deployment.md](../adr/003-gitops-deployment.md)** - GitOps deployment decision

### Operations Documentation
- **[../operations/README.md](../operations/README.md)** - Operations and maintenance guide
- **[../runbooks/incident-response.md](../runbooks/incident-response.md)** - Incident response procedures
- **[../../platform/README.md](../../platform/README.md)** - Platform scripts and cluster management

## 🔧 Development & Testing

### Development Guides
- **[../CONTRIBUTING.md](../CONTRIBUTING.md)** - Development guidelines and contribution process
- **[../SECURITY.md](../SECURITY.md)** - Security policy and vulnerability reporting
- **[../CHANGELOG.md](../CHANGELOG.md)** - Project changelog and version history
- **[../LICENSE](../LICENSE)** - MIT License

### Testing Documentation
- **[../../tests/postman/collection.json](../../tests/postman/collection.json)** - Postman API test collection
- **[../../tests/postman/environment.json](../../tests/postman/environment.json)** - Postman environment variables
- **[../../tests/k6/load-test.js](../../tests/k6/load-test.js)** - k6 load testing scripts
- **[../../tests/chaos/](../../tests/chaos/)** - Chaos Mesh experiment configurations

## 📋 Configuration & Deployment

### Infrastructure
- **[../../infra/gitops/](../../infra/gitops/)** - GitOps configuration and Argo CD applications
- **[../../infra/charts/](../../infra/charts/)** - Helm charts for all services and dependencies
- **[../../platform/](../../platform/)** - Cluster bootstrap and management scripts
- **[../../pipelines/](../../pipelines/)** - Reusable CI/CD workflows

### Service Configuration
- **[../../services/gateway/](../../services/gateway/)** - API Gateway service
- **[../../services/catalog-service/](../../services/catalog-service/)** - Catalog service
- **[../../services/order-service/](../../services/order-service/)** - Order service
- **[../../services/ai-service/](../../services/ai-service/)** - AI service
- **[../../services/common/](../../services/common/)** - Common libraries and utilities

## 🎯 Quick Reference

### Essential Commands
```bash
# Quick start
make bootstrap && make deploy && make demo

# Development
make dev-up          # Start local environment
make dev-down        # Stop local environment
./gradlew build      # Build all services
./gradlew test       # Run tests

# Testing
make test-api        # Run API tests
make test-ai         # Test AI endpoints
make chaos           # Run chaos experiments
make load            # Run load tests

# Operations
make clean           # Clean up everything
./platform/health-check.sh  # Check cluster health
```

### Access URLs
| Service | URL | Credentials |
|---------|-----|-------------|
| **Gateway** | http://localhost:8080 | - |
| **Grafana** | http://localhost:3000 | admin/admin |
| **Prometheus** | http://localhost:9090 | - |
| **Jaeger** | http://localhost:16686 | - |
| **Argo CD** | https://localhost:8080 | admin/auto-generated |
| **Keycloak** | http://localhost:8080 | admin/admin |

## 📖 Documentation Structure

```
java-springboot-golden-template/
├── README.md                    # Project overview
├── Makefile                    # Build and deployment targets
├── .env                        # Environment variables
├── docs/                       # Complete documentation
│   ├── setup/                  # Setup and deployment guides
│   │   ├── SETUP_GUIDE.md      # Complete setup instructions
│   │   ├── QUICK_START.md      # Quick reference guide
│   │   ├── TROUBLESHOOTING.md  # Troubleshooting guide
│   │   ├── DEPLOYMENT_CHECKLIST.md # Deployment verification
│   │   ├── PROJECT_SUMMARY.md  # Project completion summary
│   │   └── DOCUMENTATION_INDEX.md # This file
│   ├── architecture/           # System architecture
│   ├── adr/                   # Architecture Decision Records
│   ├── operations/            # Operations guides
│   ├── runbooks/              # Incident response procedures
│   ├── CONTRIBUTING.md        # Development guidelines
│   ├── SECURITY.md            # Security policy
│   ├── CHANGELOG.md           # Version history
│   └── LICENSE                # MIT License
├── infra/                      # Infrastructure configuration
│   ├── charts/                 # Helm charts
│   ├── gitops/                # GitOps configuration
│   └── manifests/             # Kubernetes manifests
├── platform/                  # Platform management scripts
│   ├── bootstrap-cluster.sh   # Cluster bootstrap
│   ├── cleanup-cluster.sh    # Cluster cleanup
│   ├── health-check.sh       # Health verification
│   └── README.md              # Platform documentation
├── pipelines/                 # CI/CD workflows
│   ├── reusable-build.yml    # Build workflow
│   ├── reusable-deploy.yml   # Deploy workflow
│   └── reusable-test.yml     # Test workflow
├── services/                  # Microservices
│   ├── gateway/               # API Gateway
│   ├── catalog-service/       # Catalog service
│   ├── order-service/         # Order service
│   ├── ai-service/           # AI service
│   └── common/                # Common libraries
└── tests/                     # Testing resources
    ├── postman/               # API tests
    ├── k6/                    # Load tests
    └── chaos/                 # Chaos experiments
```

## 🎯 Documentation Usage Guide

### For New Users
1. Start with **[README.md](../../README.md)** for project overview
2. Follow **[SETUP_GUIDE.md](SETUP_GUIDE.md)** for complete setup
3. Use **[QUICK_START.md](QUICK_START.md)** for quick reference
4. Check **[TROUBLESHOOTING.md](TROUBLESHOOTING.md)** if issues arise

### For Developers
1. Read **[../CONTRIBUTING.md](../CONTRIBUTING.md)** for development guidelines
2. Review **[../architecture/](../architecture/)** for system design
3. Check **[../../tests/](../../tests/)** for testing resources
4. Use **[../../pipelines/](../../pipelines/)** for CI/CD workflows

### For Operators
1. Follow **[DEPLOYMENT_CHECKLIST.md](DEPLOYMENT_CHECKLIST.md)** for deployment
2. Use **[../../platform/](../../platform/)** scripts for cluster management
3. Review **[../operations/](../operations/)** for operations
4. Check **[../runbooks/](../runbooks/)** for incident response

### For Architects
1. Review **[../adr/](../adr/)** for architecture decisions
2. Study **[../architecture/](../architecture/)** for system design
3. Check **[PROJECT_SUMMARY.md](PROJECT_SUMMARY.md)** for completion status
4. Use **[../../infra/](../../infra/)** for infrastructure configuration

## 🔍 Finding Information

### By Topic
- **Setup & Installation**: [SETUP_GUIDE.md](SETUP_GUIDE.md), [QUICK_START.md](QUICK_START.md)
- **Architecture & Design**: [../architecture/](../architecture/), [../adr/](../adr/)
- **Operations & Maintenance**: [../operations/](../operations/), [../../platform/README.md](../../platform/README.md)
- **Troubleshooting**: [TROUBLESHOOTING.md](TROUBLESHOOTING.md)
- **Testing**: [../../tests/](../../tests/), [DEPLOYMENT_CHECKLIST.md](DEPLOYMENT_CHECKLIST.md)
- **Security**: [../SECURITY.md](../SECURITY.md), [../runbooks/](../runbooks/)
- **Development**: [../CONTRIBUTING.md](../CONTRIBUTING.md), [../../services/](../../services/)

### By Audience
- **End Users**: [../../README.md](../../README.md), [QUICK_START.md](QUICK_START.md)
- **Developers**: [../CONTRIBUTING.md](../CONTRIBUTING.md), [../../services/](../../services/), [../../tests/](../../tests/)
- **DevOps**: [SETUP_GUIDE.md](SETUP_GUIDE.md), [../../platform/](../../platform/), [../../infra/](../../infra/)
- **Architects**: [../architecture/](../architecture/), [../adr/](../adr/)
- **Operators**: [../operations/](../operations/), [TROUBLESHOOTING.md](TROUBLESHOOTING.md)

## 📞 Getting Help

### Documentation Issues
- Check the relevant documentation file
- Review the troubleshooting guide
- Check the deployment checklist

### Technical Issues
- Review the troubleshooting guide
- Check the logs and monitoring
- Use the health check scripts

### Community Support
- GitHub Issues for bugs and feature requests
- GitHub Discussions for questions and discussions
- Stack Overflow for technical questions

### Professional Support
- Contact the platform team
- Enterprise support channels
- Consulting services

---

**📚 This documentation suite provides everything needed to understand, deploy, operate, and maintain the Java Spring Boot Golden Template project.**
