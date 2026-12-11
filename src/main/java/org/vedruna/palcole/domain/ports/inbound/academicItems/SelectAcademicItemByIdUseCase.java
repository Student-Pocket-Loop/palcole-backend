package org.vedruna.palcole.domain.ports.inbound.academicItems;

import org.vedruna.palcole.domain.model.AcademicItem;

/**
 * Puerto de entrada para consultar un artículo académico por su identificador.
 *
 * <p>Define el caso de uso que implementa la capa de aplicación y que recupera la ficha completa de
 * un artículo, incluidos sus datos de venta y sus imágenes, para los adaptadores de entrada.
 */
public interface SelectAcademicItemByIdUseCase {
  /**
   * Recupera el artículo académico identificado por {@code itemId}.
   *
   * @param itemId identificador del artículo que se desea consultar
   * @return el artículo encontrado, con sus datos y sus imágenes asociadas
   * @throws org.vedruna.palcole.domain.exception.academicItems.AcademicItemNotFoundException si no
   *     existe un artículo con ese identificador
   */
  AcademicItem selectAcademicItemById(Integer itemId);
}
