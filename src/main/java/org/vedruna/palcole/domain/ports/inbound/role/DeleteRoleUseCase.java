package org.vedruna.palcole.domain.ports.inbound.role;

/**
 * Puerto de entrada para eliminar un rol.
 *
 * <p>Define el caso de uso que implementa la capa de aplicación y que retira el rol indicado del
 * conjunto de roles asignables a los usuarios.
 */
public interface DeleteRoleUseCase {
  /**
   * Elimina el rol identificado por {@code roleId}.
   *
   * @param roleId identificador del rol que se desea eliminar
   * @throws org.vedruna.palcole.domain.exception.roles.RoleNotFoundException si no existe un rol
   *     con ese identificador
   */
  void deleteRole(Integer roleId);
}
