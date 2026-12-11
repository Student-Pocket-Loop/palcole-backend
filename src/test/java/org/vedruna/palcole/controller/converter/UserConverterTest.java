package org.vedruna.palcole.controller.converter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.vedruna.palcole.controller.dto.UserDto;
import org.vedruna.palcole.controller.dto.authdto.LoginRequestDto;
import org.vedruna.palcole.controller.dto.authdto.RegisterRequestDto;
import org.vedruna.palcole.persistance.model.RoleEntity;
import org.vedruna.palcole.persistance.model.UserEntity;

/**
 * Tests unitarios de {@link UserConverterImpl}.
 *
 * <p>Verifica las conversiones entre entidades {@link UserEntity} y DTO de usuario, incluyendo los
 * casos límite de rol nulo y de entrada nula, así como la construcción de entidades a partir de los
 * DTO de login y registro. No usa mocks: se instancia el conversor real en cada test.
 */
class UserConverterTest {

  /** Conversor bajo prueba, reiniciado antes de cada test. */
  private UserConverter userConverter;

  /** Crea una instancia limpia del conversor antes de cada test. */
  @BeforeEach
  void setUp() {
    userConverter = new UserConverterImpl();
  }

  /**
   * Comprueba la conversión de un usuario con rol asignado.
   *
   * <p>Entrada: entidad con todos sus campos y un rol {@code ROLE_USER}. Resultado esperado: el DTO
   * replica identificador, nombre, email, fechas de expiración, flags de bloqueo/habilitación y el
   * nombre del rol.
   */
  @Test
  void testToDto_withValidUserAndRole() {
    RoleEntity role = new RoleEntity();
    role.setUserId(2);
    role.setName("ROLE_USER");

    LocalDateTime now = LocalDateTime.now();

    UserEntity user = new UserEntity();
    user.setUserId(1);
    user.setUsername("john");
    user.setEmail("john@example.com");
    user.setPassword("secret");
    user.setCreateDate(now);
    user.setAccountExpirationDate(now.plusDays(30));
    user.setIsLocked(false);
    user.setCredentialsExpirationDate(now.plusDays(15));
    user.setIsEnabled(true);
    user.setUserRol(role);

    UserDto dto = userConverter.toDto(user);

    assertNotNull(dto);
    assertEquals(1, dto.getUserId());
    assertEquals("john", dto.getUsername());
    assertEquals("john@example.com", dto.getEmail());
    assertEquals(now, dto.getCreateDate());
    assertEquals(now.plusDays(30), dto.getAccountExpirationDate());
    assertEquals(false, dto.getIsLocked());
    assertEquals(now.plusDays(15), dto.getCredentialsExpirationDate());
    assertEquals(true, dto.getIsEnabled());
    assertEquals("ROLE_USER", dto.getUserRolName());
  }

  /**
   * Comprueba la conversión cuando el usuario no tiene rol.
   *
   * <p>Entrada: entidad con {@code userRol} nulo. Resultado esperado: DTO con datos básicos y
   * {@code userRolName} nulo, sin lanzar excepción.
   */
  @Test
  void testToDto_withUserAndNullRole() {
    UserEntity user = new UserEntity();
    user.setUserId(2);
    user.setUsername("jane");
    user.setUserRol(null);

    UserDto dto = userConverter.toDto(user);

    assertNotNull(dto);
    assertEquals(2, dto.getUserId());
    assertEquals("jane", dto.getUsername());
    assertNull(dto.getUserRolName());
  }

  /**
   * Comprueba la conversión de una entidad nula.
   *
   * <p>Entrada: {@code null}. Resultado esperado: {@code null} en lugar de excepción.
   */
  @Test
  void testToDto_withNullUser() {
    assertNull(userConverter.toDto(null));
  }

  /**
   * Comprueba la construcción de una entidad de login desde su DTO.
   *
   * <p>Entrada: DTO con usuario y contraseña. Resultado esperado: entidad con esos mismos valores.
   */
  @Test
  void testLoginToEntity_withValidDto() {
    LoginRequestDto request = new LoginRequestDto();
    request.setUsername("john");
    request.setPassword("password123");

    UserEntity entity = userConverter.loginToEntity(request);

    assertNotNull(entity);
    assertEquals("john", entity.getUsername());
    assertEquals("password123", entity.getPassword());
  }

  /**
   * Comprueba la construcción de una entidad de login desde un DTO nulo.
   *
   * <p>Entrada: {@code null}. Resultado esperado: {@code null}.
   */
  @Test
  void testLoginToEntity_withNullDto() {
    assertNull(userConverter.loginToEntity(null));
  }

  /**
   * Comprueba la construcción de una entidad de registro desde su DTO.
   *
   * <p>Entrada: DTO con usuario, email y contraseña. Resultado esperado: entidad con esos mismos
   * valores.
   */
  @Test
  void testRegisterToEntity_withValidDto() {
    RegisterRequestDto request = new RegisterRequestDto();
    request.setUsername("alice");
    request.setEmail("alice@example.com");
    request.setPassword("securePass");

    UserEntity entity = userConverter.registerToEntity(request);

    assertNotNull(entity);
    assertEquals("alice", entity.getUsername());
    assertEquals("alice@example.com", entity.getEmail());
    assertEquals("securePass", entity.getPassword());
  }

  /**
   * Comprueba la construcción de una entidad de registro desde un DTO nulo.
   *
   * <p>Entrada: {@code null}. Resultado esperado: {@code null}.
   */
  @Test
  void testRegisterToEntity_withNullDto() {
    assertNull(userConverter.registerToEntity(null));
  }
}
