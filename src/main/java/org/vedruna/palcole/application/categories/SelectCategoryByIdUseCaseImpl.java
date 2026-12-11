package org.vedruna.palcole.application.categories;

import org.vedruna.palcole.domain.model.Category;
import org.vedruna.palcole.domain.ports.inbound.categories.SelectCategoryByIdUseCase;
import org.vedruna.palcole.domain.ports.outbound.CategoryStorage;

/**
 * Implementación del caso de uso {@link SelectCategoryByIdUseCase}.
 *
 * <p>Servicio de aplicación que recupera una categoría por su identificador delegando la consulta
 * en el puerto de salida {@link CategoryStorage}.
 */
public class SelectCategoryByIdUseCaseImpl implements SelectCategoryByIdUseCase {

  /** Puerto de salida para la persistencia de categorías. */
  private final CategoryStorage categoryStorage;

  /**
   * Construye la implementación del caso de uso.
   *
   * @param categoryStorage puerto de salida para la persistencia de categorías
   */
  public SelectCategoryByIdUseCaseImpl(CategoryStorage categoryStorage) {
    this.categoryStorage = categoryStorage;
  }

  /**
   * {@inheritDoc}
   *
   * <p>Consulta la categoría mediante {@link CategoryStorage#findCategoryById(Integer)}.
   *
   * @param categoryId identificador de la categoría
   * @return la categoría encontrada
   */
  @Override
  public Category selectCategoryById(Integer categoryId) {
    return categoryStorage.findCategoryById(categoryId);
  }
}
