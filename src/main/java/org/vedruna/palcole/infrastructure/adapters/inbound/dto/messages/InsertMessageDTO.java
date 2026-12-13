package org.vedruna.palcole.infrastructure.adapters.inbound.dto.messages;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/** DTO de entrada con los datos necesarios para enviar un nuevo mensaje en una conversación. */
@Schema(description = "Datos requeridos para enviar un nuevo mensaje en una conversación")
@Data
public class InsertMessageDTO {

  /** Identificador de la conversación. */
  @Schema(
      description = "Identificador de la conversación destino",
      example = "12",
      requiredMode = Schema.RequiredMode.REQUIRED)
  @NotNull(message = "El campo es obligatorio")
  Integer conversationId;

  /** Identificador de la persona que envía el mensaje. */
  @Schema(
      description = "Identificador del usuario remitente",
      example = "8",
      requiredMode = Schema.RequiredMode.REQUIRED)
  @NotNull(message = "El campo es obligatorio")
  Integer senderId;

  /** Texto que se envía en el mensaje. */
  @Schema(
      description = "Contenido del mensaje",
      example = "Hola, ¿sigue disponible el libro?",
      requiredMode = Schema.RequiredMode.REQUIRED)
  @NotBlank(message = "El mensaje no puede estar vacio")
  String content;
}
