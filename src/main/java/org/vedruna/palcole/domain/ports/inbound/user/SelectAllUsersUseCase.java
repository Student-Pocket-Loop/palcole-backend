package org.vedruna.palcole.domain.ports.inbound.user;

import org.vedruna.palcole.domain.model.User;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;

/**
 * Puerto de entrada para listar todos los usuarios de forma paginada.
 *
 * <p>Define el caso de uso que implementa la capa de aplicación y que permite recorrer las cuentas
 * registradas junto con sus metadatos de paginación.
 */
public interface SelectAllUsersUseCase {
  /**
   * Obtiene una página de usuarios.
   *
   * @param pageableModel número de página, tamaño y criterio de ordenación solicitados
   * @return la página de usuarios junto con sus metadatos de paginación
   */
  PageModel<User> selectAllUsers(PageableModel pageableModel);
}
