package org.vedruna.palcole.domain.ports.inbound.favouriteitems;

import org.vedruna.palcole.domain.model.FavoriteItem;

/** Caso de uso para editar un artículo favorito. */
public interface UpdateFavoriteItemUseCase {

  /**
   * Actualiza un artículo favorito.
   *
   * @param userId identificador del propietario del favorito
   * @param itemId identificador del artículo actualmente guardado
   * @param newItemId identificador del artículo que lo sustituye
   * @return el favorito con el nuevo artículo
   */
  FavoriteItem updateFavoriteItem(Integer userId, Integer itemId, Integer newItemId);
}
