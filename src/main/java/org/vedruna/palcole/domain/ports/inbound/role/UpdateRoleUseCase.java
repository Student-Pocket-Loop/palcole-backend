package org.vedruna.palcole.domain.ports.inbound.role;

import org.vedruna.palcole.domain.model.Role;

/**
 * Puerto de entrada para modificar el nombre de un rol existente.
 *
 * <p>Define el caso de uso que implementa la capa de aplicación y que actualiza el rol indicado sin
 * cambiar su identificador.
 */
public interface UpdateRoleUseCase {
  /**
   * Actualiza el rol {@code roleId} con los datos recibidos.
   *
   * @param roleId identificador del rol que se desea modificar
   * @param newRole nuevos datos del rol, en particular su nombre
   * @return el rol actualizado tal y como queda almacenado
   * @throws org.vedruna.palcole.domain.exception.roles.RoleNotFoundException si no existe un rol
   *     con ese identificador
   */
  Role updateRole(Integer roleId, Role newRole);
}
