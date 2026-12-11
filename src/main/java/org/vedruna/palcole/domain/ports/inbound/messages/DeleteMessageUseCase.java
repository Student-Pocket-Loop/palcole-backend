package org.vedruna.palcole.domain.ports.inbound.messages;

/**
 * Puerto de entrada para eliminar un mensaje de una conversación.
 *
 * <p>Define el caso de uso que implementa la capa de aplicación y que retira el mensaje indicado
 * del historial de mensajería.
 */
public interface DeleteMessageUseCase {
  /**
   * Elimina el mensaje identificado por {@code messageId}.
   *
   * @param messageId identificador del mensaje que se desea eliminar
   * @throws org.vedruna.palcole.domain.exception.messages.MessageNotFoundException si no existe un
   *     mensaje con ese identificador
   */
  void deleteMessage(Integer messageId);
}
