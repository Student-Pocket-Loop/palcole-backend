package org.vedruna.palcole.domain.exception.roles;

import java.util.NoSuchElementException;

/**
 * Excepción de dominio que indica que no existe el rol por defecto asignado a los usuarios al
 * registrarse, normalmente {@code USER}.
 *
 * <p>No representa un error del cliente: significa que faltan los datos iniciales en la base de
 * datos, ya que el rol por defecto debe crearse durante la carga inicial.
 */
public class DefaultRoleNotFoundException extends NoSuchElementException {

  /**
   * Crea la excepción para el nombre del rol por defecto ausente.
   *
   * @param roleName nombre del rol por defecto que no se ha encontrado
   */
  public DefaultRoleNotFoundException(String roleName) {
    super("No existe el role por defecto '" + roleName + "' en la base de datos");
  }
}
