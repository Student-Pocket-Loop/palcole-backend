package org.vedruna.palcole.application.conversations;

import java.util.List;
import org.springframework.transaction.annotation.Transactional;
import org.vedruna.palcole.domain.model.ConversationSummary;
import org.vedruna.palcole.domain.ports.inbound.conversations.SelectMyConversationsUseCase;
import org.vedruna.palcole.domain.ports.outbound.ConversationStorage;

/**
 * Implementación del caso de uso {@link SelectMyConversationsUseCase}.
 *
 * <p>Servicio de aplicación que delega en {@link ConversationStorage} la consulta de las
 * conversaciones en las que participa un usuario.
 */
public class SelectMyConversationsUseCaseImpl implements SelectMyConversationsUseCase {

  /** Puerto de salida para la persistencia de conversaciones. */
  private final ConversationStorage conversationStorage;

  /**
   * Construye la implementación del caso de uso.
   *
   * @param conversationStorage puerto de salida para la persistencia de conversaciones
   */
  public SelectMyConversationsUseCaseImpl(ConversationStorage conversationStorage) {
    this.conversationStorage = conversationStorage;
  }

  /**
   * {@inheritDoc}
   *
   * @param userId identificador del usuario autenticado
   * @return conversaciones del usuario ordenadas por actividad reciente
   */
  @Override
  @Transactional(readOnly = true)
  public List<ConversationSummary> selectMyConversations(Integer userId) {
    return conversationStorage.selectConversationsByUser(userId);
  }
}
