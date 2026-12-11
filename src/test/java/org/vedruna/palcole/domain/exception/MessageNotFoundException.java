package org.vedruna.palcole.domain.exception;

/**
 * Excepción de dominio que indica que no existe el mensaje solicitado.
 *
 * <p>Extiende {@link ResourceNotFoundException} y construye un mensaje descriptivo a partir del
 * identificador del mensaje no encontrado.
 */
public class MessageNotFoundException extends ResourceNotFoundException {

  /**
   * Crea la excepción con un mensaje que incluye el identificador del mensaje.
   *
   * @param messageId identificador del mensaje que no existe
   */
  public MessageNotFoundException(Integer messageId) {
    super("No se encuentra el mensaje con id: " + messageId);
  }
}
