package org.vedruna.palcole.domain.exception;

import java.util.NoSuchElementException;

/**
 * Excepción base de dominio que representa que el recurso solicitado no existe.
 *
 * <p>El manejador global de errores la traduce a una respuesta HTTP 404, de modo que cada recurso
 * concreto solo tiene que extenderla y aportar su propio mensaje.
 */
public class ResourceNotFoundException extends NoSuchElementException {

  /**
   * Crea la excepción con un mensaje descriptivo del recurso no encontrado.
   *
   * @param message mensaje que identifica el recurso ausente
   */
  public ResourceNotFoundException(String message) {
    super(message);
  }
}
