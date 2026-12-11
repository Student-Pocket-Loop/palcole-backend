package org.vedruna.palcole.domain.ports.inbound.role;

import org.vedruna.palcole.domain.model.Role;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;

/**
 * Puerto de entrada para listar todos los roles de forma paginada.
 *
 * <p>Define el caso de uso que implementa la capa de aplicación y que permite recorrer los roles
 * disponibles para asignarlos a los usuarios.
 */
public interface SelectAllRolesUseCase {
  /**
   * Obtiene una página de roles.
   *
   * @param pageableModel número de página, tamaño y criterio de ordenación solicitados
   * @return la página de roles junto con sus metadatos de paginación
   */
  PageModel<Role> selectAllRoles(PageableModel pageableModel);
}
