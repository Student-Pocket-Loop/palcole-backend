package org.vedruna.palcole.application.messages;

import java.util.List;
import org.springframework.transaction.annotation.Transactional;
import org.vedruna.palcole.domain.model.Message;
import org.vedruna.palcole.domain.ports.inbound.messages.SelectConversationMessagesUseCase;
import org.vedruna.palcole.domain.ports.outbound.MessageStorage;

/**
 * Implementación del caso de uso {@link SelectConversationMessagesUseCase}.
 *
 * <p>Servicio de aplicación que delega en {@link MessageStorage} la consulta del historial de una
 * conversación.
 */
public class SelectConversationMessagesUseCaseImpl implements SelectConversationMessagesUseCase {

  /** Puerto de salida para la persistencia de mensajes. */
  private final MessageStorage messageStorage;

  /**
   * Construye la implementación del caso de uso.
   *
   * @param messageStorage puerto de salida para la persistencia de mensajes
   */
  public SelectConversationMessagesUseCaseImpl(MessageStorage messageStorage) {
    this.messageStorage = messageStorage;
  }

  /**
   * {@inheritDoc}
   *
   * @param conversationId identificador de la conversación
   * @param afterMessageId último mensaje que ya tiene el cliente
   * @return mensajes de la conversación en orden ascendente
   */
  @Override
  @Transactional(readOnly = true)
  public List<Message> selectMessages(Integer conversationId, Integer afterMessageId) {
    return messageStorage.selectMessagesByConversation(conversationId, afterMessageId);
  }
}
