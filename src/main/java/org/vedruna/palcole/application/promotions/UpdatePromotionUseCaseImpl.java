package org.vedruna.palcole.application.promotions;

import org.vedruna.palcole.domain.model.Promotion;
import org.vedruna.palcole.domain.ports.inbound.promotions.UpdatePromotionUseCase;
import org.vedruna.palcole.domain.ports.outbound.PromotionStorage;

/**
 * Implementación del caso de uso {@link UpdatePromotionUseCase}.
 *
 * <p>Servicio de aplicación que modifica una promoción existente. Aplica las mismas validaciones de
 * negocio que la creación mediante {@link PromotionRules} y delega la persistencia en el puerto de
 * salida {@link PromotionStorage}.
 */
public class UpdatePromotionUseCaseImpl implements UpdatePromotionUseCase {

  /** Puerto de salida para la persistencia de promociones. */
  private final PromotionStorage promotionStorage;

  /**
   * Construye la implementación del caso de uso.
   *
   * @param promotionStorage puerto de salida para la persistencia de promociones
   */
  public UpdatePromotionUseCaseImpl(PromotionStorage promotionStorage) {
    this.promotionStorage = promotionStorage;
  }

  /**
   * {@inheritDoc}
   *
   * <p>Valida la promoción con {@link PromotionRules#validate(Promotion)} y delega en {@link
   * PromotionStorage#updatePromotion(Integer, Promotion)}.
   *
   * @param promotionId identificador de la promoción a actualizar
   * @param newPromotion datos nuevos de la promoción
   * @return la promoción actualizada
   * @throws IllegalArgumentException si las fechas o los precios no son coherentes
   */
  @Override
  public Promotion updatePromotion(Integer promotionId, Promotion newPromotion) {
    PromotionRules.validate(newPromotion);
    return promotionStorage.updatePromotion(promotionId, newPromotion);
  }
}
