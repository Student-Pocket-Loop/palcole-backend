package org.vedruna.palcole.domain.exception.conversations;

import org.vedruna.palcole.domain.exception.ResourceNotFoundException;

/**
 * Excepción de dominio que indica que la conversación solicitada no existe.
 *
 * <p>Se lanza cuando se busca una conversación por su identificador y no hay ningún registro
 * asociado.
 */
public class ConversationNotFoundException extends ResourceNotFoundException {

  /**
   * Crea la excepción para la conversación indicada.
   *
   * @param conversationId identificador de la conversación que no se ha encontrado
   */
  public ConversationNotFoundException(Integer conversationId) {
    super("No se encuentra la conversación con id: " + conversationId);
  }
}
