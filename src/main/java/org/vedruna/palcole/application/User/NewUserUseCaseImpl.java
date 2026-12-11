package org.vedruna.palcole.application.User;

import org.vedruna.palcole.domain.model.User;
import org.vedruna.palcole.domain.ports.inbound.user.NewUserUseCase;
import org.vedruna.palcole.domain.ports.outbound.UserStorage;

/**
 * Implementación del caso de uso {@link NewUserUseCase}.
 *
 * <p>Servicio de aplicación encargado del alta de usuarios. La comprobación de duplicados y la
 * escritura en base de datos recaen en el puerto de salida {@link UserStorage}.
 */
public class NewUserUseCaseImpl implements NewUserUseCase {

  /** Puerto de salida para la persistencia de usuarios. */
  private final UserStorage userStorage;

  /**
   * Construye la implementación del caso de uso.
   *
   * @param userStorage puerto de salida para la persistencia de usuarios
   */
  public NewUserUseCaseImpl(UserStorage userStorage) {
    this.userStorage = userStorage;
  }

  /**
   * {@inheritDoc}
   *
   * <p>Delega la inserción en {@link UserStorage#insertUser(User)}; el puerto es responsable de
   * detectar correos o identificadores ya registrados.
   *
   * @param newUser datos del usuario a crear
   * @return el usuario persistido, normalmente con su identificador asignado
   */
  @Override
  public User newUser(User newUser) {
    return userStorage.insertUser(newUser);
  }
}
