package org.vedruna.palcole.infrastructure.adapters.inbound.dto.favoritePromotions;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

/** Datos de entrada para editar una promoción favorita. */
@Data
@Schema(description = "Promociones favoritas - datos de actualización")
public class UpdateFavoritePromotionDTO {

  /** Identificador de la promoción que pasa a estar guardada como favorita. */
  @NotNull
  @Positive
  @Schema(description = "Nueva promoción del favorito", example = "2")
  Integer newPromotionId;
}
