package org.vedruna.palcole.config;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.cache.CacheManager;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.web.servlet.MockMvc;
import org.vedruna.palcole.domain.model.PublicUserProfile;
import org.vedruna.palcole.domain.ports.inbound.reviews.ReviewUseCase;
import org.vedruna.palcole.domain.ports.inbound.user.SelectPublicUserProfileUseCase;
import org.vedruna.palcole.infrastructure.adapters.inbound.converter.AcademicItemInConverter;
import org.vedruna.palcole.infrastructure.adapters.inbound.converter.ReviewInConverter;
import org.vedruna.palcole.infrastructure.adapters.inbound.rest.PublicUserController;
import org.vedruna.palcole.infrastructure.adapters.inbound.rest.ReviewController;
import org.vedruna.palcole.service.impl.JwtServiceImpl;

/**
 * Tests de integración de la cadena de seguridad y CORS sobre los controladores públicos.
 *
 * <p>Usa {@link WebMvcTest} para arrancar únicamente {@link PublicUserController} y {@link
 * ReviewController} junto con {@link SecurityConfig}, de modo que se ejercitan de forma real las
 * reglas de autorización HTTP y la política CORS. La estrategia consiste en simular la capa de
 * casos de uso y los colaboradores de seguridad mediante {@link MockBeans}, y verificar mediante
 * {@link MockMvc} qué peticiones resultan accesibles de forma anónima y cuáles exigen
 * autenticación, así como qué orígenes CORS son aceptados.
 */
@WebMvcTest(controllers = {PublicUserController.class, ReviewController.class})
@Import({SecurityConfig.class, SecurityAuthorizationTest.MockBeans.class})
class SecurityAuthorizationTest {

  /** Cliente MockMvc para lanzar peticiones HTTP sin arrancar el servidor. */
  @Autowired private MockMvc mockMvc;

  /** Caso de uso simulado que devuelve el perfil público de un usuario. */
  @Autowired private SelectPublicUserProfileUseCase selectPublicUserProfileUseCase;

  /** Caso de uso simulado que devuelve las reseñas de un usuario. */
  @Autowired private ReviewUseCase reviewUseCase;

  /**
   * Restablece los dobles de prueba y define los retornos por defecto antes de cada test.
   *
   * <p>Configura un perfil público para el usuario {@code 1} y una lista vacía de reseñas para el
   * usuario {@code 2}, de forma que los escenarios de autorización se centren en las reglas de
   * seguridad y no en los datos de negocio.
   */
  @BeforeEach
  void setUp() {
    reset(selectPublicUserProfileUseCase, reviewUseCase);
    when(selectPublicUserProfileUseCase.selectPublicUserProfile(1))
        .thenReturn(new PublicUserProfile(1, "manuel", "Centro", List.of()));
    when(reviewUseCase.findReviewsForUser(2)).thenReturn(List.of());
  }

  /**
   * Verifica que los endpoints públicos son accesibles sin autenticación.
   *
   * <p>Se lanzan GET anónimos a {@code /api/v1/users/public/1} y {@code /api/v1/reviews/users/2}.
   * Resultado esperado: estado {@code 200 OK}; en el perfil se expone {@code username} pero no los
   * campos sensibles {@code email} ni {@code password}.
   */
  @Test
  void permitsUnauthenticatedGetForPublicProfileAndReviews() throws Exception {
    mockMvc
        .perform(get("/api/v1/users/public/1"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.username").value("manuel"))
        .andExpect(jsonPath("$.email").doesNotExist())
        .andExpect(jsonPath("$.password").doesNotExist());

    mockMvc.perform(get("/api/v1/reviews/users/2")).andExpect(status().isOk());
  }

  /**
   * Comprueba que el resto de operaciones sobre usuarios sigue protegida.
   *
   * <p>Se realizan peticiones anónimas de listado, actualización, ascenso a administrador y borrado
   * sobre {@code /api/v1/users}. Resultado esperado: todas responden {@code 403 Forbidden},
   * evidenciando que solo el perfil público queda abierto.
   */
  @Test
  void keepsOtherUserOperationsProtected() throws Exception {
    mockMvc.perform(get("/api/v1/users/")).andExpect(status().isForbidden());
    mockMvc.perform(put("/api/v1/users/1")).andExpect(status().isForbidden());
    mockMvc.perform(put("/api/v1/users/1/admin")).andExpect(status().isForbidden());
    mockMvc.perform(delete("/api/v1/users/1")).andExpect(status().isForbidden());
  }

  /**
   * Valida la política CORS ante peticiones preflight (OPTIONS).
   *
   * <p>Se simulan preflight con orígenes {@code http://localhost:4321} y {@code
   * http://localhost:5173}, y con el origen no autorizado {@code https://example.com}. Resultado
   * esperado: los dos orígenes locales reciben {@code 200 OK} con la cabecera {@code
   * Access-Control-Allow-Origin} correspondiente, mientras que el origen externo se rechaza con
   * {@code 403 Forbidden}.
   */
  @Test
  void corsAllowsConfiguredLocalFrontendOrigins() throws Exception {
    mockMvc
        .perform(
            options("/api/v1/users/public/1")
                .header("Origin", "http://localhost:4321")
                .header("Access-Control-Request-Method", "GET"))
        .andExpect(status().isOk())
        .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:4321"));

    mockMvc
        .perform(
            options("/api/v1/users/public/1")
                .header("Origin", "http://localhost:5173")
                .header("Access-Control-Request-Method", "GET"))
        .andExpect(status().isOk())
        .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5173"));

    mockMvc
        .perform(
            options("/api/v1/users/public/1")
                .header("Origin", "https://example.com")
                .header("Access-Control-Request-Method", "GET"))
        .andExpect(status().isForbidden());
  }

  /**
   * Configuración de pruebas que aporta los colaboradores simulados requeridos por los
   * controladores y la configuración de seguridad.
   *
   * <p>Permite que el contexto web mínimo arranque sin la infraestructura real, sustituyendo
   * repositorios, casos de uso, conversores y servicios de seguridad por mocks de Mockito.
   */
  @TestConfiguration
  static class MockBeans {

    /** Proporciona un gestor de caché en memoria para los servicios que lo requieren. */
    @Bean
    CacheManager cacheManager() {
      return new ConcurrentMapCacheManager();
    }

    /** Simula el proveedor de autenticación de Spring Security. */
    @Bean
    AuthenticationProvider authenticationProvider() {
      return mock(AuthenticationProvider.class);
    }

    /** Simula el servicio JWT para emitir y validar tokens. */
    @Bean
    JwtServiceImpl jwtService() {
      return mock(JwtServiceImpl.class);
    }

    /** Simula el servicio de carga de usuarios para la autenticación. */
    @Bean
    UserDetailsService userDetailsService() {
      return mock(UserDetailsService.class);
    }

    /** Simula el caso de uso de consulta de perfiles públicos. */
    @Bean
    SelectPublicUserProfileUseCase selectPublicUserProfileUseCase() {
      return mock(SelectPublicUserProfileUseCase.class);
    }

    /** Simula el conversor de entrada de ítems académicos. */
    @Bean
    AcademicItemInConverter academicItemInConverter() {
      return mock(AcademicItemInConverter.class);
    }

    /** Simula el caso de uso de reseñas. */
    @Bean
    ReviewUseCase reviewUseCase() {
      return mock(ReviewUseCase.class);
    }

    /** Simula el conversor de entrada de reseñas. */
    @Bean
    ReviewInConverter reviewInConverter() {
      return mock(ReviewInConverter.class);
    }
  }
}
