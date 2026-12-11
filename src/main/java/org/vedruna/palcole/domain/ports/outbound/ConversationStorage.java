package org.vedruna.palcole.domain.ports.outbound;

import org.vedruna.palcole.domain.model.Conversation;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;

/** Puerto de salida para el almacenamiento y consulta de conversaciones. */
public interface ConversationStorage {

  /**
   * Obtiene una página con todas las conversaciones.
   *
   * @param pageableModel configuración de paginación y ordenación.
   * @return página de conversaciones.
   */
  PageModel<Conversation> selectAllConversations(PageableModel pageableModel);

  /**
   * Busca una conversación por su identificador.
   *
   * @param conversationId identificador de la conversación.
   * @return la conversación encontrada.
   */
  Conversation findConversationById(Integer conversationId);

  /**
   * Registra una nueva conversación.
   *
   * @param newConversation datos de la conversación a crear.
   * @return la conversación creada.
   */
  Conversation insertConversation(Conversation newConversation);

  /**
   * Elimina una conversación por su identificador.
   *
   * @param conversationId identificador de la conversación a eliminar.
   */
  void deleteConversation(Integer conversationId);
}
