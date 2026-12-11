package org.vedruna.palcole.application.role;

import org.vedruna.palcole.domain.model.Role;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;
import org.vedruna.palcole.domain.ports.inbound.role.SelectAllRolesUseCase;
import org.vedruna.palcole.domain.ports.outbound.RoleStorage;

/**
 * Implementación del caso de uso {@link SelectAllRolesUseCase}.
 *
 * <p>Servicio de aplicación que devuelve el listado paginado de roles. La consulta se delega en el
 * puerto de salida {@link RoleStorage}.
 */
public class SelectAllRolesUseCaseImpl implements SelectAllRolesUseCase {

  /** Puerto de salida para la persistencia de roles. */
  private final RoleStorage roleStorage;

  /**
   * Construye la implementación del caso de uso.
   *
   * @param roleStorage puerto de salida para la persistencia de roles
   */
  public SelectAllRolesUseCaseImpl(RoleStorage roleStorage) {
    this.roleStorage = roleStorage;
  }

  /**
   * {@inheritDoc}
   *
   * <p>Delega el listado paginado en {@link RoleStorage#selectAllRoles(PageableModel)}.
   *
   * @param pageableModel parámetros de paginación solicitados
   * @return página de roles
   */
  @Override
  public PageModel<Role> selectAllRoles(PageableModel pageableModel) {
    return roleStorage.selectAllRoles(pageableModel);
  }
}
