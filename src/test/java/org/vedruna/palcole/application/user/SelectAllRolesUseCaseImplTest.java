package org.vedruna.palcole.application.user;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.vedruna.palcole.application.User.SelectAllUsersUseCaseImpl;
import org.vedruna.palcole.domain.model.User;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;
import org.vedruna.palcole.domain.ports.outbound.UserStorage;

/**
 * Tests unitarios de {@link SelectAllUsersUseCaseImpl}.
 *
 * <p>Cubren el listado paginado de usuarios en la capa de aplicación, usando un mock del puerto de
 * salida {@link UserStorage}.
 */
@ExtendWith(MockitoExtension.class)
class SelectAllUsersUseCaseImplTest {

  /** Mock del puerto de salida de persistencia de usuarios. */
  @Mock private UserStorage userStorage;

  /** Caso de uso bajo prueba, con el mock anterior inyectado. */
  @InjectMocks private SelectAllUsersUseCaseImpl selectAllUsersUseCaseImpl;

  /**
   * Crea un usuario de prueba con los valores indicados.
   *
   * @param userId identificador del usuario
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
   * Verifica que se devuelve la página de usuarios en el orden proporcionado.
   *
   * <p>Entrada: página 0 de 10 elementos sin orden. El mock devuelve dos usuarios y se comprueban
   * tamaño, nombres en orden y total de elementos.
   */
  @Test
  @DisplayName("Test caso de uso selectAllUsers Ok")
  void selectAllUsersOkTest() {

    LocalDateTime fechaFija = LocalDateTime.of(2026, 1, 1, 10, 0);

    // INPUT
    PageableModel pageableInput = new PageableModel(0, 10, "UNSORTED");

    // ESPERADO
    PageModel<User> pageEsperado =
        new PageModel<>(
            List.of(crearUser(1, "admin", fechaFija), crearUser(2, "juan.perez", fechaFija)),
            2,
            1,
            2,
            10,
            0);

    // MOCKS
    when(userStorage.selectAllUsers(pageableInput)).thenReturn(pageEsperado);

    // EJECUCIÓN
    PageModel<User> res = selectAllUsersUseCaseImpl.selectAllUsers(pageableInput);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertEquals(2, res.getContent().size());
          assertEquals("admin", res.getContent().get(0).getUsername());
          assertEquals("juan.perez", res.getContent().get(1).getUsername());
          assertEquals(2, res.getTotalElements());
        });
    verify(userStorage).selectAllUsers(pageableInput);
  }

  /**
   * Verifica el caso de error ante una propiedad de ordenación no válida.
   *
   * <p>Entrada: orden "inexistente: ASC". El mock lanza {@link IllegalArgumentException} con el
   * mensaje "Propiedad de ordenación inválida", que se propaga al llamador.
   */
  @Test
  @DisplayName("Test caso de uso selectAllUsers Ko")
  void selectAllUsersKoTest() {

    // INPUT
    PageableModel pageableInput = new PageableModel(0, 10, "inexistente: ASC");

    // MOCKS
    when(userStorage.selectAllUsers(pageableInput))
        .thenThrow(new IllegalArgumentException("Propiedad de ordenación inválida"));

    // EJECUCIÓN Y VALIDACIONES
    IllegalArgumentException ex =
        assertThrows(
            IllegalArgumentException.class,
            () -> selectAllUsersUseCaseImpl.selectAllUsers(pageableInput));

    assertEquals("Propiedad de ordenación inválida", ex.getMessage());
  }
}
