# Platform Scripts

This directory contains cluster bootstrap and management scripts for the Java Spring Boot Golden Template platform.

## Scripts Overview

### 🚀 Bootstrap Scripts

#### `bootstrap-cluster.sh`
Complete cluster setup script that:
- Creates all required namespaces
- Installs Helm repositories
- Deploys operators (Argo CD, NGINX Ingress, Prometheus, Chaos Mesh, External Secrets)
- Applies all dependencies and services
- Waits for all components to be ready

**Usage:**
```bash
./platform/bootstrap-cluster.sh
```

#### `cleanup-cluster.sh`
Complete cluster cleanup script that:
- Deletes all Argo CD applications
- Removes all dependencies
- Uninstalls Helm releases
- Deletes namespaces
- Cleans up persistent volumes and CRDs

**Usage:**
```bash
./platform/cleanup-cluster.sh
```

#### `health-check.sh`
Comprehensive health check script that:
- Verifies cluster connectivity
- Checks all namespaces
- Validates pod health and readiness
- Checks service endpoints
- Monitors resource usage
- Provides troubleshooting guidance

**Usage:**
```bash
./platform/health-check.sh
```

## Prerequisites

### Required Tools
- `kubectl` (v1.28+)
- `helm` (v3.12+)
- Access to a Kubernetes cluster

### Required Permissions
- Cluster admin access
- Ability to create namespaces
- Ability to install Helm charts
- Ability to create CRDs

## Quick Start

### 1. Bootstrap the Cluster
```bash
# Make scripts executable
chmod +x platform/*.sh

# Bootstrap the entire cluster
./platform/bootstrap-cluster.sh
```

### 2. Verify Health
```bash
# Check all components
./platform/health-check.sh
```

### 3. Clean Up (when done)
```bash
# Remove all resources
./platform/cleanup-cluster.sh
```

## What Gets Installed

### Operators
- **Argo CD** - GitOps continuous deployment
- **NGINX Ingress Controller** - Load balancing and TLS termination
- **Prometheus Stack** - Monitoring and alerting
- **Chaos Mesh** - Chaos engineering
- **External Secrets Operator** - Secrets management
- **Strimzi Kafka Operator** - Kafka cluster management

### Dependencies
- **PostgreSQL** - Primary database
- **Redis** - Caching and session storage
- **Kafka** - Event streaming
- **OpenSearch** - Full-text search
- **MinIO** - Object storage
- **Keycloak** - Identity and access management
- **Unleash** - Feature flags

### Services
- **API Gateway** - Spring Cloud Gateway
- **Catalog Service** - Product management
- **Order Service** - Order processing
- **AI Service** - AI capabilities

## Access URLs

After successful bootstrap, you can access:

- **Argo CD**: `https://argocd.local` (admin/auto-generated-password)
- **Grafana**: `http://grafana.local` (admin/admin)
- **Prometheus**: `http://prometheus.local`
- **Jaeger**: `http://jaeger.local`
- **Keycloak**: `http://keycloak.local` (admin/admin)
- **Unleash**: `http://unleash.local`

## Troubleshooting

### Common Issues

#### Pods Not Starting
```bash
# Check pod status
kubectl get pods -A

# Check pod logs
kubectl logs -f <pod-name> -n <namespace>

# Check pod events
kubectl describe pod <pod-name> -n <namespace>
```

#### Services Not Accessible
```bash
# Check service endpoints
kubectl get endpoints -n <namespace>

# Check ingress status
kubectl get ingress -A

# Check network policies
kubectl get networkpolicy -A
```

#### Resource Issues
```bash
# Check node resources
kubectl top nodes

# Check pod resources
kubectl top pods -A

# Check resource quotas
kubectl get resourcequota -A
```

### Health Check Commands

```bash
# Check cluster status
kubectl cluster-info

# Check all namespaces
kubectl get namespaces

# Check all pods
kubectl get pods -A

# Check all services
kubectl get services -A

# Check all ingress
kubectl get ingress -A

# Check recent events
kubectl get events --sort-by='.lastTimestamp' --all-namespaces
```

## Customization

### Environment Variables
You can customize the bootstrap process by setting environment variables:

```bash
# Custom registry
export REGISTRY=your-registry.com

# Custom namespace
export NAMESPACE_PREFIX=my-app

# Custom Helm values
export HELM_VALUES_FILE=my-values.yaml

# Run bootstrap
./platform/bootstrap-cluster.sh
```

### Custom Configurations
- Modify Helm values in `infra/charts/`
- Update Kubernetes manifests in `infra/gitops/`
- Customize scripts for your specific needs

## Security Considerations

### Network Policies
- Network policies are applied for micro-segmentation
- Services can only communicate with authorized endpoints
- Ingress traffic is controlled through NGINX Ingress

### RBAC
- Service accounts with minimal required permissions
- Role-based access control for all components
- Secrets management through External Secrets Operator

### Image Security
- All images are scanned for vulnerabilities
- Images are signed with Cosign
- Kyverno policies enforce security requirements

## Monitoring and Observability

### Metrics
- Prometheus collects metrics from all components
- Grafana dashboards for visualization
- Custom metrics for business KPIs

### Logging
- Centralized logging with Loki
- Structured JSON logs
- Log correlation with traces

### Tracing
- Distributed tracing with Jaeger
- End-to-end request tracing
- Performance bottleneck identification

## Backup and Recovery

### Data Backup
- Database backups with pg_dump
- Configuration backups in Git
- Image registry backups

### Disaster Recovery
- RTO: 4 hours
- RPO: 1 hour
- Multi-region deployment support

## Cost Optimization

### Resource Management
- Right-sizing containers
- Auto-scaling policies
- Resource quotas and limits

### Monitoring
- Cost monitoring dashboards
- Resource utilization alerts
- Optimization recommendations

## Support

For issues or questions:
1. Check the health check output
2. Review logs and events
3. Consult the troubleshooting guide
4. Create an issue in the repository
5. Contact the platform team
