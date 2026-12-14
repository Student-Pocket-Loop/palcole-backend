package org.vedruna.palcole.infrastructure.adapters.inbound.dto.marketplace;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

/** Reemplazo de los datos editables de una reserva activa desde administración. */
@Schema(description = "Artículo y comprador de la reserva activa")
@Data
public class UpdateMarketplaceTransactionDTO {

  /** Identificador del artículo que quedará reservado. */
  @NotNull
  @Positive
  @Schema(description = "Artículo actual o nuevo artículo disponible para venta", example = "1")
  Integer itemId;

  /** Identificador del comprador que tendrá asignada la reserva. */
  @NotNull
  @Positive
  @Schema(description = "Identificador del comprador", example = "3")
  Integer buyerId;
}
