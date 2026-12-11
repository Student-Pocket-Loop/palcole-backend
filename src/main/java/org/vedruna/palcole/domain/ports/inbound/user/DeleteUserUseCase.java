package org.vedruna.palcole.domain.ports.inbound.user;

/**
 * Puerto de entrada para eliminar la cuenta de un usuario.
 *
 * <p>Define el caso de uso que implementa la capa de aplicación y que retira el usuario indicado,
 * impidiendo que la operación deje el sistema sin ningún administrador disponible.
 */
public interface DeleteUserUseCase {
  /**
   * Elimina el usuario identificado por {@code userId}.
   *
   * @param userId identificador del usuario que se desea eliminar
   * @throws org.vedruna.palcole.domain.exception.users.UserNotFoundException si no existe un
   *     usuario con ese identificador
   * @throws org.vedruna.palcole.domain.exception.users.LastAdminException si el usuario es el
   *     último administrador disponible
   */
  void deleteUser(Integer userId);
}
