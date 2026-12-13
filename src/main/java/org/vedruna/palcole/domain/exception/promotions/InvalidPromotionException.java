package org.vedruna.palcole.domain.exception.promotions;

/** Los datos de la promoción incumplen sus reglas de negocio. */
public class InvalidPromotionException extends IllegalArgumentException {

  /**
   * Crea la excepción con el motivo del rechazo.
   *
   * @param message detalle de la operación rechazada
   */
  public InvalidPromotionException(String message) {
    super(message);
  }
}
