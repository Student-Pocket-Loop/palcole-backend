package org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import lombok.Data;

/**
 * Entidad JPA que representa la relación de artículo favorito en la tabla {@code favorite_items}.
 */
@Data
@Entity
@Table(name = "favorite_items")
@IdClass(FavoriteItemId.class)
public class FavoriteItemEntity {

  /** Identificador de la cuenta vinculada al recurso. */
  @Id
  @Column(name = "user_id")
  Integer userId;

  /** Identificador del artículo asociado. */
  @Id
  @Column(name = "item_id")
  Integer itemId;
}
