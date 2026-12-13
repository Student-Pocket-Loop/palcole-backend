package org.vedruna.palcole.filter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Collections;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.vedruna.palcole.service.impl.JwtServiceImpl;

/**
 * Tests unitarios de {@link JwtAuthenticationFilter}.
 *
 * <p>Verifican el procesamiento de cabeceras Bearer, la validación de tokens JWT, la carga de
 * detalles de usuario en el contexto de seguridad y el manejo de excepciones durante el filtrado.
 */
@ExtendWith(MockitoExtension.class)
class JwtAuthenticationFilterTest {

  /** Mock del servicio de tokens JWT. */
  @Mock private JwtServiceImpl jwtService;

  /** Mock del servicio de carga de usuarios. */
  @Mock private UserDetailsService userDetailsService;

  /** Mock de la petición HTTP. */
  @Mock private HttpServletRequest request;

  /** Mock de la respuesta HTTP. */
  @Mock private HttpServletResponse response;

  /** Mock de la cadena de filtros. */
  @Mock private FilterChain filterChain;

  /** Filtro de autenticación JWT bajo prueba. */
  @InjectMocks private JwtAuthenticationFilter jwtFilter;

  /** Limpia el contexto de seguridad antes de cada prueba. */
  @BeforeEach
  void setUp() {
    SecurityContextHolder.clearContext();
  }

  /** Limpia el contexto de seguridad después de cada prueba. */
  @AfterEach
  void tearDown() {
    SecurityContextHolder.clearContext();
  }

  /**
   * Verifica que, sin cabecera Authorization, el filtro delega en la cadena sin autenticar.
   *
   * @throws ServletException si ocurre un error de servlet
   * @throws IOException si ocurre un error de entrada/salida
   */
  @Test
  void testDoFilterInternal_noAuthorizationHeader() throws ServletException, IOException {
    when(request.getHeader(HttpHeaders.AUTHORIZATION)).thenReturn(null);

    jwtFilter.doFilterInternal(request, response, filterChain);

    verify(filterChain).doFilter(request, response);
    assertNull(SecurityContextHolder.getContext().getAuthentication());
  }

  /**
   * Verifica que, si la cabecera Authorization no empieza por "Bearer ", no se autentica al
   * usuario.
   *
   * @throws ServletException si ocurre un error de servlet
   * @throws IOException si ocurre un error de entrada/salida
   */
  @Test
  void testDoFilterInternal_headerNotStartingWithBearer() throws ServletException, IOException {
    when(request.getHeader(HttpHeaders.AUTHORIZATION)).thenReturn("Basic dXNlcjpwYXNz");

    jwtFilter.doFilterInternal(request, response, filterChain);

    verify(filterChain).doFilter(request, response);
    assertNull(SecurityContextHolder.getContext().getAuthentication());
  }

  /**
   * Verifica que un token Bearer válido autentica al usuario en el {@link SecurityContextHolder}.
   *
   * @throws ServletException si ocurre un error de servlet
   * @throws IOException si ocurre un error de entrada/salida
   */
  @Test
  void testDoFilterInternal_validToken_authenticatesSuccessfully()
      throws ServletException, IOException {
    String token = "valid-token";
    String username = "john";
    UserDetails userDetails = new User(username, "password", Collections.emptyList());

    when(request.getHeader(HttpHeaders.AUTHORIZATION)).thenReturn("Bearer " + token);
    when(jwtService.getUsernameFromAccessToken(token)).thenReturn(username);
    when(userDetailsService.loadUserByUsername(username)).thenReturn(userDetails);
    when(jwtService.isAccessTokenValid(token, userDetails)).thenReturn(true);

    jwtFilter.doFilterInternal(request, response, filterChain);

    verify(filterChain).doFilter(request, response);
    assertNotNull(SecurityContextHolder.getContext().getAuthentication());
    assertEquals(username, SecurityContextHolder.getContext().getAuthentication().getName());
  }

  /** Comprueba que una cuenta bloqueada no puede autenticarse con un token anterior. */
  @Test
  void testDoFilterInternal_lockedAccountIsNotAuthenticated() throws ServletException, IOException {
    String token = "previous-token";
    String username = "john";
    UserDetails account =
        User.withUsername(username).password("password").accountLocked(true).roles("USER").build();
    when(request.getHeader(HttpHeaders.AUTHORIZATION)).thenReturn("Bearer " + token);
    when(jwtService.getUsernameFromAccessToken(token)).thenReturn(username);
    when(userDetailsService.loadUserByUsername(username)).thenReturn(account);

    jwtFilter.doFilterInternal(request, response, filterChain);

    verify(filterChain).doFilter(request, response);
    assertNull(SecurityContextHolder.getContext().getAuthentication());
  }

