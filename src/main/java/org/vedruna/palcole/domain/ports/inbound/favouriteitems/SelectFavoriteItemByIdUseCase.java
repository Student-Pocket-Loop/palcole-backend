package org.vedruna.palcole.domain.ports.inbound.favouriteitems;

import org.vedruna.palcole.domain.model.FavoriteItem;

/**
 * Puerto de entrada para consultar si un artículo concreto es favorito de un usuario.
 *
 * <p>Define el caso de uso que implementa la capa de aplicación y que resuelve el favorito a partir
 * de la clave compuesta formada por el usuario y el artículo.
 */
public interface SelectFavoriteItemByIdUseCase {
  /**
   * Recupera el favorito formado por el usuario {@code userId} y el artículo {@code itemId}.
   *
   * @param userId identificador del usuario propietario de la lista de favoritos
   * @param itemId identificador del artículo consultado
   * @return el favorito encontrado con su identificador, usuario y artículo
   * @throws org.vedruna.palcole.domain.exception.favoriteItems.FavoriteItemNotFoundException si el
   *     usuario no tiene ese artículo entre sus favoritos
   */
  FavoriteItem selectFavoriteItemById(Integer userId, Integer itemId);
}
