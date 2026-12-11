package org.vedruna.palcole.domain.exception.messages;

import org.vedruna.palcole.domain.exception.ResourceNotFoundException;

/**
 * Excepción de dominio que indica que el mensaje solicitado no existe.
 *
 * <p>Se lanza cuando se busca un mensaje por su identificador y no hay ningún registro asociado.
 */
public class MessageNotFoundException extends ResourceNotFoundException {

  /**
   * Crea la excepción para el mensaje indicado.
   *
   * @param messageId identificador del mensaje que no se ha encontrado
   */
  public MessageNotFoundException(Integer messageId) {
    super("No se encuentra el mensaje con id: " + messageId);
  }
}
