package org.vedruna.palcole.domain.ports.inbound.messages;

import org.vedruna.palcole.domain.model.Message;

/**
 * Puerto de entrada para modificar el contenido de un mensaje existente.
 *
 * <p>Define el caso de uso que implementa la capa de aplicación y que actualiza el mensaje indicado
 * sin alterar su conversación, su remitente ni su fecha de envío.
 */
public interface UpdateMessageUseCase {
  /**
   * Actualiza el mensaje {@code messageId} con los datos recibidos.
   *
   * @param messageId identificador del mensaje que se desea modificar
   * @param newMessage nuevos datos del mensaje, en particular su contenido
   * @return el mensaje actualizado tal y como queda almacenado
   * @throws org.vedruna.palcole.domain.exception.messages.MessageNotFoundException si no existe un
   *     mensaje con ese identificador
   */
  Message updateMessage(Integer messageId, Message newMessage);
}
