package org.vedruna.palcole.application.favoritePromotions;

import org.vedruna.palcole.domain.model.FavoritePromotion;
import org.vedruna.palcole.domain.ports.inbound.favoritePromotions.NewFavoritePromotionUseCase;
import org.vedruna.palcole.domain.ports.outbound.FavoritePromotionStorage;

/**
 * Implementación del caso de uso {@link NewFavoritePromotionUseCase}.
 *
 * <p>Servicio de aplicación que marca una promoción como favorita para un usuario. La inserción se
 * delega en el puerto de salida {@link FavoritePromotionStorage}.
 */
public class NewFavoritePromotionUseCaseImpl implements NewFavoritePromotionUseCase {

  /** Puerto de salida para la persistencia de promociones favoritas. */
  private final FavoritePromotionStorage favoritePromotionStorage;

  /**
   * Construye la implementación del caso de uso.
   *
   * @param favoritePromotionStorage puerto de salida de promociones favoritas
   */
  public NewFavoritePromotionUseCaseImpl(FavoritePromotionStorage favoritePromotionStorage) {
    this.favoritePromotionStorage = favoritePromotionStorage;
  }

  /**
   * {@inheritDoc}
   *
   * <p>Delega en {@link FavoritePromotionStorage#insertFavoritePromotion(FavoritePromotion)}; el
   * puerto comprueba que no exista ya la misma relación usuario-promoción.
   *
   * @param newFavoritePromotion relación de promoción favorita a crear
   * @return la relación persistida
   */
  @Override
  public FavoritePromotion newFavoritePromotion(FavoritePromotion newFavoritePromotion) {
    return favoritePromotionStorage.insertFavoritePromotion(newFavoritePromotion);
  }
}
