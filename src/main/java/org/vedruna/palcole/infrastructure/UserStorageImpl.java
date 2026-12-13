package org.vedruna.palcole.infrastructure;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.vedruna.palcole.domain.exception.roles.RoleNotFoundException;
import org.vedruna.palcole.domain.exception.users.InvalidCurrentPasswordException;
import org.vedruna.palcole.domain.exception.users.LastAdminException;
import org.vedruna.palcole.domain.model.User;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;
import org.vedruna.palcole.domain.ports.outbound.UserStorage;
import org.vedruna.palcole.infrastructure.adapters.outbound.converter.UserOutConverter;
import org.vedruna.palcole.persistance.exception.UserNotFoundException;
import org.vedruna.palcole.persistance.model.RoleEntity;
import org.vedruna.palcole.persistance.model.UserEntity;
import org.vedruna.palcole.persistance.repository.RoleRepository;
import org.vedruna.palcole.persistance.repository.UserRepository;

/**
 * Adaptador de salida de los usuarios. Implementa el puerto {@link UserStorage} sobre la entidad
 * {@link UserEntity} y el repositorio {@link UserRepository} de la capa de persistencia.
 *
 * <p>Es el único punto donde se codifica la contraseña antes de guardarla y donde se aplican las
 * reglas de negocio de usuarios: rol por defecto, centro educativo por defecto, fechas de
 * expiración y protección contra la eliminación del último administrador disponible.
 */
@Component
@AllArgsConstructor
@Slf4j
public class UserStorageImpl implements UserStorage {

  /** Nombre del rol que se considera administrador dentro del sistema. */
  private static final String ADMIN_ROLE_NAME = "ADMIN";

  /** Centro educativo asignado cuando la petición no indica ninguno. */
  private static final String DEFAULT_EDUCATIONAL_CENTER = "Santa Joaquina de Vedruna";

  /** Repositorio JPA de usuarios. */
  private final UserRepository userRepository;

  /** Repositorio JPA de roles, usado para resolver el rol asignado al usuario. */
  private final RoleRepository roleRepository;

  /** Conversor entre la entidad de persistencia y el modelo de dominio. */
  private final UserOutConverter userOutConverter;

  /** Codificador de contraseñas de Spring Security. */
  private final PasswordEncoder passwordEncoder;

  /**
   * Recupera todos los usuarios de forma paginada.
   *
   * @param pageableModel página y orden solicitados por la capa de dominio
   * @return página de usuarios de dominio con sus metadatos de paginación
   */
  @Override
  public PageModel<User> selectAllUsers(PageableModel pageableModel) {
    Pageable pageable = userOutConverter.toPageable(pageableModel);
    Page<UserEntity> userPage = userRepository.findAll(pageable);
    return userOutConverter.toUserPageModel(userPage);
  }

  /**
   * Busca un usuario por su identificador.
   *
   * @param userId identificador del usuario
   * @return el usuario de dominio encontrado
   * @throws UserNotFoundException si no existe ningún usuario con ese identificador
   */
  @Override
  public User findUserById(Integer userId) {
    return userOutConverter.toDomain(findUserEntityById(userId));
  }

  /**
   * Actualiza únicamente los datos que el propio usuario puede modificar (nombre, email y
   * contraseña). Nunca toca el rol, el estado de la cuenta ni las fechas.
   *
   * <p>La contraseña solo se re-codifica si se recibe un valor no vacío. La operación se ejecuta
   * dentro de una transacción.
   *
   * @param userId identificador del usuario a actualizar
   * @param newUser datos de dominio con los nuevos valores
   * @return el usuario actualizado convertido de nuevo a dominio
   * @throws UserNotFoundException si el usuario no existe
   */
  @Override
  @Transactional
  public User updateUser(Integer userId, User newUser) {
    UserEntity userEntity = findUserEntityById(userId);

    userEntity.setUsername(newUser.getUsername());
    userEntity.setEmail(newUser.getEmail());
    updatePasswordIfPresent(userEntity, newUser.getPassword());

    UserEntity updated = userRepository.save(userEntity);
    log.debug("Perfil {} actualizado", userId);
    return userOutConverter.toDomain(updated);
  }

