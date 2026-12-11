package org.vedruna.palcole.domain.ports.inbound.promotions;

/**
 * Puerto de entrada para eliminar una promoción.
 *
 * <p>Define el caso de uso que implementa la capa de aplicación y que retira la promoción indicada
 * del catálogo de descuentos.
 */
public interface DeletePromotionUseCase {
  /**
   * Elimina la promoción identificada por {@code promotionId}.
   *
   * @param promotionId identificador de la promoción que se desea eliminar
   * @throws org.vedruna.palcole.domain.exception.promotions.PromotionNotFoundException si no existe
   *     una promoción con ese identificador
   */
  void deletePromotion(Integer promotionId);
}
