# Incident Response Runbook

## Overview
This runbook provides step-by-step procedures for responding to incidents in the Java Spring Boot Golden Template system.

## Incident Classification

### P1 - Critical
- **Definition**: Complete service outage or data loss
- **Response Time**: 15 minutes
- **Examples**: 
  - All services down
  - Database corruption
  - Security breach
  - Data loss

### P2 - High
- **Definition**: Significant service degradation
- **Response Time**: 1 hour
- **Examples**:
  - High error rates (>10%)
  - Slow response times (>5s)
  - Partial service outage
  - Performance degradation

### P3 - Medium
- **Definition**: Minor service issues
- **Response Time**: 4 hours
- **Examples**:
  - Intermittent errors
  - Slow response times (<2s)
  - Feature not working
  - Minor performance issues

### P4 - Low
- **Definition**: Cosmetic or minor issues
- **Response Time**: 24 hours
- **Examples**:
  - UI issues
  - Documentation problems
  - Non-critical features
  - Minor bugs

## Response Procedures

### Initial Response (0-15 minutes)

1. **Acknowledge Incident**
   ```bash
   # Check service status
   kubectl get pods -A
   kubectl get services -A
   kubectl get ingress -A
   ```

2. **Assess Impact**
   ```bash
   # Check metrics
   kubectl top pods -A
   kubectl top nodes
   
   # Check logs
   kubectl logs -f deployment/catalog-service -n services --tail=100
   ```

3. **Notify Team**
   - Send alert to team channel
   - Update status page
   - Notify stakeholders

### Investigation (15-60 minutes)

1. **Gather Information**
   ```bash
   # Check pod status
   kubectl describe pod <pod-name> -n services
   
   # Check events
   kubectl get events -n services --sort-by='.lastTimestamp'
   
   # Check resource usage
   kubectl top pods -n services
   ```

2. **Check Dependencies**
   ```bash
   # Check database
   kubectl exec -it deployment/postgresql -n platform -- psql -U catalog -d catalog -c "SELECT 1"
   
   # Check Redis
   kubectl exec -it deployment/redis -n platform -- redis-cli ping
   
   # Check Kafka
   kubectl exec -it deployment/kafka -n platform -- kafka-topics --bootstrap-server localhost:9092 --list
   ```

3. **Review Logs**
   ```bash
   # Application logs
   kubectl logs -f deployment/catalog-service -n services --tail=1000
   
   # System logs
   kubectl logs -f deployment/catalog-service -n services --previous
   ```

### Resolution (1-4 hours)

1. **Implement Workaround**
   ```bash
   # Scale up service
   kubectl scale deployment catalog-service --replicas=3 -n services
   
   # Restart service
   kubectl rollout restart deployment/catalog-service -n services
   
   # Check rollout status
   kubectl rollout status deployment/catalog-service -n services
   ```

2. **Apply Fix**
   ```bash
   # Update configuration
   kubectl apply -f infra/gitops/services/catalog-service.yaml
   
   # Update image
   kubectl set image deployment/catalog-service catalog-service=ghcr.io/example/catalog-service:v1.1.1 -n services
   ```

3. **Verify Resolution**
   ```bash
   # Check service health
   kubectl get pods -n services
   kubectl get services -n services
   
   # Test endpoints
   curl -f http://localhost:8080/api/v1/gateway/health
   ```

### Post-Incident (4-24 hours)

1. **Root Cause Analysis**
   - Review logs and metrics
   - Identify root cause
   - Document findings
   - Create timeline

2. **Post-Incident Review**
   - Schedule meeting
   - Review response process
   - Identify improvements
   - Update runbooks

3. **Preventive Measures**
   - Implement fixes
   - Update monitoring
   - Improve documentation
   - Train team

## Common Scenarios

### Service Down

1. **Check Pod Status**
   ```bash
   kubectl get pods -n services
   kubectl describe pod <pod-name> -n services
   ```

2. **Check Logs**
   ```bash
   kubectl logs -f deployment/catalog-service -n services
   ```

3. **Restart Service**
   ```bash
   kubectl rollout restart deployment/catalog-service -n services
   ```

4. **Check Dependencies**
   ```bash
   kubectl get pods -n platform
   kubectl logs -f deployment/postgresql -n platform
   ```

### High Error Rate

1. **Check Metrics**
   ```bash
   kubectl top pods -n services
   kubectl get hpa -n services
   ```

2. **Review Logs**
   ```bash
   kubectl logs -f deployment/catalog-service -n services --tail=1000 | grep ERROR
   ```

3. **Check Dependencies**
   ```bash
   kubectl exec -it deployment/catalog-service -n services -- nc -zv postgresql.platform.svc.cluster.local 5432
   ```

