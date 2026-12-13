package org.vedruna.palcole.domain.ports.inbound.messages;

import java.util.List;
import org.vedruna.palcole.domain.model.Message;

/**
 * Puerto de entrada para consultar los mensajes de una conversación.
 *
 * <p>Permite cargar el historial completo o solo los mensajes posteriores a uno dado, de forma que
 * el cliente pueda actualizarse periódicamente sin descargar de nuevo toda la conversación.
 */
public interface SelectConversationMessagesUseCase {

  /**
   * Obtiene los mensajes de una conversación.
   *
   * @param conversationId identificador de la conversación.
   * @param afterMessageId último mensaje que ya tiene el cliente, o {@code null} para pedir todo.
   * @return mensajes en orden ascendente.
   */
  List<Message> selectMessages(Integer conversationId, Integer afterMessageId);
}
