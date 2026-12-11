package org.vedruna.palcole.domain.ports.inbound.promotions;

import org.vedruna.palcole.domain.model.Promotion;

/**
 * Puerto de entrada para modificar los datos de una promoción existente.
 *
 * <p>Define el caso de uso que implementa la capa de aplicación y que actualiza la promoción
 * indicada validando de nuevo la coherencia de fechas y precios.
 */
public interface UpdatePromotionUseCase {
  /**
   * Actualiza la promoción {@code promotionId} con los datos recibidos.
   *
   * @param promotionId identificador de la promoción que se desea modificar
   * @param newPromotion nuevos datos de la promoción
   * @return la promoción actualizada tal y como queda almacenada
   * @throws org.vedruna.palcole.domain.exception.promotions.PromotionNotFoundException si no existe
   *     una promoción con ese identificador
   * @throws org.vedruna.palcole.domain.exception.categories.CategoryNotFoundException si no existe
   *     la categoría indicada
   * @throws IllegalArgumentException si la fecha de fin es anterior a la de inicio o si el precio
   *     con descuento supera al precio original
   */
  Promotion updatePromotion(Integer promotionId, Promotion newPromotion);
}
