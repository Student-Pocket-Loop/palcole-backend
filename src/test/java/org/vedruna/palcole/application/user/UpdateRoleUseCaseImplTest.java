package org.vedruna.palcole.application.user;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.vedruna.palcole.application.User.UpdateUserUseCaseImpl;
import org.vedruna.palcole.domain.exception.users.UserNotFoundException;
import org.vedruna.palcole.domain.model.User;
import org.vedruna.palcole.domain.ports.outbound.UserStorage;

/**
 * Tests unitarios de {@link UpdateUserUseCaseImpl}.
 *
 * <p>Cubren la actualización de usuarios en la capa de aplicación, usando un mock del puerto de
 * salida {@link UserStorage}.
 */
@ExtendWith(MockitoExtension.class)
class UpdateUserUseCaseImplTest {

  /** Mock del puerto de salida de persistencia de usuarios. */
  @Mock private UserStorage userStorage;

  /** Caso de uso bajo prueba, con el mock anterior inyectado. */
  @InjectMocks private UpdateUserUseCaseImpl updateUserUseCaseImpl;

  /**
   * Crea un usuario de prueba con los valores indicados.
   *
   * @param userId identificador del usuario (nulo si aún no está persistido)
   * @param username nombre de usuario, usado también para derivar el correo
   * @param fechaFija fecha de creación del usuario
   * @return usuario con rol 1 y contraseña "password123"
   */
  private User crearUser(Integer userId, String username, LocalDateTime fechaFija) {
    User user = new User();
    user.setUserId(userId);
    user.setRolesRoleId(1);
    user.setUsername(username);
    user.setEmail(username.toLowerCase() + "@vedruna.org");
    user.setPassword("password123");
    user.setCreateDate(fechaFija);
    return user;
  }

  /**
   * Verifica que el usuario existente se actualiza correctamente.
   *
   * <p>Entrada: id 1 y datos con nombre "maria.garcia". El mock devuelve el usuario actualizado y
   * se comprueba que el resultado coincide con el esperado.
   */
  @Test
  @DisplayName("Test caso de uso updateUser Ok")
  void updateUserOkTest() {

    LocalDateTime fechaFija = LocalDateTime.of(2026, 1, 1, 10, 0);

    // INPUT
    Integer userIdInput = 1;
    User newUserInput = crearUser(null, "maria.garcia", fechaFija);

    // ESPERADO
    User userEsperado = crearUser(1, "maria.garcia", fechaFija);

    // MOCKS
    User userActualizadoMock = crearUser(1, "maria.garcia", fechaFija);

    when(userStorage.updateUser(userIdInput, newUserInput)).thenReturn(userActualizadoMock);

    // EJECUCIÓN
    User res = updateUserUseCaseImpl.updateUser(userIdInput, newUserInput);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertEquals(userEsperado, res);
        });
    verify(userStorage).updateUser(userIdInput, newUserInput);
  }

  /**
   * Verifica el caso de error cuando el usuario a actualizar no existe.
   *
   * <p>Entrada: id 99. El mock lanza {@link UserNotFoundException} y se comprueba que el mensaje es
   * "No se encuentra el usuario con id: 99".
   */
  @Test
  @DisplayName("Test caso de uso updateUser Ko")
  void updateUserKoTest() {

    LocalDateTime fechaFija = LocalDateTime.of(2026, 1, 1, 10, 0);

    // INPUT
    Integer userIdInput = 99;
    User newUserInput = crearUser(null, "maria.garcia", fechaFija);

    // MOCKS
    when(userStorage.updateUser(userIdInput, newUserInput))
        .thenThrow(new UserNotFoundException(userIdInput));

    // EJECUCIÓN Y VALIDACIONES
    UserNotFoundException ex =
        assertThrows(
            UserNotFoundException.class,
            () -> updateUserUseCaseImpl.updateUser(userIdInput, newUserInput));

    assertEquals("No se encuentra el usuario con id: 99", ex.getMessage());
    verify(userStorage).updateUser(userIdInput, newUserInput);
  }
}
