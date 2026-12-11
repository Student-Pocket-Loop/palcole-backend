package org.vedruna.palcole.domain.ports.inbound.messages;

import org.vedruna.palcole.domain.model.Message;

/**
 * Puerto de entrada para consultar un mensaje por su identificador.
 *
 * <p>Define el caso de uso que implementa la capa de aplicación y que recupera el contenido del
 * mensaje solicitado para mostrarlo en la conversación correspondiente.
 */
public interface SelectMessageByIdUseCase {
  /**
   * Recupera el mensaje identificado por {@code messageId}.
   *
   * @param messageId identificador del mensaje que se desea consultar
   * @return el mensaje encontrado, con su conversación, remitente, contenido y fecha de envío
   * @throws org.vedruna.palcole.domain.exception.messages.MessageNotFoundException si no existe un
   *     mensaje con ese identificador
   */
  Message selectMessageById(Integer messageId);
}
