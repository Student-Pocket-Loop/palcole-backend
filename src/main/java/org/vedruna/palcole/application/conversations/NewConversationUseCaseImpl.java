package org.vedruna.palcole.application.conversations;

import java.time.LocalDateTime;
import java.util.Optional;
import org.springframework.transaction.annotation.Transactional;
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
   * <p>Si ya existe una conversación de ese comprador sobre el mismo artículo la devuelve sin crear
   * otra, de forma que pulsar varias veces el botón de contacto sea idempotente. En caso contrario
   * fija la fecha de inicio al instante actual y delega en {@link
   * ConversationStorage#insertConversation(Conversation)}.
   *
   * @param newConversation datos de la conversación a crear
   * @return la conversación existente o la recién creada
   */
  @Override
  @Transactional
  public Conversation newConversation(Conversation newConversation) {
    Optional<Conversation> existing =
        conversationStorage.findConversationByItemAndBuyer(
            newConversation.getItemId(), newConversation.getBuyerId());

    if (existing.isPresent()) {
      return existing.get();
    }

    newConversation.setStartedAt(LocalDateTime.now());
    return conversationStorage.insertConversation(newConversation);
  }
}
