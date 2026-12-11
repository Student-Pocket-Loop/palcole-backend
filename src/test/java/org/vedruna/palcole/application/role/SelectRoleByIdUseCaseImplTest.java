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
 * Tests unitarios de {@link SelectRoleByIdUseCaseImpl}.
 *
 * <p>Cubren la búsqueda de un rol por su identificador en la capa de aplicación, usando un mock del
 * puerto de salida {@link RoleStorage}.
 */
@ExtendWith(MockitoExtension.class)
class SelectRoleByIdUseCaseImplTest {

  /** Mock del puerto de salida de persistencia de roles. */
  @Mock private RoleStorage roleStorage;

  /** Caso de uso bajo prueba, con el mock anterior inyectado. */
  @InjectMocks private SelectRoleByIdUseCaseImpl selectRoleByIdUseCaseImpl;

  /**
   * Verifica que la búsqueda por identificador devuelve el rol esperado cuando existe.
   *
   * <p>Entrada: id 1. Se espera el rol "ADMIN".
   */
  @Test
  @DisplayName("Test caso de uso selectRoleById Ok")
  void selectRoleByIdOkTest() {

    // INPUT
    Integer roleIdInput = 1;

    // ESPERADO
    Role roleEsperado = new Role();
    roleEsperado.setRoleId(1);
    roleEsperado.setName("ADMIN");

    // MOCKS
    when(roleStorage.findRoleById(roleIdInput)).thenReturn(roleEsperado);

    // EJECUCIÓN
    Role res = selectRoleByIdUseCaseImpl.selectRoleById(roleIdInput);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertEquals(1, res.getRoleId());
          assertEquals("ADMIN", res.getName());
        });
    verify(roleStorage).findRoleById(roleIdInput);
  }

  /**
   * Verifica el caso de error cuando el rol buscado no existe.
   *
   * <p>Entrada: id 99. El mock lanza {@link RoleNotFoundException} con el mensaje esperado.
   */
  @Test
  @DisplayName("Test caso de uso selectRoleById Ko")
  void selectRoleByIdKoTest() {

    // INPUT
    Integer roleIdInput = 99;

    // MOCKS
    when(roleStorage.findRoleById(roleIdInput)).thenThrow(new RoleNotFoundException(roleIdInput));

    // EJECUCIÓN Y VALIDACIONES
    RoleNotFoundException ex =
        assertThrows(
            RoleNotFoundException.class,
            () -> selectRoleByIdUseCaseImpl.selectRoleById(roleIdInput));

    assertEquals("No se encuentra el role con id: 99", ex.getMessage());
  }
}
