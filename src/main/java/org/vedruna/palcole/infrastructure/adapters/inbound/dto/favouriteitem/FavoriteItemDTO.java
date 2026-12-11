package org.vedruna.palcole.infrastructure.adapters.inbound.dto.favouriteitem;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/** DTO de salida que representa un artículo académico marcado como favorito por un usuario. */
@Schema(
    description = "Representación de un artículo académico marcado como favorito por un usuario")
@Data
public class FavoriteItemDTO {

  @Schema(description = "Identificador único del usuario", example = "1")
  Integer userId;

  @Schema(description = "Identificador único del artículo académico favorito", example = "10")
  Integer itemId;
}
