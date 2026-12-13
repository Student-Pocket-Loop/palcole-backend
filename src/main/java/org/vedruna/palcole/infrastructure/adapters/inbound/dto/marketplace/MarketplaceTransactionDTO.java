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

  /** Identificador de la transacción del mercadillo. */
  @Schema(accessMode = Schema.AccessMode.READ_ONLY)
  Integer transactionId;

  /** Identificador del artículo asociado. */
  Integer itemId;

  /** Identificador de la persona que compra o se interesa por el artículo. */
  Integer buyerId;

  /** Identificador de la persona que vende el artículo. */
  Integer sellerId;

  /** Importe registrado en la reserva. */
  @Schema(description = "Precio acordado al reservar el artículo")
  BigDecimal amount;

  /** Estado actual de la transacción del mercadillo. */
  MarketplaceTransactionStatus status;

  /** Fecha y hora de creación del registro. */
  LocalDateTime createdAt;

  /** Fecha y hora de confirmación de la entrega, si se produjo. */
  LocalDateTime completedAt;

  /** Fecha y hora de cancelación de la reserva, si se produjo. */
  LocalDateTime cancelledAt;
}
