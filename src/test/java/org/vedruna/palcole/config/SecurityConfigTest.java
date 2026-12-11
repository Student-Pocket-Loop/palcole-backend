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

class SecurityConfigTest {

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
