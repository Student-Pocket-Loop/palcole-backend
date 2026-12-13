package org.vedruna.palcole.infrastructure.adapters.inbound.dto.reviews;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import lombok.Data;

/** DTO de salida que representa una valoración entre participantes de un pedido entregado. */
@Schema(description = "Valoración de un participante sobre otro en un pedido entregado")
@Data
public class ReviewDTO {

  /** Identificador de la valoración. */
  Integer reviewId;

  /** Identificador de la transacción del mercadillo. */
  Integer transactionId;

  /** Identificador del artículo asociado. */
  Integer itemId;

  /** Identificador de la cuenta autora de la valoración. */
  Integer reviewerId;

  /** Identificador de la cuenta que recibe la valoración. */
  Integer revieweeId;

  /** Puntuación que asigna el autor a la otra parte de la transacción. */
  Integer rating;

  /** Comentario escrito por el autor de la valoración. */
  String comment;

  /** Fecha y hora de creación del registro. */
  LocalDateTime createdAt;

  /** Fecha y hora de borrado lógico, si la valoración se ha eliminado. */
  LocalDateTime deletedAt;
}
