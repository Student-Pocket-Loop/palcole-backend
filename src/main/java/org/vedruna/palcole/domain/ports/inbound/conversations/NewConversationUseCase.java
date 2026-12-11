package org.vedruna.palcole.domain.ports.inbound.conversations;

import org.vedruna.palcole.domain.model.Conversation;

/**
 * Puerto de entrada para abrir una nueva conversación entre un comprador y el anuncio de un
 * artículo.
 *
 * <p>Define el caso de uso que implementa la capa de aplicación y que crea el hilo de mensajería
 * asociado a un artículo concreto y a un comprador, con la fecha de inicio del dominio.
 */
public interface NewConversationUseCase {
  /**
   * Crea una conversación a partir de los datos recibidos.
   *
   * @param newConversation datos de la conversación, con el artículo y el comprador implicados
   * @return la conversación persistida, con su identificador y su fecha de inicio
   */
  Conversation newConversation(Conversation newConversation);
}
