package org.vedruna.palcole.domain.ports.inbound.academicItemImages;

import java.util.List;
import org.vedruna.palcole.domain.model.AcademicItemImage;

/**
 * Puerto de entrada para listar todas las imágenes de un artículo académico.
 *
 * <p>Define el caso de uso que implementa la capa de aplicación y que devuelve las imágenes del
 * artículo ordenadas según su posición, para que los adaptadores de entrada puedan componer la
 * galería del anuncio.
 */
public interface SelectAllAcademicItemImagesUseCase {
  /**
   * Obtiene todas las imágenes asociadas al artículo {@code itemId}.
   *
   * @param itemId identificador del artículo cuyas imágenes se desean listar
   * @return la lista de imágenes del artículo; estará vacía si el artículo no tiene ninguna
   * @throws org.vedruna.palcole.domain.exception.academicItems.AcademicItemNotFoundException si no
   *     existe el artículo indicado
   */
  List<AcademicItemImage> selectAllByItemId(Integer itemId);
}
