#!/bin/bash

# Build script for Travel Management System
set -e

echo "🚀 Building Travel Management System..."

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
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

# Check if Maven is installed
if ! command -v mvn &> /dev/null; then
    print_error "Maven is not installed. Please install Maven first."
    exit 1
fi

# Check if Docker is installed
if ! command -v docker &> /dev/null; then
    print_error "Docker is not installed. Please install Docker first."
    exit 1
fi

# Set version from argument or default
VERSION=${1:-latest}
IMAGE_NAME="travel-management:${VERSION}"

print_status "Building application with Maven..."
mvn clean package -DskipTests

if [ $? -eq 0 ]; then
    print_status "Maven build successful!"
else
    print_error "Maven build failed!"
    exit 1
fi

print_status "Building Docker image: ${IMAGE_NAME}..."
docker build -t ${IMAGE_NAME} .

if [ $? -eq 0 ]; then
    print_status "Docker image built successfully!"
    print_status "Image: ${IMAGE_NAME}"
    
    # Show image size
    docker images ${IMAGE_NAME} --format "table {{.Repository}}\t{{.Tag}}\t{{.Size}}"
else
    print_error "Docker build failed!"
    exit 1
fi

print_status "Build completed successfully! 🎉"
print_status "To run the application:"
print_status "  docker run -p 8080:8080 ${IMAGE_NAME}"
print_status "Or use docker-compose:"
print_status "  docker-compose up -d"