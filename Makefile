# Makefile for BFF Service Deployment
# Backend for Frontend service with gRPC and HTTP endpoints

# Configuration
NAMESPACE ?= simran-assignment
TIMEOUT ?= 300s
HELM_TIMEOUT ?= 5m
SERVICE_NAME ?= bff-service

# Colors for output
RED := \033[0;31m
GREEN := \033[0;32m
YELLOW := \033[0;33m
BLUE := \033[0;34m
NC := \033[0m # No Color

.PHONY: help
help: ## Show this help message
	@echo "$(BLUE)BFF Service Deployment Makefile$(NC)"
	@echo "=================================="
	@echo ""
	@echo "$(GREEN)Available targets:$(NC)"
	@awk 'BEGIN {FS = ":.*?## "} /^[a-zA-Z_-]+:.*?## / {printf "  $(YELLOW)%-20s$(NC) %s\n", $$1, $$2}' $(MAKEFILE_LIST)
	@echo ""
	@echo "$(GREEN)Usage Examples:$(NC)"
	@echo "  make deploy              # Deploy BFF service"
	@echo "  make status              # Check service status"
	@echo "  make logs                # View service logs"
	@echo "  make port-forward        # Port forward to localhost:8080"
	@echo "  make clean               # Remove service"

.PHONY: check-prerequisites
check-prerequisites: ## Check if required tools are installed
	@echo "$(BLUE)Checking prerequisites...$(NC)"
	@command -v helm >/dev/null 2>&1 || { echo "$(RED)Error: helm is required but not installed$(NC)"; exit 1; }
	@command -v kubectl >/dev/null 2>&1 || { echo "$(RED)Error: kubectl is required but not installed$(NC)"; exit 1; }
	@echo "$(GREEN)✓ All prerequisites are installed$(NC)"

.PHONY: create-namespace
create-namespace: ## Create namespace if it doesn't exist
	@echo "$(BLUE)Creating namespace $(NAMESPACE)...$(NC)"
	@kubectl create namespace $(NAMESPACE) --dry-run=client -o yaml | kubectl apply -f -
	@echo "$(GREEN)✓ Namespace $(NAMESPACE) is ready$(NC)"

.PHONY: deploy
deploy: check-prerequisites create-namespace ## Deploy BFF service
	@echo "$(BLUE)Deploying BFF service...$(NC)"
	@helm upgrade --install $(SERVICE_NAME) ../bff \
		--namespace $(NAMESPACE) \
		--set image.tag=v2 \
		--set image.pullPolicy=Always \
		--wait \
		--timeout=$(HELM_TIMEOUT)
	@echo "$(GREEN)✓ BFF service deployed successfully$(NC)"
	@echo ""
	@echo "$(BLUE)Service Details:$(NC)"
	@echo "- Service Name: $(SERVICE_NAME)"
	@echo "- HTTP Port: 8080"
	@echo "- gRPC Port: 6565"
	@echo "- Namespace: $(NAMESPACE)"

.PHONY: status
status: ## Check service status
	@echo "$(BLUE)Checking BFF service status...$(NC)"
	@echo ""
	@echo "$(YELLOW)=== Pod Status ===$(NC)"
	@kubectl get pods -n $(NAMESPACE) -l app.kubernetes.io/name=bff -o wide
	@echo ""
	@echo "$(YELLOW)=== Service Status ===$(NC)"
	@kubectl get svc $(SERVICE_NAME) -n $(NAMESPACE)
	@echo ""
	@echo "$(YELLOW)=== Ingress Status ===$(NC)"
	@kubectl get ingress -n $(NAMESPACE) 2>/dev/null || echo "No ingress found"
	@echo ""
	@echo "$(YELLOW)=== Health Check ===$(NC)"
	@pod_name=$$(kubectl get pods -n $(NAMESPACE) -l app.kubernetes.io/name=bff -o jsonpath='{.items[0].metadata.name}' 2>/dev/null); \
	if [ -n "$$pod_name" ]; then \
		echo "Pod: $$pod_name"; \
		echo "Status: $$(kubectl get pod $$pod_name -n $(NAMESPACE) -o jsonpath='{.status.phase}')"; \
		echo "Ready: $$(kubectl get pod $$pod_name -n $(NAMESPACE) -o jsonpath='{.status.conditions[?(@.type=="Ready")].status}')"; \
		echo "Restarts: $$(kubectl get pod $$pod_name -n $(NAMESPACE) -o jsonpath='{.status.containerStatuses[0].restartCount}')"; \
	else \
		echo "$(RED)No pod found for BFF service$(NC)"; \
	fi

.PHONY: logs
logs: ## View service logs
	@echo "$(BLUE)Viewing BFF service logs...$(NC)"
	@kubectl logs -n $(NAMESPACE) -l app.kubernetes.io/name=bff --tail=50 -f

.PHONY: describe
describe: ## Describe service details
	@echo "$(BLUE)Describing BFF service...$(NC)"
	@kubectl describe pods -n $(NAMESPACE) -l app.kubernetes.io/name=bff

.PHONY: port-forward
port-forward: ## Port forward service to localhost (usage: make port-forward PORT=8080)
	@PORT=$(or $(PORT),8080)
	@echo "$(BLUE)Port forwarding BFF service to localhost:$(PORT)...$(NC)"
	@echo "Access the service at: http://localhost:$(PORT)"
	@echo "Press Ctrl+C to stop port forwarding"
	@kubectl port-forward -n $(NAMESPACE) svc/$(SERVICE_NAME) $(PORT):8080

.PHONY: test-connectivity
test-connectivity: ## Test connectivity to other services
	@echo "$(BLUE)Testing BFF service connectivity...$(NC)"
	@echo ""
	@echo "$(YELLOW)=== Testing DNS resolution to other services ===$(NC)"
	@kubectl exec -n $(NAMESPACE) deployment/$(SERVICE_NAME) -- sh -c "nslookup users-service.$(NAMESPACE).svc.cluster.local" 2>/dev/null || echo "Users service DNS resolution failed"
	@kubectl exec -n $(NAMESPACE) deployment/$(SERVICE_NAME) -- sh -c "nslookup products-service.$(NAMESPACE).svc.cluster.local" 2>/dev/null || echo "Products service DNS resolution failed"
	@kubectl exec -n $(NAMESPACE) deployment/$(SERVICE_NAME) -- sh -c "nslookup orders-service.$(NAMESPACE).svc.cluster.local" 2>/dev/null || echo "Orders service DNS resolution failed"
	@echo ""
	@echo "$(YELLOW)=== Testing external dependencies ===$(NC)"
	@kubectl exec -n $(NAMESPACE) deployment/$(SERVICE_NAME) -- sh -c "nslookup valkey-primary.valkey.svc.cluster.local" 2>/dev/null || echo "Redis DNS resolution failed"

.PHONY: restart
restart: ## Restart service
	@echo "$(BLUE)Restarting BFF service...$(NC)"
	@kubectl rollout restart deployment/$(SERVICE_NAME) -n $(NAMESPACE)
	@kubectl rollout status deployment/$(SERVICE_NAME) -n $(NAMESPACE)
	@echo "$(GREEN)✓ BFF service restarted$(NC)"

.PHONY: scale
scale: ## Scale service (usage: make scale REPLICAS=3)
	@if [ -z "$(REPLICAS)" ]; then \
		echo "$(RED)Error: REPLICAS parameter is required$(NC)"; \
		echo "Usage: make scale REPLICAS=3"; \
		exit 1; \
	fi
	@echo "$(BLUE)Scaling BFF service to $(REPLICAS) replicas...$(NC)"
	@kubectl scale deployment/$(SERVICE_NAME) --replicas=$(REPLICAS) -n $(NAMESPACE)
	@kubectl rollout status deployment/$(SERVICE_NAME) -n $(NAMESPACE)

.PHONY: update-image
update-image: ## Update service image (usage: make update-image TAG=v2)
	@if [ -z "$(TAG)" ]; then \
		echo "$(RED)Error: TAG parameter is required$(NC)"; \
		echo "Usage: make update-image TAG=v2"; \
		exit 1; \
	fi
	@echo "$(BLUE)Updating BFF service image to tag $(TAG)...$(NC)"
	@helm upgrade $(SERVICE_NAME) ../bff \
		--namespace $(NAMESPACE) \
		--set image.tag=$(TAG) \
		--wait \
		--timeout=$(HELM_TIMEOUT)
	@echo "$(GREEN)✓ BFF service image updated$(NC)"

.PHONY: backup-secrets
backup-secrets: ## Backup JWT secrets
	@echo "$(BLUE)Backing up BFF JWT secrets...$(NC)"
	@mkdir -p backups
	@kubectl get secret $(SERVICE_NAME)-secret -n $(NAMESPACE) -o yaml > backups/bff-secret-backup.yaml 2>/dev/null || echo "BFF secret not found"
	@echo "$(GREEN)✓ BFF secrets backed up to backups/ directory$(NC)"

.PHONY: restore-secrets
restore-secrets: ## Restore JWT secrets from backup
	@echo "$(BLUE)Restoring BFF JWT secrets...$(NC)"
	@kubectl apply -f backups/bff-secret-backup.yaml 2>/dev/null || echo "BFF secret restore failed"
	@echo "$(GREEN)✓ BFF secrets restored$(NC)"

.PHONY: clean
clean: ## Remove service
	@echo "$(BLUE)Removing BFF service...$(NC)"
	@helm uninstall $(SERVICE_NAME) -n $(NAMESPACE) 2>/dev/null || echo "BFF service not found"
	@echo "$(GREEN)✓ BFF service removed$(NC)"

.PHONY: debug
debug: ## Debug service issues
	@echo "$(BLUE)Debugging BFF service issues...$(NC)"
	@echo ""
	@echo "$(YELLOW)=== Service Events ===$(NC)"
	@kubectl get events -n $(NAMESPACE) --field-selector involvedObject.name=$(SERVICE_NAME) --sort-by='.lastTimestamp'
	@echo ""
	@echo "$(YELLOW)=== Pod Details ===$(NC)"
	@kubectl get pods -n $(NAMESPACE) -l app.kubernetes.io/name=bff -o wide
	@echo ""
	@echo "$(YELLOW)=== Service Endpoints ===$(NC)"
	@kubectl get endpoints $(SERVICE_NAME) -n $(NAMESPACE)

.PHONY: validate
validate: ## Validate Helm chart
	@echo "$(BLUE)Validating BFF Helm chart...$(NC)"
	@helm lint ../bff
	@echo "$(GREEN)✓ BFF chart validation completed$(NC)"

# Default target
.DEFAULT_GOAL := help
