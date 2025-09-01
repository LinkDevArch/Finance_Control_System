# FinanceControl - Despliegue con Docker

Este documento explica cómo dockerizar y desplegar la aplicación FinanceControl usando Docker y Docker Compose.

## Prerrequisitos

- Docker (versión 20.10 o superior)
- Docker Compose (versión 2.0 o superior)

## Estructura de archivos Docker

- `Dockerfile` - Imagen multi-stage para la aplicación Spring Boot
- `docker-compose.yml` - Configuración de servicios (app + PostgreSQL)
- `.dockerignore` - Archivos excluidos del contexto de build
- `deploy.sh` - Script automatizado de despliegue
- `application-docker.properties` - Configuración específica para Docker

## Comandos rápidos

### Usando el script de despliegue (Recomendado)

```bash
# Construir la imagen
./deploy.sh build

# Iniciar todos los servicios
./deploy.sh start

# Ver logs de la aplicación
./deploy.sh logs

# Detener servicios
./deploy.sh stop

# Reiniciar servicios
./deploy.sh restart

# Ver estado de servicios
./deploy.sh status

# Limpiar todo (contenedores, imágenes, volúmenes)
./deploy.sh clean
```

### Usando Docker Compose directamente

```bash
# Construir y iniciar servicios
docker-compose up -d --build

# Ver logs
docker-compose logs -f

# Detener servicios
docker-compose down

# Detener y eliminar volúmenes
docker-compose down -v
```

## Configuración

### Variables de entorno

La aplicación acepta las siguientes variables de entorno:

- `DB_HOST` - Host de PostgreSQL (default: localhost)
- `DB_PORT` - Puerto de PostgreSQL (default: 5432)
- `DB_NAME` - Nombre de la base de datos (default: financialcontrol)
- `DB_USERNAME` - Usuario de la base de datos
- `DB_PASSWORD` - Contraseña de la base de datos
- `JWT_SECRET` - Clave secreta para JWT
- `JWT_EXPIRATION` - Tiempo de expiración del JWT en ms
- `JWT_REFRESH_EXPIRATION` - Tiempo de expiración del refresh token

### Puertos expuestos

- **8080** - API REST de FinanceControl
- **5432** - Base de datos PostgreSQL

## Servicios incluidos

### 1. PostgreSQL Database (db)
- Imagen: `postgres:15-alpine`
- Volumen persistente para datos
- Health check configurado

### 2. FinanceControl App (app)
- Construida desde el Dockerfile
- Perfil Spring: `docker`
- Dependiente de la base de datos
- Health check vía Spring Actuator

## Características de la imagen

### Multi-stage build
- **Stage 1**: Compilación con Maven (imagen completa)
- **Stage 2**: Runtime con JRE mínimo (imagen optimizada)

### Seguridad
- Usuario no-root para ejecutar la aplicación
- Imagen base Alpine (menor superficie de ataque)
- Secrets via variables de entorno

### Optimizaciones
- Cache de dependencias Maven
- Imagen final lightweight (~200MB)
- Health checks configurados
- Zona horaria configurable

## Desarrollo vs Producción

### Para desarrollo local:
```bash
# Usar el docker-compose.yml por defecto
./deploy.sh start
```

### Para producción:
1. Crear un `docker-compose.prod.yml` con:
   - Variables de entorno desde archivos `.env`
   - Configuración de logs
   - Límites de recursos
   - Red personalizada

2. Ejemplo de producción:
```yaml
version: '3.8'
services:
  app:
    image: financecontrol:latest
    environment:
      - SPRING_PROFILES_ACTIVE=prod
    env_file:
      - .env.prod
    deploy:
      resources:
        limits:
          memory: 1G
        reservations:
          memory: 512M
```

## Troubleshooting

### Problemas comunes:

1. **Puerto 8080 en uso**:
   ```bash
   # Cambiar puerto en docker-compose.yml
   ports:
     - "8081:8080"  # Usar puerto 8081 externamente
   ```

2. **Error de conexión a base de datos**:
   ```bash
   # Verificar que PostgreSQL esté corriendo
   docker-compose logs db
   ```

3. **Aplicación no inicia**:
   ```bash
   # Ver logs detallados
   ./deploy.sh logs
   ```

4. **Limpiar todo y empezar de nuevo**:
   ```bash
   ./deploy.sh clean
   ./deploy.sh build
   ./deploy.sh start
   ```

## Monitoring

### Health checks disponibles:
- **Aplicación**: `http://localhost:8080/actuator/health`
- **PostgreSQL**: Verificación interna via pg_isready

### Logs:
```bash
# Todos los servicios
docker-compose logs

# Solo la aplicación
docker-compose logs app

# Solo la base de datos
docker-compose logs db

# Seguir logs en tiempo real
docker-compose logs -f
```

## Backup y restauración

### Backup de la base de datos:
```bash
docker exec financecontrol-db pg_dump -U link_dev financialcontrol > backup.sql
```

### Restaurar backup:
```bash
docker exec -i financecontrol-db psql -U link_dev financialcontrol < backup.sql
```

## Despliegue en servidor

### 1. Copiar archivos necesarios:
```bash
scp -r Dockerfile docker-compose.yml deploy.sh user@server:/path/to/app/
```

### 2. En el servidor:
```bash
cd /path/to/app/
chmod +x deploy.sh
./deploy.sh build
./deploy.sh start
```

### 3. Configurar reverse proxy (Nginx):
```nginx
server {
    listen 80;
    server_name your-domain.com;
    
    location / {
        proxy_pass http://localhost:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }
}
```

Este setup te proporciona una solución completa y robusta para dockerizar tu aplicación FinanceControl.
