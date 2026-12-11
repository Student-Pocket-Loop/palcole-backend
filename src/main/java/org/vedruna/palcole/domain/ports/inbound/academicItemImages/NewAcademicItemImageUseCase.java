package org.vedruna.palcole.domain.ports.inbound.academicItemImages;

import java.util.List;
import org.vedruna.palcole.domain.model.AcademicItemImage;
import org.vedruna.palcole.domain.model.AcademicItemImageUpload;

/**
 * Puerto de entrada para añadir una o varias imágenes a un artículo académico existente.
 *
 * <p>Define el caso de uso que implementa la capa de aplicación y que permite incorporar ficheros
 * de imagen a un artículo ya publicado, conservando el orden en el que se envían.
 */
public interface NewAcademicItemImageUseCase {
  /**
   * Añade las imágenes indicadas al artículo {@code itemId}.
   *
   * @param itemId identificador del artículo al que se asocian las imágenes
   * @param imageUploads contenido y tipo MIME de cada fichero que se desea subir
   * @return la lista de imágenes creadas con su identificador, su URL y su posición
   * @throws org.vedruna.palcole.domain.exception.academicItems.AcademicItemNotFoundException si no
   *     existe el artículo indicado
   */
  List<AcademicItemImage> newImages(Integer itemId, List<AcademicItemImageUpload> imageUploads);
}
