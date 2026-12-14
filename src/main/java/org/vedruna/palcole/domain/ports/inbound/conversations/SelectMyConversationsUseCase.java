package org.vedruna.palcole.domain.ports.inbound.conversations;

import java.util.List;
import org.vedruna.palcole.domain.model.ConversationSummary;

/**
 * Puerto de entrada para consultar la bandeja de entrada de un usuario.
 *
 * <p>Devuelve únicamente las conversaciones en las que el usuario participa, ya sea como comprador
 * o como vendedor del artículo.
 */
public interface SelectMyConversationsUseCase {

  /**
   * Obtiene las conversaciones de un usuario.
   *
   * @param userId identificador del usuario autenticado.
   * @return conversaciones del usuario ordenadas por actividad reciente.
   */
  List<ConversationSummary> selectMyConversations(Integer userId);
}
