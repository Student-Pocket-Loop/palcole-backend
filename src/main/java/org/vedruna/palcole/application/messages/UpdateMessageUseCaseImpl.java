package org.vedruna.palcole.application.messages;

import org.vedruna.palcole.domain.model.Message;
import org.vedruna.palcole.domain.ports.inbound.messages.UpdateMessageUseCase;
import org.vedruna.palcole.domain.ports.outbound.MessageStorage;

/**
 * Implementación del caso de uso {@link UpdateMessageUseCase}.
 *
 * <p>Servicio de aplicación que actualiza el contenido de un mensaje. La persistencia se delega en
 * el puerto de salida {@link MessageStorage}.
 */
public class UpdateMessageUseCaseImpl implements UpdateMessageUseCase {

  /** Puerto de salida para la persistencia de mensajes. */
  private final MessageStorage messageStorage;

  /**
   * Construye la implementación del caso de uso.
   *
   * @param messageStorage puerto de salida para la persistencia de mensajes
   */
  public UpdateMessageUseCaseImpl(MessageStorage messageStorage) {
    this.messageStorage = messageStorage;
  }

  /**
   * {@inheritDoc}
   *
   * <p>Delega en {@link MessageStorage#updateMessage(Integer, Message)}.
   *
   * @param messageId identificador del mensaje a actualizar
   * @param newMessage datos nuevos del mensaje
   * @return el mensaje actualizado
   */
  @Override
  public Message updateMessage(Integer messageId, Message newMessage) {
    return messageStorage.updateMessage(messageId, newMessage);
  }
}
