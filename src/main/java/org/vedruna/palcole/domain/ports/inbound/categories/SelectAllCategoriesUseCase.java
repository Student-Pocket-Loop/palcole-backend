package org.vedruna.palcole.domain.ports.inbound.categories;

import org.vedruna.palcole.domain.model.Category;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;

/**
 * Puerto de entrada para listar todas las categorías de forma paginada.
 *
 * <p>Define el caso de uso que implementa la capa de aplicación y que permite recorrer el conjunto
 * de categorías disponibles para construir selectores y filtros en los adaptadores de entrada.
 */
public interface SelectAllCategoriesUseCase {
  /**
   * Obtiene una página de categorías.
   *
   * @param pageableModel número de página, tamaño y criterio de ordenación solicitados
   * @return la página de categorías junto con sus metadatos de paginación
   */
  PageModel<Category> selectAllCategories(PageableModel pageableModel);
}
