package org.vedruna.palcole.controller.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.vedruna.palcole.controller.converter.UserConverter;
import org.vedruna.palcole.controller.dto.UserDto;
import org.vedruna.palcole.controller.dto.authdto.AuthResponseDto;
import org.vedruna.palcole.controller.dto.authdto.LoginRequestDto;
import org.vedruna.palcole.controller.dto.authdto.RefreshRequestDto;
import org.vedruna.palcole.controller.dto.authdto.RegisterRequestDto;
import org.vedruna.palcole.persistance.model.UserEntity;
import org.vedruna.palcole.service.AuthService;

/**
 * Tests unitarios de {@link AuthControllerImpl}.
 *
 * <p>Cubre los endpoints de registro, inicio de sesión, consulta del usuario autenticado y
 * renovación de token. Simula con Mockito el servicio de autenticación {@link AuthService} y el
 * conversor {@link UserConverter}, verificando tanto los códigos HTTP y cuerpos devueltos como las
 * interacciones esperadas con los colaboradores.
 */
@ExtendWith(MockitoExtension.class)
class AuthControllerImplTest {

  /** Servicio de autenticación simulado. */
  @Mock private AuthService authService;

  /** Conversor entre entidades y DTO de usuario simulado. */
  @Mock private UserConverter userConverter;

  /** Controlador bajo prueba con las dependencias simuladas inyectadas. */
  @InjectMocks private AuthControllerImpl authController;

  /**
   * Comprueba el registro de un nuevo usuario.
   *
   * <p>Entrada: DTO de registro con usuario, contraseña y email. El conversor produce una entidad
   * sin guardar, el servicio la persiste y el conversor la transforma en DTO. Resultado esperado:
   * estado {@code 201 Created} con el DTO convertido en el cuerpo, invocando {@code
   * registerToEntity}, {@code register} y {@code toDto} en ese orden.
   */
  @Test
  void testRegister() {
    RegisterRequestDto request = new RegisterRequestDto();
    request.setUsername("testuser");
    request.setPassword("password123");
    request.setEmail("test@example.com");

    UserEntity unconvertedEntity = new UserEntity();
    unconvertedEntity.setUsername("testuser");

    UserEntity savedEntity = new UserEntity();
    savedEntity.setUserId(1);
    savedEntity.setUsername("testuser");

    UserDto expectedDto = new UserDto();
    expectedDto.setUserId(1);
    expectedDto.setUsername("testuser");

    when(userConverter.registerToEntity(request)).thenReturn(unconvertedEntity);
    when(authService.register(unconvertedEntity)).thenReturn(savedEntity);
    when(userConverter.toDto(savedEntity)).thenReturn(expectedDto);

    ResponseEntity<UserDto> response = authController.register(request);

    assertEquals(HttpStatus.CREATED, response.getStatusCode());
    assertNotNull(response.getBody());
    assertEquals(expectedDto, response.getBody());
    verify(userConverter).registerToEntity(request);
    verify(authService).register(unconvertedEntity);
    verify(userConverter).toDto(savedEntity);
  }

  /**
   * Comprueba el inicio de sesión.
   *
   * <p>Entrada: DTO con usuario y contraseña. El conversor genera la entidad de login y el servicio
   * devuelve un {@link AuthResponseDto} con tokens. Resultado esperado: estado {@code 200 OK} y
   * cuerpo con el token de acceso esperado, invocando {@code loginToEntity} y {@code login}.
   */
  @Test
  void testLogin() {
    LoginRequestDto request = new LoginRequestDto();
    request.setUsername("testuser");
    request.setPassword("password123");

    UserEntity loginEntity = new UserEntity();
    loginEntity.setUsername("testuser");
    loginEntity.setPassword("password123");

    AuthResponseDto expectedAuthResponse =
        new AuthResponseDto("access-token-123", 3600L, "refresh-token-123", null);

    when(userConverter.loginToEntity(request)).thenReturn(loginEntity);
    when(authService.login(loginEntity)).thenReturn(expectedAuthResponse);

    ResponseEntity<AuthResponseDto> response = authController.login(request);

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertNotNull(response.getBody());
    assertEquals("access-token-123", response.getBody().getAccessToken());
    assertEquals(expectedAuthResponse, response.getBody());
    verify(userConverter).loginToEntity(request);
    verify(authService).login(loginEntity);
  }

  /**
   * Comprueba la consulta del usuario autenticado ({@code me}).
   *
   * <p>Entrada: entidad del usuario en sesión. El conversor la transforma en DTO. Resultado
   * esperado: se devuelve el DTO esperado y se invoca {@code toDto} una vez.
   */
  @Test
  void testMe() {
    UserEntity userLogueado = new UserEntity();
    userLogueado.setUserId(10);
    userLogueado.setUsername("loggeduser");

    UserDto expectedDto = new UserDto();
    expectedDto.setUserId(10);
    expectedDto.setUsername("loggeduser");

    when(userConverter.toDto(userLogueado)).thenReturn(expectedDto);

    UserDto result = authController.me(userLogueado);

    assertNotNull(result);
    assertEquals(expectedDto, result);
    verify(userConverter).toDto(userLogueado);
  }

  /**
   * Comprueba la renovación de tokens a partir de un refresh token.
   *
   * <p>Entrada: DTO con {@code sample-refresh-token}; el servicio devuelve un nuevo par de tokens.
   * Resultado esperado: estado {@code 200 OK} con el nuevo token de acceso y el mismo refresh
   * token, invocando {@code refreshToken} con el valor de entrada.
   */
  @Test
  void testRefreshToken() {
    RefreshRequestDto request = new RefreshRequestDto();
    request.setRefreshToken("sample-refresh-token");

    AuthResponseDto expectedAuthResponse =
        new AuthResponseDto("new-access-token", 3600L, "sample-refresh-token", null);

    when(authService.refreshToken("sample-refresh-token")).thenReturn(expectedAuthResponse);

    ResponseEntity<AuthResponseDto> response = authController.refreshToken(request);

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertNotNull(response.getBody());
    assertEquals("new-access-token", response.getBody().getAccessToken());
    assertEquals("sample-refresh-token", response.getBody().getRefreshToken());
    verify(authService).refreshToken("sample-refresh-token");
  }
}
