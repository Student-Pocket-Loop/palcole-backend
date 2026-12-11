package org.vedruna.palcole.domain.ports.outbound;

import org.vedruna.palcole.domain.model.PublicUserProfile;

/** Puerto de salida para la consulta del perfil público de un usuario. */
public interface PublicUserProfileStorage {
  /**
   * Obtiene el perfil público de un usuario por su identificador.
   *
   * @param userId identificador del usuario.
   * @return perfil público del usuario.
   */
  PublicUserProfile findPublicUserProfile(Integer userId);
}
