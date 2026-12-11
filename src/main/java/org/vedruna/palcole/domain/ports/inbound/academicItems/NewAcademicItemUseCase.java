package org.vedruna.palcole.domain.ports.inbound.academicItems;

import org.vedruna.palcole.domain.model.AcademicItem;

/**
 * Puerto de entrada para publicar un nuevo artículo académico sin imágenes asociadas.
 *
 * <p>Define el caso de uso que implementa la capa de aplicación y que registra el artículo con los
 * valores por defecto del dominio: precio cero si no se informa, tipo de anuncio de venta y estado
 * de venta disponible.
 */
public interface NewAcademicItemUseCase {
  /**
   * Crea un artículo académico a partir de los datos recibidos.
   *
   * @param newAcademicItem datos del artículo que se desea publicar; puede llegar sin precio, sin
   *     tipo de anuncio, sin estado de venta y sin fecha de publicación
   * @return el artículo persistido, con su identificador y con los valores por defecto aplicados
   */
  AcademicItem newAcademicItem(AcademicItem newAcademicItem);
}
