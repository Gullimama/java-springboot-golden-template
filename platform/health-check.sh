#!/bin/bash

# Health Check Script
# This script checks the health of all components in the cluster

set -e

echo "🏥 Starting cluster health check..."

# Check prerequisites
echo "📋 Checking prerequisites..."
command -v kubectl >/dev/null 2>&1 || { echo "kubectl is required but not installed. Aborting." >&2; exit 1; }

# Function to check pod health
check_pod_health() {
    local namespace=$1
    local label_selector=$2
    local service_name=$3
    
    echo "🔍 Checking $service_name in namespace $namespace..."
    
    if kubectl get pods -n $namespace -l $label_selector --no-headers | grep -q "Running"; then
        echo "✅ $service_name is running"
        
        # Check if pod is ready
        local ready_pods=$(kubectl get pods -n $namespace -l $label_selector --no-headers | grep "Running" | grep "1/1" | wc -l)
        local total_pods=$(kubectl get pods -n $namespace -l $label_selector --no-headers | wc -l)
        
        if [ $ready_pods -eq $total_pods ] && [ $total_pods -gt 0 ]; then
            echo "✅ $service_name is ready ($ready_pods/$total_pods pods)"
        else
            echo "⚠️ $service_name is not fully ready ($ready_pods/$total_pods pods)"
        fi
    else
        echo "❌ $service_name is not running"
        return 1
    fi
}

# Function to check service health
check_service_health() {
    local namespace=$1
    local service_name=$2
    
    echo "🔍 Checking $service_name service in namespace $namespace..."
    
    if kubectl get service -n $namespace $service_name >/dev/null 2>&1; then
        echo "✅ $service_name service exists"
        
        # Check if service has endpoints
        local endpoints=$(kubectl get endpoints -n $namespace $service_name -o jsonpath='{.subsets[*].addresses[*].ip}' 2>/dev/null | wc -w)
        if [ $endpoints -gt 0 ]; then
            echo "✅ $service_name has $endpoints endpoints"
        else
            echo "⚠️ $service_name has no endpoints"
        fi
    else
        echo "❌ $service_name service does not exist"
        return 1
    fi
}

# Function to check ingress health
check_ingress_health() {
    local namespace=$1
    local ingress_name=$2
    
    echo "🔍 Checking $ingress_name ingress in namespace $namespace..."
    
    if kubectl get ingress -n $namespace $ingress_name >/dev/null 2>&1; then
        echo "✅ $ingress_name ingress exists"
        
        # Check if ingress has address
        local address=$(kubectl get ingress -n $namespace $ingress_name -o jsonpath='{.status.loadBalancer.ingress[0].ip}' 2>/dev/null)
        if [ -n "$address" ]; then
            echo "✅ $ingress_name has address: $address"
        else
            echo "⚠️ $ingress_name has no address"
        fi
    else
        echo "❌ $ingress_name ingress does not exist"
        return 1
    fi
}

# Check cluster connectivity
echo "🔍 Checking cluster connectivity..."
if kubectl cluster-info >/dev/null 2>&1; then
    echo "✅ Cluster is accessible"
else
    echo "❌ Cluster is not accessible"
    exit 1
fi

# Check namespaces
echo "🔍 Checking namespaces..."
required_namespaces=("platform" "services" "monitoring" "argocd" "chaos-mesh" "external-secrets" "ingress-nginx")
for namespace in "${required_namespaces[@]}"; do
    if kubectl get namespace $namespace >/dev/null 2>&1; then
        echo "✅ Namespace $namespace exists"
    else
        echo "❌ Namespace $namespace does not exist"
    fi
done

# Check platform services
echo "🔍 Checking platform services..."
check_pod_health "platform" "app=postgresql" "PostgreSQL"
check_pod_health "platform" "app=redis" "Redis"
check_pod_health "platform" "app=kafka" "Kafka"
check_pod_health "platform" "app=opensearch" "OpenSearch"
check_pod_health "platform" "app=minio" "MinIO"
check_pod_health "platform" "app=keycloak" "Keycloak"
check_pod_health "platform" "app=unleash" "Unleash"

# Check application services
echo "🔍 Checking application services..."
check_pod_health "services" "app=gateway" "API Gateway"
check_pod_health "services" "app=catalog-service" "Catalog Service"
check_pod_health "services" "app=order-service" "Order Service"
check_pod_health "services" "app=ai-service" "AI Service"

# Check monitoring services
echo "🔍 Checking monitoring services..."
check_pod_health "monitoring" "app=prometheus" "Prometheus"
check_pod_health "monitoring" "app=grafana" "Grafana"
check_pod_health "monitoring" "app=jaeger" "Jaeger"
check_pod_health "monitoring" "app=loki" "Loki"

# Check ingress
echo "🔍 Checking ingress..."
check_pod_health "ingress-nginx" "app=nginx-ingress-controller" "NGINX Ingress Controller"

# Check Argo CD
echo "🔍 Checking Argo CD..."
check_pod_health "argocd" "app.kubernetes.io/name=argocd-server" "Argo CD Server"
check_pod_health "argocd" "app.kubernetes.io/name=argocd-application-controller" "Argo CD Application Controller"

# Check services
echo "🔍 Checking services..."
check_service_health "services" "gateway"
check_service_health "services" "catalog-service"
check_service_health "services" "order-service"
check_service_health "services" "ai-service"

# Check resource usage
echo "🔍 Checking resource usage..."
echo "📊 Node resources:"
kubectl top nodes 2>/dev/null || echo "⚠️ Metrics server not available"

echo "📊 Pod resources:"
kubectl top pods -A 2>/dev/null || echo "⚠️ Metrics server not available"

# Check events
echo "🔍 Checking recent events..."
echo "📋 Recent events (last 10):"
kubectl get events --sort-by='.lastTimestamp' --all-namespaces | tail -10

# Summary
echo ""
echo "🏥 Health check completed!"
echo ""
echo "📊 Summary:"
echo "  - Cluster: $(kubectl cluster-info --request-timeout=5s | head -1)"
echo "  - Nodes: $(kubectl get nodes --no-headers | wc -l)"
echo "  - Pods: $(kubectl get pods --all-namespaces --no-headers | wc -l)"
echo "  - Services: $(kubectl get services --all-namespaces --no-headers | wc -l)"
echo "  - Ingresses: $(kubectl get ingress --all-namespaces --no-headers | wc -l)"
echo ""
echo "🔧 Troubleshooting:"
echo "  - Check pod logs: kubectl logs -f <pod-name> -n <namespace>"
echo "  - Check pod status: kubectl describe pod <pod-name> -n <namespace>"
echo "  - Check service endpoints: kubectl get endpoints -n <namespace>"
echo "  - Check ingress status: kubectl describe ingress <ingress-name> -n <namespace>"
