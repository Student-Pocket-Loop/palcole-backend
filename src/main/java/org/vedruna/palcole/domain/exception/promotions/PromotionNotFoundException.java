package org.vedruna.palcole.domain.exception.promotions;

import org.vedruna.palcole.domain.exception.ResourceNotFoundException;

/**
 * Excepción de dominio que indica que la promoción solicitada no existe.
 *
 * <p>Se lanza cuando se busca una promoción por su identificador y no hay ningún registro asociado.
 */
public class PromotionNotFoundException extends ResourceNotFoundException {

  /**
   * Crea la excepción para la promoción indicada.
   *
   * @param promotionId identificador de la promoción que no se ha encontrado
   */
  public PromotionNotFoundException(Integer promotionId) {
    super("No se encuentra la promoción con id: " + promotionId);
  }
}
