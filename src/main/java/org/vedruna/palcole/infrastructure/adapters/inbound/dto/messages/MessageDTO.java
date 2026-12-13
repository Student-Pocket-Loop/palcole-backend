package org.vedruna.palcole.infrastructure.adapters.inbound.dto.messages;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import lombok.Data;

/** DTO de salida que representa un mensaje enviado dentro de una conversación. */
@Schema(description = "Representación de un mensaje enviado dentro de una conversación")
@Data
public class MessageDTO {

  /** Identificador del mensaje dentro del sistema. */
  @Schema(
      description = "Identificador único del mensaje",
      example = "1",
      accessMode = Schema.AccessMode.READ_ONLY)
  Integer messageId;

  /** Identificador de la conversación. */
  @Schema(
      description = "Identificador de la conversación a la que pertenece el mensaje",
      example = "12")
  Integer conversationId;

  /** Identificador de la persona que envía el mensaje. */
  @Schema(description = "Identificador del usuario que envía el mensaje", example = "8")
  Integer senderId;

  /** Texto que se envía en el mensaje. */
  @Schema(
      description = "Contenido de texto del mensaje",
      example = "Hola, ¿sigue disponible el libro?")
  String content;

  /** Fecha y hora en que se envió el mensaje. */
  @Schema(
      description = "Fecha y hora en la que se envió el mensaje",
      example = "2026-11-23T19:20:00",
      accessMode = Schema.AccessMode.READ_ONLY)
  LocalDateTime sentAt;
}
