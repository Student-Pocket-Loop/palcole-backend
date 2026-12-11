package org.vedruna.palcole.domain.ports.inbound.promotions;

import org.vedruna.palcole.domain.model.Promotion;

/**
 * Puerto de entrada para consultar una promoción por su identificador.
 *
 * <p>Define el caso de uso que implementa la capa de aplicación y que recupera la ficha completa de
 * la promoción, incluidos sus precios, su código y su periodo de vigencia.
 */
public interface SelectPromotionByIdUseCase {
  /**
   * Recupera la promoción identificada por {@code promotionId}.
   *
   * @param promotionId identificador de la promoción que se desea consultar
   * @return la promoción encontrada con todos sus datos
   * @throws org.vedruna.palcole.domain.exception.promotions.PromotionNotFoundException si no existe
   *     una promoción con ese identificador
   */
  Promotion selectPromotionById(Integer promotionId);
}
