package org.vedruna.palcole.application.messages;

import java.time.LocalDateTime;
import org.vedruna.palcole.domain.model.Message;
import org.vedruna.palcole.domain.ports.inbound.messages.NewMessageUseCase;
import org.vedruna.palcole.domain.ports.outbound.MessageStorage;

/**
 * Implementación del caso de uso {@link NewMessageUseCase}.
 *
 * <p>Servicio de aplicación que registra un nuevo mensaje dentro de una conversación. Antes de
 * persistir, fija la marca temporal de envío y delega la inserción en el puerto de salida {@link
 * MessageStorage}.
 */
public class NewMessageUseCaseImpl implements NewMessageUseCase {

  /** Puerto de salida para la persistencia de mensajes. */
  private final MessageStorage messageStorage;

  /**
   * Construye la implementación del caso de uso.
   *
   * @param messageStorage puerto de salida para la persistencia de mensajes
   */
  public NewMessageUseCaseImpl(MessageStorage messageStorage) {
    this.messageStorage = messageStorage;
  }

  /**
   * {@inheritDoc}
   *
   * <p>Establece la fecha de envío al instante actual (ignorando el valor recibido) y delega en
   * {@link MessageStorage#insertMessage(Message)}.
   *
   * @param newMessage datos del mensaje a crear
   * @return el mensaje persistido, con la fecha de envío asignada
   */
  @Override
  public Message newMessage(Message newMessage) {
    newMessage.setSentAt(LocalDateTime.now());
    return messageStorage.insertMessage(newMessage);
  }
}
