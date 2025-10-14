#!/bin/bash

# Deployment script for Travel Management System
set -e

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Function to print colored output
print_status() {
    echo -e "${GREEN}[INFO]${NC} $1"
}

print_warning() {
    echo -e "${YELLOW}[WARN]${NC} $1"
}

print_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

print_header() {
    echo -e "${BLUE}[DEPLOY]${NC} $1"
}

# Default values
ENVIRONMENT=${1:-local}
VERSION=${2:-latest}

print_header "Deploying Travel Management System"
print_status "Environment: ${ENVIRONMENT}"
print_status "Version: ${VERSION}"

case ${ENVIRONMENT} in
    "local")
        print_status "Starting local deployment with Docker Compose..."
        
        # Check if docker-compose is available
        if command -v docker-compose &> /dev/null; then
            COMPOSE_CMD="docker-compose"
        elif command -v docker &> /dev/null && docker compose version &> /dev/null; then
            COMPOSE_CMD="docker compose"
        else
            print_error "Docker Compose is not available!"
            exit 1
        fi
        
        # Build the application first
        print_status "Building application..."
        ./scripts/build.sh ${VERSION}
        
        # Start services
        print_status "Starting services..."
        ${COMPOSE_CMD} up -d
        
        # Wait for services to be ready
        print_status "Waiting for services to be ready..."
        sleep 30
        
        # Check health
        print_status "Checking application health..."
        for i in {1..10}; do
            if curl -f http://localhost:8080/actuator/health &> /dev/null; then
                print_status "Application is healthy! ✅"
                break
            else
                print_warning "Waiting for application to be ready... (attempt $i/10)"
                sleep 10
            fi
        done
        
        print_status "Local deployment completed!"
        print_status "Application: http://localhost:8080"
        print_status "Monitoring: http://localhost:8080/monitoring/dashboard"
        print_status "Prometheus: http://localhost:9090"
        print_status "Grafana: http://localhost:3000 (admin/admin)"
        print_status "pgAdmin: http://localhost:5050 (admin@tripease.com/admin)"
        print_status "phpMyAdmin: http://localhost:8081"
        ;;
        
    "kubernetes"|"k8s")
        print_status "Deploying to Kubernetes..."
        
        # Check if kubectl is available
        if ! command -v kubectl &> /dev/null; then
            print_error "kubectl is not installed!"
            exit 1
        fi
        
        # Check if cluster is accessible
        if ! kubectl cluster-info &> /dev/null; then
            print_error "Cannot connect to Kubernetes cluster!"
            exit 1
        fi
        
        # Apply Kubernetes manifests
        print_status "Creating namespace..."
        kubectl apply -f k8s/namespace.yaml
        
        print_status "Creating ConfigMap..."
        kubectl apply -f k8s/configmap.yaml
        
        print_status "Creating Secrets..."
        kubectl apply -f k8s/secret.yaml
        
        print_status "Creating Deployment..."
        kubectl apply -f k8s/deployment.yaml
        
        print_status "Creating Service..."
        kubectl apply -f k8s/service.yaml
        
        print_status "Creating Ingress..."
        kubectl apply -f k8s/ingress.yaml
        
        # Wait for deployment
        print_status "Waiting for deployment to be ready..."
        kubectl rollout status deployment/travel-management-app -n travel-management --timeout=300s
        
        # Get service info
        print_status "Kubernetes deployment completed!"
        kubectl get pods -n travel-management
        kubectl get services -n travel-management
        ;;
        
    "production"|"prod")
        print_status "Production deployment..."
        print_warning "This is a template for production deployment."
        print_warning "Please customize this section based on your production environment."
        
        # Example production steps:
        # 1. Build and tag image with version
        # 2. Push to container registry
        # 3. Update production configuration
        # 4. Deploy with zero-downtime strategy
        # 5. Run health checks
        # 6. Update load balancer
        
        print_status "Production deployment steps:"
        print_status "1. Build and tag image: docker build -t your-registry/travel-management:${VERSION} ."
        print_status "2. Push to registry: docker push your-registry/travel-management:${VERSION}"
        print_status "3. Update production config with new image version"
        print_status "4. Deploy using your orchestration tool (Kubernetes, Docker Swarm, etc.)"
        print_status "5. Run health checks and monitoring"
        ;;
        
    *)
        print_error "Unknown environment: ${ENVIRONMENT}"
        print_status "Available environments: local, kubernetes (k8s), production (prod)"
        exit 1
        ;;
esac

print_header "Deployment completed! 🚀"