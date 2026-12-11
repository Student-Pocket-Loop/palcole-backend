package org.vedruna.palcole.application.conversations;

import org.vedruna.palcole.domain.ports.inbound.conversations.DeleteConversationUseCase;
import org.vedruna.palcole.domain.ports.outbound.ConversationStorage;

/**
 * Implementación del caso de uso {@link DeleteConversationUseCase}.
 *
 * <p>Servicio de aplicación que elimina una conversación. El borrado se delega en el puerto de
 * salida {@link ConversationStorage}, que gestiona el arrastre de los mensajes asociados.
 */
public class DeleteConversationUseCaseImpl implements DeleteConversationUseCase {

  /** Puerto de salida para la persistencia de conversaciones. */
  private final ConversationStorage conversationStorage;

  /**
   * Construye la implementación del caso de uso.
   *
   * @param conversationStorage puerto de salida para la persistencia de conversaciones
   */
  public DeleteConversationUseCaseImpl(ConversationStorage conversationStorage) {
    this.conversationStorage = conversationStorage;
  }

  /**
   * {@inheritDoc}
   *
   * <p>Invoca {@link ConversationStorage#deleteConversation(Integer)}.
   *
   * @param conversationId identificador de la conversación a eliminar
   */
  @Override
  public void deleteConversation(Integer conversationId) {
    conversationStorage.deleteConversation(conversationId);
  }
}
