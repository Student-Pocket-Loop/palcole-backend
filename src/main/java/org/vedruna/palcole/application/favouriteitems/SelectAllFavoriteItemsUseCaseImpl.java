package org.vedruna.palcole.application.favouriteitems;

import org.vedruna.palcole.domain.model.FavoriteItem;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;
import org.vedruna.palcole.domain.ports.inbound.favouriteitems.SelectAllFavoriteItemsUseCase;
import org.vedruna.palcole.domain.ports.outbound.FavoriteItemStorage;

/**
 * Implementación del caso de uso {@link SelectAllFavoriteItemsUseCase}.
 *
 * <p>Servicio de aplicación que devuelve el listado paginado de artículos favoritos. El acceso a
 * datos se delega en el puerto de salida {@link FavoriteItemStorage}.
 */
public class SelectAllFavoriteItemsUseCaseImpl implements SelectAllFavoriteItemsUseCase {

  /** Puerto de salida para la persistencia de artículos favoritos. */
  private final FavoriteItemStorage favoriteItemStorage;

  /**
   * Construye la implementación del caso de uso.
   *
   * @param favoriteItemStorage puerto de salida de artículos favoritos
   */
  public SelectAllFavoriteItemsUseCaseImpl(FavoriteItemStorage favoriteItemStorage) {
    this.favoriteItemStorage = favoriteItemStorage;
  }

  /**
   * {@inheritDoc}
   *
   * <p>Delega el listado paginado en {@link
   * FavoriteItemStorage#selectAllFavoriteItems(PageableModel)}.
   *
   * @param pageableModel parámetros de paginación solicitados
   * @return página de artículos favoritos
   */
  @Override
  public PageModel<FavoriteItem> selectAllFavoriteItems(PageableModel pageableModel) {
    return favoriteItemStorage.selectAllFavoriteItems(pageableModel);
  }
}