  /**
   * Actualización administrativa completa. Solo modifica los campos editables desde el panel de
   * administración; la fecha de creación y las fechas de expiración se conservan.
   *
   * <p>Si se recibe un identificador de rol se resuelve la nueva entidad de rol; en caso contrario
   * se mantiene el rol actual. Se verifica antes de guardar que la operación no deje el sistema sin
   * ningún administrador disponible. La operación se ejecuta dentro de una transacción.
   *
   * @param userId identificador del usuario a actualizar
   * @param newUser datos de dominio con los nuevos valores
   * @return el usuario actualizado convertido de nuevo a dominio
   * @throws UserNotFoundException si el usuario no existe
   * @throws RoleNotFoundException si el rol indicado no existe
   * @throws LastAdminException si la actualización dejaría el sistema sin administradores
   *     disponibles
   */
  @Override
  @Transactional
  public User updateUserAsAdmin(Integer userId, User newUser) {
    UserEntity userEntity = findUserEntityById(userId);

    RoleEntity newRole = userEntity.getUserRol();
    if (newUser.getRolesRoleId() != null) {
      newRole = findRole(newUser.getRolesRoleId());
    }

    boolean newEnabled = newUser.getIsEnabled();
    boolean newLocked = newUser.getIsLocked();

    ensureLastAdminRemains(userEntity, newRole, newEnabled, newLocked);

    userEntity.setUsername(newUser.getUsername());
    userEntity.setEmail(newUser.getEmail());
    userEntity.setEducationalCenter(newUser.getEducationalCenter());
    userEntity.setUserRol(newRole);
    userEntity.setIsEnabled(newEnabled);
    userEntity.setIsLocked(newLocked);
    updatePasswordIfPresent(userEntity, newUser.getPassword());

    UserEntity updated = userRepository.save(userEntity);
    log.debug("Cuenta {} editada desde administración", userId);
    return userOutConverter.toDomain(updated);
  }

  /**
   * Crea un usuario nuevo.
   *
   * <p>Reglas aplicadas: la contraseña se codifica con {@link PasswordEncoder}; si no se indica rol
   * se asigna el rol {@code 2} (usuario estándar); si el centro educativo viene vacío se usa el
   * centro por defecto; las fechas de expiración se fijan en {@code 2999-12-31} para que la cuenta
   * no caduque; y los indicadores de bloqueo y habilitación toman valores por defecto ({@code
   * false} y {@code true}) cuando no se informan.
   *
   * @param newUser datos de dominio del usuario a crear
   * @return el usuario persistido convertido a dominio
   * @throws RoleNotFoundException si el rol indicado no existe
   */
  @Override
  public User insertUser(User newUser) {
    UserEntity userEntity = userOutConverter.toEntity(newUser);
    userEntity.setPassword(passwordEncoder.encode(newUser.getPassword()));

    Integer roleId = (newUser.getRolesRoleId() != null) ? newUser.getRolesRoleId() : 2;
    userEntity.setUserRol(findRole(roleId));

    if (userEntity.getEducationalCenter() == null || userEntity.getEducationalCenter().isBlank()) {
      userEntity.setEducationalCenter(DEFAULT_EDUCATIONAL_CENTER);
    }

    LocalDateTime neverExpires = LocalDateTime.of(2999, 12, 31, 23, 59, 59);

    userEntity.setCreateDate(LocalDateTime.now());
    userEntity.setAccountExpirationDate(neverExpires);
    userEntity.setCredentialsExpirationDate(neverExpires);
    if (userEntity.getIsLocked() == null) {
      userEntity.setIsLocked(false);
    }
    if (userEntity.getIsEnabled() == null) {
      userEntity.setIsEnabled(true);
    }

    return userOutConverter.toDomain(userRepository.save(userEntity));
  }

  /**
   * Elimina un usuario por su identificador.
   *
   * <p>Antes de borrar se comprueba la regla del último administrador: si el usuario es un
   * administrador disponible y no queda ningún otro, se aborta la operación. Se ejecuta dentro de
   * una transacción.
   *
   * @param userId identificador del usuario a eliminar
   * @throws UserNotFoundException si el usuario no existe
   * @throws LastAdminException si el usuario es el último administrador disponible
   */
  @Override
  @Transactional
  public void deleteUser(Integer userId) {
    UserEntity userEntity = findUserEntityById(userId);

    if (isAvailableAdmin(userEntity) && countAvailableAdminsExcluding(userId) == 0) {
      throw new LastAdminException();
    }

    userRepository.delete(userEntity);
  }

