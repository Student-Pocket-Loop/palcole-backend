package org.vedruna.palcole.application.User;

import org.vedruna.palcole.domain.exception.users.SamePasswordException;
import org.vedruna.palcole.domain.ports.inbound.user.ChangePasswordUseCase;
import org.vedruna.palcole.domain.ports.outbound.UserStorage;

/**
 * Implementación del caso de uso {@link ChangePasswordUseCase}.
 *
 * <p>Servicio de aplicación para el cambio de contraseña de un usuario. Aplica la regla de negocio
 * que impide reutilizar la contraseña actual antes de delegar la verificación y el guardado en el
 * puerto de salida {@link UserStorage}.
 */
public class ChangePasswordUseCaseImpl implements ChangePasswordUseCase {

  /** Puerto de salida para la persistencia de usuarios. */
  private final UserStorage userStorage;

  /**
   * Construye la implementación del caso de uso.
   *
   * @param userStorage puerto de salida para la persistencia de usuarios
   */
  public ChangePasswordUseCaseImpl(UserStorage userStorage) {
    this.userStorage = userStorage;
  }

  /**
   * {@inheritDoc}
   *
   * <p>Valida que la contraseña nueva sea distinta de la actual y, en caso contrario, lanza {@link
   * SamePasswordException}. Si la validación pasa, delega en {@link
   * UserStorage#changePassword(Integer, String, String)}, que comprueba que la contraseña actual
   * sea correcta.
   *
   * @param userId identificador del usuario
   * @param currentPassword contraseña actual del usuario
   * @param newPassword contraseña nueva solicitada
   * @throws SamePasswordException si la contraseña nueva coincide con la actual
   */
  @Override
  public void changePassword(Integer userId, String currentPassword, String newPassword) {
    if (currentPassword.equals(newPassword)) {
      throw new SamePasswordException();
    }
    userStorage.changePassword(userId, currentPassword, newPassword);
  }
}
