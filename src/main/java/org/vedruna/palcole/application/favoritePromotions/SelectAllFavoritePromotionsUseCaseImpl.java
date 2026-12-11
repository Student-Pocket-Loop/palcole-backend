package org.vedruna.palcole.application.favoritePromotions;

import org.vedruna.palcole.domain.model.FavoritePromotion;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;
import org.vedruna.palcole.domain.ports.inbound.favoritePromotions.SelectAllFavoritePromotionsUseCase;
import org.vedruna.palcole.domain.ports.outbound.FavoritePromotionStorage;

/**
 * Implementación del caso de uso {@link SelectAllFavoritePromotionsUseCase}.
 *
 * <p>Servicio de aplicación que devuelve el listado paginado de promociones favoritas. El acceso a
 * datos se delega en el puerto de salida {@link FavoritePromotionStorage}.
 */
public class SelectAllFavoritePromotionsUseCaseImpl implements SelectAllFavoritePromotionsUseCase {

  /** Puerto de salida para la persistencia de promociones favoritas. */
  private final FavoritePromotionStorage favoritePromotionStorage;

  /**
   * Construye la implementación del caso de uso.
   *
   * @param favoritePromotionStorage puerto de salida de promociones favoritas
   */
  public SelectAllFavoritePromotionsUseCaseImpl(FavoritePromotionStorage favoritePromotionStorage) {
    this.favoritePromotionStorage = favoritePromotionStorage;
  }

  /**
   * {@inheritDoc}
   *
   * <p>Delega el listado paginado en {@link
   * FavoritePromotionStorage#selectAllFavoritePromotions(PageableModel)}.
   *
   * @param pageableModel parámetros de paginación solicitados
   * @return página de promociones favoritas
   */
  @Override
  public PageModel<FavoritePromotion> selectAllFavoritePromotions(PageableModel pageableModel) {
    return favoritePromotionStorage.selectAllFavoritePromotions(pageableModel);
  }
}
