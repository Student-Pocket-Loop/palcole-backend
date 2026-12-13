package org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity;

import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Clave primaria compuesta de la tabla favorite_items. */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FavoriteItemId implements Serializable {

  /** Versión de serialización de la clave compuesta. */
  private static final long serialVersionUID = 1L;

  /** Identificador de la cuenta vinculada al recurso. */
  private Integer userId;

  /** Identificador del artículo asociado. */
  private Integer itemId;
}
