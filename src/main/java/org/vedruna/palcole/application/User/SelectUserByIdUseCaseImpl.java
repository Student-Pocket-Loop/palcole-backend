package org.vedruna.palcole.application.User;

import org.vedruna.palcole.domain.model.User;
import org.vedruna.palcole.domain.ports.inbound.user.SelectUserByIdUseCase;
import org.vedruna.palcole.domain.ports.outbound.UserStorage;

/**
 * Implementación del caso de uso {@link SelectUserByIdUseCase}.
 *
 * <p>Servicio de aplicación que resuelve la consulta de un usuario por su identificador. La
 * recuperación efectiva de los datos se delega en el puerto de salida {@link UserStorage}.
 */
public class SelectUserByIdUseCaseImpl implements SelectUserByIdUseCase {

  /** Puerto de salida para la persistencia de usuarios. */
  private final UserStorage userStorage;

  /**
   * Construye la implementación del caso de uso.
   *
   * @param userStorage puerto de salida para la persistencia de usuarios
   */
  public SelectUserByIdUseCaseImpl(UserStorage userStorage) {
    this.userStorage = userStorage;
  }

  /**
   * {@inheritDoc}
   *
   * <p>Consulta el usuario mediante {@link UserStorage#findUserById(Integer)}; si no existe, la
   * implementación del puerto decide la excepción de dominio correspondiente.
   *
   * @param userId identificador del usuario
   * @return el usuario encontrado
   */
  @Override
  public User selectUserById(Integer userId) {
    return userStorage.findUserById(userId);
  }
}
