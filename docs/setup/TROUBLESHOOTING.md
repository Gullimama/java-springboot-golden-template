# Troubleshooting Guide

## 🚨 Common Issues & Solutions

### 1. Pods Not Starting

#### Symptoms
- Pods stuck in `Pending` or `CrashLoopBackOff` state
- Pods not reaching `Ready` state

#### Diagnosis
```bash
# Check pod status
kubectl get pods -A

# Check pod events
kubectl describe pod <pod-name> -n <namespace>

# Check pod logs
kubectl logs <pod-name> -n <namespace>

# Check resource usage
kubectl top pods -A
kubectl top nodes
```

#### Solutions

**Insufficient Resources**
```bash
# Check node resources
kubectl describe nodes

# Check resource requests/limits
kubectl get pods -o wide -A

# Scale down if needed
kubectl scale deployment <deployment-name> -n <namespace> --replicas=1
```

**Image Pull Issues**
```bash
# Check image pull secrets
kubectl get secrets -A | grep docker

# Check image availability
docker pull <image-name>

# Update image pull policy
kubectl patch deployment <deployment-name> -n <namespace> -p '{"spec":{"template":{"spec":{"containers":[{"name":"<container-name>","imagePullPolicy":"IfNotPresent"}]}}}}'
```

**Configuration Issues**
```bash
# Check ConfigMaps
kubectl get configmaps -A
kubectl describe configmap <configmap-name> -n <namespace>

# Check Secrets
kubectl get secrets -A
kubectl describe secret <secret-name> -n <namespace>
```

### 2. Services Not Accessible

#### Symptoms
- Services not responding to requests
- 503 Service Unavailable errors
- Connection timeouts

#### Diagnosis
```bash
# Check service endpoints
kubectl get endpoints -A
kubectl describe endpoints <service-name> -n <namespace>

# Check service status
kubectl get services -A
kubectl describe service <service-name> -n <namespace>

# Check ingress status
kubectl get ingress -A
kubectl describe ingress <ingress-name> -n <namespace>

# Test service connectivity
kubectl exec -n <namespace> -it <pod-name> -- curl <service-name>:<port>
```

#### Solutions

**No Endpoints**
```bash
# Check pod labels match service selector
kubectl get pods -n <namespace> --show-labels
kubectl get service <service-name> -n <namespace> -o yaml

# Fix label mismatch
kubectl label pod <pod-name> -n <namespace> app=<correct-label>
```

**Ingress Issues**
```bash
# Check ingress controller
kubectl get pods -n ingress-nginx
kubectl logs -n ingress-nginx -l app.kubernetes.io/name=ingress-nginx-controller

# Check ingress configuration
kubectl get ingress -A -o yaml
```

**Network Policies**
```bash
# Check network policies
kubectl get networkpolicy -A
kubectl describe networkpolicy <policy-name> -n <namespace>

# Temporarily disable network policies
kubectl delete networkpolicy <policy-name> -n <namespace>
```

### 3. Database Connection Issues

#### Symptoms
- Database connection timeouts
- Authentication failures
- Schema migration errors

#### Diagnosis
```bash
# Check database pods
kubectl get pods -n platform -l app=postgresql

# Check database logs
kubectl logs -n platform -l app=postgresql

# Test database connection
kubectl exec -n platform -it <postgresql-pod> -- psql -U catalog -d catalog

# Check database service
kubectl get service postgresql -n platform
kubectl describe service postgresql -n platform
```

#### Solutions

**Connection String Issues**
```bash
# Check application configuration
kubectl get configmap <service-name> -n services -o yaml

# Update database URL
kubectl patch configmap <service-name> -n services --type merge -p '{"data":{"spring.datasource.url":"jdbc:postgresql://postgresql:5432/catalog"}}'
```

**Authentication Issues**
```bash
# Check database credentials
kubectl get secret postgresql-secret -n platform -o yaml

# Reset database password
kubectl patch secret postgresql-secret -n platform --type merge -p '{"data":{"password":"'$(echo -n 'newpassword' | base64)'"}}'
```

**Schema Issues**
```bash
# Check Flyway logs
kubectl logs -n services -l app=catalog-service | grep -i flyway

# Manually run migrations
kubectl exec -n services -it <catalog-service-pod> -- ./gradlew flywayMigrate
```

