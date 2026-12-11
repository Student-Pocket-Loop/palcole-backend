package org.vedruna.palcole.domain.ports.inbound.academicItemImages;

import java.util.List;
import org.vedruna.palcole.domain.model.AcademicItem;
import org.vedruna.palcole.domain.model.AcademicItemImageUpload;

/**
 * Puerto de entrada para publicar un artículo académico junto con sus imágenes iniciales.
 *
 * <p>Define el caso de uso que implementa la capa de aplicación y que crea el artículo y sus
 * imágenes como una única operación de negocio, de modo que no se genera un artículo sin las
 * imágenes solicitadas ni imágenes sin artículo.
 */
public interface NewAcademicItemWithImagesUseCase {
  /**
   * Crea un artículo académico y le asocia las imágenes indicadas.
   *
   * @param academicItem datos del artículo que se desea publicar
   * @param imageUploads contenido y tipo MIME de las imágenes que se adjuntan al artículo
   * @return el artículo creado, ya con su identificador y con las imágenes asociadas
   */
  AcademicItem newAcademicItem(
      AcademicItem academicItem, List<AcademicItemImageUpload> imageUploads);
}
