package org.vedruna.palcole.infrastructure.adapters.inbound.dto.marketplace;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;
import org.vedruna.palcole.domain.model.enums.MarketplaceTransactionStatus;

/** DTO de salida que representa una transacción de reserva o compra en el marketplace. */
@Schema(description = "Reserva o compra de un artículo del marketplace")
@Data
public class MarketplaceTransactionDTO {

  @Schema(accessMode = Schema.AccessMode.READ_ONLY)
  Integer transactionId;

  Integer itemId;

  Integer buyerId;

  Integer sellerId;

  @Schema(description = "Precio acordado al reservar el artículo")
  BigDecimal amount;

  MarketplaceTransactionStatus status;

  LocalDateTime createdAt;

  LocalDateTime completedAt;

  LocalDateTime cancelledAt;
}
