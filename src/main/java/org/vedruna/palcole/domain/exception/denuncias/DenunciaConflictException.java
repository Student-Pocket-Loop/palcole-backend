package org.vedruna.palcole.domain.exception.denuncias;

import org.vedruna.palcole.domain.exception.ResourceAlreadyExistsException;

public class DenunciaConflictException extends ResourceAlreadyExistsException {

  public DenunciaConflictException(Integer articuloId) {
    super("Ya has denunciado el artículo con id: " + articuloId);
  }
}
