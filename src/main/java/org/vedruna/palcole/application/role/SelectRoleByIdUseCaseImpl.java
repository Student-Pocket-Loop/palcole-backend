package org.vedruna.palcole.application.role;

import org.vedruna.palcole.domain.model.Role;
import org.vedruna.palcole.domain.ports.inbound.role.SelectRoleByIdUseCase;
import org.vedruna.palcole.domain.ports.outbound.RoleStorage;

/**
 * Implementación del caso de uso {@link SelectRoleByIdUseCase}.
 *
 * <p>Servicio de aplicación que recupera un rol por su identificador delegando la consulta en el
 * puerto de salida {@link RoleStorage}.
 */
public class SelectRoleByIdUseCaseImpl implements SelectRoleByIdUseCase {

  /** Puerto de salida para la persistencia de roles. */
  private final RoleStorage roleStorage;

  /**
   * Construye la implementación del caso de uso.
   *
   * @param roleStorage puerto de salida para la persistencia de roles
   */
  public SelectRoleByIdUseCaseImpl(RoleStorage roleStorage) {
    this.roleStorage = roleStorage;
  }

  /**
   * {@inheritDoc}
   *
   * <p>Consulta el rol mediante {@link RoleStorage#findRoleById(Integer)}.
   *
   * @param roleId identificador del rol
   * @return el rol encontrado
   */
  @Override
  public Role selectRoleById(Integer roleId) {
    return roleStorage.findRoleById(roleId);
  }
}
