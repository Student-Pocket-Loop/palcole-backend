package org.vedruna.palcole.domain.exception.users;

/** El token de renovación no se puede utilizar. */
public class InvalidRefreshTokenException extends IllegalArgumentException {

  /**
   * Crea la excepción con el motivo del rechazo.
   *
   * @param message detalle de la operación rechazada
   */
  public InvalidRefreshTokenException(String message) {
    super(message);
  }

  /**
   * Crea la excepción y conserva la causa original.
   *
   * @param message detalle de la operación rechazada
   * @param cause error original que provocó el fallo
   */
  public InvalidRefreshTokenException(String message, Throwable cause) {
    super(message, cause);
  }
}
