package org.vedruna.palcole.domain.exception.favoritePromotions;

import org.vedruna.palcole.domain.exception.ResourceAlreadyExistsException;

/**
 * Excepción de dominio que indica que ya existe el favorito de promoción con esa clave.
 *
 * <p>Se lanza al intentar marcar como favorita una promoción que el usuario ya tenía guardada, ya
 * que la pareja usuario-promoción debe ser única.
 */
public class FavoritePromotionAlreadyExistsException extends ResourceAlreadyExistsException {

  /**
   * Crea la excepción para la pareja usuario-promoción indicada.
   *
   * @param userId identificador del usuario propietario del favorito
   * @param promotionId identificador de la promoción marcada como favorita
   */
  public FavoritePromotionAlreadyExistsException(Integer userId, Integer promotionId) {
    super(
        "Ya existe el favorito de promoción"
            + " con userId: "
            + userId
            + " e promotionId: "
            + promotionId);
  }
}
