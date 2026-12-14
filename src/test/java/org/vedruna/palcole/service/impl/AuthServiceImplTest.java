package org.vedruna.palcole.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import io.jsonwebtoken.JwtException;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.vedruna.palcole.controller.dto.authdto.AuthResponseDto;
import org.vedruna.palcole.domain.exception.roles.DefaultRoleNotFoundException;
import org.vedruna.palcole.domain.exception.users.AuthenticationUserNotFoundException;
import org.vedruna.palcole.domain.exception.users.TooManyLoginAttemptsException;
import org.vedruna.palcole.persistance.model.RoleEntity;
import org.vedruna.palcole.persistance.model.UserEntity;
import org.vedruna.palcole.persistance.repository.RoleRepository;
import org.vedruna.palcole.persistance.repository.UserRepository;
import org.vedruna.palcole.service.LoginAttemptService;

/**
 * Tests unitarios de {@link AuthServiceImpl}.
 *
 * <p>Verifican los flujos de inicio de sesión, registro de usuarios y renovación de tokens JWT,
 * usando mocks para repositorios, gestor de autenticación y servicios auxiliares.
 */
@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

  /** Mock del repositorio de usuarios. */
  @Mock private UserRepository userRepo;

  /** Mock del repositorio de roles. */
  @Mock private RoleRepository rolRepo;

  /** Mock del servicio de tokens JWT. */
  @Mock private JwtServiceImpl jwtService;

  /** Mock del codificador de contraseñas. */
  @Mock private PasswordEncoder passwordEncoder;

  /** Mock del gestor de autenticación de Spring Security. */
  @Mock private AuthenticationManager authenticationManager;

  /** Mock del servicio de carga de detalles de usuario. */
  @Mock private UserDetailsService userDetailsService;

  /** Mock del servicio de control de intentos fallidos de inicio de sesión. */
  @Mock private LoginAttemptService loginAttemptService;

  /** Servicio de autenticación bajo prueba. */
  @InjectMocks private AuthServiceImpl authService;

  /** Verifica que el inicio de sesión exitoso autentica al usuario y devuelve los tokens JWT. */
  @Test
  void testLogin_success() {
    UserEntity inputUser = new UserEntity();
    inputUser.setUsername("testuser");
    inputUser.setPassword("plainPassword");

    UserEntity dbUser = new UserEntity();
    dbUser.setUserId(1);
    dbUser.setUsername("testuser");

    when(userRepo.findByUsername("testuser")).thenReturn(Optional.of(dbUser));
    when(jwtService.generateAccessToken(dbUser)).thenReturn("access-token-abc");
    when(jwtService.getAccessTokenExpiresIn()).thenReturn(3600L);
    when(jwtService.generateRefreshToken(dbUser)).thenReturn("refresh-token-xyz");

    AuthResponseDto response = authService.login(inputUser);

    assertNotNull(response);
    assertEquals("access-token-abc", response.getAccessToken());
    assertEquals(3600L, response.getExpiresIn());
    assertEquals("refresh-token-xyz", response.getRefreshToken());

    verify(authenticationManager)
        .authenticate(new UsernamePasswordAuthenticationToken("testuser", "plainPassword"));
    verify(userRepo).findByUsername("testuser");
  }

  /**
   * Verifica que se lanza {@link AuthenticationUserNotFoundException} si el usuario no existe en
   * base de datos.
   */
  @Test
  void testLogin_userNotFoundInDb() {
    UserEntity inputUser = new UserEntity();
    inputUser.setUsername("nonexistent");
    inputUser.setPassword("password");

    when(userRepo.findByUsername("nonexistent")).thenReturn(Optional.empty());

    AuthenticationUserNotFoundException ex =
        assertThrows(AuthenticationUserNotFoundException.class, () -> authService.login(inputUser));

    assertEquals("User not found", ex.getMessage());
    verify(authenticationManager)
        .authenticate(new UsernamePasswordAuthenticationToken("nonexistent", "password"));
  }

  /**
   * Verifica que se lanza {@link TooManyLoginAttemptsException} cuando el usuario está bloqueado.
   */
  @Test
  void testLogin_blocked() {
    UserEntity inputUser = new UserEntity();
    inputUser.setUsername("blockedUser");
    inputUser.setPassword("password");

    when(loginAttemptService.isBlocked("blockedUser")).thenReturn(true);

    assertThrows(TooManyLoginAttemptsException.class, () -> authService.login(inputUser));
  }

  /**
   * Verifica que ante credenciales incorrectas se registra el intento fallido y se propaga el
   * error.
   */
  @Test
  void testLogin_badCredentialsRecordsFailure() {
    UserEntity inputUser = new UserEntity();
    inputUser.setUsername("testuser");
    inputUser.setPassword("wrong");

    when(loginAttemptService.isBlocked("testuser")).thenReturn(false);
    when(authenticationManager.authenticate(any()))
        .thenThrow(new org.springframework.security.authentication.BadCredentialsException("Bad"));

    assertThrows(
        org.springframework.security.authentication.BadCredentialsException.class,
        () -> authService.login(inputUser));
    verify(loginAttemptService).loginFailed("testuser");
    verify(userRepo, never()).lockAccountById(any());
  }

  /**
   * Comprueba que el tercer fallo bloquea la cuenta, incluso ante un intento posterior con la
   * contraseña correcta.
   */
  @Test
  void thirdWrongPasswordLocksTheAccountAndRejectsTheCorrectPasswordAfterwards() {
    UserEntity account = new UserEntity();
    account.setUserId(12);
    account.setUsername("testuser");
    UserEntity credentials = new UserEntity();
    credentials.setUsername("testuser");
    credentials.setPassword("wrong");
    LoginAttemptService attempts =
        new LoginAttemptService(
            new ConcurrentMapCacheManager(LoginAttemptService.LOGIN_ATTEMPTS_CACHE));
    AuthServiceImpl service =
        new AuthServiceImpl(
            userRepo,
            rolRepo,
            jwtService,
            passwordEncoder,
            authenticationManager,
            userDetailsService,
            attempts);
    when(userRepo.findByUsername("testuser")).thenReturn(Optional.of(account));
    when(authenticationManager.authenticate(
            eq(new UsernamePasswordAuthenticationToken("testuser", "wrong"))))
        .thenThrow(new BadCredentialsException("Bad"));
    doAnswer(
            invocation -> {
              account.setIsLocked(true);
              return null;
            })
        .when(userRepo)
        .lockAccountById(12);

    assertThrows(BadCredentialsException.class, () -> service.login(credentials));
    assertThrows(BadCredentialsException.class, () -> service.login(credentials));
    assertTrue(account.isAccountNonLocked());

    assertThrows(LockedException.class, () -> service.login(credentials));
    verify(userRepo).lockAccountById(12);
    credentials.setPassword("correct");
    assertThrows(LockedException.class, () -> service.login(credentials));
    verify(jwtService, never()).generateAccessToken(any());
  }

  /** Comprueba que el último administrador solo recibe el límite temporal de intentos. */
  @Test
  void lastAvailableAdministratorIsTemporarilyLimited() {
    UserEntity account = new UserEntity();
    account.setUserId(1);
    account.setUsername("admin");
    RoleEntity adminRole = new RoleEntity();
    adminRole.setName("ADMIN");
    account.setUserRol(adminRole);
    when(authenticationManager.authenticate(any())).thenThrow(new BadCredentialsException("Bad"));
    when(userRepo.findByUsername("admin")).thenReturn(Optional.of(account));
    when(loginAttemptService.loginFailed("admin")).thenReturn(3);
    when(userRepo.countAvailableAdminsExcluding("ADMIN", 1)).thenReturn(0L);

    assertThrows(TooManyLoginAttemptsException.class, () -> authService.login(account));
    verify(userRepo, never()).lockAccountById(any());
    verify(loginAttemptService, never()).loginSucceeded(any());
  }

  /** Comprueba que superar el límite con un nombre desconocido no modifica ninguna cuenta. */
  @Test
  void unknownUsernameIsTemporarilyLimited() {
    UserEntity credentials = new UserEntity();
    credentials.setUsername("unknown");
    when(authenticationManager.authenticate(any())).thenThrow(new BadCredentialsException("Bad"));
    when(loginAttemptService.loginFailed("unknown")).thenReturn(3);

    assertThrows(TooManyLoginAttemptsException.class, () -> authService.login(credentials));
    verify(userRepo, never()).lockAccountById(any());
  }

  /** Comprueba que el token de renovación no se puede usar si la cuenta está bloqueada. */
  @Test
  void lockedAccountCannotRenewItsToken() {
    UserEntity account = new UserEntity();
    account.setIsLocked(true);
    when(jwtService.getUsernameFromRefreshToken("refresh")).thenReturn("testuser");
    when(userDetailsService.loadUserByUsername("testuser")).thenReturn(account);

    assertThrows(LockedException.class, () -> authService.refreshToken("refresh"));
    verify(jwtService, never()).generateAccessToken(any());
  }

  /**
   * Verifica que el registro asigna el rol por defecto, codifica la contraseña y persiste el
   * usuario.
   */
  @Test
  void testRegister_success() {
    UserEntity inputUser = new UserEntity();
    inputUser.setUsername("newuser");
    inputUser.setPassword("rawPassword");

    RoleEntity defaultRole = new RoleEntity();
    defaultRole.setUserId(2);
    defaultRole.setName("USER");

    when(rolRepo.findByName("USER")).thenReturn(Optional.of(defaultRole));
    when(passwordEncoder.encode("rawPassword")).thenReturn("encodedPassword");
    when(userRepo.save(any(UserEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

    UserEntity savedUser = authService.register(inputUser);

    assertNotNull(savedUser);
    assertEquals("encodedPassword", savedUser.getPassword());
    assertEquals(defaultRole, savedUser.getUserRol());
    assertFalse(savedUser.getIsLocked());
    assertTrue(savedUser.getIsEnabled());
    assertNotNull(savedUser.getCreateDate());
    assertNotNull(savedUser.getAccountExpirationDate());
    assertNotNull(savedUser.getCredentialsExpirationDate());

    verify(rolRepo).findByName("USER");
    verify(passwordEncoder).encode("rawPassword");
    verify(userRepo).save(inputUser);
  }

  /**
   * Verifica que el registro lanza {@link DefaultRoleNotFoundException} si no existe el rol por
   * defecto.
   */
  @Test
  void testRegister_roleNotFound() {
    UserEntity inputUser = new UserEntity();
    inputUser.setUsername("newuser");

    when(rolRepo.findByName("USER")).thenReturn(Optional.empty());

    DefaultRoleNotFoundException ex =
        assertThrows(DefaultRoleNotFoundException.class, () -> authService.register(inputUser));

    assertTrue(ex.getMessage().contains("USER"));
  }

  /** Verifica que la renovación con un refresh token válido genera un nuevo access token. */
  @Test
  void testRefreshToken_success() {
    String refreshToken = "valid-refresh-token";
    String username = "john";

    UserEntity userEntity = new UserEntity();
    userEntity.setUserId(1);
    userEntity.setUsername(username);

    when(jwtService.getUsernameFromRefreshToken(refreshToken)).thenReturn(username);
    when(userDetailsService.loadUserByUsername(username)).thenReturn(userEntity);
    when(jwtService.isRefreshTokenValid(refreshToken, userEntity)).thenReturn(true);
    when(jwtService.generateAccessToken(userEntity)).thenReturn("new-access-token");
    when(jwtService.getAccessTokenExpiresIn()).thenReturn(3600L);

    AuthResponseDto response = authService.refreshToken(refreshToken);

    assertNotNull(response);
    assertEquals("new-access-token", response.getAccessToken());
    assertEquals(3600L, response.getExpiresIn());
    assertEquals(refreshToken, response.getRefreshToken());
  }

  /** Verifica que un refresh token malformado provoca una {@link IllegalArgumentException}. */
  @Test
  void testRefreshToken_invalidJwtException() {
    String refreshToken = "corrupted-token";

    when(jwtService.getUsernameFromRefreshToken(refreshToken))
        .thenThrow(new JwtException("Token is malformed"));

    IllegalArgumentException ex =
        assertThrows(IllegalArgumentException.class, () -> authService.refreshToken(refreshToken));

    assertEquals("Refresh Token inválido.", ex.getMessage());
  }

  /**
   * Verifica que un refresh token no válido para el usuario provoca {@link
   * IllegalArgumentException}.
   */
  @Test
  void testRefreshToken_tokenNotValidForUser() {
    String refreshToken = "expired-token";
    String username = "john";

    UserEntity userEntity = new UserEntity();
    userEntity.setUsername(username);

    when(jwtService.getUsernameFromRefreshToken(refreshToken)).thenReturn(username);
    when(userDetailsService.loadUserByUsername(username)).thenReturn(userEntity);
    when(jwtService.isRefreshTokenValid(refreshToken, userEntity)).thenReturn(false);

    IllegalArgumentException ex =
        assertThrows(IllegalArgumentException.class, () -> authService.refreshToken(refreshToken));

    assertTrue(ex.getMessage().contains("Refresh Token expirado o no válido para el usuario."));
  }
}
