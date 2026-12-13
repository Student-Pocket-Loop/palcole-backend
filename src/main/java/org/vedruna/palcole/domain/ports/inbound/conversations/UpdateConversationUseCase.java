package org.vedruna.palcole.domain.ports.inbound.conversations;

import org.vedruna.palcole.domain.model.Conversation;

/** Caso de uso para editar una conversación sin mensajes. */
public interface UpdateConversationUseCase {

  /**
   * Actualiza una conversación sin mensajes.
   *
   * @param conversationId identificador de la conversación que se quiere editar
   * @param itemId identificador del artículo asociado tras la edición
   * @param buyerId identificador del comprador asociado tras la edición
   * @return la conversación actualizada
   */
  Conversation updateConversation(Integer conversationId, Integer itemId, Integer buyerId);
}
