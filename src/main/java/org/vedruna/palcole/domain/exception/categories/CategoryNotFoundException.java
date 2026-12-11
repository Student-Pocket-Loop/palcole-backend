package org.vedruna.palcole.domain.exception.categories;

import org.vedruna.palcole.domain.exception.ResourceNotFoundException;

/**
 * Excepción de dominio que indica que la categoría solicitada no existe.
 *
 * <p>Se lanza cuando se busca una categoría por su identificador y no hay registro asociado.
 */
public class CategoryNotFoundException extends ResourceNotFoundException {

  /**
   * Crea la excepción para la categoría indicada.
   *
   * @param categoryId identificador de la categoría que no se ha encontrado
   */
  public CategoryNotFoundException(Integer categoryId) {
    super("No se encuentra la categoría con id: " + categoryId);
  }
}
