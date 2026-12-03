package org.vedruna.palcole.domain.exception.academicItemImages;

import org.vedruna.palcole.domain.exception.ResourceNotFoundException;

public class AcademicItemImageNotFoundException extends ResourceNotFoundException {

  public AcademicItemImageNotFoundException(Integer imageId) {
    super("No se encuentra la imagen del artículo con id: " + imageId);
  }
}
