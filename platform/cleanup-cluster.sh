#!/bin/bash

# Cleanup Cluster Script
# This script removes all resources and cleans up the cluster

set -e

echo "🧹 Starting cluster cleanup..."

# Check prerequisites
echo "📋 Checking prerequisites..."
command -v kubectl >/dev/null 2>&1 || { echo "kubectl is required but not installed. Aborting." >&2; exit 1; }
command -v helm >/dev/null 2>&1 || { echo "helm is required but not installed. Aborting." >&2; exit 1; }

# Delete Argo CD applications
echo "🗑️ Deleting Argo CD applications..."
kubectl delete -f infra/gitops/app-of-apps.yaml --ignore-not-found=true
kubectl delete -f infra/gitops/dependencies.yaml --ignore-not-found=true
kubectl delete -f infra/gitops/services.yaml --ignore-not-found=true

# Wait for applications to be deleted
echo "⏳ Waiting for applications to be deleted..."
kubectl wait --for=delete pod -l app=gateway -n services --timeout=60s || true
kubectl wait --for=delete pod -l app=catalog-service -n services --timeout=60s || true
kubectl wait --for=delete pod -l app=order-service -n services --timeout=60s || true
kubectl wait --for=delete pod -l app=ai-service -n services --timeout=60s || true

# Delete dependencies
echo "🗑️ Deleting dependencies..."
kubectl delete -f infra/gitops/dependencies/ --ignore-not-found=true

# Wait for dependencies to be deleted
echo "⏳ Waiting for dependencies to be deleted..."
kubectl wait --for=delete pod -l app=postgresql -n platform --timeout=60s || true
kubectl wait --for=delete pod -l app=redis -n platform --timeout=60s || true
kubectl wait --for=delete pod -l app=kafka -n platform --timeout=60s || true
kubectl wait --for=delete pod -l app=opensearch -n platform --timeout=60s || true
kubectl wait --for=delete pod -l app=minio -n platform --timeout=60s || true
kubectl wait --for=delete pod -l app=keycloak -n platform --timeout=60s || true
kubectl wait --for=delete pod -l app=unleash -n platform --timeout=60s || true

# Uninstall Helm releases
echo "🗑️ Uninstalling Helm releases..."
helm uninstall prometheus -n monitoring --ignore-not-found
helm uninstall ingress-nginx -n ingress-nginx --ignore-not-found
helm uninstall chaos-mesh -n chaos-mesh --ignore-not-found
helm uninstall external-secrets -n external-secrets --ignore-not-found
helm uninstall argocd -n argocd --ignore-not-found

# Delete namespaces
echo "🗑️ Deleting namespaces..."
kubectl delete namespace services --ignore-not-found=true
kubectl delete namespace platform --ignore-not-found=true
kubectl delete namespace monitoring --ignore-not-found=true
kubectl delete namespace argocd --ignore-not-found=true
kubectl delete namespace chaos-mesh --ignore-not-found=true
kubectl delete namespace external-secrets --ignore-not-found=true
kubectl delete namespace ingress-nginx --ignore-not-found=true
kubectl delete namespace kafka --ignore-not-found=true

# Wait for namespaces to be deleted
echo "⏳ Waiting for namespaces to be deleted..."
kubectl wait --for=delete namespace services --timeout=60s || true
kubectl wait --for=delete namespace platform --timeout=60s || true
kubectl wait --for=delete namespace monitoring --timeout=60s || true
kubectl wait --for=delete namespace argocd --timeout=60s || true
kubectl wait --for=delete namespace chaos-mesh --timeout=60s || true
kubectl wait --for=delete namespace external-secrets --timeout=60s || true
kubectl wait --for=delete namespace ingress-nginx --timeout=60s || true
kubectl wait --for=delete namespace kafka --timeout=60s || true

# Clean up persistent volumes
echo "🗑️ Cleaning up persistent volumes..."
kubectl delete pv --all --ignore-not-found=true

# Clean up CRDs
echo "🗑️ Cleaning up CRDs..."
kubectl delete crd --all --ignore-not-found=true

echo "✅ Cluster cleanup completed successfully!"
echo ""
echo "🔧 Next steps:"
echo "  1. Verify all resources are deleted: kubectl get all -A"
echo "  2. Check for any remaining resources: kubectl get pv,pvc,secrets,configmaps -A"
echo "  3. If needed, manually delete any remaining resources"
