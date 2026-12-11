package org.vedruna.palcole.application.promotions;

import org.vedruna.palcole.domain.ports.inbound.promotions.DeletePromotionUseCase;
import org.vedruna.palcole.domain.ports.outbound.PromotionStorage;

/**
 * Implementación del caso de uso {@link DeletePromotionUseCase}.
 *
 * <p>Servicio de aplicación que elimina una promoción. El borrado efectivo y sus comprobaciones se
 * delegan en el puerto de salida {@link PromotionStorage}.
 */
public class DeletePromotionUseCaseImpl implements DeletePromotionUseCase {

  /** Puerto de salida para la persistencia de promociones. */
  private final PromotionStorage promotionStorage;

  /**
   * Construye la implementación del caso de uso.
   *
   * @param promotionStorage puerto de salida para la persistencia de promociones
   */
  public DeletePromotionUseCaseImpl(PromotionStorage promotionStorage) {
    this.promotionStorage = promotionStorage;
  }

  /**
   * {@inheritDoc}
   *
   * <p>Invoca {@link PromotionStorage#deletePromotion(Integer)}.
   *
   * @param promotionId identificador de la promoción a eliminar
   */
  @Override
  public void deletePromotion(Integer promotionId) {
    promotionStorage.deletePromotion(promotionId);
  }
}
