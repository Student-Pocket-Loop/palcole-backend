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
 */
@Component("ownershipGuard")
@AllArgsConstructor
public class OwnershipGuard {

  private final AcademicItemRepository academicItemRepository;
  private final ConversationRepository conversationRepository;
  private final MarketplaceTransactionRepository marketplaceTransactionRepository;
  private final MessageRepository messageRepository;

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
