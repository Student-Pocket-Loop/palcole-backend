package org.vedruna.palcole.domain.ports.inbound.conversations;

/**
 * Puerto de entrada para eliminar una conversación.
 *
 * <p>Define el caso de uso que implementa la capa de aplicación y que retira la conversación
 * indicada junto con su contexto de mensajería asociado.
 */
public interface DeleteConversationUseCase {
  /**
   * Elimina la conversación identificada por {@code conversationId}.
   *
   * @param conversationId identificador de la conversación que se desea eliminar
   * @throws org.vedruna.palcole.domain.exception.conversations.ConversationNotFoundException si no
   *     existe una conversación con ese identificador
   */
  void deleteConversation(Integer conversationId);
}
