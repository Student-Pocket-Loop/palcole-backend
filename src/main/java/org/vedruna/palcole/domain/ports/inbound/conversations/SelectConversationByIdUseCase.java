package org.vedruna.palcole.domain.ports.inbound.conversations;

import org.vedruna.palcole.domain.model.Conversation;

/**
 * Puerto de entrada para consultar una conversación por su identificador.
 *
 * <p>Define el caso de uso que implementa la capa de aplicación y que recupera los datos del hilo
 * de mensajería solicitado para que los adaptadores de entrada puedan mostrarlo.
 */
public interface SelectConversationByIdUseCase {
  /**
   * Recupera la conversación identificada por {@code conversationId}.
   *
   * @param conversationId identificador de la conversación que se desea consultar
   * @return la conversación encontrada, con su artículo, su comprador y su fecha de inicio
   * @throws org.vedruna.palcole.domain.exception.conversations.ConversationNotFoundException si no
   *     existe una conversación con ese identificador
   */
  Conversation selectConversationById(Integer conversationId);
}
