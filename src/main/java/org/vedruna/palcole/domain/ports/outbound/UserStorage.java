package org.vedruna.palcole.domain.ports.outbound;

import org.vedruna.palcole.domain.model.User;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;

/** Puerto de salida para el almacenamiento y gestión de usuarios. */
public interface UserStorage {

  /**
   * Obtiene una página con todos los usuarios registrados.
   *
   * @param pageableModel configuración de paginación y ordenación.
   * @return página de usuarios.
   */
  PageModel<User> selectAllUsers(PageableModel pageableModel);

  /**
   * Busca un usuario por su identificador.
   *
   * @param userId identificador del usuario.
   * @return el usuario encontrado.
   */
  User findUserById(Integer userId);

  /**
   * Actualiza los datos de perfil de un usuario.
   *
   * @param userId identificador del usuario a actualizar.
   * @param newUser nuevos datos del usuario.
   * @return el usuario actualizado.
   */
  User updateUser(Integer userId, User newUser);

  /**
   * Actualiza un usuario con privilegios de administrador.
   *
   * @param userId identificador del usuario a actualizar.
   * @param newUser nuevos datos del usuario.
   * @return el usuario actualizado.
   */
  User updateUserAsAdmin(Integer userId, User newUser);

  /**
   * Registra un nuevo usuario.
   *
   * @param newUser datos del usuario a crear.
   * @return el usuario creado.
   */
  User insertUser(User newUser);

  /**
   * Elimina un usuario por su identificador.
   *
   * @param userId identificador del usuario a eliminar.
   */
  void deleteUser(Integer userId);

  /**
   * Cambia la contraseña de un usuario previa verificación de la contraseña actual.
   *
   * @param userId identificador del usuario.
   * @param currentPassword contraseña actual del usuario.
   * @param newPassword nueva contraseña a establecer.
   */
  void changePassword(Integer userId, String currentPassword, String newPassword);
}