### 4. Kafka Issues

#### Symptoms
- Kafka connection failures
- Message publishing/consuming errors
- Topic creation issues

#### Diagnosis
```bash
# Check Kafka pods
kubectl get pods -n platform -l app=kafka

# Check Kafka logs
kubectl logs -n platform -l app=kafka

# Test Kafka connectivity
kubectl exec -n platform -it <kafka-pod> -- kafka-topics --bootstrap-server localhost:9092 --list

# Check Kafka service
kubectl get service kafka -n platform
```

#### Solutions

**Connection Issues**
```bash
# Check Kafka configuration
kubectl get configmap kafka-config -n platform -o yaml

# Update Kafka bootstrap servers
kubectl patch configmap <service-name> -n services --type merge -p '{"data":{"spring.kafka.bootstrap-servers":"kafka:9092"}}'
```

**Topic Issues**
```bash
# Create topics manually
kubectl exec -n platform -it <kafka-pod> -- kafka-topics --bootstrap-server localhost:9092 --create --topic catalog.product.created.v1

# Check topic configuration
kubectl exec -n platform -it <kafka-pod> -- kafka-topics --bootstrap-server localhost:9092 --describe --topic catalog.product.created.v1
```

### 5. Argo CD Issues

#### Symptoms
- Applications not syncing
- Deployment failures
- Resource conflicts

#### Diagnosis
```bash
# Check Argo CD pods
kubectl get pods -n argocd

# Check Argo CD logs
kubectl logs -n argocd -l app.kubernetes.io/name=argocd-server

# Check applications
kubectl get applications -n argocd
kubectl describe application <app-name> -n argocd

# Check application sync status
kubectl get applications -n argocd -o wide
```

#### Solutions

**Sync Issues**
```bash
# Force sync application
kubectl patch application <app-name> -n argocd --type merge -p '{"spec":{"syncPolicy":{"automated":{"prune":true,"selfHeal":true}}}}'

# Manual sync
kubectl exec -n argocd -it <argocd-server-pod> -- argocd app sync <app-name>
```

**Resource Conflicts**
```bash
# Check for conflicting resources
kubectl get all -A | grep <resource-name>

# Delete conflicting resources
kubectl delete <resource-type> <resource-name> -n <namespace>

# Refresh application
kubectl exec -n argocd -it <argocd-server-pod> -- argocd app get <app-name>
```

### 6. Monitoring Issues

#### Symptoms
- Metrics not appearing
- Dashboards not loading
- Alerts not firing

#### Diagnosis
```bash
# Check Prometheus targets
curl http://localhost:9090/api/v1/targets

# Check Grafana datasources
curl http://localhost:3000/api/datasources

# Check Jaeger services
curl http://localhost:16686/api/services

# Check monitoring pods
kubectl get pods -n monitoring
```

#### Solutions

**Metrics Issues**
```bash
# Check Prometheus configuration
kubectl get configmap prometheus-config -n monitoring -o yaml

# Restart Prometheus
kubectl rollout restart deployment prometheus -n monitoring

# Check service discovery
kubectl get pods -A --show-labels | grep prometheus.io/scrape
```

**Dashboard Issues**
```bash
# Check Grafana configuration
kubectl get configmap grafana-datasources -n monitoring -o yaml

# Restart Grafana
kubectl rollout restart deployment grafana -n monitoring

# Check dashboard imports
kubectl logs -n monitoring -l app=grafana | grep -i dashboard
```

### 7. Security Issues

#### Symptoms
- Authentication failures
- Authorization errors
- Certificate issues

#### Diagnosis
```bash
# Check Keycloak pods
kubectl get pods -n platform -l app=keycloak

# Check Keycloak logs
kubectl logs -n platform -l app=keycloak

# Test authentication
curl -X POST http://localhost:8080/auth/realms/demo/protocol/openid-connect/token \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "username=admin&password=admin&grant_type=password&client_id=spa"
```

#### Solutions

**Authentication Issues**
```bash
# Check Keycloak configuration
kubectl get configmap keycloak-config -n platform -o yaml

# Reset Keycloak admin password
kubectl patch secret keycloak-secret -n platform --type merge -p '{"data":{"password":"'$(echo -n 'newpassword' | base64)'"}}'
```

