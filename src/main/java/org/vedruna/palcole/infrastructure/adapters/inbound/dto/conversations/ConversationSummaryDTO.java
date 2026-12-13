package org.vedruna.palcole.infrastructure.adapters.inbound.dto.conversations;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;
import org.vedruna.palcole.domain.model.enums.ListingType;
import org.vedruna.palcole.domain.model.enums.SaleStatus;

/**
 * DTO de salida con el resumen de una conversación para la bandeja de entrada.
 *
 * <p>Incluye al interlocutor, el artículo sobre el que se habla, el rol del usuario autenticado y
 * el último mensaje, de forma que el cliente pueda pintar la lista de chats sin peticiones
 * adicionales.
 */
@Schema(description = "Resumen de una conversación para la bandeja de entrada")
@Data
public class ConversationSummaryDTO {

  @Schema(description = "Identificador único de la conversación", example = "1")
  Integer conversationId;

  @Schema(description = "Identificador del artículo", example = "5")
  Integer itemId;

  @Schema(description = "Identificador del comprador", example = "3")
  Integer buyerId;

  @Schema(description = "Identificador del vendedor", example = "2")
  Integer sellerId;

  @Schema(
      description = "Rol del usuario autenticado en la conversación",
      example = "VENTA",
      allowableValues = {"COMPRA", "VENTA"})
  String role;

  @Schema(
      description = "Fecha y hora de inicio de la conversación",
      example = "2026-10-19T09:00:00")
  LocalDateTime startedAt;

  @Schema(description = "Datos del otro participante de la conversación")
  UserSummary otherUser;

  @Schema(description = "Datos del artículo sobre el que trata la conversación")
  ItemSummary item;

  @Schema(description = "Último mensaje de la conversación, o null si aún no hay mensajes")
  MessageSummary lastMessage;

  /** Datos mínimos del interlocutor. */
  @Schema(description = "Datos mínimos de un participante de la conversación")
  @Data
  public static class UserSummary {

    @Schema(description = "Identificador del usuario", example = "3")
    Integer userId;

    @Schema(description = "Nombre de usuario", example = "lucia")
    String username;
  }

  /** Datos mínimos del artículo. */
  @Schema(description = "Datos mínimos del artículo asociado a la conversación")
  @Data
  public static class ItemSummary {

    @Schema(description = "Identificador del artículo", example = "5")
    Integer itemId;

    @Schema(description = "Título del artículo", example = "Libro de programación")
    String title;

    @Schema(description = "Precio del artículo", example = "12.50")
    BigDecimal price;

    @Schema(description = "Tipo de publicación", example = "VENTA")
    ListingType listingType;

    @Schema(description = "Estado de venta", example = "DISPONIBLE")
    SaleStatus saleStatus;

    @Schema(description = "URL de la imagen principal")
    String imageUrl;
  }

  /** Datos mínimos del último mensaje. */
  @Schema(description = "Datos mínimos del último mensaje de la conversación")
  @Data
  public static class MessageSummary {

    @Schema(description = "Identificador del mensaje", example = "2")
    Integer messageId;

    @Schema(description = "Identificador del remitente", example = "2")
    Integer senderId;

    @Schema(description = "Contenido del mensaje")
    String content;

    @Schema(description = "Fecha y hora de envío", example = "2026-10-19T09:05:00")
    LocalDateTime sentAt;
  }
}
