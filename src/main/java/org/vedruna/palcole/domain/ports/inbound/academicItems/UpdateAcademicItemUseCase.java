package org.vedruna.palcole.domain.ports.inbound.academicItems;

import org.vedruna.palcole.domain.model.AcademicItem;

/**
 * Puerto de entrada para modificar los datos de un artículo académico existente.
 *
 * <p>Define el caso de uso que implementa la capa de aplicación y que actualiza la información del
 * anuncio sin alterar su identificador ni su propietario.
 */
public interface UpdateAcademicItemUseCase {
  /**
   * Actualiza el artículo {@code itemId} con los datos recibidos.
   *
   * @param itemId identificador del artículo que se desea modificar
   * @param newAcademicItem nuevos datos del artículo; los campos no informados conservan su valor
   *     actual según la implementación del puerto de salida
   * @return el artículo actualizado tal y como queda almacenado
   * @throws org.vedruna.palcole.domain.exception.academicItems.AcademicItemNotFoundException si no
   *     existe el artículo indicado
   */
  AcademicItem updateAcademicItem(Integer itemId, AcademicItem newAcademicItem);
}
