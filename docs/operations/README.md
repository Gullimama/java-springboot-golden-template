# Operations Guide

This guide provides operational procedures for the Java Spring Boot Golden Template system.

## Prerequisites

### Required Tools
- `kubectl` (v1.28+)
- `helm` (v3.12+)
- `argocd` CLI
- `docker` or `podman`
- `jq` for JSON processing

### Required Access
- AKS cluster access
- GitHub Container Registry access
- Argo CD admin access

## Deployment Procedures

### Initial Setup

1. **Clone Repository**
   ```bash
   git clone https://github.com/example/java-springboot-golden-template.git
   cd java-springboot-golden-template
   ```

2. **Configure Environment**
   ```bash
   export KUBECONFIG=~/.kube/config
   export GITHUB_TOKEN=your_github_token
   export REGISTRY=ghcr.io/your-org
   ```

3. **Bootstrap Cluster**
   ```bash
   make bootstrap
   ```

4. **Deploy Services**
   ```bash
   make deploy
   ```

5. **Run Demo**
   ```bash
   make demo
   ```

### Service Management

#### Deploying a Service
```bash
# Deploy specific service
kubectl apply -f infra/gitops/services/catalog-service.yaml

# Check deployment status
kubectl get pods -n services -l app=catalog-service
```

#### Updating a Service
```bash
# Update image tag
kubectl set image deployment/catalog-service catalog-service=ghcr.io/example/catalog-service:v1.1.0 -n services

# Check rollout status
kubectl rollout status deployment/catalog-service -n services
```

#### Rolling Back a Service
```bash
# Rollback to previous version
kubectl rollout undo deployment/catalog-service -n services

# Check rollback status
kubectl rollout status deployment/catalog-service -n services
```

## Monitoring and Observability

### Accessing Dashboards

#### Grafana
```bash
# Port forward to Grafana
kubectl port-forward svc/grafana 3000:80 -n monitoring

# Access at http://localhost:3000
# Default credentials: admin/admin
```

#### Jaeger
```bash
# Port forward to Jaeger
kubectl port-forward svc/jaeger 16686:80 -n monitoring

# Access at http://localhost:16686
```

#### Prometheus
```bash
# Port forward to Prometheus
kubectl port-forward svc/prometheus 9090:80 -n monitoring

# Access at http://localhost:9090
```

### Key Metrics to Monitor

#### Application Metrics
- Request rate (RPS)
- Response time (p95, p99)
- Error rate
- Active connections
- Memory usage
- CPU usage

#### Infrastructure Metrics
- Node CPU/Memory usage
- Pod resource usage
- Network I/O
- Disk I/O
- Storage usage

#### Business Metrics
- Orders per minute
- Product views
- AI requests
- Cache hit rate
- Database connections

### Alerting Rules

#### Critical Alerts
- Service down (pod not ready)
- High error rate (>5%)
- High response time (>2s p95)
- Resource exhaustion
- Database connection failures

#### Warning Alerts
- High CPU usage (>80%)
- High memory usage (>80%)
- Disk space low (<20%)
- Slow queries
- Cache miss rate high

## Troubleshooting

### Common Issues

#### Service Not Starting
```bash
# Check pod status
kubectl get pods -n services

# Check pod logs
kubectl logs -f deployment/catalog-service -n services

# Check events
kubectl get events -n services --sort-by='.lastTimestamp'
```

#### Database Connection Issues
```bash
# Check database connectivity
kubectl exec -it deployment/catalog-service -n services -- nc -zv postgresql.platform.svc.cluster.local 5432

# Check database logs
kubectl logs -f deployment/postgresql -n platform
```

#### Kafka Issues
```bash
# Check Kafka connectivity
kubectl exec -it deployment/catalog-service -n services -- nc -zv kafka.platform.svc.cluster.local 9092

# Check Kafka logs
kubectl logs -f deployment/kafka -n platform
```

