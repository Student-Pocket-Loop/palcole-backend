package org.vedruna.palcole.application.conversations;

import org.vedruna.palcole.domain.model.Conversation;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;
import org.vedruna.palcole.domain.ports.inbound.conversations.SelectAllConversationsUseCase;
import org.vedruna.palcole.domain.ports.outbound.ConversationStorage;

/**
 * Implementación del caso de uso {@link SelectAllConversationsUseCase}.
 *
 * <p>Servicio de aplicación que devuelve el listado paginado de conversaciones delegando la
 * consulta en el puerto de salida {@link ConversationStorage}.
 */
public class SelectAllConversationsUseCaseImpl implements SelectAllConversationsUseCase {

  /** Puerto de salida para la persistencia de conversaciones. */
  private final ConversationStorage conversationStorage;

  /**
   * Construye la implementación del caso de uso.
   *
   * @param conversationStorage puerto de salida para la persistencia de conversaciones
   */
  public SelectAllConversationsUseCaseImpl(ConversationStorage conversationStorage) {
    this.conversationStorage = conversationStorage;
  }

  /**
   * {@inheritDoc}
   *
   * <p>Delega el listado paginado en {@link
   * ConversationStorage#selectAllConversations(PageableModel)}.
   *
   * @param pageableModel parámetros de paginación solicitados
   * @return página de conversaciones
   */
  @Override
  public PageModel<Conversation> selectAllConversations(PageableModel pageableModel) {
    return conversationStorage.selectAllConversations(pageableModel);
  }
}
