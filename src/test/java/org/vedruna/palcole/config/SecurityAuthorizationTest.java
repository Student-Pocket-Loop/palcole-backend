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

@WebMvcTest(controllers = {PublicUserController.class, ReviewController.class})
@Import({SecurityConfig.class, SecurityAuthorizationTest.MockBeans.class})
class SecurityAuthorizationTest {

  @Autowired private MockMvc mockMvc;

  @Autowired private SelectPublicUserProfileUseCase selectPublicUserProfileUseCase;

  @Autowired private ReviewUseCase reviewUseCase;

  @BeforeEach
  void setUp() {
    reset(selectPublicUserProfileUseCase, reviewUseCase);
    when(selectPublicUserProfileUseCase.selectPublicUserProfile(1))
        .thenReturn(new PublicUserProfile(1, "manuel", "Centro", List.of()));
    when(reviewUseCase.findReviewsForUser(2)).thenReturn(List.of());
  }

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

  @Test
  void keepsOtherUserOperationsProtected() throws Exception {
    mockMvc.perform(get("/api/v1/users/")).andExpect(status().isForbidden());
    mockMvc.perform(put("/api/v1/users/1")).andExpect(status().isForbidden());
    mockMvc.perform(put("/api/v1/users/1/admin")).andExpect(status().isForbidden());
    mockMvc.perform(delete("/api/v1/users/1")).andExpect(status().isForbidden());
  }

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

  @TestConfiguration
  static class MockBeans {

    @Bean
    CacheManager cacheManager() {
      return new ConcurrentMapCacheManager();
    }

    @Bean
    AuthenticationProvider authenticationProvider() {
      return mock(AuthenticationProvider.class);
    }

    @Bean
    JwtServiceImpl jwtService() {
      return mock(JwtServiceImpl.class);
    }

    @Bean
    UserDetailsService userDetailsService() {
      return mock(UserDetailsService.class);
    }

    @Bean
    SelectPublicUserProfileUseCase selectPublicUserProfileUseCase() {
      return mock(SelectPublicUserProfileUseCase.class);
    }

    @Bean
    AcademicItemInConverter academicItemInConverter() {
      return mock(AcademicItemInConverter.class);
    }

    @Bean
    ReviewUseCase reviewUseCase() {
      return mock(ReviewUseCase.class);
    }

    @Bean
    ReviewInConverter reviewInConverter() {
      return mock(ReviewInConverter.class);
    }
  }
}
