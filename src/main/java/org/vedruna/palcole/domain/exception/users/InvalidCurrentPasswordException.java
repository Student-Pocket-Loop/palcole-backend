package org.vedruna.palcole.domain.exception.users;

/**
 * Excepción de dominio que indica que la contraseña actual facilitada no es correcta.
 *
 * <p>Se lanza al intentar cambiar la contraseña cuando el valor actual introducido no coincide con
 * el almacenado para el usuario.
 */
public class InvalidCurrentPasswordException extends IllegalArgumentException {

  /** Crea la excepción con el mensaje que indica que la contraseña actual es incorrecta. */
  public InvalidCurrentPasswordException() {
    super("La contraseña actual no es correcta");
  }
}
