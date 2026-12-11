package org.vedruna.palcole.application.role;

import org.vedruna.palcole.domain.model.Role;
import org.vedruna.palcole.domain.ports.inbound.role.NewRoleUseCase;
import org.vedruna.palcole.domain.ports.outbound.RoleStorage;

/**
 * Implementación del caso de uso {@link NewRoleUseCase}.
 *
 * <p>Servicio de aplicación encargado del alta de roles. La inserción y la detección de duplicados
 * se delegan en el puerto de salida {@link RoleStorage}.
 */
public class NewRoleUseCaseImpl implements NewRoleUseCase {

  /** Puerto de salida para la persistencia de roles. */
  private final RoleStorage roleStorage;

  /**
   * Construye la implementación del caso de uso.
   *
   * @param roleStorage puerto de salida para la persistencia de roles
   */
  public NewRoleUseCaseImpl(RoleStorage roleStorage) {
    this.roleStorage = roleStorage;
  }

  /**
   * {@inheritDoc}
   *
   * <p>Delega la inserción en {@link RoleStorage#insertRole(Role)}.
   *
   * @param newRole datos del rol a crear
   * @return el rol persistido
   */
  @Override
  public Role newRole(Role newRole) {
    return roleStorage.insertRole(newRole);
  }
}
