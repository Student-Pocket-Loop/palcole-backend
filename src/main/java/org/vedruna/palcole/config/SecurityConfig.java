package org.vedruna.palcole.config;

import java.util.List;
import lombok.AllArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.vedruna.palcole.filter.JwtAuthenticationFilter;

/**
 * Clase de configuración principal para Spring Security.
 *
 * <p>Define la cadena de filtros de seguridad que se aplicarán a todas las peticiones HTTP,
 * configurando el acceso a los endpoints, la gestión de sesiones como sin estado (stateless) y la
 * integración del filtro JWT. También declara la política CORS que permite el acceso desde los
 * frontends locales.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@AllArgsConstructor
public class SecurityConfig {

  /** Filtro personalizado para procesar y validar JSON Web Tokens (JWT). */
  private final JwtAuthenticationFilter jwtAuthenticationFilter;

  /**
   * Proveedor de autenticación configurado para la carga de usuarios y codificación de contraseñas
   * (definido en ApplicationConfig).
   */
  private final AuthenticationProvider authProvider;

  /**
   * Define la política CORS de la aplicación.
   *
   * <p>Solo se permiten peticiones desde los orígenes del frontend local ({@code
   * http://localhost:4321} y {@code http://localhost:5173}), con los métodos HTTP habituales de la
   * API y cualquier cabecera. La configuración se aplica a todas las rutas mediante el patrón
   * {@code /**}.
   *
   * @return fuente de configuración CORS basada en URL registrada para todos los endpoints.
   */
  @Bean
  CorsConfigurationSource corsConfigurationSource() {
    CorsConfiguration configuration = new CorsConfiguration();
    configuration.setAllowedOrigins(List.of("http://localhost:4321", "http://localhost:5173"));
    configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
    configuration.setAllowedHeaders(List.of("*"));

    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/**", configuration);
    return source;
  }

  /**
   * Define la cadena de filtros de seguridad (SecurityFilterChain) que interceptará todas las
   * peticiones HTTP.
   *
   * <p>Esta es la configuración central de la seguridad de la aplicación. Deshabilita CSRF por
   * tratarse de una API REST sin sesiones, habilita CORS, declara los endpoints públicos (catálogo,
   * documentación OpenAPI y autenticación), exige autenticación para el resto, establece sesiones
   * stateless e incorpora el filtro JWT antes del filtro de autenticación por usuario y contraseña.
   *
   * @param http Objeto para configurar Spring Security a nivel HTTP.
   * @return La cadena de filtros de seguridad construida.
   * @throws Exception Si ocurre un error durante la configuración.
   */
  @Bean
  SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
    return http
        // 1. Deshabilita la protección CSRF (necesario para APIs REST sin sesiones)
        .csrf(csrf -> csrf.disable())
        .cors(cors -> cors.configurationSource(corsConfigurationSource()))
        // 2. Configura las reglas de autorización para las peticiones HTTP
        .authorizeHttpRequests(
            authReq ->
                authReq
                    // Permite acceso sin autenticación a endpoints públicos y de documentación
                    .requestMatchers("/api/v1/main/public")
                    .permitAll()
                    .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html")
                    .permitAll() // OpenAPI/Swagger Docs y todos sus recursos estáticos
                    .requestMatchers("/api/v1/auth/**")
                    .permitAll() // Todos los endpoints de /auth (login, register)
                    .requestMatchers(
                        HttpMethod.GET,
                        "/api/v1/academic-items/**",
                        "/api/v1/categories/**",
                        "/api/v1/promotions/**")
                    .permitAll() // Catálogo público de artículos, categorías y promociones
                    .requestMatchers(
                        HttpMethod.GET, "/api/v1/users/public/*", "/api/v1/reviews/users/*")
                    .permitAll()
                    .requestMatchers("/error")
                    .permitAll()
                    // Cualquier otra petición requiere autenticación
                    .anyRequest()
                    .authenticated())
        // 3. Configura la gestión de sesiones como STATELESS
        // Esto es crucial para el uso de JWT, ya que no se almacenan estados de sesión en el
        // servidor
        .sessionManagement(
            sessionManager -> sessionManager.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        // 4. Asigna el proveedor de autenticación personalizado
        .authenticationProvider(authProvider)
        // 5. Agrega el filtro JWT antes del filtro estándar de autenticación por nombre de usuario
        // y contraseña
        // Esto asegura que cada petición con un JWT sea autenticada antes de llegar a los recursos.
        .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
        .build();
  }
}
