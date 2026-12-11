package org.vedruna.palcole.domain.ports.inbound.favouriteitems;

import org.vedruna.palcole.domain.model.FavoriteItem;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;

/**
 * Puerto de entrada para listar los artículos favoritos de forma paginada.
 *
 * <p>Define el caso de uso que implementa la capa de aplicación y que devuelve las relaciones de
 * favorito existentes entre usuarios y artículos junto con sus metadatos de paginación.
 */
public interface SelectAllFavoriteItemsUseCase {
  /**
   * Obtiene una página de artículos favoritos.
   *
   * @param pageableModel número de página, tamaño y criterio de ordenación solicitados
   * @return la página de favoritos junto con sus metadatos de paginación
   */
  PageModel<FavoriteItem> selectAllFavoriteItems(PageableModel pageableModel);
}
