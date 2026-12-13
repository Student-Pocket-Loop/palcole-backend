package org.vedruna.palcole.infrastructure.adapters.inbound.dto.messages;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/** DTO de entrada con el nuevo contenido para actualizar un mensaje existente. */
@Schema(description = "Datos requeridos para actualizar el contenido de un mensaje existente")
@Data
public class UpdateMessageDTO {

  /** Texto que se envía en el mensaje. */
  @Schema(
      description = "Nuevo contenido del mensaje",
      example = "Hola, ¿podemos quedar mañana en la entrada?",
      requiredMode = Schema.RequiredMode.REQUIRED)
  @NotBlank(message = "El mensaje no puede estar vacio")
  String content;
}
