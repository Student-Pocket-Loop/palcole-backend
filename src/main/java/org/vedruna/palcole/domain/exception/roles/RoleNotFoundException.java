package org.vedruna.palcole.domain.exception.roles;

import org.vedruna.palcole.domain.exception.ResourceNotFoundException;

/**
 * Excepción de dominio que indica que el rol solicitado no existe.
 *
 * <p>Se lanza cuando se busca un rol por su identificador y no hay ningún registro asociado.
 * Pertenece al dominio y no depende de ningún framework, por lo que pueden lanzarla tanto los casos
 * de uso como los adaptadores que implementan los puertos de salida.
 */
public class RoleNotFoundException extends ResourceNotFoundException {

  /**
   * Crea la excepción para el rol indicado.
   *
   * @param roleId identificador del rol que no se ha encontrado
   */
  public RoleNotFoundException(Integer roleId) {
    super("No se encuentra el role con id: " + roleId);
  }
}
