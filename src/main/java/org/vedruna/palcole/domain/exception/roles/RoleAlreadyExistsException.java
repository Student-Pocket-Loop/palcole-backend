package org.vedruna.palcole.domain.exception.roles;

import org.vedruna.palcole.domain.exception.ResourceAlreadyExistsException;

/**
 * Excepción de dominio que indica que ya existe un rol con el mismo nombre.
 *
 * <p>Se lanza al intentar crear un rol cuyo nombre ya está en uso. Regla de negocio: el nombre de
 * un rol debe ser único en el sistema.
 */
public class RoleAlreadyExistsException extends ResourceAlreadyExistsException {

  /**
   * Crea la excepción para el nombre de rol duplicado.
   *
   * @param name nombre del rol que ya existe
   */
  public RoleAlreadyExistsException(String name) {
    super("Ya existe un role con el nombre: " + name);
  }
}
