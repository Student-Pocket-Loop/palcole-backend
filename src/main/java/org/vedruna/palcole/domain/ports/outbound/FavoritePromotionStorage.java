package org.vedruna.palcole.domain.ports.outbound;

import org.vedruna.palcole.domain.model.FavoritePromotion;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;

/** Puerto de salida para el almacenamiento y consulta de promociones favoritas. */
public interface FavoritePromotionStorage {

  /**
   * Obtiene una página con todas las promociones favoritas registradas.
   *
   * @param pageableModel configuración de paginación y ordenación.
   * @return página de promociones favoritas.
   */
  PageModel<FavoritePromotion> selectAllFavoritePromotions(PageableModel pageableModel);

  /**
   * Busca una promoción favorita por usuario y promoción.
   *
   * @param userId identificador del usuario.
   * @param promotionId identificador de la promoción.
   * @return la promoción favorita encontrada.
   */
  FavoritePromotion findFavoritePromotionById(Integer userId, Integer promotionId);

  /**
   * Registra una nueva promoción favorita para un usuario.
   *
   * @param newFavoritePromotion datos de la promoción favorita a crear.
   * @return la promoción favorita creada.
   */
  FavoritePromotion insertFavoritePromotion(FavoritePromotion newFavoritePromotion);

  /**
   * Actualiza una promoción favorita.
   *
   * @param userId identificador del propietario del favorito
   * @param promotionId identificador de la promoción actualmente guardada
   * @param newPromotionId identificador de la promoción que la sustituye
   * @return el favorito con la nueva promoción
   */
  FavoritePromotion updateFavoritePromotion(
      Integer userId, Integer promotionId, Integer newPromotionId);

  /**
   * Elimina una promoción favorita de un usuario.
   *
   * @param userId identificador del usuario.
   * @param promotionId identificador de la promoción.
   */
  void deleteFavoritePromotion(Integer userId, Integer promotionId);
}
