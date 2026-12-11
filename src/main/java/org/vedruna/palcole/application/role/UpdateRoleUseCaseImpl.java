package org.vedruna.palcole.application.role;

import org.vedruna.palcole.domain.model.Role;
import org.vedruna.palcole.domain.ports.inbound.role.UpdateRoleUseCase;
import org.vedruna.palcole.domain.ports.outbound.RoleStorage;

/**
 * Implementación del caso de uso {@link UpdateRoleUseCase}.
 *
 * <p>Servicio de aplicación que actualiza un rol existente. La persistencia y las comprobaciones de
 * integridad se delegan en el puerto de salida {@link RoleStorage}.
 */
public class UpdateRoleUseCaseImpl implements UpdateRoleUseCase {

  /** Puerto de salida para la persistencia de roles. */
  private final RoleStorage roleStorage;

  /**
   * Construye la implementación del caso de uso.
   *
   * @param roleStorage puerto de salida para la persistencia de roles
   */
  public UpdateRoleUseCaseImpl(RoleStorage roleStorage) {
    this.roleStorage = roleStorage;
  }

  /**
   * {@inheritDoc}
   *
   * <p>Delega la actualización en {@link RoleStorage#updateRole(Integer, Role)}.
   *
   * @param roleId identificador del rol a actualizar
   * @param newRole datos nuevos del rol
   * @return el rol actualizado
   */
  @Override
  public Role updateRole(Integer roleId, Role newRole) {
    return roleStorage.updateRole(roleId, newRole);
  }
}