**Certificate Issues**
```bash
# Check certificate status
kubectl get certificates -A
kubectl describe certificate <cert-name> -n <namespace>

# Check certificate secrets
kubectl get secrets -A | grep tls
kubectl describe secret <tls-secret> -n <namespace>
```

## 🔍 Debug Commands

### System Health
```bash
# Overall cluster health
kubectl get nodes
kubectl get pods -A
kubectl get services -A
kubectl get ingress -A

# Resource usage
kubectl top nodes
kubectl top pods -A

# Events
kubectl get events --sort-by='.lastTimestamp' --all-namespaces
```

### Service-Specific Debug
```bash
# Check specific service
kubectl get pods -n services -l app=gateway
kubectl describe pod <pod-name> -n services
kubectl logs <pod-name> -n services

# Check service connectivity
kubectl exec -n services -it <pod-name> -- curl localhost:8080/actuator/health

# Check service configuration
kubectl get configmap <service-name> -n services -o yaml
kubectl get secret <service-name> -n services -o yaml
```

### Network Debug
```bash
# Check network policies
kubectl get networkpolicy -A
kubectl describe networkpolicy <policy-name> -n <namespace>

# Test network connectivity
kubectl exec -n services -it <pod-name> -- ping <target-host>
kubectl exec -n services -it <pod-name> -- nslookup <target-host>
```

### Storage Debug
```bash
# Check persistent volumes
kubectl get pv,pvc -A

# Check storage classes
kubectl get storageclass

# Check volume mounts
kubectl describe pod <pod-name> -n <namespace> | grep -A 10 "Mounts:"
```

## 📊 Performance Issues

### High Resource Usage
```bash
# Check resource usage
kubectl top nodes
kubectl top pods -A

# Check resource limits
kubectl get pods -A -o jsonpath='{range .items[*]}{.metadata.name}{"\t"}{.spec.containers[*].resources}{"\n"}{end}'

# Scale services
kubectl scale deployment <deployment-name> -n <namespace> --replicas=<replica-count>
```

### Slow Response Times
```bash
# Check application metrics
curl http://localhost:9090/api/v1/query?query=spring_boot_application_ready

# Check database performance
kubectl exec -n platform -it <postgresql-pod> -- psql -U catalog -d catalog -c "SELECT * FROM pg_stat_activity;"

# Check cache performance
kubectl exec -n platform -it <redis-pod> -- redis-cli info stats
```

## 🆘 Emergency Procedures

### Complete Reset
```bash
# Stop all services
kubectl delete -f infra/gitops/app-of-apps.yaml
kubectl delete -f infra/gitops/dependencies.yaml
kubectl delete -f infra/gitops/services.yaml

# Clean up namespaces
kubectl delete namespace services platform monitoring argocd

# Restart from scratch
make bootstrap && make deploy && make demo
```

### Data Recovery
```bash
# Backup database
kubectl exec -n platform -it <postgresql-pod> -- pg_dump -U catalog catalog > backup.sql

# Restore database
kubectl exec -n platform -i <postgresql-pod> -- psql -U catalog catalog < backup.sql

# Backup Redis
kubectl exec -n platform -it <redis-pod> -- redis-cli BGSAVE
```

### Log Collection
```bash
# Collect all logs
kubectl logs -n services -l app=gateway > gateway.log
kubectl logs -n services -l app=catalog-service > catalog.log
kubectl logs -n services -l app=order-service > order.log
kubectl logs -n services -l app=ai-service > ai.log

# Collect system logs
kubectl get events --sort-by='.lastTimestamp' --all-namespaces > events.log
```

## 📞 Getting Help

### Documentation
- [Setup Guide](SETUP_GUIDE.md)
- [Architecture Guide](docs/architecture/README.md)
- [Operations Guide](docs/operations/README.md)

### Community
- GitHub Issues
- Stack Overflow
- Spring Boot Community
- Kubernetes Community

### Professional Support
- Contact the platform team
- Enterprise support channels
- Consulting services

---

**Remember**: Always check the logs first, then work your way up the stack from pods to services to ingress!
