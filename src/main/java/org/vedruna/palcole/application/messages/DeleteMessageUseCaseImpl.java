package org.vedruna.palcole.application.messages;

import org.vedruna.palcole.domain.ports.inbound.messages.DeleteMessageUseCase;
import org.vedruna.palcole.domain.ports.outbound.MessageStorage;

/**
 * Implementación del caso de uso {@link DeleteMessageUseCase}.
 *
 * <p>Servicio de aplicación que elimina un mensaje. El borrado efectivo y la comprobación de
 * permisos se delegan en el puerto de salida {@link MessageStorage}.
 */
public class DeleteMessageUseCaseImpl implements DeleteMessageUseCase {

  /** Puerto de salida para la persistencia de mensajes. */
  private final MessageStorage messageStorage;

  /**
   * Construye la implementación del caso de uso.
   *
   * @param messageStorage puerto de salida para la persistencia de mensajes
   */
  public DeleteMessageUseCaseImpl(MessageStorage messageStorage) {
    this.messageStorage = messageStorage;
  }

  /**
   * {@inheritDoc}
   *
   * <p>Invoca {@link MessageStorage#deleteMessage(Integer)}.
   *
   * @param messageId identificador del mensaje a eliminar
   */
  @Override
  public void deleteMessage(Integer messageId) {
    messageStorage.deleteMessage(messageId);
  }
}
