package org.vedruna.palcole.infrastructure.adapters.inbound.dto.favouriteitem;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

/** Datos de entrada para editar un artículo favorito. */
@Data
@Schema(description = "Artículos favoritos - datos de actualización")
public class UpdateFavoriteItemDTO {

  /** Identificador del artículo que pasa a estar guardado como favorito. */
  @NotNull
  @Positive
  @Schema(description = "Nuevo artículo del favorito", example = "2")
  Integer newItemId;
}
