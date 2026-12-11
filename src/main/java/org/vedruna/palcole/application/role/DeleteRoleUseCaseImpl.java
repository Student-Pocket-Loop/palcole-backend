package org.vedruna.palcole.application.role;

import org.vedruna.palcole.domain.ports.inbound.role.DeleteRoleUseCase;
import org.vedruna.palcole.domain.ports.outbound.RoleStorage;

/**
 * Implementación del caso de uso {@link DeleteRoleUseCase}.
 *
 * <p>Servicio de aplicación que elimina un rol. El borrado efectivo se delega en el puerto de
 * salida {@link RoleStorage}.
 */
public class DeleteRoleUseCaseImpl implements DeleteRoleUseCase {

  /** Puerto de salida para la persistencia de roles. */
  private final RoleStorage roleStorage;

  /**
   * Construye la implementación del caso de uso.
   *
   * @param roleStorage puerto de salida para la persistencia de roles
   */
  public DeleteRoleUseCaseImpl(RoleStorage roleStorage) {
    this.roleStorage = roleStorage;
  }

  /**
   * {@inheritDoc}
   *
   * <p>Invoca {@link RoleStorage#deleteRole(Integer)}; el puerto decide si un rol en uso puede
   * eliminarse o debe rechazarse.
   *
   * @param roleId identificador del rol a eliminar
   */
  @Override
  public void deleteRole(Integer roleId) {
    roleStorage.deleteRole(roleId);
  }
}
