package org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import lombok.Data;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.FavoritePromotionId;

/**
 * Entidad JPA que representa la relación de promoción favorita en la tabla {@code
 * favorite_promotions}.
 */
@Data
@Entity
@Table(name = "favorite_promotions")
@IdClass(FavoritePromotionId.class)
public class FavoritePromotionEntity {

  /** Identificador de la cuenta vinculada al recurso. */
  @Id
  @Column(name = "user_id")
  Integer userId;

  /** Identificador de la promoción asociada. */
  @Id
  @Column(name = "promotion_id")
  Integer promotionId;
}
