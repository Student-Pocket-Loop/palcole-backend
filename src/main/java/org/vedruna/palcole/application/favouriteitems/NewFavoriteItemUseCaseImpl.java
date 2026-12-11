package org.vedruna.palcole.application.favouriteitems;

import org.vedruna.palcole.domain.model.FavoriteItem;
import org.vedruna.palcole.domain.ports.inbound.favouriteitems.NewFavoriteItemUseCase;
import org.vedruna.palcole.domain.ports.outbound.FavoriteItemStorage;

/**
 * Implementación del caso de uso {@link NewFavoriteItemUseCase}.
 *
 * <p>Servicio de aplicación que marca un artículo académico como favorito para un usuario. La
 * inserción se delega en el puerto de salida {@link FavoriteItemStorage}.
 */
public class NewFavoriteItemUseCaseImpl implements NewFavoriteItemUseCase {

  /** Puerto de salida para la persistencia de artículos favoritos. */
  private final FavoriteItemStorage favoriteItemStorage;

  /**
   * Construye la implementación del caso de uso.
   *
   * @param favoriteItemStorage puerto de salida de artículos favoritos
   */
  public NewFavoriteItemUseCaseImpl(FavoriteItemStorage favoriteItemStorage) {
    this.favoriteItemStorage = favoriteItemStorage;
  }

  /**
   * {@inheritDoc}
   *
   * <p>Delega en {@link FavoriteItemStorage#insertFavoriteItem(FavoriteItem)}; el puerto comprueba
   * que no exista ya la misma relación usuario-artículo.
   *
   * @param newFavoriteItem relación de artículo favorito a crear
   * @return la relación persistida
   */
  @Override
  public FavoriteItem newFavoriteItem(FavoriteItem newFavoriteItem) {
    return favoriteItemStorage.insertFavoriteItem(newFavoriteItem);
  }
}
