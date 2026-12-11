package org.vedruna.palcole.application.role;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.vedruna.palcole.domain.exception.roles.RoleNotFoundException;
import org.vedruna.palcole.domain.ports.outbound.RoleStorage;

/**
 * Tests unitarios de {@link DeleteRoleUseCaseImpl}.
 *
 * <p>Cubren el borrado de roles en la capa de aplicación, usando un mock del puerto de salida
 * {@link RoleStorage}.
 */
@ExtendWith(MockitoExtension.class)
class DeleteRoleUseCaseImplTest {

  /** Mock del puerto de salida de persistencia de roles. */
  @Mock private RoleStorage roleStorage;

  /** Caso de uso bajo prueba, con el mock anterior inyectado. */
  @InjectMocks private DeleteRoleUseCaseImpl deleteRoleUseCaseImpl;

  /**
   * Verifica que el borrado se completa sin excepciones cuando el id existe.
   *
   * <p>Entrada: id 1. El mock no lanza error y se comprueba que se invoca una única vez.
   */
  @Test
  @DisplayName("Test caso de uso deleteRole Ok")
  void deleteRoleOkTest() {

    // INPUT
    Integer roleIdInput = 1;

    // MOCKS
    doNothing().when(roleStorage).deleteRole(roleIdInput);

    // EJECUCIÓN Y VALIDACIONES
    assertDoesNotThrow(() -> deleteRoleUseCaseImpl.deleteRole(roleIdInput));
    verify(roleStorage).deleteRole(roleIdInput);
  }

  /**
   * Verifica el caso de error cuando el rol a borrar no existe.
   *
   * <p>Entrada: id 99. El mock lanza {@link RoleNotFoundException} y se comprueba que el mensaje es
   * "No se encuentra el role con id: 99".
   */
  @Test
  void deleteRoleKoTest() {

    // INPUT
    Integer roleIdInput = 99;

    // MOCKS
    doThrow(new RoleNotFoundException(roleIdInput)).when(roleStorage).deleteRole(roleIdInput);

    // EJECUCIÓN Y VALIDACIONES
    RoleNotFoundException ex =
        assertThrows(
            RoleNotFoundException.class, () -> deleteRoleUseCaseImpl.deleteRole(roleIdInput));

    assertEquals("No se encuentra el role con id: 99", ex.getMessage());
  }
}
