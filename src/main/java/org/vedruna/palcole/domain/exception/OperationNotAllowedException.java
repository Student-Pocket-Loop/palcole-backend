package org.vedruna.palcole.domain.exception;

import org.springframework.security.access.AccessDeniedException;

/** La operación solicitada exige un permiso de negocio que el usuario no tiene. */
public class OperationNotAllowedException extends AccessDeniedException {

  /**
   * Crea la excepción con el motivo del rechazo.
   *
   * @param message detalle de la operación rechazada
   */
  public OperationNotAllowedException(String message) {
    super(message);
  }
}
