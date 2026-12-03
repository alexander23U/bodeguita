package com.mibodeguita.api.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Documentación Swagger de la API de Mi Bodeguita.
 * Pasos para probar endpoints protegidos:
 *  1) POST /api/auth/login con usuario y contraseña (ej. admin / admin123).
 *  2) Copiar el valor de "token" de la respuesta.
 *  3) Botón "Authorize" (candado) -> pegar el token -> Authorize.
 */
@Configuration
public class OpenApiConfig {

    private static final String ESQUEMA_JWT = "bearerAuth";

    @Bean
    public OpenAPI bodeguitaOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Mi Bodeguita - API REST")
                        .version("1.0")
                        .description("API del sistema web de ventas e inventario del minimarket Mi Bodeguita. "
                                + "Los endpoints protegidos requieren un token JWT: inicie sesión en "
                                + "POST /api/auth/login y use el botón Authorize."))
                .addSecurityItem(new SecurityRequirement().addList(ESQUEMA_JWT))
                .components(new Components().addSecuritySchemes(ESQUEMA_JWT,
                        new SecurityScheme()
                                .name(ESQUEMA_JWT)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")));
    }
}
