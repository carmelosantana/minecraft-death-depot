#!/bin/bash

# DeathDepot Plugin Debug Script
# Interactive testing and debugging commands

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

# Check if server is running
check_server() {
    if ! screen -list | grep -q "minecraft"; then
        print_error "Minecraft server is not running!"
        print_status "Start the server with: make start"
        exit 1
    fi
}

# Send command to server
send_command() {
    local cmd="$1"
    print_status "Sending command: $cmd"
    screen -S minecraft -p 0 -X stuff "$cmd$(printf \\r)"
    sleep 1
}

# Show help
show_help() {
    echo "🧪 DeathDepot Plugin Debug Menu"
    echo ""
    echo "Available Commands:"
    echo "  1) View current configuration"
    echo "  2) Test default mode"
    echo "  3) Test retain inventory mode"
    echo "  4) Test death chest mode"
    echo "  5) Test world-specific settings"
    echo "  6) Test player-specific settings"
    echo "  7) Reload configuration"
    echo "  8) Give admin user items for testing"
    echo "  9) Teleport admin user to spawn"
    echo "  10) Show server logs"
    echo "  11) Custom command"
    echo "  h) Show this help"
    echo "  q) Quit"
    echo ""
}

# Main debug loop
debug_loop() {
    check_server
    
    print_success "Connected to DeathDepot server"
    show_help
    
    while true; do
        echo ""
        read -p "Enter command number (or 'h' for help, 'q' to quit): " choice
        
        case $choice in
            1)
                send_command "deathdepot view"
                ;;
            2)
                print_status "Setting server to DEFAULT mode..."
                send_command "deathdepot set server default"
                ;;
            3)
                print_status "Setting server to RETAIN_INVENTORY mode..."
                send_command "deathdepot set server retain_inventory"
                ;;
            4)
                print_status "Setting server to DEATH_CHEST mode..."
                send_command "deathdepot set server death_chest"
                ;;
            5)
                echo "Available worlds:"
                send_command "worlds"
                sleep 2
                read -p "Enter world name: " world_name
                echo "1) default  2) retain_inventory  3) death_chest"
                read -p "Enter mode (1-3): " mode_choice
                case $mode_choice in
                    1) mode="default" ;;
                    2) mode="retain_inventory" ;;
                    3) mode="death_chest" ;;
                    *) print_error "Invalid mode"; continue ;;
                esac
                send_command "deathdepot set world $world_name $mode"
                ;;
            6)
                read -p "Enter player name: " player_name
                read -p "Enter world name: " world_name
                echo "1) default  2) retain_inventory  3) death_chest"
                read -p "Enter mode (1-3): " mode_choice
                case $mode_choice in
                    1) mode="default" ;;
                    2) mode="retain_inventory" ;;
                    3) mode="death_chest" ;;
                    *) print_error "Invalid mode"; continue ;;
                esac
                send_command "deathdepot set player $player_name $world_name $mode"
                ;;
            7)
                send_command "deathdepot reload"
                ;;
            8)
                print_status "Giving test items to admin user..."
                send_command "give aacarm diamond_sword 1"
                send_command "give aacarm diamond_pickaxe 1"
                send_command "give aacarm golden_apple 16"
                send_command "give aacarm experience_bottle 64"
                ;;
            9)
                send_command "tp aacarm 0 100 0"
                ;;
            10)
                print_status "Recent server logs:"
                tail -20 server/logs/latest.log
                ;;
            11)
                read -p "Enter custom command: " custom_cmd
                send_command "$custom_cmd"
                ;;
            h|help)
                show_help
                ;;
            q|quit|exit)
                print_status "Exiting debug session"
                break
                ;;
            *)
                print_error "Invalid choice. Enter 'h' for help."
                ;;
        esac
    done
}

# Quick test functions
quick_test_all() {
    print_status "Running quick test of all modes..."
    
    # Test default mode
    print_status "Testing DEFAULT mode..."
    send_command "deathdepot set server default"
    send_command "deathdepot view"
    
    # Test retain inventory mode
    print_status "Testing RETAIN_INVENTORY mode..."
    send_command "deathdepot set server retain_inventory"
    send_command "deathdepot view"
    
    # Test death chest mode
    print_status "Testing DEATH_CHEST mode..."
    send_command "deathdepot set server death_chest"
    send_command "deathdepot view"
    
    print_success "Quick test completed!"
}

# Main execution
case "${1:-interactive}" in
    interactive|debug)
        debug_loop
        ;;
    test|quick)
        check_server
        quick_test_all
        ;;
    help|*)
        echo "DeathDepot Plugin Debug Script"
        echo ""
        echo "Usage: $0 <mode>"
        echo ""
        echo "Modes:"
        echo "  interactive  - Interactive debug session (default)"
        echo "  test         - Quick test of all modes"
        echo "  help         - Show this help"
        echo ""
        echo "Prerequisites:"
        echo "  - Server must be running (make start)"
        echo "  - User 'aacarm' should be online for testing"
        ;;
esac
