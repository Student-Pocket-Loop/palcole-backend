package org.vedruna.palcole.application.messages;

import org.vedruna.palcole.domain.model.Message;
import org.vedruna.palcole.domain.ports.inbound.messages.SelectMessageByIdUseCase;
import org.vedruna.palcole.domain.ports.outbound.MessageStorage;

/**
 * Implementación del caso de uso {@link SelectMessageByIdUseCase}.
 *
 * <p>Servicio de aplicación que recupera un mensaje por su identificador delegando la consulta en
 * el puerto de salida {@link MessageStorage}.
 */
public class SelectMessageByIdUseCaseImpl implements SelectMessageByIdUseCase {

  /** Puerto de salida para la persistencia de mensajes. */
  private final MessageStorage messageStorage;

  /**
   * Construye la implementación del caso de uso.
   *
   * @param messageStorage puerto de salida para la persistencia de mensajes
   */
  public SelectMessageByIdUseCaseImpl(MessageStorage messageStorage) {
    this.messageStorage = messageStorage;
  }

  /**
   * {@inheritDoc}
   *
   * <p>Consulta el mensaje mediante {@link MessageStorage#findMessageById(Integer)}.
   *
   * @param messageId identificador del mensaje
   * @return el mensaje encontrado
   */
  @Override
  public Message selectMessageById(Integer messageId) {
    return messageStorage.findMessageById(messageId);
  }
}