  /**
   * Verifica que no se recarga el usuario si ya existe autenticación en el contexto de seguridad.
   *
   * @throws ServletException si ocurre un error de servlet
   * @throws IOException si ocurre un error de entrada/salida
   */
  @Test
  void testDoFilterInternal_alreadyAuthenticated() throws ServletException, IOException {
    String token = "valid-token";
    String username = "john";

    UsernamePasswordAuthenticationToken existingAuth =
        new UsernamePasswordAuthenticationToken("alreadyAuth", null, Collections.emptyList());
    SecurityContextHolder.getContext().setAuthentication(existingAuth);

    when(request.getHeader(HttpHeaders.AUTHORIZATION)).thenReturn("Bearer " + token);
    when(jwtService.getUsernameFromAccessToken(token)).thenReturn(username);

    jwtFilter.doFilterInternal(request, response, filterChain);

    verify(userDetailsService, never()).loadUserByUsername(any());
    verify(filterChain).doFilter(request, response);
    assertEquals(existingAuth, SecurityContextHolder.getContext().getAuthentication());
  }

  /**
   * Verifica que un token inválido no establece autenticación en el contexto de seguridad.
   *
   * @throws ServletException si ocurre un error de servlet
   * @throws IOException si ocurre un error de entrada/salida
   */
  @Test
  void testDoFilterInternal_tokenInvalid() throws ServletException, IOException {
    String token = "invalid-token";
    String username = "john";
    UserDetails userDetails = new User(username, "password", Collections.emptyList());

    when(request.getHeader(HttpHeaders.AUTHORIZATION)).thenReturn("Bearer " + token);
    when(jwtService.getUsernameFromAccessToken(token)).thenReturn(username);
    when(userDetailsService.loadUserByUsername(username)).thenReturn(userDetails);
    when(jwtService.isAccessTokenValid(token, userDetails)).thenReturn(false);

    jwtFilter.doFilterInternal(request, response, filterChain);

    verify(filterChain).doFilter(request, response);
    assertNull(SecurityContextHolder.getContext().getAuthentication());
  }

  /**
   * Verifica que un token sin nombre de usuario no consulta {@link UserDetailsService} ni
   * autentica.
   *
   * @throws ServletException si ocurre un error de servlet
   * @throws IOException si ocurre un error de entrada/salida
   */
  @Test
  void testDoFilterInternal_nullUsername() throws ServletException, IOException {
    String token = "token-without-sub";

    when(request.getHeader(HttpHeaders.AUTHORIZATION)).thenReturn("Bearer " + token);
    when(jwtService.getUsernameFromAccessToken(token)).thenReturn(null);

    jwtFilter.doFilterInternal(request, response, filterChain);

    verify(userDetailsService, never()).loadUserByUsername(any());
    verify(filterChain).doFilter(request, response);
    assertNull(SecurityContextHolder.getContext().getAuthentication());
  }

  /**
   * Verifica que ante una {@link JwtException} el filtro continúa la cadena sin autenticar.
   *
   * @throws ServletException si ocurre un error de servlet
   * @throws IOException si ocurre un error de entrada/salida
   */
  @Test
  void testDoFilterInternal_jwtException() throws ServletException, IOException {
    String token = "malformed-token";

    when(request.getHeader(HttpHeaders.AUTHORIZATION)).thenReturn("Bearer " + token);
    when(request.getRequestURI()).thenReturn("/api/test");
    when(jwtService.getUsernameFromAccessToken(token))
        .thenThrow(new JwtException("Signature failed"));

    jwtFilter.doFilterInternal(request, response, filterChain);

    verify(filterChain).doFilter(request, response);
    assertNull(SecurityContextHolder.getContext().getAuthentication());
  }

  /**
   * Verifica que ante {@link UsernameNotFoundException} el filtro continúa la cadena sin
   * autenticar.
   *
   * @throws ServletException si ocurre un error de servlet
   * @throws IOException si ocurre un error de entrada/salida
   */
  @Test
  void testDoFilterInternal_usernameNotFoundException() throws ServletException, IOException {
    String token = "valid-token";
    String username = "unknownUser";

    when(request.getHeader(HttpHeaders.AUTHORIZATION)).thenReturn("Bearer " + token);
    when(jwtService.getUsernameFromAccessToken(token)).thenReturn(username);
    when(userDetailsService.loadUserByUsername(username))
        .thenThrow(new UsernameNotFoundException("User not in DB"));

    jwtFilter.doFilterInternal(request, response, filterChain);

    verify(filterChain).doFilter(request, response);
    assertNull(SecurityContextHolder.getContext().getAuthentication());
  }

  /**
   * Verifica que ante una excepción inesperada el filtro continúa la cadena sin autenticar.
   *
   * @throws ServletException si ocurre un error de servlet
   * @throws IOException si ocurre un error de entrada/salida
   */
  @Test
  void testDoFilterInternal_unexpectedException() throws ServletException, IOException {
    String token = "valid-token";

    when(request.getHeader(HttpHeaders.AUTHORIZATION)).thenReturn("Bearer " + token);
    when(jwtService.getUsernameFromAccessToken(token))
        .thenThrow(new RuntimeException("Database down"));

    jwtFilter.doFilterInternal(request, response, filterChain);

    verify(filterChain).doFilter(request, response);
    assertNull(SecurityContextHolder.getContext().getAuthentication());
  }
}
