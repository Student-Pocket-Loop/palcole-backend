package org.vedruna.palcole.infrastructure.adapters.inbound.dto.marketplace;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/** DTO de entrada para que un administrador cree una reserva en el marketplace. */
@Schema(description = "Datos para que ADMIN cree una reserva de marketplace")
@Data
public class InsertMarketplaceTransactionDTO {

  @NotNull(message = "El campo es obligatorio")
  @Schema(description = "Identificador del artículo disponible", example = "1")
  Integer itemId;

  @NotNull(message = "El campo es obligatorio")
  @Schema(description = "Identificador del comprador", example = "2")
  Integer buyerId;
}
