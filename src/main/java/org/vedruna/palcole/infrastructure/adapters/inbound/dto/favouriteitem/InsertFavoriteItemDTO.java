package org.vedruna.palcole.infrastructure.adapters.inbound.dto.favouriteitem;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/** DTO de entrada con los datos necesarios para marcar un artículo académico como favorito. */
@Schema(description = "Datos requeridos para marcar un artículo académico como favorito")
@Data
public class InsertFavoriteItemDTO {

  /** Identificador de la cuenta vinculada al recurso. */
  @Schema(
      description = "Identificador del usuario que guarda el artículo",
      example = "1",
      requiredMode = Schema.RequiredMode.REQUIRED)
  @NotNull(message = "El campo es obligatorio")
  Integer userId;

  /** Identificador del artículo asociado. */
  @Schema(
      description = "Identificador del artículo académico que se desea guardar como favorito",
      example = "10",
      requiredMode = Schema.RequiredMode.REQUIRED)
  @NotNull(message = "El campo es obligatorio")
  Integer itemId;
}
