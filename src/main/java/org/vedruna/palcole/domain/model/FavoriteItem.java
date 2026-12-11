package org.vedruna.palcole.domain.model;

import java.util.Objects;

/**
 * Entidad de dominio que representa la marca de un usuario sobre un artículo como favorito.
 *
 * <p>Relaciona un usuario con un artículo para que pueda conservarlo en su lista de favoritos. La
 * combinación de usuario y artículo identifica de forma lógica el favorito. Es una clase mutable
 * sin dependencias de framework.
 */
public class FavoriteItem {
  /** Identificador único del favorito; nulo mientras no se ha persistido. */
  private Integer favoriteId;

  /** Identificador del usuario propietario del favorito. */
  private Integer userId;

  /** Identificador del artículo marcado como favorito. */
  private Integer itemId;

  /** Construye un favorito de artículo vacío. */
  public FavoriteItem() {}

  /** Devuelve el identificador único del favorito. */
  public Integer getFavoriteId() {
    return favoriteId;
  }

  /** Establece el identificador único del favorito. */
  public void setFavoriteId(Integer favoriteId) {
    this.favoriteId = favoriteId;
  }

  /** Devuelve el identificador del usuario propietario del favorito. */
  public Integer getUserId() {
    return userId;
  }

  /** Establece el identificador del usuario propietario del favorito. */
  public void setUserId(Integer userId) {
    this.userId = userId;
  }

  /** Devuelve el identificador del artículo favorito. */
  public Integer getItemId() {
    return itemId;
  }

  /** Establece el identificador del artículo favorito. */
  public void setItemId(Integer itemId) {
    this.itemId = itemId;
  }

  /**
   * Compara este favorito con otro objeto atendiendo únicamente a la pareja de usuario y artículo,
   * que es su clave lógica.
   *
   * @param o objeto con el que se compara
   * @return {@code true} si ambos favoritos representan la misma pareja usuario-artículo
   */
  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;
    FavoriteItem that = (FavoriteItem) o;
    return Objects.equals(userId, that.userId) && Objects.equals(itemId, that.itemId);
  }

  /**
   * Calcula un código hash coherente con {@link #equals(Object)} a partir del usuario y el
   * artículo.
   *
   * @return el código hash del favorito
   */
  @Override
  public int hashCode() {
    return Objects.hash(userId, itemId);
  }
}
