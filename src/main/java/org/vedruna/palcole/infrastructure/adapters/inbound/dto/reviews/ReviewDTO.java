package org.vedruna.palcole.infrastructure.adapters.inbound.dto.reviews;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import lombok.Data;

/** DTO de salida que representa una valoración entre participantes de un pedido entregado. */
@Schema(description = "Valoración de un participante sobre otro en un pedido entregado")
@Data
public class ReviewDTO {

  Integer reviewId;
  Integer transactionId;
  Integer itemId;
  Integer reviewerId;
  Integer revieweeId;
  Integer rating;
  String comment;
  LocalDateTime createdAt;
  LocalDateTime deletedAt;
}
