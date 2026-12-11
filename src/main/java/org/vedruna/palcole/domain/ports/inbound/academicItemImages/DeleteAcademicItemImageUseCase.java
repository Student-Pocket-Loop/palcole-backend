package org.vedruna.palcole.domain.ports.inbound.academicItemImages;

/**
 * Puerto de entrada para eliminar una imagen concreta de un artículo académico.
 *
 * <p>Define el caso de uso que implementa la capa de aplicación y que los adaptadores de entrada
 * invocan cuando se solicita retirar una imagen del catálogo sin afectar al resto de imágenes ni al
 * propio artículo.
 */
public interface DeleteAcademicItemImageUseCase {
  /**
   * Elimina la imagen {@code imageId} del artículo {@code itemId}.
   *
   * @param itemId identificador del artículo al que pertenece la imagen
   * @param imageId identificador de la imagen que se desea eliminar
   * @throws org.vedruna.palcole.domain.exception.academicItems.AcademicItemNotFoundException si no
   *     existe el artículo indicado
   * @throws
   *     org.vedruna.palcole.domain.exception.academicItemImages.AcademicItemImageNotFoundException
   *     si el artículo no contiene una imagen con ese identificador
   */
  void deleteImage(Integer itemId, Integer imageId);
}
