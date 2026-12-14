package org.vedruna.palcole.service.impl;

import io.jsonwebtoken.JwtException;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.vedruna.palcole.controller.dto.authdto.AuthResponseDto;
import org.vedruna.palcole.domain.exception.roles.DefaultRoleNotFoundException;
import org.vedruna.palcole.domain.exception.users.AuthenticationUserNotFoundException;
import org.vedruna.palcole.domain.exception.users.InvalidRefreshTokenException;
import org.vedruna.palcole.domain.exception.users.LockedAccountException;
import org.vedruna.palcole.domain.exception.users.TooManyLoginAttemptsException;
import org.vedruna.palcole.persistance.model.RoleEntity;
import org.vedruna.palcole.persistance.model.UserEntity;
import org.vedruna.palcole.persistance.repository.RoleRepository;
import org.vedruna.palcole.persistance.repository.UserRepository;
import org.vedruna.palcole.service.AuthService;
import org.vedruna.palcole.service.LoginAttemptService;

/**
 * Servicio encargado de gestionar las operaciones de autenticación (login) y registro de usuarios.
 *
 * <p>Utiliza varios componentes de Spring Security y otros servicios para realizar la validación de
 * credenciales, la gestión de roles, la codificación de contraseñas y la generación de tokens JWT.
 */
@Service
@AllArgsConstructor
@Slf4j
public class AuthServiceImpl implements AuthService {

  /** Repositorio para acceder y manipular los datos de la entidad User. */
  private final UserRepository userRepo;

  /** Repositorio para acceder y manipular los datos de la entidad Rol. */
  private final RoleRepository rolRepo;

  /** Servicio para la creación y validación de JSON Web Tokens (JWT). */
  private final JwtServiceImpl jwtService;

  /** Componente para codificar y verificar contraseñas. */
  private final PasswordEncoder passwordEncoder;

  /** Componente central de Spring Security para gestionar la autenticación. */
  private final AuthenticationManager authenticationManager;

  /** Servicio para obtener detalles de usuario. */
  private final UserDetailsService userDetailsService;

  /** Servicio que contabiliza los intentos fallidos de inicio de sesión. */
  private final LoginAttemptService loginAttemptService;

  /**
   * Procesa la solicitud de inicio de sesión de un usuario.
   *
   * <p>Autentica al usuario usando las credenciales proporcionadas. Si la autenticación es exitosa,
   * recupera la entidad completa del usuario y genera un token JWT.
   *
   * <p>Al tercer fallo de contraseña, bloquea la cuenta. Si es el último administrador disponible,
   * aplica un límite temporal de intentos.
   *
   * @param user Objeto User que contiene el nombre de usuario y la contraseña para la
   *     autenticación.
   * @return AuthResponseDTO que contiene el JWT generado.
   * @throws AuthenticationUserNotFoundException Si el usuario es autenticado pero no se encuentra
   *     en la base de datos (situación inusual).
   */
  public AuthResponseDto login(UserEntity user) {
    String key = user.getUsername();
    if (loginAttemptService.isBlocked(key)) {
      throw loginTemporarilyLimited();
    }

    // 1. Intenta autenticar al usuario usando el AuthenticationManager
    try {
      authenticationManager.authenticate(
          new UsernamePasswordAuthenticationToken(user.getUsername(), user.getPassword()));
    } catch (BadCredentialsException ex) {
      handleBadCredentials(key);
      throw ex;
    }

    // TODO: Excepcion personalizada
    // 2. Si la autenticación es exitosa, busca el usuario completo en la DB
    UserEntity userEntity =
        userRepo
            .findByUsername(user.getUsername())
            .orElseThrow(() -> new AuthenticationUserNotFoundException("User not found"));
    requireUnlockedAccount(userEntity);
    if (!key.equals(userEntity.getUsername())
        && loginAttemptService.isBlocked(userEntity.getUsername())) {
      throw loginTemporarilyLimited();
    }
    loginAttemptService.loginSucceeded(userEntity.getUsername());
    log.debug("Inicio de sesión correcto para la cuenta {}", userEntity.getUserId());

    // 3. Genera el JWT
    String accessToken = jwtService.generateAccessToken(userEntity);

    // 4. Crea el AuthResponseDTO y lo devuelve en el DTO de respuesta
    return new AuthResponseDto(
        accessToken,
        jwtService.getAccessTokenExpiresIn(),
        jwtService.generateRefreshToken(userEntity),
        null);
  }

  /**
   * Registra un fallo de contraseña bajo el nombre de usuario guardado.
   *
   * @param username nombre enviado con las credenciales
   * @throws LockedAccountException si se alcanza el límite y la cuenta queda bloqueada
   * @throws TooManyLoginAttemptsException si se alcanza el límite temporal
   */
  private void handleBadCredentials(String username) {
    UserEntity account = userRepo.findByUsername(username).orElse(null);
    String key = account == null ? username : account.getUsername();
    if (loginAttemptService.loginFailed(key) < LoginAttemptService.MAX_ATTEMPTS) {
      return;
    }
    if (account == null || !lockAccount(account)) {
      throw loginTemporarilyLimited();
    }

    loginAttemptService.loginSucceeded(key);
    throw new LockedAccountException("Cuenta bloqueada por tres intentos fallidos.");
  }

