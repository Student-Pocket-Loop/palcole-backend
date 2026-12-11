package org.vedruna.palcole.infrastructure;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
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
 * Adaptador de salida de los usuarios. Reutiliza la {@link UserEntity} y el {@link UserRepository}
 * de la capa persistance. Es el único sitio donde se codifica la contraseña antes de guardarla.
 */
@Component
@AllArgsConstructor
public class UserStorageImpl implements UserStorage {

  private static final String ADMIN_ROLE_NAME = "ADMIN";
  private static final String DEFAULT_EDUCATIONAL_CENTER = "Santa Joaquina de Vedruna";

  private final UserRepository userRepository;
  private final RoleRepository roleRepository;
  private final UserOutConverter userOutConverter;
  private final PasswordEncoder passwordEncoder;

  @Override
  public PageModel<User> selectAllUsers(PageableModel pageableModel) {
    Pageable pageable = userOutConverter.toPageable(pageableModel);
    Page<UserEntity> userPage = userRepository.findAll(pageable);
    return userOutConverter.toUserPageModel(userPage);
  }

  @Override
  public User findUserById(Integer userId) {
    return userOutConverter.toDomain(findUserEntityById(userId));
  }

  /**
   * Actualiza únicamente los datos que el propio usuario puede modificar (nombre, email y
   * contraseña). Nunca toca el rol, el estado de la cuenta ni las fechas.
   */
  @Override
  @Transactional
  public User updateUser(Integer userId, User newUser) {
    UserEntity userEntity = findUserEntityById(userId);

    userEntity.setUsername(newUser.getUsername());
    userEntity.setEmail(newUser.getEmail());
    updatePasswordIfPresent(userEntity, newUser.getPassword());

    return userOutConverter.toDomain(userRepository.save(userEntity));
  }

  /**
   * Actualización administrativa completa. Solo modifica los campos editables desde el panel de
   * administración; la fecha de creación y las fechas de expiración se conservan.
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

    return userOutConverter.toDomain(userRepository.save(userEntity));
  }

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

  @Override
  @Transactional
  public void deleteUser(Integer userId) {
    UserEntity userEntity = findUserEntityById(userId);

    if (isAvailableAdmin(userEntity) && countAvailableAdminsExcluding(userId) == 0) {
      throw new LastAdminException();
    }

    userRepository.delete(userEntity);
  }

  @Override
  public void changePassword(Integer userId, String currentPassword, String newPassword) {
    UserEntity userEntity = findUserEntityById(userId);

    if (!passwordEncoder.matches(currentPassword, userEntity.getPassword())) {
      throw new InvalidCurrentPasswordException();
    }

    userEntity.setPassword(passwordEncoder.encode(newPassword));
    userRepository.save(userEntity);
  }

  private UserEntity findUserEntityById(Integer userId) {
    return userRepository.findById(userId).orElseThrow(() -> new UserNotFoundException(userId));
  }

  private RoleEntity findRole(Integer roleId) {
    return roleRepository.findById(roleId).orElseThrow(() -> new RoleNotFoundException(roleId));
  }

  private void updatePasswordIfPresent(UserEntity userEntity, String newPassword) {
    if (newPassword != null && !newPassword.isBlank()) {
      userEntity.setPassword(passwordEncoder.encode(newPassword));
    }
  }

  /**
   * Impide que la operación deje el sistema sin ningún administrador disponible. Solo se comprueba
   * cuando el usuario objetivo es ahora mismo un administrador disponible y va a dejar de serlo.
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

  private boolean isAvailableAdmin(UserEntity userEntity) {
    return isAdminRole(userEntity.getUserRol())
        && Boolean.TRUE.equals(userEntity.getIsEnabled())
        && !Boolean.TRUE.equals(userEntity.getIsLocked());
  }

  private boolean isAdminRole(RoleEntity role) {
    return role != null
        && role.getName() != null
        && ADMIN_ROLE_NAME.equalsIgnoreCase(role.getName());
  }

  private long countAvailableAdminsExcluding(Integer userId) {
    return userRepository.countAvailableAdminsExcluding(ADMIN_ROLE_NAME, userId);
  }
}