  /**
   * Cambia la contraseña de un usuario verificando previamente la contraseña actual.
   *
   * @param userId identificador del usuario
   * @param currentPassword contraseña actual en texto plano
   * @param newPassword nueva contraseña en texto plano que se codificará antes de guardar
   * @throws UserNotFoundException si el usuario no existe
   * @throws InvalidCurrentPasswordException si la contraseña actual no coincide con la almacenada
   */
  @Override
  public void changePassword(Integer userId, String currentPassword, String newPassword) {
    UserEntity userEntity = findUserEntityById(userId);

    if (!passwordEncoder.matches(currentPassword, userEntity.getPassword())) {
      throw new InvalidCurrentPasswordException();
    }

    userEntity.setPassword(passwordEncoder.encode(newPassword));
    userRepository.save(userEntity);
    log.info("Contraseña actualizada para la cuenta {}", userId);
  }

  /**
   * Recupera la entidad JPA de un usuario o lanza una excepción si no existe.
   *
   * @param userId identificador del usuario
   * @return la entidad de persistencia del usuario
   * @throws UserNotFoundException si no existe ningún usuario con ese identificador
   */
  private UserEntity findUserEntityById(Integer userId) {
    return userRepository.findById(userId).orElseThrow(() -> new UserNotFoundException(userId));
  }

  /**
   * Recupera la entidad JPA de un rol o lanza una excepción si no existe.
   *
   * @param roleId identificador del rol
   * @return la entidad de persistencia del rol
   * @throws RoleNotFoundException si no existe ningún rol con ese identificador
   */
  private RoleEntity findRole(Integer roleId) {
    return roleRepository.findById(roleId).orElseThrow(() -> new RoleNotFoundException(roleId));
  }

  /**
   * Actualiza la contraseña de la entidad solo cuando se recibe un valor no nulo ni vacío.
   *
   * @param userEntity entidad del usuario a modificar
   * @param newPassword nueva contraseña en texto plano, puede ser {@code null} o vacía
   */
  private void updatePasswordIfPresent(UserEntity userEntity, String newPassword) {
    if (newPassword != null && !newPassword.isBlank()) {
      userEntity.setPassword(passwordEncoder.encode(newPassword));
    }
  }

  /**
   * Impide que la operación deje el sistema sin ningún administrador disponible. Solo se comprueba
   * cuando el usuario objetivo es ahora mismo un administrador disponible y va a dejar de serlo.
   *
   * @param currentUser entidad del usuario en su estado actual
   * @param newRole nuevo rol que se va a asignar
   * @param newEnabled nuevo estado de habilitación
   * @param newLocked nuevo estado de bloqueo
   * @throws LastAdminException si el usuario dejaría de ser administrador disponible y es el último
   */
  private void ensureLastAdminRemains(
      UserEntity currentUser, RoleEntity newRole, boolean newEnabled, boolean newLocked) {
    boolean remainsAvailableAdmin = isAdminRole(newRole) && newEnabled && !newLocked;

    if (isAvailableAdmin(currentUser)
        && !remainsAvailableAdmin
        && countAvailableAdminsExcluding(currentUser.getUserId()) == 0) {
      throw new LastAdminException();
    }
  }

  /**
   * Indica si el usuario es un administrador disponible (rol ADMIN, habilitado y no bloqueado).
   *
   * @param userEntity entidad del usuario a evaluar
   * @return {@code true} si el usuario es un administrador disponible
   */
  private boolean isAvailableAdmin(UserEntity userEntity) {
    return isAdminRole(userEntity.getUserRol())
        && Boolean.TRUE.equals(userEntity.getIsEnabled())
        && !Boolean.TRUE.equals(userEntity.getIsLocked());
  }

  /**
   * Comprueba si el rol recibido es el rol de administrador, comparando sin distinguir mayúsculas.
   *
   * @param role entidad del rol a evaluar, puede ser {@code null}
   * @return {@code true} si el rol es {@code ADMIN}
   */
  private boolean isAdminRole(RoleEntity role) {
    return role != null
        && role.getName() != null
        && ADMIN_ROLE_NAME.equalsIgnoreCase(role.getName());
  }

  /**
   * Cuenta los administradores disponibles excluyendo al usuario indicado.
   *
   * @param userId identificador del usuario que se excluye del recuento
   * @return número de administradores disponibles distintos del usuario indicado
   */
  private long countAvailableAdminsExcluding(Integer userId) {
    return userRepository.countAvailableAdminsExcluding(ADMIN_ROLE_NAME, userId);
  }
}
