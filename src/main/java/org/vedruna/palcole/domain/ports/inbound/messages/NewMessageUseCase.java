package org.vedruna.palcole.domain.ports.inbound.messages;

import org.vedruna.palcole.domain.model.Message;

/**
 * Puerto de entrada para enviar un mensaje dentro de una conversación.
 *
 * <p>Define el caso de uso que implementa la capa de aplicación y que registra el mensaje con su
 * remitente, su contenido y la fecha de envío del dominio si no viene informada.
 */
public interface NewMessageUseCase {
  /**
   * Crea un mensaje a partir de los datos recibidos.
   *
   * @param newMessage datos del mensaje, con la conversación, el remitente y el contenido
   * @return el mensaje persistido, con su identificador y su fecha de envío
   * @throws org.vedruna.palcole.domain.exception.conversations.ConversationNotFoundException si no
   *     existe la conversación indicada
   * @throws org.vedruna.palcole.domain.exception.users.UserNotFoundException si no existe el
   *     remitente indicado
   */
  Message newMessage(Message newMessage);
}
