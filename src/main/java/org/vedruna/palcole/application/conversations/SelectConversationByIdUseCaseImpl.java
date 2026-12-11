package org.vedruna.palcole.application.conversations;

import org.vedruna.palcole.domain.model.Conversation;
import org.vedruna.palcole.domain.ports.inbound.conversations.SelectConversationByIdUseCase;
import org.vedruna.palcole.domain.ports.outbound.ConversationStorage;

/**
 * Implementación del caso de uso {@link SelectConversationByIdUseCase}.
 *
 * <p>Servicio de aplicación que recupera una conversación por su identificador delegando la
 * consulta en el puerto de salida {@link ConversationStorage}.
 */
public class SelectConversationByIdUseCaseImpl implements SelectConversationByIdUseCase {

  /** Puerto de salida para la persistencia de conversaciones. */
  private final ConversationStorage conversationStorage;

  /**
   * Construye la implementación del caso de uso.
   *
   * @param conversationStorage puerto de salida para la persistencia de conversaciones
   */
  public SelectConversationByIdUseCaseImpl(ConversationStorage conversationStorage) {
    this.conversationStorage = conversationStorage;
  }

  /**
   * {@inheritDoc}
   *
   * <p>Consulta la conversación mediante {@link ConversationStorage#findConversationById(Integer)}.
   *
   * @param conversationId identificador de la conversación
   * @return la conversación encontrada
   */
  @Override
  public Conversation selectConversationById(Integer conversationId) {
    return conversationStorage.findConversationById(conversationId);
  }
}
