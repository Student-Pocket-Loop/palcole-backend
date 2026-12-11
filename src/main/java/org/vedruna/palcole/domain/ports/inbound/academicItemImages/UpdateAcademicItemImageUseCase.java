package org.vedruna.palcole.domain.ports.inbound.academicItemImages;

import org.vedruna.palcole.domain.model.AcademicItemImage;
import org.vedruna.palcole.domain.model.AcademicItemImageUpload;

/**
 * Puerto de entrada para reemplazar el contenido de una imagen de un artículo académico.
 *
 * <p>Define el caso de uso que implementa la capa de aplicación y que sustituye el fichero asociado
 * a una imagen existente, manteniendo su vínculo con el artículo y su posición en la galería.
 */
public interface UpdateAcademicItemImageUseCase {
  /**
   * Sustituye el contenido de la imagen {@code imageId} del artículo {@code itemId}.
   *
   * @param itemId identificador del artículo al que pertenece la imagen
   * @param imageId identificador de la imagen que se desea actualizar
   * @param imageUpload nuevo contenido y tipo MIME del fichero de imagen
   * @return la imagen actualizada con la nueva URL y el nuevo identificador público
   * @throws org.vedruna.palcole.domain.exception.academicItems.AcademicItemNotFoundException si no
   *     existe el artículo indicado
   * @throws
   *     org.vedruna.palcole.domain.exception.academicItemImages.AcademicItemImageNotFoundException
   *     si el artículo no contiene una imagen con ese identificador
   */
  AcademicItemImage updateImage(
      Integer itemId, Integer imageId, AcademicItemImageUpload imageUpload);
}
