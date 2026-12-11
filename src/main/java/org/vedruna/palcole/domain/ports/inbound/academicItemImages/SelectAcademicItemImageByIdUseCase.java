package org.vedruna.palcole.domain.ports.inbound.academicItemImages;

import org.vedruna.palcole.domain.model.AcademicItemImage;

/**
 * Puerto de entrada para consultar una imagen concreta de un artículo académico.
 *
 * <p>Define el caso de uso que implementa la capa de aplicación y que recupera los metadatos de una
 * imagen a partir del artículo al que pertenece y de su propio identificador.
 */
public interface SelectAcademicItemImageByIdUseCase {
  /**
   * Recupera la imagen {@code imageId} del artículo {@code itemId}.
   *
   * @param itemId identificador del artículo al que pertenece la imagen
   * @param imageId identificador de la imagen que se desea consultar
   * @return la imagen encontrada, con su identificador, URL, posición e identificador público
   * @throws org.vedruna.palcole.domain.exception.academicItems.AcademicItemNotFoundException si no
   *     existe el artículo indicado
   * @throws
   *     org.vedruna.palcole.domain.exception.academicItemImages.AcademicItemImageNotFoundException
   *     si el artículo no contiene una imagen con ese identificador
   */
  AcademicItemImage selectById(Integer itemId, Integer imageId);
}
