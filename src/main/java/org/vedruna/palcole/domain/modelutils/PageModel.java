package org.vedruna.palcole.domain.modelutils;

import java.io.Serializable;
import java.util.List;
import java.util.Objects;

/**
 * Modelo genérico para representar una página de resultados con metadatos de paginación.
 *
 * @param <T> el tipo de contenido de la página
 */
public class PageModel<T> implements Serializable {

  /** Identificador de versión para la serialización de la clase. */
  private static final long serialVersionUID = 1L;

  /** El listado de elementos contenidos en la página actual. */
  private List<T> content;

  /** El número total de elementos existentes en todas las páginas. */
  private long totalElements;

  /** El número total de páginas generadas según el tamaño solicitado. */
  private int totalPages;

  /** El número de elementos presentes específicamente en esta página. */
  private int numberOfElements;

  /** El tamaño máximo de elementos solicitado por página. */
  private int size;

  /** El índice de la página actual, empezando por cero. */
  private int number;

  /** Construye una página vacía. */
  public PageModel() {}

  /**
   * Construye una página con su contenido y sus metadatos de paginación.
   *
   * @param content elementos contenidos en la página
   * @param totalElements número total de elementos de todas las páginas
   * @param totalPages número total de páginas
   * @param numberOfElements número de elementos de esta página
   * @param size tamaño máximo de página solicitado
   * @param number índice de la página actual, empezando por cero
   */
  public PageModel(
      List<T> content,
      long totalElements,
      int totalPages,
      int numberOfElements,
      int size,
      int number) {
    this.content = content;
    this.totalElements = totalElements;
    this.totalPages = totalPages;
    this.numberOfElements = numberOfElements;
    this.size = size;
    this.number = number;
  }

  /** Devuelve los elementos de la página actual. */
  public List<T> getContent() {
    return content;
  }

  /** Establece los elementos de la página actual. */
  public void setContent(List<T> content) {
    this.content = content;
  }

  /** Devuelve el número total de elementos de todas las páginas. */
  public long getTotalElements() {
    return totalElements;
  }

  /** Establece el número total de elementos de todas las páginas. */
  public void setTotalElements(long totalElements) {
    this.totalElements = totalElements;
  }

  /** Devuelve el número total de páginas. */
  public int getTotalPages() {
    return totalPages;
  }

  /** Establece el número total de páginas. */
  public void setTotalPages(int totalPages) {
    this.totalPages = totalPages;
  }

  /** Devuelve el número de elementos de esta página. */
  public int getNumberOfElements() {
    return numberOfElements;
  }

  /** Establece el número de elementos de esta página. */
  public void setNumberOfElements(int numberOfElements) {
    this.numberOfElements = numberOfElements;
  }

  /** Devuelve el tamaño máximo de página solicitado. */
  public int getSize() {
    return size;
  }

  /** Establece el tamaño máximo de página solicitado. */
  public void setSize(int size) {
    this.size = size;
  }

  /** Devuelve el índice de la página actual. */
  public int getNumber() {
    return number;
  }

  /** Establece el índice de la página actual. */
  public void setNumber(int number) {
    this.number = number;
  }

  /**
   * Compara esta página con otro objeto comprobando que sean del mismo tipo y que coincidan su
   * contenido y todos los metadatos de paginación.
   *
   * @param o objeto con el que se compara
   * @return {@code true} si ambas páginas son equivalentes; {@code false} en caso contrario
   */
  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;
    PageModel<?> pageModel = (PageModel<?>) o;
    return totalElements == pageModel.totalElements
        && totalPages == pageModel.totalPages
        && numberOfElements == pageModel.numberOfElements
        && size == pageModel.size
        && number == pageModel.number
        && Objects.equals(content, pageModel.content);
  }

  /**
   * Calcula un código hash coherente con {@link #equals(Object)} a partir del contenido y los
   * metadatos de paginación.
   *
   * @return el código hash de la página
   */
  @Override
  public int hashCode() {
    return Objects.hash(content, totalElements, totalPages, numberOfElements, size, number);
  }
}
