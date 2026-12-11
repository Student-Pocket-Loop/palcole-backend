package org.vedruna.palcole.domain.ports.inbound.favoritePromotions;

/**
 * Puerto de entrada para retirar una promoción de la lista de favoritas de un usuario.
 *
 * <p>Define el caso de uso que implementa la capa de aplicación y que elimina la relación entre el
 * usuario y la promoción identificados por la clave compuesta de ambos.
 */
public interface DeleteFavoritePromotionUseCase {
  /**
   * Elimina la promoción {@code promotionId} de los favoritos del usuario {@code userId}.
   *
   * @param userId identificador del usuario propietario de la lista de favoritos
   * @param promotionId identificador de la promoción que se desea retirar
   * @throws
   *     org.vedruna.palcole.domain.exception.favoritePromotions.FavoritePromotionNotFoundException
   *     si el usuario no tiene esa promoción entre sus favoritas
   */
  void deleteFavoritePromotion(Integer userId, Integer promotionId);
}
