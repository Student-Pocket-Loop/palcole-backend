package org.vedruna.palcole.domain.exception.users;

import org.vedruna.palcole.domain.exception.ResourceNotFoundException;

/**
 * Excepción de dominio que indica que el usuario solicitado no existe.
 *
 * <p>Se lanza cuando se busca un usuario por su identificador y no hay ningún registro asociado.
 * Pertenece al dominio y no depende de ningún framework, por lo que pueden lanzarla tanto los casos
 * de uso como los adaptadores que implementan los puertos de salida.
 */
public class UserNotFoundException extends ResourceNotFoundException {

  /**
   * Crea la excepción para el usuario indicado.
   *
   * @param userId identificador del usuario que no se ha encontrado
   */
  public UserNotFoundException(Integer userId) {
    super("No se encuentra el usuario con id: " + userId);
  }
}
