package org.vedruna.palcole.infrastructure.adapters.inbound.dto.favoritePromotions;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/** DTO de salida que representa una promoción marcada como favorita por un usuario. */
@Schema(description = "Representación de una promoción marcada como favorita por un usuario")
@Data
public class FavoritePromotionDTO {

  /** Identificador de la cuenta vinculada al recurso. */
  @Schema(description = "Identificador único del usuario", example = "1")
  Integer userId;

  /** Identificador de la promoción asociada. */
  @Schema(description = "Identificador único de la promoción favorita", example = "5")
  Integer promotionId;
}
