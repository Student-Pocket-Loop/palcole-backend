package org.vedruna.palcole.domain.model;

import java.util.Objects;

/**
 * Entidad de dominio que representa un rol o perfil de acceso del sistema.
 *
 * <p>Cada rol se identifica por un nombre único y se asigna a los usuarios para determinar sus
 * permisos. Es una clase mutable sin dependencias de framework.
 */
public class Role {
  /** Identificador único del rol; es nulo mientras la entidad no se ha persistido. */
  private Integer roleId;

  /** Nombre del rol, que debe ser único en el sistema. */
  private String name;

  /** Construye un rol vacío. */
  public Role() {}

  /** Devuelve el identificador único del rol. */
  public Integer getRoleId() {
    return roleId;
  }

  /** Establece el identificador único del rol. */
  public void setRoleId(Integer roleId) {
    this.roleId = roleId;
  }

  /** Devuelve el nombre del rol. */
  public String getName() {
    return name;
  }

  /** Establece el nombre del rol. */
  public void setName(String name) {
    this.name = name;
  }

  /**
   * Compara este rol con otro objeto comprobando que sean del mismo tipo y que coincidan su
   * identificador y su nombre.
   *
   * @param o objeto con el que se compara
   * @return {@code true} si ambos roles son equivalentes; {@code false} en caso contrario
   */
  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;
    Role role = (Role) o;
    return Objects.equals(roleId, role.roleId) && Objects.equals(name, role.name);
  }

  /**
   * Calcula un código hash coherente con {@link #equals(Object)} a partir del identificador y el
   * nombre del rol.
   *
   * @return el código hash del rol
   */
  @Override
  public int hashCode() {
    return Objects.hash(roleId, name);
  }
}
