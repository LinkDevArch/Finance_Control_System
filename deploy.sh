#!/bin/bash

# Script de despliegue para
# Importante tener la V2 de docker

set -e

# Colores para output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

print_step() {
    echo -e "${GREEN}[INFO]${NC} $1"
}

print_warning() {
    echo -e "${YELLOW}[WARNING]${NC} $1"
}

print_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# Función para mostrar ayuda
show_help() {
    echo "Uso: $0 [COMANDO]"
    echo ""
    echo "Comandos disponibles:"
    echo "  build     - Construir la imagen Docker"
    echo "  start     - Iniciar los servicios (base de datos + aplicación)"
    echo "  stop      - Detener los servicios"
    echo "  restart   - Reiniciar los servicios"
    echo "  logs      - Mostrar logs de la aplicación"
    echo "  clean     - Limpiar contenedores e imágenes"
    echo "  status    - Mostrar estado de los servicios"
    echo "  help      - Mostrar esta ayuda"
}

# Función para verificar si Docker y Docker Compose están disponibles
check_docker() {
    if ! command -v docker &> /dev/null; then
        print_error "Docker no está instalado o no está en el PATH"
        exit 1
    fi

    if ! docker compose version &> /dev/null; then
        print_error "Docker Compose (plugin oficial) no está instalado o no está en el PATH"
        exit 1
    fi
}

# Función para construir la imagen
build_image() {
    print_step "Construyendo imagen Docker para FinanceControl..."
    docker compose build --no-cache
    print_step "Imagen construida exitosamente"
}

# Función para iniciar servicios
start_services() {
    print_step "Iniciando servicios de FinanceControl..."
    docker compose up -d
    print_step "Servicios iniciados. La aplicación estará disponible en http://localhost:8080"
    print_step "Base de datos PostgreSQL disponible en localhost:5432"
}

# Función para detener servicios
stop_services() {
    print_step "Deteniendo servicios de FinanceControl..."
    docker compose down
    print_step "Servicios detenidos"
}

# Función para reiniciar servicios
restart_services() {
    print_step "Reiniciando servicios de FinanceControl..."
    docker compose restart
    print_step "Servicios reiniciados"
}

# Función para mostrar logs
show_logs() {
    print_step "Mostrando logs de la aplicación..."
    docker compose logs -f app
}

# Función para limpiar
clean_docker() {
    print_warning "Esta operación eliminará todos los contenedores, imágenes y volúmenes relacionados"
    read -p "¿Estás seguro? (y/N): " -n 1 -r
    echo
    if [[ $REPLY =~ ^[Yy]$ ]]; then
        print_step "Deteniendo servicios..."
        docker compose down -v
        print_step "Eliminando imágenes..."
        docker rmi $(docker images | grep financecontrol | awk '{print $3}') 2>/dev/null || true
        print_step "Limpieza completada"
    else
        print_step "Operación cancelada"
    fi
}

# Función para mostrar estado
show_status() {
    print_step "Estado de los servicios:"
    docker compose ps
}

# Main script
check_docker

case "${1:-help}" in
    build)
        build_image
        ;;
    start)
        start_services
        ;;
    stop)
        stop_services
        ;;
    restart)
        restart_services
        ;;
    logs)
        show_logs
        ;;
    clean)
        clean_docker
        ;;
    status)
        show_status
        ;;
    help|*)
        show_help
        ;;
esac
