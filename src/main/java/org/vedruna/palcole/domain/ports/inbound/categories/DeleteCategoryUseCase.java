package org.vedruna.palcole.domain.ports.inbound.categories;

/**
 * Puerto de entrada para eliminar una categoría del catálogo.
 *
 * <p>Define el caso de uso que implementa la capa de aplicación y que retira la categoría indicada,
 * de modo que deja de estar disponible para clasificar artículos y promociones.
 */
public interface DeleteCategoryUseCase {
  /**
   * Elimina la categoría identificada por {@code categoryId}.
   *
   * @param categoryId identificador de la categoría que se desea eliminar
   * @throws org.vedruna.palcole.domain.exception.categories.CategoryNotFoundException si no existe
   *     una categoría con ese identificador
   */
  void deleteCategory(Integer categoryId);
}
