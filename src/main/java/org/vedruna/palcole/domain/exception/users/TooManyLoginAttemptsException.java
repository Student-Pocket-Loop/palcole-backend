package org.vedruna.palcole.domain.exception.users;

/**
 * Excepción de dominio que indica que una cuenta ha superado el máximo de intentos fallidos de
 * inicio de sesión.
 *
 * <p>Se lanza cuando el número de intentos fallidos alcanza el límite permitido y la cuenta queda
 * bloqueada temporalmente para evitar ataques de fuerza bruta.
 */
public class TooManyLoginAttemptsException extends RuntimeException {

  /**
   * Crea la excepción con un mensaje que explica el bloqueo por intentos fallidos.
   *
   * @param message mensaje descriptivo del motivo del bloqueo
   */
  public TooManyLoginAttemptsException(String message) {
    super(message);
  }
}
