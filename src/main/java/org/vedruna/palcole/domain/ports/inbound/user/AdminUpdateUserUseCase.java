package org.vedruna.palcole.domain.ports.inbound.user;

import org.vedruna.palcole.domain.model.User;

/**
 * Puerto de entrada para que un administrador modifique la cuenta de cualquier usuario.
 *
 * <p>Define el caso de uso que implementa la capa de aplicación y que permite cambiar rol, centro
 * educativo, estado de habilitación y bloqueo, además de los datos personales. La operación impide
 * dejar el sistema sin ningún administrador disponible.
 */
public interface AdminUpdateUserUseCase {
  /**
   * Actualiza la cuenta {@code userId} con privilegios administrativos.
   *
   * @param userId identificador del usuario que se desea modificar
   * @param newUser nuevos datos de la cuenta, incluidos el rol y los indicadores de estado
   * @return el usuario actualizado tal y como queda almacenado
   * @throws org.vedruna.palcole.domain.exception.users.UserNotFoundException si no existe un
   *     usuario con ese identificador
   * @throws org.vedruna.palcole.domain.exception.roles.RoleNotFoundException si el rol indicado no
   *     existe
   * @throws org.vedruna.palcole.domain.exception.users.LastAdminException si la actualización
   *     dejaría el sistema sin administradores disponibles
   */
  User updateUserAsAdmin(Integer userId, User newUser);
}
