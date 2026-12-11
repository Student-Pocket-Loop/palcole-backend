package org.vedruna.palcole.domain.ports.inbound.user;

import org.vedruna.palcole.domain.model.PublicUserProfile;

/**
 * Puerto de entrada para consultar el perfil público de un usuario.
 *
 * <p>Define el caso de uso que implementa la capa de aplicación y que expone únicamente la
 * información visible para terceros: nombre, centro educativo y artículos activos, sin datos
 * sensibles de la cuenta.
 */
public interface SelectPublicUserProfileUseCase {
  /**
   * Recupera el perfil público del usuario {@code userId}.
   *
   * @param userId identificador del usuario cuyo perfil se desea consultar
   * @return el perfil público con el nombre, el centro educativo y los artículos activos del
   *     usuario
   * @throws org.vedruna.palcole.domain.exception.users.UserNotFoundException si no existe un
   *     usuario con ese identificador
   */
  PublicUserProfile selectPublicUserProfile(Integer userId);
}
