package org.vedruna.palcole.infrastructure.adapters.inbound.dto.conversations;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

/** Datos de entrada para editar una conversación sin mensajes. */
@Data
@Schema(description = "Conversaciones - datos de actualización")
public class UpdateConversationDTO {

  /** Identificador del artículo asociado a la conversación tras la edición. */
  @NotNull
  @Positive
  @Schema(description = "Artículo de la conversación", example = "2")
  Integer itemId;

  /** Identificador del comprador asociado a la conversación tras la edición. */
  @NotNull
  @Positive
  @Schema(description = "Comprador de la conversación", example = "3")
  Integer buyerId;
}
