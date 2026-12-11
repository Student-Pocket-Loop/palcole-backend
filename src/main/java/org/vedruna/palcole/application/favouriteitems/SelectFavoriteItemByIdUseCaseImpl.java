package org.vedruna.palcole.application.favouriteitems;

import org.vedruna.palcole.domain.model.FavoriteItem;
import org.vedruna.palcole.domain.ports.inbound.favouriteitems.SelectFavoriteItemByIdUseCase;
import org.vedruna.palcole.domain.ports.outbound.FavoriteItemStorage;

/**
 * Implementación del caso de uso {@link SelectFavoriteItemByIdUseCase}.
 *
 * <p>Servicio de aplicación que recupera la relación de artículo favorito de un usuario. La
 * consulta se delega en el puerto de salida {@link FavoriteItemStorage}.
 */
public class SelectFavoriteItemByIdUseCaseImpl implements SelectFavoriteItemByIdUseCase {

  /** Puerto de salida para la persistencia de artículos favoritos. */
  private final FavoriteItemStorage favoriteItemStorage;

  /**
   * Construye la implementación del caso de uso.
   *
   * @param favoriteItemStorage puerto de salida de artículos favoritos
   */
  public SelectFavoriteItemByIdUseCaseImpl(FavoriteItemStorage favoriteItemStorage) {
    this.favoriteItemStorage = favoriteItemStorage;
  }

  /**
   * {@inheritDoc}
   *
   * <p>Identifica la favorita por la pareja usuario-artículo mediante {@link
   * FavoriteItemStorage#findFavoriteItemById(Integer, Integer)}.
   *
   * @param userId identificador del usuario
   * @param itemId identificador del artículo académico
   * @return el artículo favorito encontrado
   */
  @Override
  public FavoriteItem selectFavoriteItemById(Integer userId, Integer itemId) {
    return favoriteItemStorage.findFavoriteItemById(userId, itemId);
  }
}
