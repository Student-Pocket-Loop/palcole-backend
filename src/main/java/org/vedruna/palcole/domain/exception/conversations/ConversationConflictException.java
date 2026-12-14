package org.vedruna.palcole.domain.exception.conversations;

import org.vedruna.palcole.domain.exception.ResourceAlreadyExistsException;

/**
 * Conflicto al editar una conversación con mensajes o duplicar un chat del mismo comprador y
 * artículo.
 */
public class ConversationConflictException extends ResourceAlreadyExistsException {

  /**
   * Crea el conflicto con una descripción de la regla incumplida.
   *
   * @param message detalle del conflicto
   */
  public ConversationConflictException(String message) {
    super(message);
  }
}
