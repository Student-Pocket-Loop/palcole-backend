package org.vedruna.palcole.domain.exception.academicItems;

import org.vedruna.palcole.domain.exception.ResourceNotFoundException;

/**
 * Excepción de dominio que indica que el artículo académico solicitado no existe.
 *
 * <p>Se lanza cuando se busca un artículo por su identificador y no hay ningún registro asociado.
 */
public class AcademicItemNotFoundException extends ResourceNotFoundException {

  /**
   * Crea la excepción para el artículo indicado.
   *
   * @param itemId identificador del artículo que no se ha encontrado
   */
  public AcademicItemNotFoundException(Integer itemId) {
    super("No se encuentra el artículo con id: " + itemId);
  }
}
