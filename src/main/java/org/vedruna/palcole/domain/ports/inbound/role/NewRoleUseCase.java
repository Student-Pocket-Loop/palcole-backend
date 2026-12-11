package org.vedruna.palcole.domain.ports.inbound.role;

import org.vedruna.palcole.domain.model.Role;

/**
 * Puerto de entrada para crear un nuevo rol.
 *
 * <p>Define el caso de uso que implementa la capa de aplicación y que registra un rol con su nombre
 * para poder asignarlo posteriormente a los usuarios.
 */
public interface NewRoleUseCase {
  /**
   * Crea un rol a partir de los datos recibidos.
   *
   * @param newRole datos del rol que se desea crear, con al menos su nombre
   * @return el rol persistido, con su identificador asignado
   */
  Role newRole(Role newRole);
}