4. **Scale Service**
   ```bash
   kubectl scale deployment catalog-service --replicas=5 -n services
   ```

### Database Issues

1. **Check Database Status**
   ```bash
   kubectl get pods -n platform -l app=postgresql
   kubectl logs -f deployment/postgresql -n platform
   ```

2. **Check Connections**
   ```bash
   kubectl exec -it deployment/postgresql -n platform -- psql -U catalog -d catalog -c "SELECT count(*) FROM pg_stat_activity;"
   ```

3. **Check Disk Space**
   ```bash
   kubectl exec -it deployment/postgresql -n platform -- df -h
   ```

4. **Restart Database**
   ```bash
   kubectl rollout restart deployment/postgresql -n platform
   ```

### Kafka Issues

1. **Check Kafka Status**
   ```bash
   kubectl get pods -n platform -l app=kafka
   kubectl logs -f deployment/kafka -n platform
   ```

2. **Check Topics**
   ```bash
   kubectl exec -it deployment/kafka -n platform -- kafka-topics --bootstrap-server localhost:9092 --list
   ```

3. **Check Consumer Groups**
   ```bash
   kubectl exec -it deployment/kafka -n platform -- kafka-consumer-groups --bootstrap-server localhost:9092 --list
   ```

### AI Service Issues

1. **Check AI Service Status**
   ```bash
   kubectl get pods -n services -l app=ai-service
   kubectl logs -f deployment/ai-service -n services
   ```

2. **Check Model Availability**
   ```bash
   kubectl exec -it deployment/ai-service -n services -- curl -s http://localhost:11434/api/tags
   ```

3. **Check Vector Database**
   ```bash
   kubectl exec -it deployment/postgresql -n platform -- psql -U catalog -d catalog -c "SELECT count(*) FROM embeddings;"
   ```

## Escalation Procedures

### Level 1 - On-Call Engineer
- **Responsibilities**: Initial response, basic troubleshooting
- **Escalation**: If issue not resolved in 30 minutes

### Level 2 - Senior Engineer
- **Responsibilities**: Complex troubleshooting, system analysis
- **Escalation**: If issue not resolved in 2 hours

### Level 3 - Principal Engineer
- **Responsibilities**: Architecture issues, major system changes
- **Escalation**: If issue not resolved in 4 hours

### Level 4 - Engineering Manager
- **Responsibilities**: Business impact, resource allocation
- **Escalation**: If issue not resolved in 8 hours

## Communication Templates

### Initial Alert
```
🚨 INCIDENT ALERT
Service: [Service Name]
Severity: P[1-4]
Status: Investigating
Impact: [Description]
Time: [Timestamp]
Assigned: [Engineer Name]
```

### Status Update
```
📊 INCIDENT UPDATE
Service: [Service Name]
Severity: P[1-4]
Status: [Investigating/Resolved]
Impact: [Description]
Progress: [What's been done]
Next Steps: [What's next]
ETA: [Estimated resolution time]
```

### Resolution
```
✅ INCIDENT RESOLVED
Service: [Service Name]
Severity: P[1-4]
Status: Resolved
Root Cause: [Brief description]
Resolution: [What was done]
Prevention: [Preventive measures]
```

## Tools and Commands

### Monitoring Commands
```bash
# Check cluster status
kubectl get nodes
kubectl get pods -A
kubectl top nodes
kubectl top pods -A

# Check service status
kubectl get services -A
kubectl get ingress -A
kubectl get endpoints -A

# Check events
kubectl get events -A --sort-by='.lastTimestamp'
```

### Logging Commands
```bash
# Application logs
kubectl logs -f deployment/<service-name> -n services

# System logs
kubectl logs -f deployment/<service-name> -n services --previous

# Multiple pods
kubectl logs -f -l app=<service-name> -n services
```

### Debugging Commands
```bash
# Pod details
kubectl describe pod <pod-name> -n services

# Service details
kubectl describe service <service-name> -n services

# Ingress details
kubectl describe ingress <ingress-name> -n services

# Network policy
kubectl describe networkpolicy <policy-name> -n services
```

### Recovery Commands
```bash
# Restart service
kubectl rollout restart deployment/<service-name> -n services

# Scale service
kubectl scale deployment/<service-name> --replicas=<count> -n services

# Update image
kubectl set image deployment/<service-name> <container-name>=<new-image> -n services

# Rollback
kubectl rollout undo deployment/<service-name> -n services
```

## Post-Incident Checklist

- [ ] Incident resolved
- [ ] Root cause identified
- [ ] Timeline documented
- [ ] Post-incident review scheduled
- [ ] Preventive measures identified
- [ ] Runbooks updated
- [ ] Team notified
- [ ] Stakeholders updated
- [ ] Status page updated
- [ ] Lessons learned documented
