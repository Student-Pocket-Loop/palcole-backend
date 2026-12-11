package org.vedruna.palcole.domain.ports.inbound.user;

import org.vedruna.palcole.domain.model.User;

/**
 * Puerto de entrada para registrar un nuevo usuario.
 *
 * <p>Define el caso de uso que implementa la capa de aplicación y que crea la cuenta aplicando los
 * valores por defecto de rol, centro educativo, fechas de expiración y estado de la cuenta.
 */
public interface NewUserUseCase {
  /**
   * Crea un usuario a partir de los datos recibidos.
   *
   * @param newUser datos del usuario que se desea registrar; la contraseña se almacena codificada
   * @return el usuario persistido, con su identificador y con los valores por defecto aplicados
   * @throws org.vedruna.palcole.domain.exception.roles.RoleNotFoundException si el rol indicado no
   *     existe
   */
  User newUser(User newUser);
}
