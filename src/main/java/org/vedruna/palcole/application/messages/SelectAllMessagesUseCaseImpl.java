package org.vedruna.palcole.application.messages;

import org.vedruna.palcole.domain.model.Message;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;
import org.vedruna.palcole.domain.ports.inbound.messages.SelectAllMessagesUseCase;
import org.vedruna.palcole.domain.ports.outbound.MessageStorage;

/**
 * Implementación del caso de uso {@link SelectAllMessagesUseCase}.
 *
 * <p>Servicio de aplicación que devuelve el listado paginado de mensajes delegando la consulta en
 * el puerto de salida {@link MessageStorage}.
 */
public class SelectAllMessagesUseCaseImpl implements SelectAllMessagesUseCase {

  /** Puerto de salida para la persistencia de mensajes. */
  private final MessageStorage messageStorage;

  /**
   * Construye la implementación del caso de uso.
   *
   * @param messageStorage puerto de salida para la persistencia de mensajes
   */
  public SelectAllMessagesUseCaseImpl(MessageStorage messageStorage) {
    this.messageStorage = messageStorage;
  }

  /**
   * {@inheritDoc}
   *
   * <p>Delega el listado paginado en {@link MessageStorage#selectAllMessages(PageableModel)}.
   *
   * @param pageableModel parámetros de paginación solicitados
   * @return página de mensajes
   */
  @Override
  public PageModel<Message> selectAllMessages(PageableModel pageableModel) {
    return messageStorage.selectAllMessages(pageableModel);
  }
}
