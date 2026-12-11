package org.vedruna.palcole.domain.model;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Entidad de dominio que representa una cuenta de usuario del sistema.
 *
 * <p>Agrupa los datos de identificación y autenticación de la persona (nombre de usuario, correo y
 * contraseña), el centro educativo al que pertenece, el rol asignado y los indicadores de vigencia
 * de la cuenta: bloqueo, habilitación y fechas de expiración de la cuenta y de las credenciales.
 *
 * <p>Es una clase mutable y sin dependencias de framework, por lo que puede utilizarse tanto en los
 * casos de uso como en los adaptadores de persistencia.
 */
public class User {
  /** Identificador único del usuario; es nulo mientras la entidad no se ha persistido. */
  private Integer userId;

  /** Identificador del rol asignado al usuario. */
  private Integer rolesRoleId;

  /** Nombre de usuario único con el que se identifica la cuenta. */
  private String username;

  /** Dirección de correo electrónico asociada a la cuenta. */
  private String email;

  /** Contraseña de la cuenta, almacenada preferentemente en forma cifrada. */
  private String password;

  /** Nombre del centro educativo al que pertenece el usuario. */
  private String educationalCenter = "Santa Joaquina de Vedruna";

  /** Fecha y hora de creación de la cuenta; se inicializa al construir el objeto. */
  private LocalDateTime createDate = LocalDateTime.now();

  /** Fecha y hora en las que la cuenta deja de ser válida; nula si no caduca. */
  private LocalDateTime accountExpirationDate;

  /** Indica si la cuenta está bloqueada; por defecto es {@code false}. */
  private Boolean isLocked = false;

  /** Fecha y hora en las que caducan las credenciales del usuario. */
  private LocalDateTime credentialsExpirationDate;

  /** Indica si la cuenta está habilitada; por defecto es {@code true}. */
  private Boolean isEnabled = true;

  /** Construye un usuario vacío con los valores por defecto de centro, fecha y estado. */
  public User() {}

  /** Devuelve el identificador único del usuario. */
  public Integer getUserId() {
    return userId;
  }

  /** Establece el identificador único del usuario. */
  public void setUserId(Integer userId) {
    this.userId = userId;
  }

  /** Devuelve el identificador del rol asignado al usuario. */
  public Integer getRolesRoleId() {
    return rolesRoleId;
  }

  /** Establece el identificador del rol asignado al usuario. */
  public void setRolesRoleId(Integer rolesRoleId) {
    this.rolesRoleId = rolesRoleId;
  }

  /** Devuelve el nombre de usuario de la cuenta. */
  public String getUsername() {
    return username;
  }

  /** Establece el nombre de usuario de la cuenta. */
  public void setUsername(String username) {
    this.username = username;
  }

  /** Devuelve la dirección de correo electrónico de la cuenta. */
  public String getEmail() {
    return email;
  }

  /** Establece la dirección de correo electrónico de la cuenta. */
  public void setEmail(String email) {
    this.email = email;
  }

  /** Devuelve la contraseña almacenada para la cuenta. */
  public String getPassword() {
    return password;
  }

  /** Establece la contraseña de la cuenta. */
  public void setPassword(String password) {
    this.password = password;
  }

  /** Devuelve el nombre del centro educativo del usuario. */
  public String getEducationalCenter() {
    return educationalCenter;
  }

  /** Establece el nombre del centro educativo del usuario. */
  public void setEducationalCenter(String educationalCenter) {
    this.educationalCenter = educationalCenter;
  }

  /** Devuelve la fecha y hora de creación de la cuenta. */
  public LocalDateTime getCreateDate() {
    return createDate;
  }

  /** Establece la fecha y hora de creación de la cuenta. */
  public void setCreateDate(LocalDateTime createDate) {
    this.createDate = createDate;
  }

  /** Devuelve la fecha y hora de expiración de la cuenta. */
  public LocalDateTime getAccountExpirationDate() {
    return accountExpirationDate;
  }

  /** Establece la fecha y hora de expiración de la cuenta. */
  public void setAccountExpirationDate(LocalDateTime accountExpirationDate) {
    this.accountExpirationDate = accountExpirationDate;
  }

  /** Indica si la cuenta está bloqueada. */
  public boolean getIsLocked() {
    return isLocked;
  }

  /** Establece si la cuenta está bloqueada. */
  public void setIsLocked(boolean locked) {
    isLocked = locked;
  }

  /** Devuelve la fecha y hora de expiración de las credenciales. */
  public LocalDateTime getCredentialsExpirationDate() {
    return credentialsExpirationDate;
  }

  /** Establece la fecha y hora de expiración de las credenciales. */
  public void setCredentialsExpirationDate(LocalDateTime credentialsExpirationDate) {
    this.credentialsExpirationDate = credentialsExpirationDate;
  }

  /** Indica si la cuenta está habilitada. */
  public boolean getIsEnabled() {
    return isEnabled;
  }

  /** Establece si la cuenta está habilitada. */
  public void setIsEnabled(boolean enabled) {
    isEnabled = enabled;
  }

  /**
   * Compara esta cuenta con otro objeto comprobando que sean del mismo tipo y que todos sus campos
   * coincidan.
   *
   * @param o objeto con el que se compara
   * @return {@code true} si ambos usuarios son equivalentes; {@code false} en caso contrario
   */
  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;
    User user = (User) o;
    return isLocked == user.isLocked
        && isEnabled == user.isEnabled
        && Objects.equals(userId, user.userId)
        && Objects.equals(rolesRoleId, user.rolesRoleId)
        && Objects.equals(username, user.username)
        && Objects.equals(email, user.email)
        && Objects.equals(password, user.password)
        && Objects.equals(educationalCenter, user.educationalCenter)
        && Objects.equals(createDate, user.createDate)
        && Objects.equals(accountExpirationDate, user.accountExpirationDate)
        && Objects.equals(credentialsExpirationDate, user.credentialsExpirationDate);
  }

  /**
   * Calcula un código hash coherente con {@link #equals(Object)} a partir de todos los campos del
   * usuario.
   *
   * @return el código hash del usuario
   */
  @Override
  public int hashCode() {
    return Objects.hash(
        userId,
        rolesRoleId,
        username,
        email,
        password,
        educationalCenter,
        createDate,
        accountExpirationDate,
        isLocked,
        credentialsExpirationDate,
        isEnabled);
  }
}
