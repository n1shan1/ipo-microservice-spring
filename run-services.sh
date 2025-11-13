#!/bin/bash

# IPO Microservices - Clean and Run Script
# This script demonstrates the complete microservices workflow

set -e  # Exit on any error

echo "🚀 Starting IPO Microservices System..."
echo "========================================"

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

print_step() {
    echo -e "${BLUE}[STEP]${NC} $1"
}

# Check if Docker is running
check_docker() {
    if ! docker info > /dev/null 2>&1; then
        print_error "Docker is not running. Please start Docker first."
        exit 1
    fi
}

# Test basic connectivity
test_services() {
    print_step "Testing service connectivity..."

    # Test API Gateway
    if curl -s http://localhost:8080/actuator/health > /dev/null; then
        print_status "API Gateway (8080) is responding"
    else
        print_warning "API Gateway (8080) is not responding yet"
    fi

    # Test Eureka Server
    if curl -s http://localhost:8761 > /dev/null; then
        print_status "Eureka Server (8761) is responding"
    else
        print_warning "Eureka Server (8761) is not responding yet"
    fi
}

# Show usage instructions
show_instructions() {
    echo ""
    echo "🎉 IPO Microservices System is running!"
    echo "========================================"
    echo ""
    echo "Services running on:"
    echo "  🚪 API Gateway:         http://localhost:8080"
    echo "  🌐 Eureka Discovery:    http://localhost:8761"
    echo "  🐘 PostgreSQL:          localhost:5432"
    echo "  📨 ActiveMQ:            localhost:61616 (Web Console: http://localhost:8161)"
    echo ""
    echo "Test the APIs via the Gateway:"
    echo "  1. Import IPO_Microservices_API.postman_collection.json into Postman"
    echo "  2. Update the base URL in the collection variables to http://localhost:8080"
    echo "  3. Use the 'Complete Flow Test' folder to test end-to-end"
    echo ""
    echo "Manual testing:"
    echo "  # Submit application"
    echo "  curl -X POST http://localhost:8080/ipo-application-service/api/v1/ipo/testipo/apply \\"
    echo "    -H 'Content-Type: application/json' \\"
    echo "    -H 'Idempotency-Key: test123' \\"
    echo "    -d '{\"investorId\":\"user1\",\"lots\":5,\"userUpiId\":\"user@upi\"}'"
    echo ""
    echo "  # Approve payment (replace APP_ID with actual application ID)"
    echo "  curl -X POST http://localhost:8080/ipo-payment-service/api/v1/payments/webhook \\"
    echo "    -H 'Content-Type: application/json' \\"
    echo "    -d '{\"applicationId\":\"APP_ID\",\"status\":\"APPROVED\",\"bankReferenceId\":\"BANK123\"}'"
    echo ""
    echo "Stop services: ./stop-services.sh"
    echo ""
}

# Main execution
main() {
    print_status "IPO Microservices Clean and Run Script"
    print_status "======================================"

    # Check prerequisites
    check_docker

    # Start all services with Docker Compose
    print_step "Starting all services with Docker Compose..."
    docker-compose down -v --remove-orphans 2>/dev/null || true
    if docker-compose up --build -d; then
        print_status "All services started successfully!"
    else
        print_error "Failed to start services with Docker Compose. Check logs with 'docker-compose logs -f'"
        exit 1
    fi

    # Wait for services to be ready
    print_status "Waiting for services to be ready..."
    sleep 45

    # Test connectivity
    test_services

    # Show instructions
    show_instructions

    print_status "System is ready! Run './stop-services.sh' to stop all services."
    print_status "View logs with 'docker-compose logs -f'"

    # Keep running
    print_status "Press Ctrl+C to stop..."
    trap 'print_step "Stopping services..."; docker-compose down --remove-orphans; exit 0' INT
    while true; do sleep 1; done
}

# Run main function
main "$@"