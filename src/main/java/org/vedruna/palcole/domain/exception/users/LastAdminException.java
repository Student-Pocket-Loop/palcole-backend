package org.vedruna.palcole.domain.exception.users;

/**
 * Excepción de dominio que impide dejar el sistema sin administradores disponibles.
 *
 * <p>Se lanza al intentar eliminar, deshabilitar o degradar al último usuario con rol de
 * administrador, ya que el sistema debe conservar siempre al menos uno. El manejador global la
 * traduce a una respuesta HTTP 409 (Conflict).
 */
public class LastAdminException extends RuntimeException {

  /** Crea la excepción con el mensaje que explica la operación no permitida. */
  public LastAdminException() {
    super(
        "No se puede realizar la operación: la cuenta es el último administrador disponible del sistema.");
  }
}
