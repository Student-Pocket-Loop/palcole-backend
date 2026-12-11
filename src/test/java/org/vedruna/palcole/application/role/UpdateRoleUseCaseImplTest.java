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
import org.vedruna.palcole.domain.exception.roles.RoleNotFoundException;
import org.vedruna.palcole.domain.model.Role;
import org.vedruna.palcole.domain.ports.outbound.RoleStorage;

/**
 * Tests unitarios de {@link UpdateRoleUseCaseImpl}.
 *
 * <p>Cubren la actualización de roles en la capa de aplicación, usando un mock del puerto de salida
 * {@link RoleStorage}.
 */
@ExtendWith(MockitoExtension.class)
class UpdateRoleUseCaseImplTest {

  /** Mock del puerto de salida de persistencia de roles. */
  @Mock private RoleStorage roleStorage;

  /** Caso de uso bajo prueba, con el mock anterior inyectado. */
  @InjectMocks private UpdateRoleUseCaseImpl updateRoleUseCaseImpl;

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
   * Verifica que la actualización de un rol existente devuelve el rol actualizado.
   *
   * <p>Entrada: id 1 y rol con nombre "TEACHER".
   */
  @Test
  @DisplayName("Test caso de uso updateRole Ok")
  void updateRoleOkTest() {

    // INPUT
    Integer roleIdInput = 1;
    Role newRoleInput = crearRole(null, "TEACHER");

    // ESPERADO
    Role roleEsperado = crearRole(1, "TEACHER");

    // MOCKS
    Role roleActualizadoMock = crearRole(1, "TEACHER");

    when(roleStorage.updateRole(roleIdInput, newRoleInput)).thenReturn(roleActualizadoMock);

    // EJECUCIÓN
    Role res = updateRoleUseCaseImpl.updateRole(roleIdInput, newRoleInput);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertEquals(roleEsperado, res);
        });
    verify(roleStorage).updateRole(roleIdInput, newRoleInput);
  }

  /**
   * Verifica el caso de error cuando el rol a actualizar no existe.
   *
   * <p>Entrada: id 99. El mock lanza {@link RoleNotFoundException} con el mensaje esperado.
   */
  @Test
  @DisplayName("Test caso de uso updateRole Ko")
  void updateRoleKoTest() {

    // INPUT
    Integer roleIdInput = 99;
    Role newRoleInput = crearRole(null, "TEACHER");

    // MOCKS
    when(roleStorage.updateRole(roleIdInput, newRoleInput))
        .thenThrow(new RoleNotFoundException(roleIdInput));

    // EJECUCIÓN Y VALIDACIONES
    RoleNotFoundException ex =
        assertThrows(
            RoleNotFoundException.class,
            () -> updateRoleUseCaseImpl.updateRole(roleIdInput, newRoleInput));

    assertEquals("No se encuentra el role con id: 99", ex.getMessage());
    verify(roleStorage).updateRole(roleIdInput, newRoleInput);
  }
}
