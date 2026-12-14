package org.vedruna.palcole.domain.ports.inbound.favoritePromotions;

import org.vedruna.palcole.domain.model.FavoritePromotion;

/** Caso de uso para editar una promoción favorita. */
public interface UpdateFavoritePromotionUseCase {

  /**
   * Actualiza una promoción favorita.
   *
   * @param userId identificador del propietario del favorito
   * @param promotionId identificador de la promoción actualmente guardada
   * @param newPromotionId identificador de la promoción que la sustituye
   * @return el favorito con la nueva promoción
   */
  FavoritePromotion updateFavoritePromotion(
      Integer userId, Integer promotionId, Integer newPromotionId);
}
