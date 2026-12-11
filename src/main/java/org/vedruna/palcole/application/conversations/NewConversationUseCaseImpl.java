package org.vedruna.palcole.application.conversations;

import java.time.LocalDateTime;
import org.vedruna.palcole.domain.model.Conversation;
import org.vedruna.palcole.domain.ports.inbound.conversations.NewConversationUseCase;
import org.vedruna.palcole.domain.ports.outbound.ConversationStorage;

/**
 * Implementación del caso de uso {@link NewConversationUseCase}.
 *
 * <p>Servicio de aplicación que abre una nueva conversación entre usuarios. Antes de persistir,
 * fija la marca temporal de inicio y delega la inserción en el puerto de salida {@link
 * ConversationStorage}.
 */
public class NewConversationUseCaseImpl implements NewConversationUseCase {

  /** Puerto de salida para la persistencia de conversaciones. */
  private final ConversationStorage conversationStorage;

  /**
   * Construye la implementación del caso de uso.
   *
   * @param conversationStorage puerto de salida para la persistencia de conversaciones
   */
  public NewConversationUseCaseImpl(ConversationStorage conversationStorage) {
    this.conversationStorage = conversationStorage;
  }

  /**
   * {@inheritDoc}
   *
   * <p>Establece la fecha de inicio al instante actual (ignorando el valor recibido) y delega en
   * {@link ConversationStorage#insertConversation(Conversation)}.
   *
   * @param newConversation datos de la conversación a crear
   * @return la conversación persistida, con la fecha de inicio asignada
   */
  @Override
  public Conversation newConversation(Conversation newConversation) {
    newConversation.setStartedAt(LocalDateTime.now());
    return conversationStorage.insertConversation(newConversation);
  }
}
