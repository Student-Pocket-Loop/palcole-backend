package org.vedruna.palcole.domain.exception.favoriteItems;

import org.vedruna.palcole.domain.exception.ResourceNotFoundException;

/**
 * Excepción de dominio que indica que no existe el favorito de artículo solicitado.
 *
 * <p>Se lanza cuando se busca un favorito por la pareja de usuario y artículo y no hay ningún
 * registro asociado.
 */
public class FavoriteItemNotFoundException extends ResourceNotFoundException {

  /**
   * Crea la excepción para la pareja usuario-artículo indicada.
   *
   * @param userId identificador del usuario propietario del favorito
   * @param itemId identificador del artículo marcado como favorito
   */
  public FavoriteItemNotFoundException(Integer userId, Integer itemId) {
    super(
        "No se encuentra el favorito de artículo"
            + " con userId: "
            + userId
            + " e itemId: "
            + itemId);
  }
}
