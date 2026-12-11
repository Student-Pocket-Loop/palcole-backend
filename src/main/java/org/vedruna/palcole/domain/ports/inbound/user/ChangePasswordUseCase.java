package org.vedruna.palcole.domain.ports.inbound.user;

/**
 * Puerto de entrada para que un usuario cambie su contraseña.
 *
 * <p>Define el caso de uso que implementa la capa de aplicación y que exige conocer la contraseña
 * actual antes de establecer una nueva, que se almacena codificada.
 */
public interface ChangePasswordUseCase {
  /**
   * Cambia la contraseña del usuario {@code userId}.
   *
   * @param userId identificador del usuario cuya contraseña se desea cambiar
   * @param currentPassword contraseña actual en texto plano, usada para verificar la identidad
   * @param newPassword nueva contraseña en texto plano
   * @throws org.vedruna.palcole.domain.exception.users.UserNotFoundException si no existe un
   *     usuario con ese identificador
   * @throws org.vedruna.palcole.domain.exception.users.InvalidCurrentPasswordException si la
   *     contraseña actual no coincide con la almacenada
   * @throws org.vedruna.palcole.domain.exception.users.SamePasswordException si la contraseña nueva
   *     coincide con la actual
   */
  void changePassword(Integer userId, String currentPassword, String newPassword);
}
