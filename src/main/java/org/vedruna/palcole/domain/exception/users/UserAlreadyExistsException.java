package org.vedruna.palcole.domain.exception.users;

import org.vedruna.palcole.domain.exception.ResourceAlreadyExistsException;

/**
 * Excepción de dominio que indica que ya existe un usuario con el mismo nombre de usuario.
 *
 * <p>Se lanza al intentar registrar un usuario cuyo nombre ya está en uso. Regla de negocio: el
 * nombre de usuario debe ser único en el sistema.
 */
public class UserAlreadyExistsException extends ResourceAlreadyExistsException {

  /**
   * Crea la excepción para el nombre de usuario duplicado.
   *
   * @param username nombre de usuario que ya existe
   */
  public UserAlreadyExistsException(String username) {
    super("Ya existe un usuario con el nombre: " + username);
  }
}
