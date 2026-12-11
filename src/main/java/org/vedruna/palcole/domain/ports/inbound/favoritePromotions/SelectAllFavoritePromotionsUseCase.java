package org.vedruna.palcole.domain.ports.inbound.favoritePromotions;

import org.vedruna.palcole.domain.model.FavoritePromotion;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;

/**
 * Puerto de entrada para listar las promociones favoritas de forma paginada.
 *
 * <p>Define el caso de uso que implementa la capa de aplicación y que devuelve las relaciones de
 * favorito existentes entre usuarios y promociones junto con sus metadatos de paginación.
 */
public interface SelectAllFavoritePromotionsUseCase {
  /**
   * Obtiene una página de promociones favoritas.
   *
   * @param pageableModel número de página, tamaño y criterio de ordenación solicitados
   * @return la página de favoritos junto con sus metadatos de paginación
   */
  PageModel<FavoritePromotion> selectAllFavoritePromotions(PageableModel pageableModel);
}
