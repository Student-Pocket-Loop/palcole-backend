package org.vedruna.palcole.domain.ports.outbound;

import org.vedruna.palcole.domain.model.Category;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;

/** Puerto de salida para el almacenamiento y consulta de categorías. */
public interface CategoryStorage {

  /**
   * Obtiene una página con todas las categorías.
   *
   * @param pageableModel configuración de paginación y ordenación.
   * @return página de categorías.
   */
  PageModel<Category> selectAllCategories(PageableModel pageableModel);

  /**
   * Busca una categoría por su identificador.
   *
   * @param categoryId identificador de la categoría.
   * @return la categoría encontrada.
   */
  Category findCategoryById(Integer categoryId);

  /**
   * Actualiza una categoría existente.
   *
   * @param categoryId identificador de la categoría a actualizar.
   * @param newCategory nuevos datos de la categoría.
   * @return la categoría actualizada.
   */
  Category updateCategory(Integer categoryId, Category newCategory);

  /**
   * Registra una nueva categoría.
   *
   * @param newCategory datos de la categoría a crear.
   * @return la categoría creada.
   */
  Category insertCategory(Category newCategory);

  /**
   * Elimina una categoría por su identificador.
   *
   * @param categoryId identificador de la categoría a eliminar.
   */
  void deleteCategory(Integer categoryId);
}
