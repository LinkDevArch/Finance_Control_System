# Finance Control System

## Descripción

Finance Control System es una aplicación web de gestión financiera personal desarrollada con Spring Boot. El sistema proporciona una solución integral para el seguimiento y control de finanzas personales, incluyendo gestión de gastos, ingresos, deudas, metas financieras y generación de reportes.

## Características Principales

- **Gestión de Gastos**: Registro, categorización y seguimiento de gastos personales
- **Control de Ingresos**: Administración de fuentes de ingresos y seguimiento de entradas monetarias
- **Gestión de Deudas**: Tracking de deudas y pagos realizados
- **Metas Financieras**: Establecimiento y seguimiento de objetivos financieros
- **Gestión de Cuentas**: Administración de cuentas bancarias y financieras
- **Reportes**: Generación de reportes financieros y análisis de datos
- **Exportación de Datos**: Exportación de información financiera a hojas de cálculo
- **Autenticación JWT**: Sistema de autenticación seguro basado en tokens
- **API RESTful**: Interfaz de programación completa para integración externa
- **Documentación Swagger**: Documentación interactiva completa de la API

## Tecnologías Utilizadas

- **Framework**: Spring Boot 3.5.5
- **Lenguaje**: Java 21
- **Base de Datos**: PostgreSQL
- **Seguridad**: Spring Security con JWT
- **ORM**: Spring Data JPA con Hibernate
- **Validación**: Bean Validation (Jakarta Validation)
- **Mapeo de Objetos**: MapStruct
- **Documentación**: Swagger
- **Gestión de Dependencias**: Maven
- **Contenedores**: Docker y Docker Compose

## Arquitectura del Sistema

El proyecto sigue una arquitectura multicapa bien estructurada:

```
src/main/java/org/linkdev/financecontrol/
├── auth/                    # Módulo de autenticación y autorización
├── config/                  # Configuraciones de Spring
├── controllers/             # Controladores REST
├── domain/                  # Entidades del dominio
├── dtos/                    # Data Transfer Objects
├── exceptions/              # Manejo de excepciones
├── mapper/                  # Mappers de MapStruct
├── repositories/            # Repositorios JPA
├── services/                # Lógica de negocio
├── validation/              # Validaciones personalizadas
└── schedulers/              # Tareas programadas
```

## Requisitos del Sistema

### Requisitos Mínimos

- **Java**: JDK 21 o superior
- **Maven**: 3.6+ 
- **PostgreSQL**: 12+
- **Docker**: 20.10+ (para ejecución con contenedores)
- **Docker Compose**: 1.29+ (para ejecución con contenedores)

### Variables de Entorno Requeridas

Las siguientes variables de entorno deben configurarse:

```bash
# Configuración de Base de Datos
DB_HOST=localhost
DB_PORT=5432
DB_NAME=financialcontrol
DB_USERNAME=your_username
DB_PASSWORD=your_password

# Configuración JWT
JWT_SECRET=your_jwt_secret_key
JWT_EXPIRATION=86400000
JWT_REFRESH_EXPIRATION=30d
```

## Instalación y Configuración

### Opción 1: Ejecución con Docker (Recomendado)

1. **Clonar el repositorio**:
   ```bash
   git clone https://github.com/LinkDevArch/FinanceControl.git
   cd FinanceControl
   ```

2. **Ejecutar con Docker Compose**:
   ```bash
   docker-compose up -d
   ```

   Este comando iniciará automáticamente:
   - Contenedor de PostgreSQL en el puerto 5432
   - Aplicación Spring Boot en el puerto 8080

3. **Verificar el estado de los servicios**:
   ```bash
   docker-compose ps
   ```

### Opción 2: Ejecución Local

1. **Clonar el repositorio**:
   ```bash
   git clone https://github.com/LinkDevArch/FinanceControl.git
   cd FinanceControl
   ```

2. **Configurar PostgreSQL**:
   - Instalar PostgreSQL
   - Crear una base de datos llamada `financialcontrol`
   - Configurar un usuario con permisos adecuados

3. **Configurar variables de entorno**:
   Crear un archivo `.env` en la raíz del proyecto:
   ```bash
   DB_HOST=localhost
   DB_PORT=5432
   DB_NAME=financialcontrol
   DB_USERNAME=your_username
   DB_PASSWORD=your_password
   JWT_SECRET=your_secure_jwt_secret_key_here
   JWT_EXPIRATION=86400000
   JWT_REFRESH_EXPIRATION=30d
   ```

