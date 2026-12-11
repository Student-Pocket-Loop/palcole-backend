package org.vedruna.palcole.application.User;

import org.vedruna.palcole.domain.model.User;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;
import org.vedruna.palcole.domain.ports.inbound.user.SelectAllUsersUseCase;
import org.vedruna.palcole.domain.ports.outbound.UserStorage;

/**
 * Implementación del caso de uso {@link SelectAllUsersUseCase}.
 *
 * <p>Servicio de aplicación que devuelve el listado paginado de usuarios. La paginación y la
 * consulta se delegan íntegramente en el puerto de salida {@link UserStorage}.
 */
public class SelectAllUsersUseCaseImpl implements SelectAllUsersUseCase {

  /** Puerto de salida para la persistencia de usuarios. */
  private final UserStorage userStorage;

  /**
   * Construye la implementación del caso de uso.
   *
   * @param userStorage puerto de salida para la persistencia de usuarios
   */
  public SelectAllUsersUseCaseImpl(UserStorage userStorage) {
    this.userStorage = userStorage;
  }

  /**
   * {@inheritDoc}
   *
   * <p>Delega el listado paginado en {@link UserStorage#selectAllUsers(PageableModel)}.
   *
   * @param pageableModel parámetros de paginación solicitados
   * @return página de usuarios
   */
  @Override
  public PageModel<User> selectAllUsers(PageableModel pageableModel) {
    return userStorage.selectAllUsers(pageableModel);
  }
}
