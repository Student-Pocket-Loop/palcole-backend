package org.vedruna.palcole.infrastructure.adapters.inbound.converter;

import java.io.IOException;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.web.multipart.MultipartFile;
import org.vedruna.palcole.domain.exception.academicItemImages.AcademicItemImageStorageException;
import org.vedruna.palcole.domain.model.AcademicItemImageUpload;

/**
 * Converter del adaptador de entrada que transforma los ficheros multipart de imagen en el modelo
 * de dominio {@link AcademicItemImageUpload}.
 *
 * <p>Se registra como componente de Spring y se apoya en {@link MultipartFile} para leer el
 * contenido binario y el tipo MIME de cada imagen antes de enviarla al caso de uso.
 */
@Mapper(componentModel = "spring")
public interface AcademicItemImageUploadConverter {

  /**
   * Convierte un fichero subido en el modelo de subida de imagen del dominio.
   *
   * @param image fichero multipart recibido en la petición
   * @return la imagen de dominio con sus bytes y tipo de contenido
   * @throws AcademicItemImageStorageException si no se puede leer el contenido del fichero
   */
  @Mapping(target = "content", expression = "java(readContent(image))")
  AcademicItemImageUpload toUpload(MultipartFile image);

  /**
   * Lee los bytes de la parte multipart antes de que MapStruct construya el modelo.
   *
   * @param image fichero recibido
   * @return contenido binario del fichero
   */
  default byte[] readContent(MultipartFile image) {
    try {
      return image.getBytes();
    } catch (IOException exception) {
      throw new AcademicItemImageStorageException(
          "No se pudo leer el archivo de imagen", exception);
    }
  }
}