4. **Compilar y ejecutar la aplicación**:
   ```bash
   ./mvnw clean compile
   ./mvnw spring-boot:run
   ```

   En Windows:
   ```bash
   mvnw.cmd clean compile
   mvnw.cmd spring-boot:run
   ```

## Uso de la API

### Endpoints Principales

La aplicación expone los siguientes endpoints principales:

#### Autenticación
- `POST /api/auth/register` - Registro de usuario
- `POST /api/auth/login` - Inicio de sesión
- `POST /api/auth/refresh` - Renovación de token

#### Gestión Financiera
- `GET/POST /api/auth/expenses` - Gestión de gastos
- `GET/POST /api/auth/income` - Gestión de ingresos
- `GET/POST /api/auth/debts` - Gestión de deudas
- `GET/POST /api/auth/goals` - Metas financieras
- `GET/POST /api/auth/accounts` - Cuentas bancarias

#### Reportes y Exportación
- `GET /api/auth/reports` - Generación de reportes
- `GET /api/auth/exports/calc-sheet` - Exportación a hojas de cálculo

### Autenticación

La API utiliza autenticación JWT. Para acceder a los endpoints protegidos:

1. Registrarse o iniciar sesión para obtener un token
2. Incluir el token en el header de autorización:
   ```
   Authorization: Bearer {your_jwt_token}
   ```

### Documentación de la API

El proyecto incluye documentación interactiva completa con Swagger/OpenAPI:

- **Swagger UI**: `http://localhost:8080/swagger-ui.html`
- **OpenAPI JSON**: `http://localhost:8080/api-docs`

La documentación incluye:
- Descripción detallada de todos los endpoints
- Ejemplos de requests y responses
- Esquemas de autenticación JWT integrados
- Interfaz interactiva para probar la API
- Organización por módulos funcionales

Para usar Swagger UI:
1. Inicia la aplicación
2. Visita `http://localhost:8080/swagger-ui.html`
3. Para endpoints protegidos, haz clic en "Authorize" e introduce tu JWT token
4. Prueba los endpoints directamente desde la interfaz

## Monitoreo y Salud

La aplicación incluye Spring Boot Actuator para monitoreo:

- **Health Check**: `GET /actuator/health`
- **Métricas**: `GET /actuator/metrics`
- **Info**: `GET /actuator/info`

## Estructura de Base de Datos

El sistema gestiona las siguientes entidades principales:

- **Users**: Usuarios del sistema
- **Accounts**: Cuentas financieras
- **Categories**: Categorías de gastos e ingresos
- **Expenses**: Registro de gastos
- **Income**: Registro de ingresos
- **IncomeSource**: Fuentes de ingresos
- **Debts**: Gestión de deudas
- **DebtPayment**: Pagos de deudas
- **Goal**: Metas financieras
- **GoalDeposit**: Depósitos hacia metas

## Desarrollo

### Compilación del Proyecto

```bash
./mvnw clean compile
```

### Ejecución de Pruebas

```bash
./mvnw test
```

### Generación de JAR

```bash
./mvnw clean package
```

### Perfil de Desarrollo

Para desarrollo local, el proyecto utiliza el perfil por defecto con recarga automática habilitada mediante Spring Boot DevTools.

## Resolución de Problemas

### Problemas Comunes

1. **Error de conexión a PostgreSQL**:
   - Verificar que PostgreSQL esté ejecutándose
   - Confirmar las credenciales de base de datos
   - Revisar las variables de entorno

2. **Error de compilación**:
   - Asegurar que Java 21 esté instalado
   - Verificar la configuración de JAVA_HOME

3. **Errores de JWT**:
   - Verificar que JWT_SECRET esté configurado
   - Confirmar que el token no haya expirado

### Logs

Los logs de la aplicación se muestran en la consola y contienen información detallada sobre:
- Consultas SQL (cuando `spring.jpa.show-sql=true`)
- Errores de autenticación
- Excepciones del sistema

## Contribución

Para contribuir al proyecto:

1. Fork el repositorio
2. Crear una rama para la nueva funcionalidad
3. Implementar los cambios siguiendo las convenciones del código
4. Ejecutar las pruebas
5. Crear un Pull Request

## Licencia

Este proyecto está bajo la licencia **MIT**.