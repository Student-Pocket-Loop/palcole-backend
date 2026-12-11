package org.vedruna.palcole.domain.ports.inbound.categories;

import org.vedruna.palcole.domain.model.Category;

/**
 * Puerto de entrada para modificar los datos de una categoría existente.
 *
 * <p>Define el caso de uso que implementa la capa de aplicación y que actualiza la categoría
 * indicada sin cambiar su identificador.
 */
public interface UpdateCategoryUseCase {
  /**
   * Actualiza la categoría {@code categoryId} con los datos recibidos.
   *
   * @param categoryId identificador de la categoría que se desea modificar
   * @param newCategory nuevos datos de la categoría, en particular su nombre
   * @return la categoría actualizada tal y como queda almacenada
   * @throws org.vedruna.palcole.domain.exception.categories.CategoryNotFoundException si no existe
   *     una categoría con ese identificador
   */
  Category updateCategory(Integer categoryId, Category newCategory);
}
