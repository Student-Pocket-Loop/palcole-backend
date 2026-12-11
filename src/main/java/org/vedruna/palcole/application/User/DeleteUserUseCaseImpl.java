package org.vedruna.palcole.application.User;

import org.vedruna.palcole.domain.ports.inbound.user.DeleteUserUseCase;
import org.vedruna.palcole.domain.ports.outbound.UserStorage;

/**
 * Implementación del caso de uso {@link DeleteUserUseCase}.
 *
 * <p>Servicio de aplicación que elimina un usuario existente. El borrado efectivo se delega en el
 * puerto de salida {@link UserStorage}.
 */
public class DeleteUserUseCaseImpl implements DeleteUserUseCase {

  /** Puerto de salida para la persistencia de usuarios. */
  private final UserStorage userStorage;

  /**
   * Construye la implementación del caso de uso.
   *
   * @param userStorage puerto de salida para la persistencia de usuarios
   */
  public DeleteUserUseCaseImpl(UserStorage userStorage) {
    this.userStorage = userStorage;
  }

  /**
   * {@inheritDoc}
   *
   * <p>Invoca {@link UserStorage#deleteUser(Integer)}, que decide cómo tratar las relaciones del
   * usuario (por ejemplo, borrado lógico o en cascada).
   *
   * @param userId identificador del usuario a eliminar
   */
  @Override
  public void deleteUser(Integer userId) {
    userStorage.deleteUser(userId);
  }
}
