package org.vedruna.palcole.infrastructure.adapters.inbound.converter;

import java.io.IOException;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import org.vedruna.palcole.domain.model.AcademicItemImageUpload;

@Component
public class AcademicItemImageUploadConverter {

  public AcademicItemImageUpload toUpload(MultipartFile image) {
    try {
      return new AcademicItemImageUpload(image.getBytes(), image.getContentType());
    } catch (IOException exception) {
      throw new IllegalStateException("No se pudo leer el archivo de imagen", exception);
    }
  }
}
