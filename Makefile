# Java Spring Boot Golden Template - Makefile
# Provides targets for development, deployment, and testing

.PHONY: help bootstrap deploy demo test-api test-ai chaos load clean dev-up dev-down

# Default target
help:
	@echo "Available targets:"
	@echo "  bootstrap  - Install CRDs/operators and dependencies via Argo CD"
	@echo "  deploy     - Build images and deploy services via Argo CD"
	@echo "  demo       - Seed data and run demo scenarios"
	@echo "  test-api   - Run API tests with Postman collection"
	@echo "  test-ai    - Test AI endpoints (embeddings, RAG, chat)"
	@echo "  chaos      - Run chaos experiments"
	@echo "  load       - Run k6 load tests"
	@echo "  clean      - Clean up Argo apps and namespaces"
	@echo "  dev-up     - Start local development environment"
	@echo "  dev-down   - Stop local development environment"

# Bootstrap the cluster with dependencies
bootstrap:
	@echo "Installing CRDs and operators..."
	kubectl apply -f infra/manifests/crds/
	kubectl apply -f infra/manifests/operators/
	@echo "Installing Argo CD app-of-apps..."
	kubectl apply -f infra/gitops/app-of-apps.yaml
	@echo "Waiting for dependencies to be ready..."
	kubectl wait --for=condition=ready pod -l app=postgresql --timeout=300s
	kubectl wait --for=condition=ready pod -l app=redis --timeout=300s
	kubectl wait --for=condition=ready pod -l app=opensearch --timeout=300s
	@echo "Bootstrap complete!"

# Deploy services
deploy:
	@echo "Building and pushing images..."
	./gradlew jib
	@echo "Deploying services via Argo CD..."
	kubectl apply -f infra/gitops/services/
	@echo "Waiting for services to be ready..."
	kubectl wait --for=condition=ready pod -l app=gateway --timeout=300s
	kubectl wait --for=condition=ready pod -l app=catalog-service --timeout=300s
	kubectl wait --for=condition=ready pod -l app=order-service --timeout=300s
	kubectl wait --for=condition=ready pod -l app=ai-service --timeout=300s
	@echo "Deployment complete!"

# Run demo scenarios
demo:
	@echo "Seeding database with sample data..."
	kubectl apply -f infra/manifests/demo-data/
	@echo "Building embeddings..."
	kubectl apply -f infra/manifests/embeddings-job/
	@echo "Indexing OpenSearch..."
	kubectl apply -f infra/manifests/opensearch-index/
	@echo "Demo setup complete!"

# Test API endpoints
test-api:
	@echo "Running API tests..."
	cd tests/postman && newman run collection.json -e environment.json
	@echo "API tests complete!"

# Test AI endpoints
test-ai:
	@echo "Testing AI endpoints..."
	curl -X POST http://localhost:8080/api/v1/ai/embeddings \
		-H "Content-Type: application/json" \
		-d '{"text": "test embedding"}'
	curl -X POST http://localhost:8080/api/v1/ai/rag/query \
		-H "Content-Type: application/json" \
		-d '{"query": "test query"}'
	@echo "AI tests complete!"

# Run chaos experiments
chaos:
	@echo "Running chaos experiments..."
	kubectl apply -f tests/chaos/
	@echo "Chaos experiments started!"

# Run load tests
load:
	@echo "Running load tests..."
	cd tests/k6 && k6 run --out json=results.json load-test.js
	@echo "Load test results saved to tests/k6/results.json"

# Clean up
clean:
	@echo "Cleaning up Argo apps..."
	kubectl delete -f infra/gitops/app-of-apps.yaml --ignore-not-found=true
	kubectl delete -f infra/gitops/services/ --ignore-not-found=true
	@echo "Cleanup complete!"

# Local development
dev-up:
	@echo "Starting local development environment..."
	docker-compose -f docker-compose.dev.yml up -d
	@echo "Development environment started!"

dev-down:
	@echo "Stopping local development environment..."
	docker-compose -f docker-compose.dev.yml down
	@echo "Development environment stopped!"

# Build all services
build:
	@echo "Building all services..."
	./gradlew build

# Run tests
test:
	@echo "Running all tests..."
	./gradlew test

# Run integration tests
integration-test:
	@echo "Running integration tests..."
	./gradlew integrationTest

# Security scan
security-scan:
	@echo "Running security scans..."
	./gradlew dependencyCheckAnalyze
	trivy fs .

# Generate SBOM
sbom:
	@echo "Generating SBOM..."
	syft . -o spdx-json=sbom.json
