package org.vedruna.palcole.infrastructure.adapters.inbound.dto.reviews;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/** Datos editables de una valoración. */
@Schema(description = "Edición de una valoración")
@Data
public class UpdateReviewDTO {

  /** Puntuación que sustituye a la anterior, de una a cinco estrellas. */
  @NotNull(message = "La valoración es obligatoria")
  @Min(value = 1, message = "La valoración mínima es 1 estrella")
  @Max(value = 5, message = "La valoración máxima es 5 estrellas")
  @Schema(description = "Valoración entre 1 y 5 estrellas", example = "5")
  Integer rating;

  /** Comentario que sustituye al anterior, de hasta 2000 caracteres. */
  @NotBlank(message = "El comentario es obligatorio")
  @Size(max = 2000, message = "El comentario no puede superar los 2000 caracteres")
  @Schema(description = "Comentario de la valoración", example = "Entrega puntual y buen trato")
  String comment;
}
