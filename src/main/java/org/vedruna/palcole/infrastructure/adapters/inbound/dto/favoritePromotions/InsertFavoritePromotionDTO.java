package org.vedruna.palcole.infrastructure.adapters.inbound.dto.favoritePromotions;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/** DTO de entrada con los datos necesarios para marcar una promoción como favorita. */
@Schema(description = "Datos requeridos para marcar una promoción como favorita")
@Data
public class InsertFavoritePromotionDTO {

  /** Identificador de la cuenta vinculada al recurso. */
  @Schema(
      description = "Identificador del usuario que guarda la promoción",
      example = "1",
      requiredMode = Schema.RequiredMode.REQUIRED)
  @NotNull(message = "El campo es obligatorio")
  Integer userId;

  /** Identificador de la promoción asociada. */
  @Schema(
      description = "Identificador de la promoción que se desea guardar como favorita",
      example = "5",
      requiredMode = Schema.RequiredMode.REQUIRED)
  @NotNull(message = "El campo es obligatorio")
  Integer promotionId;
}
