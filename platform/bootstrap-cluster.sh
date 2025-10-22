#!/bin/bash

# Bootstrap Cluster Script
# This script sets up the cluster with all required operators and dependencies

set -e

echo "🚀 Starting cluster bootstrap..."

# Check prerequisites
echo "📋 Checking prerequisites..."
command -v kubectl >/dev/null 2>&1 || { echo "kubectl is required but not installed. Aborting." >&2; exit 1; }
command -v helm >/dev/null 2>&1 || { echo "helm is required but not installed. Aborting." >&2; exit 1; }

# Create namespaces
echo "📁 Creating namespaces..."
kubectl create namespace platform --dry-run=client -o yaml | kubectl apply -f -
kubectl create namespace services --dry-run=client -o yaml | kubectl apply -f -
kubectl create namespace monitoring --dry-run=client -o yaml | kubectl apply -f -
kubectl create namespace argocd --dry-run=client -o yaml | kubectl apply -f -
kubectl create namespace chaos-mesh --dry-run=client -o yaml | kubectl apply -f -
kubectl create namespace external-secrets --dry-run=client -o yaml | kubectl apply -f -
kubectl create namespace ingress-nginx --dry-run=client -o yaml | kubectl apply -f -

# Add Helm repositories
echo "📦 Adding Helm repositories..."
helm repo add argo https://argoproj.github.io/argo-helm
helm repo add prometheus-community https://prometheus-community.github.io/helm-charts
helm repo add grafana https://grafana.github.io/helm-charts
helm repo add chaos-mesh https://charts.chaos-mesh.org
helm repo add external-secrets https://charts.external-secrets.io
helm repo add ingress-nginx https://kubernetes.github.io/ingress-nginx
helm repo add bitnami https://charts.bitnami.com/bitnami
helm repo update

# Install Argo CD
echo "🔄 Installing Argo CD..."
helm upgrade --install argocd argo/argo-cd \
  --namespace argocd \
  --create-namespace \
  --set server.service.type=LoadBalancer \
  --set server.service.ports.https=443 \
  --wait

# Install NGINX Ingress Controller
echo "🌐 Installing NGINX Ingress Controller..."
helm upgrade --install ingress-nginx ingress-nginx/ingress-nginx \
  --namespace ingress-nginx \
  --create-namespace \
  --set controller.service.type=LoadBalancer \
  --wait

# Install Prometheus Stack
echo "📊 Installing Prometheus Stack..."
helm upgrade --install prometheus prometheus-community/kube-prometheus-stack \
  --namespace monitoring \
  --create-namespace \
  --set grafana.adminPassword=admin \
  --set prometheus.prometheusSpec.serviceMonitorSelectorNilUsesHelmValues=false \
  --set prometheus.prometheusSpec.podMonitorSelectorNilUsesHelmValues=false \
  --set prometheus.prometheusSpec.ruleSelectorNilUsesHelmValues=false \
  --wait

# Install Chaos Mesh
echo "🌪️ Installing Chaos Mesh..."
helm upgrade --install chaos-mesh chaos-mesh/chaos-mesh \
  --namespace chaos-mesh \
  --create-namespace \
  --set chaosDaemon.runtime=containerd \
  --set chaosDaemon.socketPath=/run/containerd/containerd.sock \
  --wait

# Install External Secrets Operator
echo "🔐 Installing External Secrets Operator..."
helm upgrade --install external-secrets external-secrets/external-secrets \
  --namespace external-secrets \
  --create-namespace \
  --wait

# Install Strimzi Kafka Operator
echo "📨 Installing Strimzi Kafka Operator..."
kubectl create namespace kafka --dry-run=client -o yaml | kubectl apply -f -
kubectl apply -f https://strimzi.io/install/latest?namespace=kafka -n kafka

# Wait for operators to be ready
echo "⏳ Waiting for operators to be ready..."
kubectl wait --for=condition=ready pod -l app.kubernetes.io/name=argocd-server -n argocd --timeout=300s
kubectl wait --for=condition=ready pod -l app.kubernetes.io/name=ingress-nginx-controller -n ingress-nginx --timeout=300s
kubectl wait --for=condition=ready pod -l app.kubernetes.io/name=prometheus -n monitoring --timeout=300s
kubectl wait --for=condition=ready pod -l app.kubernetes.io/name=chaos-controller-manager -n chaos-mesh --timeout=300s
kubectl wait --for=condition=ready pod -l app.kubernetes.io/name=external-secrets -n external-secrets --timeout=300s

# Apply CRDs and manifests
echo "📋 Applying CRDs and manifests..."
kubectl apply -f infra/gitops/dependencies/

# Wait for dependencies to be ready
echo "⏳ Waiting for dependencies to be ready..."
kubectl wait --for=condition=ready pod -l app=postgresql -n platform --timeout=300s
kubectl wait --for=condition=ready pod -l app=redis -n platform --timeout=300s
kubectl wait --for=condition=ready pod -l app=kafka -n platform --timeout=300s
kubectl wait --for=condition=ready pod -l app=opensearch -n platform --timeout=300s
kubectl wait --for=condition=ready pod -l app=minio -n platform --timeout=300s
kubectl wait --for=condition=ready pod -l app=keycloak -n platform --timeout=300s
kubectl wait --for=condition=ready pod -l app=unleash -n platform --timeout=300s

# Deploy Argo CD applications
echo "🚀 Deploying Argo CD applications..."
kubectl apply -f infra/gitops/app-of-apps.yaml
kubectl apply -f infra/gitops/dependencies.yaml
kubectl apply -f infra/gitops/services.yaml

# Wait for services to be ready
echo "⏳ Waiting for services to be ready..."
kubectl wait --for=condition=ready pod -l app=gateway -n services --timeout=300s
kubectl wait --for=condition=ready pod -l app=catalog-service -n services --timeout=300s
kubectl wait --for=condition=ready pod -l app=order-service -n services --timeout=300s
kubectl wait --for=condition=ready pod -l app=ai-service -n services --timeout=300s

echo "✅ Cluster bootstrap completed successfully!"
echo ""
echo "📊 Access URLs:"
echo "  - Argo CD: https://argocd.local (admin/$(kubectl -n argocd get secret argocd-initial-admin-secret -o jsonpath="{.data.password}" | base64 -d))"
echo "  - Grafana: http://grafana.local (admin/admin)"
echo "  - Prometheus: http://prometheus.local"
echo "  - Jaeger: http://jaeger.local"
echo "  - Keycloak: http://keycloak.local (admin/admin)"
echo "  - Unleash: http://unleash.local"
echo ""
echo "🔧 Next steps:"
echo "  1. Configure DNS or hosts file for local access"
echo "  2. Run 'make demo' to seed data"
echo "  3. Run 'make test-api' to test endpoints"
echo "  4. Run 'make chaos' to test resilience"
