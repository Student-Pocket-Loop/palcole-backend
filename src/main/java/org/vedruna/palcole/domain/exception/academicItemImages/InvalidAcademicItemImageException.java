package org.vedruna.palcole.domain.exception.academicItemImages;

/** La imagen recibida incumple las reglas de validación. */
public class InvalidAcademicItemImageException extends IllegalArgumentException {

  /**
   * Crea la excepción con el motivo del rechazo.
   *
   * @param message detalle de la operación rechazada
   */
  public InvalidAcademicItemImageException(String message) {
    super(message);
  }
}
