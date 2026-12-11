package org.vedruna.palcole.domain.model;

import java.util.Objects;

/**
 * Entidad de dominio que representa una categoría de clasificación de artículos y promociones.
 *
 * <p>Cada categoría se identifica por un nombre y agrupa los elementos del mercado que comparten
 * una misma temática. Es una clase mutable sin dependencias de framework.
 */
public class Category {
  /** Identificador único de la categoría; nulo mientras no se ha persistido. */
  private Integer categoryId;

  /** Nombre de la categoría. */
  private String name;

  /** Construye una categoría vacía. */
  public Category() {}

  /** Devuelve el identificador único de la categoría. */
  public Integer getCategoryId() {
    return categoryId;
  }

  /** Establece el identificador único de la categoría. */
  public void setCategoryId(Integer categoryId) {
    this.categoryId = categoryId;
  }

  /** Devuelve el nombre de la categoría. */
  public String getName() {
    return name;
  }

  /** Establece el nombre de la categoría. */
  public void setName(String name) {
    this.name = name;
  }

  /**
   * Compara esta categoría con otro objeto comprobando que sean del mismo tipo y que coincidan su
   * identificador y su nombre.
   *
   * @param o objeto con el que se compara
   * @return {@code true} si ambas categorías son equivalentes; {@code false} en caso contrario
   */
  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;
    Category that = (Category) o;
    return Objects.equals(categoryId, that.categoryId) && Objects.equals(name, that.name);
  }

  /**
   * Calcula un código hash coherente con {@link #equals(Object)} a partir del identificador y el
   * nombre de la categoría.
   *
   * @return el código hash de la categoría
   */
  @Override
  public int hashCode() {
    return Objects.hash(categoryId, name);
  }
}
