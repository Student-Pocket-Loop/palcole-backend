package org.vedruna.palcole.domain.exception.favoritePromotions;

import org.vedruna.palcole.domain.exception.ResourceNotFoundException;

/**
 * Excepción de dominio que indica que no existe el favorito de promoción solicitado.
 *
 * <p>Se lanza cuando se busca un favorito por la pareja de usuario y promoción y no hay ningún
 * registro asociado.
 */
public class FavoritePromotionNotFoundException extends ResourceNotFoundException {

  /**
   * Crea la excepción para la pareja usuario-promoción indicada.
   *
   * @param userId identificador del usuario propietario del favorito
   * @param promotionId identificador de la promoción marcada como favorita
   */
  public FavoritePromotionNotFoundException(Integer userId, Integer promotionId) {
    super(
        "No se encuentra el favorito de promoción"
            + " con userId: "
            + userId
            + " e promotionId: "
            + promotionId);
  }
}
