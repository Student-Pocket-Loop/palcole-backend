package org.vedruna.palcole.domain.ports.inbound.favouriteitems;

/**
 * Puerto de entrada para retirar un artículo de la lista de favoritos de un usuario.
 *
 * <p>Define el caso de uso que implementa la capa de aplicación y que elimina la relación entre el
 * usuario y el artículo identificados por la clave compuesta de ambos.
 */
public interface DeleteFavoriteItemUseCase {
  /**
   * Elimina el artículo {@code itemId} de los favoritos del usuario {@code userId}.
   *
   * @param userId identificador del usuario propietario de la lista de favoritos
   * @param itemId identificador del artículo que se desea retirar
   * @throws org.vedruna.palcole.domain.exception.favoriteItems.FavoriteItemNotFoundException si el
   *     usuario no tiene ese artículo entre sus favoritos
   */
  void deleteFavoriteItem(Integer userId, Integer itemId);
}
