package org.vedruna.palcole.application.promotions;

import org.vedruna.palcole.domain.model.Promotion;
import org.vedruna.palcole.domain.ports.inbound.promotions.NewPromotionUseCase;
import org.vedruna.palcole.domain.ports.outbound.PromotionStorage;

/**
 * Implementación del caso de uso {@link NewPromotionUseCase}.
 *
 * <p>Servicio de aplicación que publica una nueva promoción. Antes de delegar la inserción en el
 * puerto de salida {@link PromotionStorage}, valida la coherencia de fechas y precios mediante
 * {@link PromotionRules}.
 */
public class NewPromotionUseCaseImpl implements NewPromotionUseCase {

  /** Puerto de salida para la persistencia de promociones. */
  private final PromotionStorage promotionStorage;

  /**
   * Construye la implementación del caso de uso.
   *
   * @param promotionStorage puerto de salida para la persistencia de promociones
   */
  public NewPromotionUseCaseImpl(PromotionStorage promotionStorage) {
    this.promotionStorage = promotionStorage;
  }

  /**
   * {@inheritDoc}
   *
   * <p>Valida la promoción con {@link PromotionRules#validate(Promotion)} y delega en {@link
   * PromotionStorage#insertPromotion(Promotion)}.
   *
   * @param newPromotion datos de la promoción a crear
   * @return la promoción persistida
   * @throws IllegalArgumentException si las fechas o los precios no son coherentes
   */
  @Override
  public Promotion newPromotion(Promotion newPromotion) {
    PromotionRules.validate(newPromotion);
    return promotionStorage.insertPromotion(newPromotion);
  }
}
