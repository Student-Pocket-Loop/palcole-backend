package org.vedruna.palcole.application.favoritePromotions;

import org.vedruna.palcole.domain.model.FavoritePromotion;
import org.vedruna.palcole.domain.ports.inbound.favoritePromotions.UpdateFavoritePromotionUseCase;
import org.vedruna.palcole.domain.ports.outbound.FavoritePromotionStorage;

/** Implementación del caso de uso de edición de una promoción favorita. */
public class UpdateFavoritePromotionUseCaseImpl implements UpdateFavoritePromotionUseCase {

  /** Puerto de persistencia que aplica la actualización. */
  private final FavoritePromotionStorage favoritePromotionStorage;

  /**
   * Construye el caso de uso con su puerto de persistencia.
   *
   * @param favoritePromotionStorage puerto de salida para guardar la actualización
   */
  public UpdateFavoritePromotionUseCaseImpl(FavoritePromotionStorage favoritePromotionStorage) {
    this.favoritePromotionStorage = favoritePromotionStorage;
  }

  /** {@inheritDoc} */
  @Override
  public FavoritePromotion updateFavoritePromotion(
      Integer userId, Integer promotionId, Integer newPromotionId) {
    return favoritePromotionStorage.updateFavoritePromotion(userId, promotionId, newPromotionId);
  }
}
