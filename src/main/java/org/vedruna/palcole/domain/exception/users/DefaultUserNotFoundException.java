package org.vedruna.palcole.domain.exception.users;

import java.util.NoSuchElementException;

/**
 * Excepción de dominio que indica que no existe el usuario por defecto del sistema.
 *
 * <p>No representa un error del cliente: significa que faltan los datos iniciales en la base de
 * datos, ya que el usuario por defecto debe crearse durante la carga inicial.
 */
public class DefaultUserNotFoundException extends NoSuchElementException {

  /**
   * Crea la excepción para el nombre del usuario por defecto ausente.
   *
   * @param username nombre del usuario por defecto que no se ha encontrado
   */
  public DefaultUserNotFoundException(String username) {
    super("No existe el usuario por defecto '" + username + "' en la base de datos");
  }
}
