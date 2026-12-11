package org.vedruna.palcole.domain.ports.outbound;

import org.vedruna.palcole.domain.model.FavoriteItem;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;

/** Puerto de salida para el almacenamiento y consulta de artículos favoritos. */
public interface FavoriteItemStorage {

  /**
   * Obtiene una página con todos los artículos favoritos registrados.
   *
   * @param pageableModel configuración de paginación y ordenación.
   * @return página de artículos favoritos.
   */
  PageModel<FavoriteItem> selectAllFavoriteItems(PageableModel pageableModel);

  /**
   * Busca un artículo favorito por usuario y artículo.
   *
   * @param userId identificador del usuario.
   * @param itemId identificador del artículo académico.
   * @return el favorito encontrado.
   */
  FavoriteItem findFavoriteItemById(Integer userId, Integer itemId);

  /**
   * Registra un nuevo artículo favorito para un usuario.
   *
   * @param newFavoriteItem datos del favorito a crear.
   * @return el favorito creado.
   */
  FavoriteItem insertFavoriteItem(FavoriteItem newFavoriteItem);

  /**
   * Elimina un artículo favorito de un usuario.
   *
   * @param userId identificador del usuario.
   * @param itemId identificador del artículo académico.
   */
  void deleteFavoriteItem(Integer userId, Integer itemId);
}
