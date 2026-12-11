package org.vedruna.palcole.domain.ports.inbound.favoritePromotions;

import org.vedruna.palcole.domain.model.FavoritePromotion;

/**
 * Puerto de entrada para marcar una promoción como favorita de un usuario.
 *
 * <p>Define el caso de uso que implementa la capa de aplicación y que registra la relación entre el
 * usuario y la promoción para que pueda consultarse posteriormente.
 */
public interface NewFavoritePromotionUseCase {
  /**
   * Crea la relación de favorito entre un usuario y una promoción.
   *
   * @param newFavoritePromotion datos del favorito, con el usuario y la promoción implicados
   * @return el favorito persistido, con su identificador asignado
   * @throws
   *     org.vedruna.palcole.domain.exception.favoritePromotions.FavoritePromotionAlreadyExistsException
   *     si el usuario ya tenía esa promoción entre sus favoritas
   */
  FavoritePromotion newFavoritePromotion(FavoritePromotion newFavoritePromotion);
}
