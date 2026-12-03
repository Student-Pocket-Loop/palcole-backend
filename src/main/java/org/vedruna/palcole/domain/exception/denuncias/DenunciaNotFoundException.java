package org.vedruna.palcole.domain.exception.denuncias;

import org.vedruna.palcole.domain.exception.ResourceNotFoundException;

public class DenunciaNotFoundException extends ResourceNotFoundException {

  public DenunciaNotFoundException(Integer denunciaId) {
    super("No se encuentra la denuncia con id: " + denunciaId);
  }
}
