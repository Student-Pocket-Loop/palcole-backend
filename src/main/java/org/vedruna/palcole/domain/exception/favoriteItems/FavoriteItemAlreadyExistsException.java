package org.vedruna.palcole.domain.exception.favoriteItems;

import org.vedruna.palcole.domain.exception.ResourceAlreadyExistsException;

/**
 * Excepción de dominio que indica que ya existe el favorito de artículo con esa clave.
 *
 * <p>Se lanza al intentar marcar como favorito un artículo que el usuario ya tenía guardado, ya que
 * la pareja usuario-artículo debe ser única.
 */
public class FavoriteItemAlreadyExistsException extends ResourceAlreadyExistsException {

  /**
   * Crea la excepción para la pareja usuario-artículo indicada.
   *
   * @param userId identificador del usuario propietario del favorito
   * @param itemId identificador del artículo marcado como favorito
   */
  public FavoriteItemAlreadyExistsException(Integer userId, Integer itemId) {
    super("Ya existe el favorito de artículo" + " con userId: " + userId + " e itemId: " + itemId);
  }
}
