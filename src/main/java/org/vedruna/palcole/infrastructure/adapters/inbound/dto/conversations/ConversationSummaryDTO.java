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

  /** Identificador de la conversación. */
  @Schema(description = "Identificador único de la conversación", example = "1")
  Integer conversationId;

  /** Identificador del artículo asociado. */
  @Schema(description = "Identificador del artículo", example = "5")
  Integer itemId;

  /** Identificador de la persona que compra o se interesa por el artículo. */
  @Schema(description = "Identificador del comprador", example = "3")
  Integer buyerId;

  /** Identificador de la persona que vende el artículo. */
  @Schema(description = "Identificador del vendedor", example = "2")
  Integer sellerId;

  /** Papel del usuario solicitante dentro de la conversación. */
  @Schema(
      description = "Rol del usuario autenticado en la conversación",
      example = "VENTA",
      allowableValues = {"COMPRA", "VENTA"})
  String role;

  /** Fecha y hora de apertura de la conversación. */
  @Schema(
      description = "Fecha y hora de inicio de la conversación",
      example = "2026-10-19T09:00:00")
  LocalDateTime startedAt;

  /** Datos resumidos de la otra persona que participa en el chat. */
  @Schema(description = "Datos del otro participante de la conversación")
  UserSummary otherUser;

  /** Resumen del artículo asociado a la conversación. */
  @Schema(description = "Datos del artículo sobre el que trata la conversación")
  ItemSummary item;

  /** Último mensaje registrado en la conversación, si existe. */
  @Schema(description = "Último mensaje de la conversación, o null si aún no hay mensajes")
  MessageSummary lastMessage;

  /** Datos mínimos del interlocutor. */
  @Schema(description = "Datos mínimos de un participante de la conversación")
  @Data
  public static class UserSummary {

    /** Identificador de la cuenta vinculada al recurso. */
    @Schema(description = "Identificador del usuario", example = "3")
    Integer userId;

    /** Nombre que identifica a la cuenta al iniciar sesión. */
    @Schema(description = "Nombre de usuario", example = "lucia")
    String username;
  }

  /** Datos mínimos del artículo. */
  @Schema(description = "Datos mínimos del artículo asociado a la conversación")
  @Data
  public static class ItemSummary {

    /** Identificador del artículo asociado. */
    @Schema(description = "Identificador del artículo", example = "5")
    Integer itemId;

    /** Título visible del recurso en el catálogo. */
    @Schema(description = "Título del artículo", example = "Libro de programación")
    String title;

    /** Importe de venta anunciado para el artículo. */
    @Schema(description = "Precio del artículo", example = "12.50")
    BigDecimal price;

    /** Modalidad de publicación del artículo. */
    @Schema(description = "Tipo de publicación", example = "VENTA")
    ListingType listingType;

    /** Disponibilidad del artículo para el mercadillo. */
    @Schema(description = "Estado de venta", example = "DISPONIBLE")
    SaleStatus saleStatus;

    /** URL pública de la imagen que consume el cliente. */
    @Schema(description = "URL de la imagen principal")
    String imageUrl;
  }

  /** Datos mínimos del último mensaje. */
  @Schema(description = "Datos mínimos del último mensaje de la conversación")
  @Data
  public static class MessageSummary {

    /** Identificador del mensaje dentro del sistema. */
    @Schema(description = "Identificador del mensaje", example = "2")
    Integer messageId;

    /** Identificador de la persona que envía el mensaje. */
    @Schema(description = "Identificador del remitente", example = "2")
    Integer senderId;

    /** Texto que se envía en el mensaje. */
    @Schema(description = "Contenido del mensaje")
    String content;

    /** Fecha y hora en que se envió el mensaje. */
    @Schema(description = "Fecha y hora de envío", example = "2026-10-19T09:05:00")
    LocalDateTime sentAt;
  }
}
