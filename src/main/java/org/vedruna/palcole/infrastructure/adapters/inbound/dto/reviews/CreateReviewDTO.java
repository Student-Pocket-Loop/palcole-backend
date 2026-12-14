package org.vedruna.palcole.infrastructure.adapters.inbound.dto.reviews;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/** DTO de entrada con la puntuación y comentario para valorar un pedido entregado. */
@Schema(description = "Valoración de un pedido entregado")
@Data
public class CreateReviewDTO {

  /** Identificador de la transacción del mercadillo. */
  @NotNull(message = "El pedido es obligatorio")
  @Schema(description = "Identificador del pedido entregado", example = "1")
  Integer transactionId;

  /** Puntuación que asigna el autor a la otra parte de la transacción. */
  @NotNull(message = "La valoración es obligatoria")
  @Min(value = 1, message = "La valoración mínima es 1 estrella")
  @Max(value = 5, message = "La valoración máxima es 5 estrellas")
  @Schema(description = "Valoración entre 1 y 5 estrellas", example = "5")
  Integer rating;

  /** Comentario escrito por el autor de la valoración. */
  @NotBlank(message = "El comentario es obligatorio")
  @Size(max = 2000, message = "El comentario no puede superar los 2000 caracteres")
  @Schema(description = "Comentario de la valoración", example = "Entrega puntual y buen trato")
  String comment;
}
