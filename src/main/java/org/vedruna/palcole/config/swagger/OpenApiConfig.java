package org.vedruna.palcole.config.swagger;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuración de la documentación OpenAPI (Swagger) de la API de Palcole.
 *
 * <p>Define los metadatos de la API e incorpora el esquema de seguridad {@code bearerAuth} para que
 * Swagger UI permita enviar el Access Token JWT en la cabecera {@code Authorization} de las
 * peticiones protegidas.
 */
@Configuration
public class OpenApiConfig {

  /**
   * Define el bean {@link OpenAPI} con la información general de la API y el esquema de seguridad
   * Bearer JWT.
   *
   * @return documento OpenAPI configurado con título, versión, descripción y seguridad bearer.
   */
  @Bean
  public OpenAPI customOpenAPI() {
    final String securitySchemeName = "bearerAuth";

    return new OpenAPI()
        .info(
            new Info()
                .title("Palcole API")
                .version("1.0.0")
                .description("Documentación de la API de Palcole"))
        .addSecurityItem(new SecurityRequirement().addList(securitySchemeName))
        .components(
            new Components()
                .addSecuritySchemes(
                    securitySchemeName,
                    new SecurityScheme()
                        .name(securitySchemeName)
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT")));
  }
}