  /**
   * Guarda el bloqueo de la cuenta y protege al último administrador disponible.
   *
   * @param account cuenta que ha alcanzado el límite de intentos fallidos
   * @return {@code true} si se guarda el bloqueo
   */
  private synchronized boolean lockAccount(UserEntity account) {
    RoleEntity role = account.getUserRol();
    if (role != null
        && "ADMIN".equalsIgnoreCase(role.getName())
        && userRepo.countAvailableAdminsExcluding("ADMIN", account.getUserId()) == 0) {
      return false;
    }
    userRepo.lockAccountById(account.getUserId());
    log.info("Cuenta {} bloqueada por intentos fallidos", account.getUserId());
    return true;
  }

  /**
   * Comprueba que la cuenta puede recibir un token.
   *
   * @param userDetails estado actual de la cuenta
   * @throws LockedAccountException si la cuenta está bloqueada
   */
  private void requireUnlockedAccount(UserDetails userDetails) {
    if (!userDetails.isAccountNonLocked()) {
      throw new LockedAccountException("La cuenta está bloqueada.");
    }
  }

  /**
   * Crea el error de límite temporal de intentos de inicio de sesión.
   *
   * @return la excepción que el controlador traduce a HTTP 429
   */
  private TooManyLoginAttemptsException loginTemporarilyLimited() {
    return new TooManyLoginAttemptsException(
        "Demasiados intentos fallidos de inicio de sesión. Inténtalo más tarde.");
  }

  /**
   * Registra un nuevo usuario en la aplicación.
   *
   * <p>Asigna el rol predefinido (con ID 2), codifica la contraseña y establece la fecha de
   * creación antes de guardar el usuario en la base de datos.
   *
   * @param user Objeto User con los datos del nuevo usuario a registrar.
   * @return La entidad User guardada en la base de datos.
   * @throws DefaultRoleNotFoundException Si el Rol por defecto (ID 2) no se encuentra en la base de
   *     datos.
   */
  public UserEntity register(UserEntity user) {
    // 1. Busca el rol por defecto (asumido como ID 2)
    // TODO: excepcion personalizada
    RoleEntity rol =
        rolRepo.findByName("USER").orElseThrow(() -> new DefaultRoleNotFoundException("USER"));

    LocalDateTime now = LocalDateTime.now();

    // 2. Codifica la contraseña y establece los datos por defecto
    user.setPassword(passwordEncoder.encode(user.getPassword()));
    user.setCreateDate(now);
    user.setAccountExpirationDate(now.plusYears(2));
    user.setIsLocked(false);
    user.setCredentialsExpirationDate(now.plusYears(1));
    user.setIsEnabled(true);
    user.setUserRol(rol);

    // 3. Guarda el nuevo usuario en la base de datos
    UserEntity registered = userRepo.save(user);
    log.debug("Cuenta {} registrada", registered.getUserId());
    return registered;
  }

  /**
   * Procesa la renovación de tokens utilizando el Refresh Token proporcionado. Genera un nuevo
   * Access Token y devuelve el nuevo par (o mantiene el mismo Refresh Token).
   *
   * @param refreshToken El Refresh Token recibido del cliente.
   * @return AuthResponseDTO con el nuevo Access Token y el Refresh Token.
   * @throws LockedAccountException si la cuenta está bloqueada
   */
  public AuthResponseDto refreshToken(String refreshToken) {

    // 1. Validar y obtener el username del Refresh Token
    final String username;
    try {
      username = jwtService.getUsernameFromRefreshToken(refreshToken);
    } catch (JwtException e) {
      // Captura si el token es inválido (firma, formato, etc.)
      throw new InvalidRefreshTokenException("Refresh Token inválido.", e);
    }

    // 2. Cargar detalles del usuario y verificar la validez final del token
    UserDetails userDetails = userDetailsService.loadUserByUsername(username);
    requireUnlockedAccount(userDetails);

    if (!jwtService.isRefreshTokenValid(refreshToken, userDetails)) {
      // Captura si el token ha expirado o no pertenece al usuario cargado
      throw new InvalidRefreshTokenException("Refresh Token expirado o no válido para el usuario.");
    }

    // 3. Generar un NUEVO Access Token
    UserEntity userEntity = (UserEntity) userDetails; // Castear al tipo de entidad si es necesario

    String newAccessToken = jwtService.generateAccessToken(userEntity);

    // 4. Devolver la respuesta con el nuevo Access Token
    return AuthResponseDto.builder()
        .accessToken(newAccessToken)
        .expiresIn(jwtService.getAccessTokenExpiresIn())
        .refreshToken(refreshToken) // Se mantiene el Refresh Token actual (sin rotación)
        .build();
  }
}
