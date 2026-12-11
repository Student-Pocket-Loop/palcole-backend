package org.vedruna.palcole.domain.ports.inbound.user;

import org.vedruna.palcole.domain.model.User;

/**
 * Puerto de entrada para consultar un usuario por su identificador.
 *
 * <p>Define el caso de uso que implementa la capa de aplicación y que recupera la cuenta completa
 * del usuario, incluidos su rol, su estado y sus fechas de vigencia.
 */
public interface SelectUserByIdUseCase {
  /**
   * Recupera el usuario identificado por {@code userId}.
   *
   * @param userId identificador del usuario que se desea consultar
   * @return el usuario encontrado con todos sus datos de cuenta
   * @throws org.vedruna.palcole.domain.exception.users.UserNotFoundException si no existe un
   *     usuario con ese identificador
   */
  User selectUserById(Integer userId);
}
