package org.vedruna.palcole.application.favouriteitems;

import org.vedruna.palcole.domain.model.FavoriteItem;
import org.vedruna.palcole.domain.ports.inbound.favouriteitems.UpdateFavoriteItemUseCase;
import org.vedruna.palcole.domain.ports.outbound.FavoriteItemStorage;

/** Implementación del caso de uso de edición de un artículo favorito. */
public class UpdateFavoriteItemUseCaseImpl implements UpdateFavoriteItemUseCase {

  /** Puerto de persistencia que aplica la actualización. */
  private final FavoriteItemStorage favoriteItemStorage;

  /**
   * Construye el caso de uso con su puerto de persistencia.
   *
   * @param favoriteItemStorage puerto de salida para guardar la actualización
   */
  public UpdateFavoriteItemUseCaseImpl(FavoriteItemStorage favoriteItemStorage) {
    this.favoriteItemStorage = favoriteItemStorage;
  }

  /** {@inheritDoc} */
  @Override
  public FavoriteItem updateFavoriteItem(Integer userId, Integer itemId, Integer newItemId) {
    return favoriteItemStorage.updateFavoriteItem(userId, itemId, newItemId);
  }
}