#### AI Service Issues
```bash
# Check AI service logs
kubectl logs -f deployment/ai-service -n services

# Check model availability
kubectl exec -it deployment/ai-service -n services -- curl -s http://localhost:11434/api/tags
```

### Performance Issues

#### High Response Times
1. Check service metrics in Grafana
2. Review Jaeger traces for bottlenecks
3. Check database query performance
4. Verify cache hit rates
5. Check network latency

#### Memory Issues
1. Check JVM heap usage
2. Review garbage collection logs
3. Check for memory leaks
4. Adjust JVM parameters if needed

#### CPU Issues
1. Check CPU usage per pod
2. Review application profiling
3. Check for infinite loops
4. Optimize algorithms if needed

## Security Operations

### Access Management

#### Service Account Management
```bash
# Create service account
kubectl create serviceaccount catalog-service-sa -n services

# Create role binding
kubectl create rolebinding catalog-service-rb --clusterrole=edit --serviceaccount=services:catalog-service-sa -n services
```

#### Secret Management
```bash
# Create secret
kubectl create secret generic db-secret --from-literal=password=secretpassword -n services

# Update secret
kubectl create secret generic db-secret --from-literal=password=newpassword -n services --dry-run=client -o yaml | kubectl apply -f -
```

### Security Scanning

#### Image Scanning
```bash
# Scan images with Trivy
trivy image ghcr.io/example/catalog-service:latest

# Scan for vulnerabilities
trivy image --severity HIGH,CRITICAL ghcr.io/example/catalog-service:latest
```

#### Policy Enforcement
```bash
# Check Kyverno policies
kubectl get policy -A

# Check policy violations
kubectl get policyreport -A
```

## Backup and Recovery

### Database Backup
```bash
# Create backup
kubectl exec -it deployment/postgresql -n platform -- pg_dump -U catalog catalog > backup.sql

# Restore backup
kubectl exec -i deployment/postgresql -n platform -- psql -U catalog catalog < backup.sql
```

### Configuration Backup
```bash
# Backup all configurations
kubectl get all -A -o yaml > cluster-backup.yaml

# Backup specific namespace
kubectl get all -n services -o yaml > services-backup.yaml
```

### Disaster Recovery
1. Restore from backup
2. Verify service health
3. Check data consistency
4. Update DNS records
5. Notify stakeholders

## Scaling Operations

### Horizontal Scaling
```bash
# Scale service
kubectl scale deployment catalog-service --replicas=5 -n services

# Check scaling status
kubectl get hpa -n services
```

### Vertical Scaling
```bash
# Update resource limits
kubectl patch deployment catalog-service -n services -p '{"spec":{"template":{"spec":{"containers":[{"name":"catalog-service","resources":{"limits":{"memory":"2Gi"}}}]}}}}'
```

## Maintenance

### Rolling Updates
```bash
# Update service
kubectl set image deployment/catalog-service catalog-service=ghcr.io/example/catalog-service:v1.2.0 -n services

# Monitor rollout
kubectl rollout status deployment/catalog-service -n services
```

### Maintenance Windows
1. Schedule maintenance window
2. Notify users
3. Perform maintenance
4. Verify service health
5. Close maintenance window

## Cost Optimization

### Resource Optimization
1. Review resource requests and limits
2. Implement HPA and VPA
3. Use spot instances for non-critical workloads
4. Optimize container images
5. Implement resource quotas

### Monitoring Costs
1. Set up cost monitoring dashboards
2. Configure budget alerts
3. Review resource usage regularly
4. Optimize based on usage patterns

## Incident Response

### Incident Classification
- **P1**: Critical service down
- **P2**: High impact performance issues
- **P3**: Low impact issues
- **P4**: Minor issues

### Response Procedures
1. Acknowledge incident
2. Assess impact
3. Implement workaround if needed
4. Root cause analysis
5. Post-incident review
6. Implement preventive measures

### Communication
1. Internal team notification
2. Stakeholder communication
3. Status page updates
4. Resolution communication
5. Lessons learned sharing
