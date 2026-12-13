package org.vedruna.palcole.domain.exception.users;

import org.springframework.security.core.userdetails.UsernameNotFoundException;

/** No existe la cuenta solicitada durante la autenticación. */
public class AuthenticationUserNotFoundException extends UsernameNotFoundException {

  /**
   * Crea la excepción con el motivo del rechazo.
   *
   * @param message detalle de la operación rechazada
   */
  public AuthenticationUserNotFoundException(String message) {
    super(message);
  }
}
