package org.vedruna.palcole.domain.ports.inbound.favoritePromotions;

import org.vedruna.palcole.domain.model.FavoritePromotion;

/**
 * Puerto de entrada para consultar si una promoción concreta es favorita de un usuario.
 *
 * <p>Define el caso de uso que implementa la capa de aplicación y que resuelve el favorito a partir
 * de la clave compuesta formada por el usuario y la promoción.
 */
public interface SelectFavoritePromotionByIdUseCase {
  /**
   * Recupera el favorito formado por el usuario {@code userId} y la promoción {@code promotionId}.
   *
   * @param userId identificador del usuario propietario de la lista de favoritos
   * @param promotionId identificador de la promoción consultada
   * @return el favorito encontrado con su identificador, usuario y promoción
   * @throws
   *     org.vedruna.palcole.domain.exception.favoritePromotions.FavoritePromotionNotFoundException
   *     si el usuario no tiene esa promoción entre sus favoritas
   */
  FavoritePromotion selectFavoritePromotionById(Integer userId, Integer promotionId);
}
