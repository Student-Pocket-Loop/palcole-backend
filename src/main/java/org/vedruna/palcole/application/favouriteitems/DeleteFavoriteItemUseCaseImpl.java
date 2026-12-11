package org.vedruna.palcole.application.favouriteitems;

import org.vedruna.palcole.domain.ports.inbound.favouriteitems.DeleteFavoriteItemUseCase;
import org.vedruna.palcole.domain.ports.outbound.FavoriteItemStorage;

/**
 * Implementación del caso de uso {@link DeleteFavoriteItemUseCase}.
 *
 * <p>Servicio de aplicación que elimina un artículo de la lista de favoritos de un usuario. El
 * borrado se delega en el puerto de salida {@link FavoriteItemStorage}.
 */
public class DeleteFavoriteItemUseCaseImpl implements DeleteFavoriteItemUseCase {

  /** Puerto de salida para la persistencia de artículos favoritos. */
  private final FavoriteItemStorage favoriteItemStorage;

  /**
   * Construye la implementación del caso de uso.
   *
   * @param favoriteItemStorage puerto de salida de artículos favoritos
   */
  public DeleteFavoriteItemUseCaseImpl(FavoriteItemStorage favoriteItemStorage) {
    this.favoriteItemStorage = favoriteItemStorage;
  }

  /**
   * {@inheritDoc}
   *
   * <p>Localiza y elimina la relación mediante {@link
   * FavoriteItemStorage#deleteFavoriteItem(Integer, Integer)}.
   *
   * @param userId identificador del usuario
   * @param itemId identificador del artículo a quitar de favoritos
   */
  @Override
  public void deleteFavoriteItem(Integer userId, Integer itemId) {
    favoriteItemStorage.deleteFavoriteItem(userId, itemId);
  }
}
