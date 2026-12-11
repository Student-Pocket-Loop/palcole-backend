package org.vedruna.palcole.infrastructure.adapters.inbound.converter;

import java.io.IOException;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import org.vedruna.palcole.domain.model.AcademicItemImageUpload;

/**
 * Converter del adaptador de entrada que transforma los ficheros multipart de imagen en el modelo
 * de dominio {@link AcademicItemImageUpload}.
 *
 * <p>Se registra como componente de Spring y se apoya en {@link MultipartFile} para leer el
 * contenido binario y el tipo MIME de cada imagen antes de enviarla al caso de uso.
 */
@Component
public class AcademicItemImageUploadConverter {

  /**
   * Convierte un fichero subido en el modelo de subida de imagen del dominio.
   *
   * @param image fichero multipart recibido en la petición
   * @return la imagen de dominio con sus bytes y tipo de contenido
   * @throws IllegalStateException si no se puede leer el contenido del fichero
   */
  public AcademicItemImageUpload toUpload(MultipartFile image) {
    try {
      return new AcademicItemImageUpload(image.getBytes(), image.getContentType());
    } catch (IOException exception) {
      throw new IllegalStateException("No se pudo leer el archivo de imagen", exception);
    }
  }
}
