package org.vedruna.palcole.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.web.cors.CorsConfiguration;
import org.vedruna.palcole.filter.JwtAuthenticationFilter;

/**
 * Tests unitarios de la configuración de seguridad {@link SecurityConfig}.
 *
 * <p>Verifica que la política CORS generada por {@code corsConfigurationSource()} restringe los
 * orígenes permitidos a los frontends locales de desarrollo y no abre la API a cualquier origen
 * mediante el comodín {@code "*"}. Se instancia la configuración con dependencias simuladas de
 * {@link JwtAuthenticationFilter} y {@link AuthenticationProvider} para aislar el comportamiento de
 * CORS.
 */
class SecurityConfigTest {

  /**
   * Comprueba que la configuración CORS solo autoriza los orígenes locales esperados.
   *
   * <p>Entrada: petición GET simulada a un endpoint público. Resultado esperado: se obtiene una
   * {@link CorsConfiguration} con los orígenes {@code http://localhost:4321} y {@code
   * http://localhost:5173}, y sin el comodín {@code "*"}.
   */
  @Test
  void allowsCorsFromLocalFrontendOrigins() {
    SecurityConfig securityConfig =
        new SecurityConfig(mock(JwtAuthenticationFilter.class), mock(AuthenticationProvider.class));

    CorsConfiguration corsConfiguration =
        securityConfig
            .corsConfigurationSource()
            .getCorsConfiguration(new MockHttpServletRequest("GET", "/api/v1/users/public/1"));

    assertNotNull(corsConfiguration);
    assertEquals(
        List.of("http://localhost:4321", "http://localhost:5173"),
        corsConfiguration.getAllowedOrigins());
    assertFalse(corsConfiguration.getAllowedOrigins().contains("*"));
  }
}
