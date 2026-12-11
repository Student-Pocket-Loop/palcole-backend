package org.vedruna.palcole.application.role;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.vedruna.palcole.domain.exception.roles.RoleAlreadyExistsException;
import org.vedruna.palcole.domain.model.Role;
import org.vedruna.palcole.domain.ports.outbound.RoleStorage;

/**
 * Tests unitarios de {@link NewRoleUseCaseImpl}.
 *
 * <p>Cubren la creación de roles en la capa de aplicación, usando un mock del puerto de salida
 * {@link RoleStorage}.
 */
@ExtendWith(MockitoExtension.class)
class NewRoleUseCaseImplTest {

  /** Mock del puerto de salida de persistencia de roles. */
  @Mock private RoleStorage roleStorage;

  /** Caso de uso bajo prueba, con el mock anterior inyectado. */
  @InjectMocks private NewRoleUseCaseImpl newRoleUseCaseImpl;

  /**
   * Crea un objeto {@link Role} de prueba con los datos indicados.
   *
   * @param roleId identificador del rol
   * @param name nombre del rol
   * @return instancia de {@link Role} construida
   */
  private Role crearRole(Integer roleId, String name) {
    Role role = new Role();
    role.setRoleId(roleId);
    role.setName(name);
    return role;
  }

  /**
   * Verifica que la creación de un rol nuevo devuelve el rol persistido.
   *
   * <p>Entrada: rol con nombre "MODERATOR". El mock devuelve el rol con id 3.
   */
  @Test
  @DisplayName("Test caso de uso newRole Ok")
  void newRoleOkTest() {

    // INPUT
    Role newRoleInput = crearRole(null, "MODERATOR");

    // ESPERADO
    Role roleEsperado = crearRole(3, "MODERATOR");

    // MOCKS
    Role roleCreadoMock = crearRole(3, "MODERATOR");

    when(roleStorage.insertRole(newRoleInput)).thenReturn(roleCreadoMock);

    // EJECUCIÓN
    Role res = newRoleUseCaseImpl.newRole(newRoleInput);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertEquals(roleEsperado, res);
        });
    verify(roleStorage).insertRole(newRoleInput);
  }

  /**
   * Verifica el caso de error cuando ya existe un rol con el mismo nombre.
   *
   * <p>Entrada: rol con nombre "ADMIN". El mock lanza {@link RoleAlreadyExistsException}.
   */
  @Test
  @DisplayName("Test caso de uso newRole Ko")
  void newRoleKoTest() {

    // INPUT
    Role newRoleInput = crearRole(null, "ADMIN");

    // MOCKS
    when(roleStorage.insertRole(newRoleInput)).thenThrow(new RoleAlreadyExistsException("ADMIN"));

    // EJECUCIÓN Y VALIDACIONES
    RoleAlreadyExistsException ex =
        assertThrows(
            RoleAlreadyExistsException.class, () -> newRoleUseCaseImpl.newRole(newRoleInput));

    assertEquals("Ya existe un role con el nombre: ADMIN", ex.getMessage());
    verify(roleStorage).insertRole(newRoleInput);
  }
}
