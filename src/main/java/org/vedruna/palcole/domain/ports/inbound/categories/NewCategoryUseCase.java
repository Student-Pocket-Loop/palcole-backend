package org.vedruna.palcole.domain.ports.inbound.categories;

import org.vedruna.palcole.domain.model.Category;

/**
 * Puerto de entrada para crear una nueva categoría.
 *
 * <p>Define el caso de uso que implementa la capa de aplicación y que registra una categoría con su
 * nombre para poder clasificar artículos académicos y promociones.
 */
public interface NewCategoryUseCase {
  /**
   * Crea una categoría a partir de los datos recibidos.
   *
   * @param newCategory datos de la categoría que se desea crear, con al menos su nombre
   * @return la categoría persistida, con su identificador asignado
   */
  Category newCategory(Category newCategory);
}
