package org.vedruna.palcole.application.user;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.vedruna.palcole.application.User.ChangePasswordUseCaseImpl;
import org.vedruna.palcole.domain.exception.users.SamePasswordException;
import org.vedruna.palcole.domain.exception.users.UserNotFoundException;
import org.vedruna.palcole.domain.ports.outbound.UserStorage;

/**
 * Tests unitarios de {@link ChangePasswordUseCaseImpl}.
 *
 * <p>Cubren el cambio de contraseña en la capa de aplicación, incluidas las validaciones de
 * contraseña repetida y usuario inexistente, con un mock del puerto {@link UserStorage}.
 */
@ExtendWith(MockitoExtension.class)
class ChangePasswordUseCaseImplTest {

  /** Mock del puerto de salida de persistencia de usuarios. */
  @Mock private UserStorage userStorage;

  /** Caso de uso bajo prueba, con el mock anterior inyectado. */
  @InjectMocks private ChangePasswordUseCaseImpl changePasswordUseCaseImpl;

  /**
   * Verifica que la contraseña se cambia correctamente.
   *
   * <p>Entrada: usuario 1 con contraseña actual "OldPassword123!" y nueva "NewPassword456!". Se
   * comprueba que no se lanza excepción y que se delega en el puerto.
   */
  @Test
  @DisplayName("Test use case changePassword Ok")
  void changePasswordOkTest() {

    // INPUT
    Integer userIdInput = 1;
    String currentPasswordInput = "OldPassword123!";
    String newPasswordInput = "NewPassword456!";

    // MOCKS
    doNothing()
        .when(userStorage)
        .changePassword(userIdInput, currentPasswordInput, newPasswordInput);

    // EJECUCIÓN Y VALIDACIONES
    assertAll(
        () -> {
          assertDoesNotThrow(
              () ->
                  changePasswordUseCaseImpl.changePassword(
                      userIdInput, currentPasswordInput, newPasswordInput));
          verify(userStorage).changePassword(userIdInput, currentPasswordInput, newPasswordInput);
        });
  }

  /**
   * Verifica el rechazo cuando la contraseña nueva coincide con la actual.
   *
   * <p>Entrada: usuario 1 con la misma contraseña "SamePassword123!" en ambos campos. Se espera
   * {@link SamePasswordException} y que no se invoque al puerto de persistencia.
   */
  @Test
  @DisplayName("Test use case changePassword Ko SamePasswordException")
  void changePasswordKoSamePasswordTest() {

    // INPUT
    Integer userIdInput = 1;
    String currentPasswordInput = "SamePassword123!";
    String newPasswordInput = "SamePassword123!";

    // EJECUCIÓN Y VALIDACIONES
    assertAll(
        () -> {
          assertThrows(
              SamePasswordException.class,
              () ->
                  changePasswordUseCaseImpl.changePassword(
                      userIdInput, currentPasswordInput, newPasswordInput));
          verify(userStorage, never())
              .changePassword(userIdInput, currentPasswordInput, newPasswordInput);
        });
  }

  /**
   * Verifica el caso de error cuando el usuario no existe.
   *
   * <p>Entrada: usuario 99. El mock lanza {@link UserNotFoundException}, que se propaga al
   * llamador.
   */
  @Test
  @DisplayName("Test use case changePassword Ko UserNotFoundException")
  void changePasswordKoUserNotFoundTest() {

    // INPUT
    Integer userIdInput = 99;
    String currentPasswordInput = "OldPassword123!";
    String newPasswordInput = "NewPassword456!";

    // MOCKS
    doThrow(new UserNotFoundException(userIdInput))
        .when(userStorage)
        .changePassword(userIdInput, currentPasswordInput, newPasswordInput);

    // EJECUCIÓN Y VALIDACIONES
    assertAll(
        () -> {
          assertThrows(
              UserNotFoundException.class,
              () ->
                  changePasswordUseCaseImpl.changePassword(
                      userIdInput, currentPasswordInput, newPasswordInput));
          verify(userStorage).changePassword(userIdInput, currentPasswordInput, newPasswordInput);
        });
  }
}
