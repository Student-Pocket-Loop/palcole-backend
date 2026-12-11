package org.vedruna.palcole.domain.ports.inbound.user;

import org.vedruna.palcole.domain.model.User;

/**
 * Puerto de entrada para que un usuario modifique sus propios datos de cuenta.
 *
 * <p>Define el caso de uso que implementa la capa de aplicación y que permite cambiar el nombre, el
 * correo y la contraseña, sin tocar el rol, el estado de la cuenta ni las fechas de vigencia.
 */
public interface UpdateUserUseCase {
  /**
   * Actualiza los datos editables del usuario {@code userId}.
   *
   * @param userId identificador del usuario que se desea modificar
   * @param newUser nuevos datos del usuario; la contraseña solo se cambia si llega informada
   * @return el usuario actualizado tal y como queda almacenado
   * @throws org.vedruna.palcole.domain.exception.users.UserNotFoundException si no existe un
   *     usuario con ese identificador
   */
  User updateUser(Integer userId, User newUser);
}
