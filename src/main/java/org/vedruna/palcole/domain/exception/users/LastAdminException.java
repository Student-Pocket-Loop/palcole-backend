package org.vedruna.palcole.domain.exception.users;

/**
 * Excepción de dominio que impide dejar el sistema sin administradores disponibles. El manejador
 * global la traduce a una respuesta 409 (Conflict).
 */
public class LastAdminException extends RuntimeException {

  public LastAdminException() {
    super(
        "No se puede realizar la operación: la cuenta es el último administrador disponible del sistema.");
  }
}
