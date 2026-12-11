package org.vedruna.palcole.domain.ports.inbound.favouriteitems;

import org.vedruna.palcole.domain.model.FavoriteItem;

/**
 * Puerto de entrada para marcar un artículo como favorito de un usuario.
 *
 * <p>Define el caso de uso que implementa la capa de aplicación y que registra la relación entre el
 * usuario y el artículo para que pueda consultarse posteriormente.
 */
public interface NewFavoriteItemUseCase {
  /**
   * Crea la relación de favorito entre un usuario y un artículo.
   *
   * @param newFavoriteItem datos del favorito, con el usuario y el artículo implicados
   * @return el favorito persistido, con su identificador asignado
   * @throws org.vedruna.palcole.domain.exception.favoriteItems.FavoriteItemAlreadyExistsException
   *     si el usuario ya tenía ese artículo entre sus favoritos
   */
  FavoriteItem newFavoriteItem(FavoriteItem newFavoriteItem);
}
