package org.vedruna.palcole.application.conversations;

import org.vedruna.palcole.domain.model.Conversation;
import org.vedruna.palcole.domain.ports.inbound.conversations.UpdateConversationUseCase;
import org.vedruna.palcole.domain.ports.outbound.ConversationStorage;

/** Implementación del caso de uso de edición de una conversación sin mensajes. */
public class UpdateConversationUseCaseImpl implements UpdateConversationUseCase {

  /** Puerto de persistencia que aplica la actualización. */
  private final ConversationStorage conversationStorage;

  /**
   * Construye el caso de uso con su puerto de persistencia.
   *
   * @param conversationStorage puerto de salida para guardar la actualización
   */
  public UpdateConversationUseCaseImpl(ConversationStorage conversationStorage) {
    this.conversationStorage = conversationStorage;
  }

  /** {@inheritDoc} */
  @Override
  public Conversation updateConversation(Integer conversationId, Integer itemId, Integer buyerId) {
    return conversationStorage.updateConversation(conversationId, itemId, buyerId);
  }
}
