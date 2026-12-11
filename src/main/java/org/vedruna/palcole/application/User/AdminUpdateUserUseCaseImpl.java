package org.vedruna.palcole.application.User;

import org.vedruna.palcole.domain.model.User;
import org.vedruna.palcole.domain.ports.inbound.user.AdminUpdateUserUseCase;
import org.vedruna.palcole.domain.ports.outbound.UserStorage;

/**
 * Implementación del caso de uso {@link AdminUpdateUserUseCase}.
 *
 * <p>Servicio de aplicación para la actualización de usuarios con privilegios de administrador, que
 * puede modificar campos restringidos (como el rol o el estado). La operación se delega en el
 * puerto de salida {@link UserStorage}.
 */
public class AdminUpdateUserUseCaseImpl implements AdminUpdateUserUseCase {

  /** Puerto de salida para la persistencia de usuarios. */
  private final UserStorage userStorage;

  /**
   * Construye la implementación del caso de uso.
   *
   * @param userStorage puerto de salida para la persistencia de usuarios
   */
  public AdminUpdateUserUseCaseImpl(UserStorage userStorage) {
    this.userStorage = userStorage;
  }

  /**
   * {@inheritDoc}
   *
   * <p>Delega en {@link UserStorage#updateUserAsAdmin(Integer, User)}, que aplica las reglas de
   * actualización reservadas al rol administrador.
   *
   * @param userId identificador del usuario a actualizar
   * @param newUser datos nuevos del usuario
   * @return el usuario actualizado
   */
  @Override
  public User updateUserAsAdmin(Integer userId, User newUser) {
    return userStorage.updateUserAsAdmin(userId, newUser);
  }
}
