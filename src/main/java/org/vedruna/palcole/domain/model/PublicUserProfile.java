package org.vedruna.palcole.domain.model;

import java.util.List;

/**
 * Modelo de solo lectura que expone la información pública de un usuario.
 *
 * <p>Se utiliza para mostrar el perfil de un usuario a terceros sin revelar datos sensibles como el
 * correo, la contraseña o el estado de la cuenta. Incluye los artículos activos publicados por el
 * usuario. Es una clase inmutable: sus campos se asignan únicamente en el constructor.
 */
public class PublicUserProfile {
  /** Identificador del usuario al que pertenece el perfil. */
  private final Integer userId;

  /** Nombre público del usuario. */
  private final String username;

  /** Centro educativo asociado al usuario. */
  private final String educationalCenter;

  /** Lista inmutable de artículos activos publicados por el usuario. */
  private final List<AcademicItem> activeItems;

  /**
   * Construye el perfil público de un usuario.
   *
   * @param userId identificador del usuario
   * @param username nombre público del usuario
   * @param educationalCenter centro educativo del usuario
   * @param activeItems artículos activos publicados; se copia en una lista inmutable y no puede ser
   *     nula
   */
  public PublicUserProfile(
      Integer userId, String username, String educationalCenter, List<AcademicItem> activeItems) {
    this.userId = userId;
    this.username = username;
    this.educationalCenter = educationalCenter;
    this.activeItems = List.copyOf(activeItems);
  }

  /** Devuelve el identificador del usuario. */
  public Integer getUserId() {
    return userId;
  }

  /** Devuelve el nombre público del usuario. */
  public String getUsername() {
    return username;
  }

  /** Devuelve el centro educativo del usuario. */
  public String getEducationalCenter() {
    return educationalCenter;
  }

  /** Devuelve la lista inmutable de artículos activos del usuario. */
  public List<AcademicItem> getActiveItems() {
    return activeItems;
  }
}
