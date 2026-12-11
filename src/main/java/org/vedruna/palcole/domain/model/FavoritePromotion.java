package org.vedruna.palcole.domain.model;

import java.util.Objects;

/**
 * Entidad de dominio que representa la marca de un usuario sobre una promoción como favorita.
 *
 * <p>Relaciona un usuario con una promoción para que pueda conservarla en su lista de favoritos. La
 * combinación de usuario y promoción identifica de forma lógica el favorito. Es una clase mutable
 * sin dependencias de framework.
 */
public class FavoritePromotion {
  /** Identificador único del favorito; nulo mientras no se ha persistido. */
  private Integer favoriteId;

  /** Identificador del usuario propietario del favorito. */
  private Integer userId;

  /** Identificador de la promoción marcada como favorita. */
  private Integer promotionId;

  /** Construye un favorito de promoción vacío. */
  public FavoritePromotion() {}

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

  /** Devuelve el identificador de la promoción favorita. */
  public Integer getPromotionId() {
    return promotionId;
  }

  /** Establece el identificador de la promoción favorita. */
  public void setPromotionId(Integer promotionId) {
    this.promotionId = promotionId;
  }

  /**
   * Compara este favorito con otro objeto atendiendo únicamente a la pareja de usuario y promoción,
   * que es su clave lógica.
   *
   * @param o objeto con el que se compara
   * @return {@code true} si ambos favoritos representan la misma pareja usuario-promoción
   */
  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;
    FavoritePromotion that = (FavoritePromotion) o;
    return Objects.equals(userId, that.userId) && Objects.equals(promotionId, that.promotionId);
  }

  /**
   * Calcula un código hash coherente con {@link #equals(Object)} a partir del usuario y la
   * promoción.
   *
   * @return el código hash del favorito
   */
  @Override
  public int hashCode() {
    return Objects.hash(userId, promotionId);
  }
}
