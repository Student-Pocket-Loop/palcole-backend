package org.vedruna.palcole.application.categories;

import org.vedruna.palcole.domain.model.Category;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;
import org.vedruna.palcole.domain.ports.inbound.categories.SelectAllCategoriesUseCase;
import org.vedruna.palcole.domain.ports.outbound.CategoryStorage;

/**
 * Implementación del caso de uso {@link SelectAllCategoriesUseCase}.
 *
 * <p>Servicio de aplicación que devuelve el listado paginado de categorías delegando la consulta en
 * el puerto de salida {@link CategoryStorage}.
 */
public class SelectAllCategoriesUseCaseImpl implements SelectAllCategoriesUseCase {

  /** Puerto de salida para la persistencia de categorías. */
  private final CategoryStorage categoryStorage;

  /**
   * Construye la implementación del caso de uso.
   *
   * @param categoryStorage puerto de salida para la persistencia de categorías
   */
  public SelectAllCategoriesUseCaseImpl(CategoryStorage categoryStorage) {
    this.categoryStorage = categoryStorage;
  }

  /**
   * {@inheritDoc}
   *
   * <p>Delega el listado paginado en {@link CategoryStorage#selectAllCategories(PageableModel)}.
   *
   * @param pageableModel parámetros de paginación solicitados
   * @return página de categorías
   */
  @Override
  public PageModel<Category> selectAllCategories(PageableModel pageableModel) {
    return categoryStorage.selectAllCategories(pageableModel);
  }
}
