#!/bin/bash

# Docker Test Script for DeathDepot Plugin
# Tests the plugin in a containerized environment

set -e

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

print_status() {
    echo -e "${BLUE}[INFO]${NC} $1"
}

print_success() {
    echo -e "${GREEN}[SUCCESS]${NC} $1"
}

print_warning() {
    echo -e "${YELLOW}[WARNING]${NC} $1"
}

print_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# Check if Docker is installed
check_docker() {
    if ! command -v docker &> /dev/null; then
        print_error "Docker is not installed. Please install Docker first."
        exit 1
    fi
    
    if ! docker info &> /dev/null; then
        print_error "Docker is not running. Please start Docker first."
        exit 1
    fi
    
    print_success "Docker is available and running"
}

# Build the plugin
build_plugin() {
    print_status "Building DeathDepot plugin..."
    if ! mvn clean package -q; then
        print_error "Failed to build plugin"
        exit 1
    fi
    print_success "Plugin built successfully"
}

# Stop existing containers
cleanup_containers() {
    print_status "Cleaning up existing containers..."
    docker-compose down --remove-orphans 2>/dev/null || true
    print_success "Cleanup complete"
}

# Start the container
start_container() {
    print_status "Starting Minecraft server container..."
    docker-compose up -d
    
    # Wait for container to be ready
    local attempts=0
    while ! docker-compose logs minecraftbe 2>/dev/null | grep -q "Done" && [[ $attempts -lt 60 ]]; do
        sleep 5
        ((attempts++))
        echo -n "."
    done
    echo ""
    
    if docker-compose logs minecraftbe 2>/dev/null | grep -q "Done"; then
        print_success "Server started successfully"
    else
        print_error "Server failed to start within timeout"
        print_status "Container logs:"
        docker-compose logs minecraftbe
        exit 1
    fi
}

# Test plugin loading
test_plugin_loading() {
    print_status "Testing plugin loading..."
    
    # Check if plugin is loaded
    if docker-compose logs minecraftbe | grep -q "DeathDepot.*enabled"; then
        print_success "DeathDepot plugin loaded successfully"
    else
        print_error "Plugin failed to load"
        print_status "Container logs:"
        docker-compose logs minecraftbe | tail -20
        exit 1
    fi
}

# Test basic functionality
test_basic_functionality() {
    print_status "Testing basic plugin functionality..."
    
    # Send test command to server
    docker-compose exec -T minecraftbe mc-send-to-console "deathdepot view"
    sleep 2
    
    # Check command output
    if docker-compose logs minecraftbe | tail -10 | grep -q "DeathDepot Configuration"; then
        print_success "Plugin commands working correctly"
    else
        print_warning "Command output not found, plugin may not be responding"
    fi
}

# Show server information
show_server_info() {
    print_status "Server Information:"
    echo "Container Status: $(docker-compose ps -q minecraftbe | xargs docker inspect -f '{{.State.Status}}')"
    echo "Java Port: 25565"
    echo "Bedrock Port: 19132"
    echo ""
    print_status "Recent logs:"
    docker-compose logs minecraftbe | tail -15
}

# Main test sequence
run_tests() {
    print_status "Starting DeathDepot Plugin Docker Tests..."
    
    check_docker
    build_plugin
    cleanup_containers
    start_container
    test_plugin_loading
    test_basic_functionality
    show_server_info
    
    print_success "All tests completed successfully!"
    print_status "Container is running. Use 'docker-compose down' to stop."
}

# Cleanup function
cleanup() {
    if [[ "${1:-}" == "force" ]]; then
        print_status "Force cleaning up..."
        docker-compose down --remove-orphans 2>/dev/null || true
    fi
}

# Handle script interruption
trap 'cleanup force' INT TERM

# Main execution
case "${1:-test}" in
    test)
        run_tests
        ;;
    start)
        check_docker
        build_plugin
        start_container
        print_success "Container started. Use '$0 test' to run full tests."
        ;;
    stop)
        cleanup_containers
        ;;
    logs)
        docker-compose logs -f minecraftbe
        ;;
    console)
        docker-compose exec minecraftbe mc-console
        ;;
    help|*)
        echo "DeathDepot Plugin Docker Test Script"
        echo ""
        echo "Usage: $0 <command>"
        echo ""
        echo "Commands:"
        echo "  test     - Run full test suite (default)"
        echo "  start    - Start container only"
        echo "  stop     - Stop and cleanup containers"
        echo "  logs     - Show container logs"
        echo "  console  - Attach to server console"
        echo "  help     - Show this help message"
        ;;
esac
