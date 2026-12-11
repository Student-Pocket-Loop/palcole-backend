package org.vedruna.palcole.application.categories;

import org.vedruna.palcole.domain.model.Category;
import org.vedruna.palcole.domain.ports.inbound.categories.NewCategoryUseCase;
import org.vedruna.palcole.domain.ports.outbound.CategoryStorage;

/**
 * Implementación del caso de uso {@link NewCategoryUseCase}.
 *
 * <p>Servicio de aplicación encargado del alta de categorías. La inserción y la detección de
 * nombres duplicados se delegan en el puerto de salida {@link CategoryStorage}.
 */
public class NewCategoryUseCaseImpl implements NewCategoryUseCase {

  /** Puerto de salida para la persistencia de categorías. */
  private final CategoryStorage categoryStorage;

  /**
   * Construye la implementación del caso de uso.
   *
   * @param categoryStorage puerto de salida para la persistencia de categorías
   */
  public NewCategoryUseCaseImpl(CategoryStorage categoryStorage) {
    this.categoryStorage = categoryStorage;
  }

  /**
   * {@inheritDoc}
   *
   * <p>Delega la inserción en {@link CategoryStorage#insertCategory(Category)}.
   *
   * @param newCategory datos de la categoría a crear
   * @return la categoría persistida
   */
  @Override
  public Category newCategory(Category newCategory) {
    return categoryStorage.insertCategory(newCategory);
  }
}
