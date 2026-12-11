package org.vedruna.palcole.domain.exception.reviews;

import org.vedruna.palcole.domain.exception.ResourceNotFoundException;

/**
 * Excepción de dominio que indica que la valoración solicitada no existe.
 *
 * <p>Se lanza cuando se busca una valoración por su identificador y no hay ningún registro
 * asociado.
 */
public class ReviewNotFoundException extends ResourceNotFoundException {

  /**
   * Crea la excepción para la valoración indicada.
   *
   * @param reviewId identificador de la valoración que no se ha encontrado
   */
  public ReviewNotFoundException(Integer reviewId) {
    super("No se encuentra la valoración con id: " + reviewId);
  }
}
