package org.vedruna.palcole.domain.ports.inbound.role;

import org.vedruna.palcole.domain.model.Role;

/**
 * Puerto de entrada para consultar un rol por su identificador.
 *
 * <p>Define el caso de uso que implementa la capa de aplicación y que recupera la definición de un
 * rol concreto para su consulta o para validarlo antes de asignarlo.
 */
public interface SelectRoleByIdUseCase {
  /**
   * Recupera el rol identificado por {@code roleId}.
   *
   * @param roleId identificador del rol que se desea consultar
   * @return el rol encontrado con su identificador y su nombre
   * @throws org.vedruna.palcole.domain.exception.roles.RoleNotFoundException si no existe un rol
   *     con ese identificador
   */
  Role selectRoleById(Integer roleId);
}
