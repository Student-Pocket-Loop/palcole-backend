package org.vedruna.palcole.application.categories;

import org.vedruna.palcole.domain.model.Category;
import org.vedruna.palcole.domain.ports.inbound.categories.UpdateCategoryUseCase;
import org.vedruna.palcole.domain.ports.outbound.CategoryStorage;

/**
 * Implementación del caso de uso {@link UpdateCategoryUseCase}.
 *
 * <p>Servicio de aplicación que actualiza una categoría existente. La persistencia se delega en el
 * puerto de salida {@link CategoryStorage}.
 */
public class UpdateCategoryUseCaseImpl implements UpdateCategoryUseCase {

  /** Puerto de salida para la persistencia de categorías. */
  private final CategoryStorage categoryStorage;

  /**
   * Construye la implementación del caso de uso.
   *
   * @param categoryStorage puerto de salida para la persistencia de categorías
   */
  public UpdateCategoryUseCaseImpl(CategoryStorage categoryStorage) {
    this.categoryStorage = categoryStorage;
  }

  /**
   * {@inheritDoc}
   *
   * <p>Delega en {@link CategoryStorage#updateCategory(Integer, Category)}.
   *
   * @param categoryId identificador de la categoría a actualizar
   * @param newCategory datos nuevos de la categoría
   * @return la categoría actualizada
   */
  @Override
  public Category updateCategory(Integer categoryId, Category newCategory) {
    return categoryStorage.updateCategory(categoryId, newCategory);
  }
}
