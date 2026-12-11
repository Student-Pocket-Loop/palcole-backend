package org.vedruna.palcole.domain.exception;

/**
 * Excepción base de dominio que representa que el recurso que se intenta crear ya existe.
 *
 * <p>El manejador global de errores la traduce a una respuesta HTTP 409 (Conflict), de modo que
 * cada recurso concreto solo tiene que extenderla y aportar su propio mensaje.
 */
public class ResourceAlreadyExistsException extends RuntimeException {

  /**
   * Crea la excepción con un mensaje descriptivo del conflicto.
   *
   * @param message mensaje que identifica el recurso duplicado
   */
  public ResourceAlreadyExistsException(String message) {
    super(message);
  }
}
