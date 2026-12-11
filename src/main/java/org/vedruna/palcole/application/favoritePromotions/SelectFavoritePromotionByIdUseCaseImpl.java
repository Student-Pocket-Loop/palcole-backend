package org.vedruna.palcole.application.favoritePromotions;

import org.vedruna.palcole.domain.model.FavoritePromotion;
import org.vedruna.palcole.domain.ports.inbound.favoritePromotions.SelectFavoritePromotionByIdUseCase;
import org.vedruna.palcole.domain.ports.outbound.FavoritePromotionStorage;

/**
 * Implementación del caso de uso {@link SelectFavoritePromotionByIdUseCase}.
 *
 * <p>Servicio de aplicación que recupera la relación de promoción favorita de un usuario. La
 * consulta se delega en el puerto de salida {@link FavoritePromotionStorage}.
 */
public class SelectFavoritePromotionByIdUseCaseImpl implements SelectFavoritePromotionByIdUseCase {

  /** Puerto de salida para la persistencia de promociones favoritas. */
  private final FavoritePromotionStorage favoritePromotionStorage;

  /**
   * Construye la implementación del caso de uso.
   *
   * @param favoritePromotionStorage puerto de salida de promociones favoritas
   */
  public SelectFavoritePromotionByIdUseCaseImpl(FavoritePromotionStorage favoritePromotionStorage) {
    this.favoritePromotionStorage = favoritePromotionStorage;
  }

  /**
   * {@inheritDoc}
   *
   * <p>Identifica la favorita por la pareja usuario-promoción mediante {@link
   * FavoritePromotionStorage#findFavoritePromotionById(Integer, Integer)}.
   *
   * @param userId identificador del usuario
   * @param promotionId identificador de la promoción
   * @return la promoción favorita encontrada
   */
  @Override
  public FavoritePromotion selectFavoritePromotionById(Integer userId, Integer promotionId) {
    return favoritePromotionStorage.findFavoritePromotionById(userId, promotionId);
  }
}
