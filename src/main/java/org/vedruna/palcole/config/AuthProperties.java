package org.vedruna.palcole.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Propiedades de configuración de la autenticación JWT, enlazadas con el prefijo {@code auth} del
 * fichero de configuración de la aplicación.
 *
 * <p>Agrupa las claves secretas y los tiempos de vida de los Access Tokens y Refresh Tokens. Al
 * estar anotada con {@link ConfigurationProperties}, Spring Boot crea un bean con estos valores y
 * Lombok genera los getters y setters utilizados para inyectarlos y consultarlos.
 */
@Data
@ConfigurationProperties(prefix = "auth")
public class AuthProperties {

  /**
   * Clave secreta (Base64) utilizada para firmar y verificar el Access Token. Inyectada desde la
   * configuración de la aplicación (e.g., application.properties).
   */
  private String accessTokenSecretKey;

  /**
   * Tiempo de vida del Access Token en milisegundos. Debe ser un periodo corto (máximo unos 3
   * minutos!).
   */
  private Long accessTokenExpiration;

  /**
   * Clave secreta (Base64) utilizada para firmar y verificar el Refresh Token. Se recomienda que
   * sea distinta a la del Access Token por seguridad.
   */
  private String refreshTokenSecretKey;

  /**
   * Tiempo de vida del Refresh Token en milisegundos. Debe ser un periodo largo (máximo unos 7
   * días!).
   */
  private Long refreshTokenExpiration;
}
