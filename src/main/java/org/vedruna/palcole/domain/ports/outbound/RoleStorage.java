package org.vedruna.palcole.domain.ports.outbound;

import org.vedruna.palcole.domain.model.Role;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;

/** Puerto de salida para el almacenamiento y consulta de roles. */
public interface RoleStorage {

  /**
   * Obtiene una página con todos los roles registrados.
   *
   * @param pageableModel configuración de paginación y ordenación.
   * @return página de roles.
   */
  PageModel<Role> selectAllRoles(PageableModel pageableModel);

  /**
   * Busca un rol por su identificador.
   *
   * @param roleId identificador del rol.
   * @return el rol encontrado.
   */
  Role findRoleById(Integer roleId);

  /**
   * Actualiza un rol existente.
   *
   * @param roleId identificador del rol a actualizar.
   * @param newRole nuevos datos del rol.
   * @return el rol actualizado.
   */
  Role updateRole(Integer roleId, Role newRole);

  /**
   * Registra un nuevo rol.
   *
   * @param newRole datos del rol a crear.
   * @return el rol creado.
   */
  Role insertRole(Role newRole);

  /**
   * Elimina un rol por su identificador.
   *
   * @param roleId identificador del rol a eliminar.
   */
  void deleteRole(Integer roleId);
}
