package org.vedruna.palcole.application.User;

import org.vedruna.palcole.domain.model.User;
import org.vedruna.palcole.domain.ports.inbound.user.UpdateUserUseCase;
import org.vedruna.palcole.domain.ports.outbound.UserStorage;

/**
 * Implementación del caso de uso {@link UpdateUserUseCase}.
 *
 * <p>Servicio de aplicación de la capa hexagonal encargado de actualizar los datos de un usuario
 * existente. No contiene lógica de persistencia propia: delega en el puerto de salida {@link
 * UserStorage}.
 */
public class UpdateUserUseCaseImpl implements UpdateUserUseCase {

  /** Puerto de salida para la persistencia de usuarios. */
  private final UserStorage userStorage;

  /**
   * Construye la implementación del caso de uso.
   *
   * @param userStorage puerto de salida para la persistencia de usuarios
   */
  public UpdateUserUseCaseImpl(UserStorage userStorage) {
    this.userStorage = userStorage;
  }

  /**
   * {@inheritDoc}
   *
   * <p>Delega la actualización en {@link UserStorage#updateUser(Integer, User)}, que es quien
   * valida la existencia del usuario y aplica los cambios.
   *
   * @param userId identificador del usuario a actualizar
   * @param newUser datos nuevos del usuario
   * @return el usuario actualizado
   */
  @Override
  public User updateUser(Integer userId, User newUser) {
    return userStorage.updateUser(userId, newUser);
  }
}
