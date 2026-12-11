package org.vedruna.palcole.application.categories;

import org.vedruna.palcole.domain.ports.inbound.categories.DeleteCategoryUseCase;
import org.vedruna.palcole.domain.ports.outbound.CategoryStorage;

/**
 * Implementación del caso de uso {@link DeleteCategoryUseCase}.
 *
 * <p>Servicio de aplicación que elimina una categoría. El borrado efectivo y la comprobación de
 * dependencias se delegan en el puerto de salida {@link CategoryStorage}.
 */
public class DeleteCategoryUseCaseImpl implements DeleteCategoryUseCase {

  /** Puerto de salida para la persistencia de categorías. */
  private final CategoryStorage categoryStorage;

  /**
   * Construye la implementación del caso de uso.
   *
   * @param categoryStorage puerto de salida para la persistencia de categorías
   */
  public DeleteCategoryUseCaseImpl(CategoryStorage categoryStorage) {
    this.categoryStorage = categoryStorage;
  }

  /**
   * {@inheritDoc}
   *
   * <p>Invoca {@link CategoryStorage#deleteCategory(Integer)}.
   *
   * @param categoryId identificador de la categoría a eliminar
   */
  @Override
  public void deleteCategory(Integer categoryId) {
    categoryStorage.deleteCategory(categoryId);
  }
}
