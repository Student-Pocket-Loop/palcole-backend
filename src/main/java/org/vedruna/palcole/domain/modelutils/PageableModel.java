package org.vedruna.palcole.domain.modelutils;

import java.util.Objects;

/**
 * Modelo que encapsula los parámetros de una petición de paginación.
 *
 * <p>Indica qué página se solicita, cuántos elementos debe contener y el criterio de ordenación
 * aplicado. Es una clase mutable independiente de cualquier framework de persistencia.
 */
public class PageableModel {
  /** El número de página solicitado, empezando por cero. */
  private int page;

  /** La cantidad de elementos por página deseada. */
  private int size;

  /** La propiedad de ordenamiento. */
  private String sort;

  /** Construye una paginación vacía. */
  public PageableModel() {}

  /**
   * Construye una paginación con sus parámetros.
   *
   * @param page número de página solicitado, empezando por cero
   * @param size cantidad de elementos por página
   * @param sort propiedad de ordenamiento
   */
  public PageableModel(int page, int size, String sort) {
    this.page = page;
    this.size = size;
    this.sort = sort;
  }

  /** Devuelve el número de página solicitado. */
  public int getPage() {
    return page;
  }

  /** Establece el número de página solicitado. */
  public void setPage(int page) {
    this.page = page;
  }

  /** Devuelve la cantidad de elementos por página. */
  public int getSize() {
    return size;
  }

  /** Establece la cantidad de elementos por página. */
  public void setSize(int size) {
    this.size = size;
  }

  /** Devuelve la propiedad de ordenamiento. */
  public String getSort() {
    return sort;
  }

  /** Establece la propiedad de ordenamiento. */
  public void setSort(String sort) {
    this.sort = sort;
  }

  /**
   * Compara esta paginación con otro objeto comprobando que coincidan el número de página, el
   * tamaño y el criterio de ordenación.
   *
   * @param o objeto con el que se compara
   * @return {@code true} si ambas paginaciones son equivalentes; {@code false} en caso contrario
   */
  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;
    PageableModel that = (PageableModel) o;
    return page == that.page && size == that.size && Objects.equals(sort, that.sort);
  }

  /**
   * Calcula un código hash coherente con {@link #equals(Object)} a partir de los parámetros de
   * paginación.
   *
   * @return el código hash de la paginación
   */
  @Override
  public int hashCode() {
    return Objects.hash(page, size, sort);
  }
}
