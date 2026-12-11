package org.vedruna.palcole.domain.exception.reviews;

import org.vedruna.palcole.domain.exception.ResourceAlreadyExistsException;

/**
 * Excepción de dominio que indica un conflicto al crear o gestionar una valoración.
 *
 * <p>Se lanza cuando la operación infringe las reglas de negocio de las valoraciones, por ejemplo
 * al intentar valorar dos veces la misma transacción o valorar una transacción no completada. El
 * manejador global la traduce a una respuesta HTTP 409 (Conflict).
 */
public class ReviewConflictException extends ResourceAlreadyExistsException {

  /**
   * Crea la excepción con un mensaje que describe el conflicto detectado.
   *
   * @param message mensaje descriptivo del conflicto
   */
  public ReviewConflictException(String message) {
    super(message);
  }
}
