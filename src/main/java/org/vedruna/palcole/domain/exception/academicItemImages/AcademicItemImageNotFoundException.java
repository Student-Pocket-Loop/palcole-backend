package org.vedruna.palcole.domain.exception.academicItemImages;

import org.vedruna.palcole.domain.exception.ResourceNotFoundException;

/**
 * Excepción de dominio que indica que la imagen de artículo solicitada no existe.
 *
 * <p>Se lanza cuando se busca una imagen por su identificador y no hay ningún registro asociado.
 */
public class AcademicItemImageNotFoundException extends ResourceNotFoundException {

  /**
   * Crea la excepción para la imagen indicada.
   *
   * @param imageId identificador de la imagen que no se ha encontrado
   */
  public AcademicItemImageNotFoundException(Integer imageId) {
    super("No se encuentra la imagen del artículo con id: " + imageId);
  }
}
