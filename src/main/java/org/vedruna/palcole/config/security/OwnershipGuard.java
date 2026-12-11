package org.vedruna.palcole.config.security;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.ConversationEntity;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.repository.AcademicItemRepository;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.repository.ConversationRepository;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.repository.MarketplaceTransactionRepository;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.repository.MessageRepository;

/**
 * Componente de autorización para validar la propiedad (ownership) o participación en recursos
 * desde expresiones {@code @PreAuthorize}.
 *
 * <p>Se registra con el nombre {@code ownershipGuard} para poder invocarlo desde anotaciones como
 * {@code @PreAuthorize("@ownershipGuard.isConversationParticipant(#id, #userId)")}. Cada
 * comprobación se ejecuta en una transacción de solo lectura y devuelve {@code false} ante
 * identificadores nulos o recursos inexistentes, denegando el acceso de forma segura.
 */
@Component("ownershipGuard")
@AllArgsConstructor
public class OwnershipGuard {

  /** Repositorio de artículos académicos para comprobar la propiedad de un anuncio. */
  private final AcademicItemRepository academicItemRepository;

  /** Repositorio de conversaciones para comprobar la participación en un chat. */
  private final ConversationRepository conversationRepository;

  /** Repositorio de transacciones de marketplace para comprobar comprador o vendedor. */
  private final MarketplaceTransactionRepository marketplaceTransactionRepository;

  /** Repositorio de mensajes para comprobar remitente o participación en la conversación. */
  private final MessageRepository messageRepository;

  /**
   * Comprueba si un usuario es el propietario (estudiante) de un artículo académico.
   *
   * @param itemId identificador del artículo académico.
   * @param userId identificador del usuario a comprobar.
   * @return {@code true} si el usuario es el propietario del artículo; {@code false} en caso
   *     contrario, si algún identificador es nulo o si el artículo no existe.
   */
  @Transactional(readOnly = true)
  public boolean isAcademicItemOwner(Integer itemId, Integer userId) {
    if (itemId == null || userId == null) {
      return false;
    }
    return academicItemRepository
        .findById(itemId)
        .map(item -> item.getStudent() != null && userId.equals(item.getStudent().getUserId()))
        .orElse(false);
  }

  /**
   * Comprueba si un usuario participa en una conversación, ya sea como comprador o como vendedor
   * del artículo asociado.
   *
   * @param conversationId identificador de la conversación.
   * @param userId identificador del usuario a comprobar.
   * @return {@code true} si el usuario participa en la conversación; {@code false} en caso
   *     contrario, si algún identificador es nulo o si la conversación no existe.
   */
  @Transactional(readOnly = true)
  public boolean isConversationParticipant(Integer conversationId, Integer userId) {
    if (conversationId == null || userId == null) {
      return false;
    }
    return conversationRepository
        .findById(conversationId)
        .map(conv -> isParticipant(conv, userId))
        .orElse(false);
  }

  /**
   * Comprueba si un usuario es el remitente de un mensaje.
   *
   * @param messageId identificador del mensaje.
   * @param userId identificador del usuario a comprobar.
   * @return {@code true} si el usuario envió el mensaje; {@code false} en caso contrario, si algún
   *     identificador es nulo o si el mensaje no existe.
   */
  @Transactional(readOnly = true)
  public boolean isMessageSender(Integer messageId, Integer userId) {
    if (messageId == null || userId == null) {
      return false;
    }
    return messageRepository
        .findById(messageId)
        .map(msg -> msg.getSender() != null && userId.equals(msg.getSender().getUserId()))
        .orElse(false);
  }

  /**
   * Comprueba si un usuario puede interactuar con un mensaje, bien porque es su remitente o bien
   * porque participa en la conversación a la que pertenece.
   *
   * @param messageId identificador del mensaje.
   * @param userId identificador del usuario a comprobar.
   * @return {@code true} si el usuario es remitente o participante de la conversación; {@code
   *     false} en caso contrario, si algún identificador es nulo o si el mensaje no existe.
   */
  @Transactional(readOnly = true)
  public boolean isMessageParticipant(Integer messageId, Integer userId) {
    if (messageId == null || userId == null) {
      return false;
    }
    return messageRepository
        .findById(messageId)
        .map(
            msg ->
                (msg.getSender() != null && userId.equals(msg.getSender().getUserId()))
                    || (msg.getConversation() != null
                        && isParticipant(msg.getConversation(), userId)))
        .orElse(false);
  }

  /**
   * Comprueba si un usuario participa en una transacción de marketplace como comprador o vendedor.
   *
   * @param transactionId identificador de la transacción.
   * @param userId identificador del usuario a comprobar.
   * @return {@code true} si el usuario es comprador o vendedor de la transacción; {@code false} en
   *     caso contrario, si algún identificador es nulo o si la transacción no existe.
   */
  @Transactional(readOnly = true)
  public boolean isMarketplaceTransactionParticipant(Integer transactionId, Integer userId) {
    if (transactionId == null || userId == null) {
      return false;
    }
    return marketplaceTransactionRepository
        .findById(transactionId)
        .map(
            transaction ->
                (transaction.getBuyer() != null
                        && userId.equals(transaction.getBuyer().getUserId()))
                    || (transaction.getSeller() != null
                        && userId.equals(transaction.getSeller().getUserId())))
        .orElse(false);
  }

  /**
   * Determina si un usuario es comprador o vendedor del artículo de una conversación.
   *
   * @param conversation conversación a evaluar.
   * @param userId identificador del usuario a comprobar.
   * @return {@code true} si el usuario es el comprador o el estudiante propietario del artículo;
   *     {@code false} en caso contrario.
   */
  private boolean isParticipant(ConversationEntity conversation, Integer userId) {
    boolean isBuyer =
        conversation.getBuyer() != null && userId.equals(conversation.getBuyer().getUserId());
    boolean isSeller =
        conversation.getItem() != null
            && conversation.getItem().getStudent() != null
            && userId.equals(conversation.getItem().getStudent().getUserId());
    return isBuyer || isSeller;
  }
}
