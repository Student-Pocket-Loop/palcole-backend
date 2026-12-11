package org.vedruna.palcole.application.user;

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
import org.vedruna.palcole.application.User.DeleteUserUseCaseImpl;
import org.vedruna.palcole.domain.exception.users.UserNotFoundException;
import org.vedruna.palcole.domain.ports.outbound.UserStorage;

/**
 * Tests unitarios de {@link DeleteUserUseCaseImpl}.
 *
 * <p>Cubren el borrado de usuarios en la capa de aplicación, usando un mock del puerto de salida
 * {@link UserStorage}.
 */
@ExtendWith(MockitoExtension.class)
class DeleteUserUseCaseImplTest {

  /** Mock del puerto de salida de persistencia de usuarios. */
  @Mock private UserStorage userStorage;

  /** Caso de uso bajo prueba, con el mock anterior inyectado. */
  @InjectMocks private DeleteUserUseCaseImpl deleteUserUseCaseImpl;

  /**
   * Verifica que el borrado se completa sin excepciones cuando el id existe.
   *
   * <p>Entrada: id 1. El mock no lanza error y se comprueba que se invoca una única vez.
   */
  @Test
  @DisplayName("Test caso de uso deleteUser Ok")
  void deleteUserOkTest() {

    // INPUT
    Integer userIdInput = 1;

    // MOCKS
    doNothing().when(userStorage).deleteUser(userIdInput);

    // EJECUCIÓN Y VALIDACIONES
    assertDoesNotThrow(() -> deleteUserUseCaseImpl.deleteUser(userIdInput));
    verify(userStorage).deleteUser(userIdInput);
  }

  /**
   * Verifica el caso de error cuando el usuario a borrar no existe.
   *
   * <p>Entrada: id 99. El mock lanza {@link UserNotFoundException} y se comprueba que el mensaje es
   * "No se encuentra el usuario con id: 99".
   */
  @Test
  @DisplayName("Test caso de uso deleteUser Ko")
  void deleteUserKoTest() {

    // INPUT
    Integer userIdInput = 99;

    // MOCKS
    doThrow(new UserNotFoundException(userIdInput)).when(userStorage).deleteUser(userIdInput);

    // EJECUCIÓN Y VALIDACIONES
    UserNotFoundException ex =
        assertThrows(
            UserNotFoundException.class, () -> deleteUserUseCaseImpl.deleteUser(userIdInput));

    assertEquals("No se encuentra el usuario con id: 99", ex.getMessage());
  }
}
