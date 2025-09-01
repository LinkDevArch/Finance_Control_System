package org.linkdev.financecontrol.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Configuración de OpenAPI 3 para la documentación de la API REST del sistema Finance Control.
 * Esta configuración genera automáticamente la documentación Swagger UI y proporciona
 * especificaciones detalladas de todos los endpoints disponibles en la aplicación.
 *
 * @author Finance Control System
 * @version 1.0
 * @since 1.0
 */
@Configuration
public class OpenApiConfig {

    /**
     * Configura la especificación OpenAPI para la aplicación Finance Control System.
     * Define la información general de la API, esquemas de seguridad JWT,
     * servidores disponibles y metadatos de contacto.
     *
     * @return instancia configurada de OpenAPI
     */
    @Bean
    public OpenAPI financeControlOpenAPI() {
        return new OpenAPI()
                .info(createApiInfo())
                .servers(createServersList())
                .addSecurityItem(createSecurityRequirement())
                .components(createSecurityComponents());
    }

    /**
     * Crea la información general de la API incluyendo título, descripción,
     * versión y datos de contacto.
     *
     * @return objeto Info configurado
     */
    private Info createApiInfo() {
        return new Info()
                .title("Finance Control System API")
                .description("""
                        API REST para el sistema de control financiero personal. Proporciona endpoints 
                        para la gestión integral de finanzas personales incluyendo:
                        
                        • Gestión de gastos y categorización
                        • Control de ingresos y fuentes de ingreso
                        • Administración de deudas y pagos
                        • Establecimiento y seguimiento de metas financieras
                        • Gestión de cuentas bancarias
                        • Generación de reportes financieros
                        • Exportación de datos a hojas de cálculo
                        • Autenticación y autorización basada en JWT
                        
                        Todos los endpoints protegidos requieren autenticación mediante token JWT 
                        en el header Authorization con el formato: Bearer {token}
                        """)
                .version("1.0.0")
                .contact(createContactInfo())
                .license(createLicenseInfo());
    }

    /**
     * Crea la información de contacto para el desarrollador de la API.
     *
     * @return objeto Contact configurado
     */
    private Contact createContactInfo() {
        return new Contact()
                .name("Finance Control Development Team")
                .email("contact@financecontrol.com")
                .url("https://github.com/your-username/FinanceControl");
    }

    /**
     * Crea la información de licencia de la API.
     *
     * @return objeto License configurado
     */
    private License createLicenseInfo() {
        return new License()
                .name("MIT License")
                .url("https://opensource.org/licenses/MIT");
    }

    /**
     * Crea la lista de servidores disponibles para la API.
     *
     * @return lista de servidores configurados
     */
    private List<Server> createServersList() {
        Server localServer = new Server()
                .url("http://localhost:8080")
                .description("Servidor de desarrollo local");

        Server dockerServer = new Server()
                .url("http://localhost:8080")
                .description("Servidor Docker local");

        return List.of(localServer, dockerServer);
    }

    /**
     * Crea el requerimiento de seguridad JWT para los endpoints protegidos.
     *
     * @return objeto SecurityRequirement configurado
     */
    private SecurityRequirement createSecurityRequirement() {
        return new SecurityRequirement().addList("Bearer Authentication");
    }

    /**
     * Crea los componentes de seguridad definiendo el esquema de autenticación JWT.
     *
     * @return objeto Components con esquemas de seguridad configurados
     */
    private Components createSecurityComponents() {
        return new Components()
                .addSecuritySchemes("Bearer Authentication", createSecurityScheme());
    }

    /**
     * Define el esquema de seguridad JWT para la autenticación Bearer.
     *
     * @return objeto SecurityScheme configurado
     */
    private SecurityScheme createSecurityScheme() {
        return new SecurityScheme()
                .type(SecurityScheme.Type.HTTP)
                .scheme("bearer")
                .bearerFormat("JWT")
                .in(SecurityScheme.In.HEADER)
                .name("Authorization")
                .description("""
                        Token JWT requerido para acceder a endpoints protegidos.
                        
                        Para obtener el token:
                        1. Registrarse usando POST /api/auth/register
                        2. Iniciar sesión usando POST /api/auth/login
                        3. Incluir el token en el header Authorization: Bearer {token}
                        
                        El token tiene una duración configurable y puede renovarse 
                        usando el endpoint POST /api/auth/refresh
                        """);
    }
}
