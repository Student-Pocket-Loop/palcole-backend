package org.vedruna.palcole.domain.exception.users;

/**
 * Excepción de dominio que indica que la nueva contraseña coincide con la actual.
 *
 * <p>Se lanza al intentar cambiar la contraseña por otra idéntica, ya que el cambio debe suponer un
 * valor distinto al vigente.
 */
public class SamePasswordException extends IllegalArgumentException {

  /** Crea la excepción con el mensaje que indica que la contraseña debe ser distinta. */
  public SamePasswordException() {
    super("La nueva contraseña debe ser distinta de la actual");
  }
}
