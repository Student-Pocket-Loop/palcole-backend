package org.vedruna.palcole.application.favoritePromotions;

import org.vedruna.palcole.domain.ports.inbound.favoritePromotions.DeleteFavoritePromotionUseCase;
import org.vedruna.palcole.domain.ports.outbound.FavoritePromotionStorage;

/**
 * Implementación del caso de uso {@link DeleteFavoritePromotionUseCase}.
 *
 * <p>Servicio de aplicación que elimina una promoción de la lista de favoritas de un usuario. El
 * borrado se delega en el puerto de salida {@link FavoritePromotionStorage}.
 */
public class DeleteFavoritePromotionUseCaseImpl implements DeleteFavoritePromotionUseCase {

  /** Puerto de salida para la persistencia de promociones favoritas. */
  private final FavoritePromotionStorage favoritePromotionStorage;

  /**
   * Construye la implementación del caso de uso.
   *
   * @param favoritePromotionStorage puerto de salida de promociones favoritas
   */
  public DeleteFavoritePromotionUseCaseImpl(FavoritePromotionStorage favoritePromotionStorage) {
    this.favoritePromotionStorage = favoritePromotionStorage;
  }

  /**
   * {@inheritDoc}
   *
   * <p>Localiza y elimina la relación mediante {@link
   * FavoritePromotionStorage#deleteFavoritePromotion(Integer, Integer)}.
   *
   * @param userId identificador del usuario
   * @param promotionId identificador de la promoción a quitar de favoritas
   */
  @Override
  public void deleteFavoritePromotion(Integer userId, Integer promotionId) {
    favoritePromotionStorage.deleteFavoritePromotion(userId, promotionId);
  }
}
