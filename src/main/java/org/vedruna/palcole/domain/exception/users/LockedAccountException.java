package org.vedruna.palcole.domain.exception.users;

import org.springframework.security.authentication.LockedException;

/** La cuenta está bloqueada y no puede autenticarse. */
public class LockedAccountException extends LockedException {

  /**
   * Crea la excepción con el motivo del rechazo.
   *
   * @param message detalle de la operación rechazada
   */
  public LockedAccountException(String message) {
    super(message);
  }
}
