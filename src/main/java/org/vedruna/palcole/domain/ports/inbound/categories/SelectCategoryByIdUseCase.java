package org.vedruna.palcole.domain.ports.inbound.categories;

import org.vedruna.palcole.domain.model.Category;

/**
 * Puerto de entrada para consultar una categoría por su identificador.
 *
 * <p>Define el caso de uso que implementa la capa de aplicación y que recupera los datos de una
 * categoría concreta para su consulta o para validarla antes de asociarla a otros recursos.
 */
public interface SelectCategoryByIdUseCase {
  /**
   * Recupera la categoría identificada por {@code categoryId}.
   *
   * @param categoryId identificador de la categoría que se desea consultar
   * @return la categoría encontrada con su identificador y su nombre
   * @throws org.vedruna.palcole.domain.exception.categories.CategoryNotFoundException si no existe
   *     una categoría con ese identificador
   */
  Category selectCategoryById(Integer categoryId);
}
