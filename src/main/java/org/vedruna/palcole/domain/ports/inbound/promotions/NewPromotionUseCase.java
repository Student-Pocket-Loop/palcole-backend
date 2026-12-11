package org.vedruna.palcole.domain.ports.inbound.promotions;

import org.vedruna.palcole.domain.model.Promotion;

/**
 * Puerto de entrada para crear una nueva promoción.
 *
 * <p>Define el caso de uso que implementa la capa de aplicación y que valida la coherencia de
 * fechas y precios antes de registrar la promoción en la categoría indicada.
 */
public interface NewPromotionUseCase {
  /**
   * Crea una promoción a partir de los datos recibidos.
   *
   * @param newPromotion datos de la promoción, con su categoría, precios, descuento, código y
   *     periodo de vigencia
   * @return la promoción persistida, con su identificador asignado
   * @throws org.vedruna.palcole.domain.exception.categories.CategoryNotFoundException si no existe
   *     la categoría indicada
   * @throws IllegalArgumentException si la fecha de fin es anterior a la de inicio o si el precio
   *     con descuento supera al precio original
   */
  Promotion newPromotion(Promotion newPromotion);
}
