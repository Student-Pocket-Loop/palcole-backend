package org.vedruna.palcole.domain.ports.outbound;

import java.util.List;
import java.util.Optional;
import org.vedruna.palcole.domain.model.Conversation;
import org.vedruna.palcole.domain.model.ConversationSummary;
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
   * Busca la conversación de un comprador sobre un artículo concreto.
   *
   * @param itemId identificador del artículo.
   * @param buyerId identificador del comprador.
   * @return la conversación existente, o vacío si todavía no se ha abierto.
   */
  Optional<Conversation> findConversationByItemAndBuyer(Integer itemId, Integer buyerId);

  /**
   * Obtiene el resumen de todas las conversaciones en las que participa un usuario.
   *
   * @param userId identificador del usuario.
   * @return conversaciones del usuario con interlocutor, artículo y último mensaje.
   */
  List<ConversationSummary> selectConversationsByUser(Integer userId);

  /**
   * Registra una nueva conversación.
   *
   * @param newConversation datos de la conversación a crear.
   * @return la conversación creada.
   */
  Conversation insertConversation(Conversation newConversation);

  /**
   * Actualiza una conversación sin mensajes.
   *
   * @param conversationId identificador de la conversación que se quiere editar
   * @param itemId identificador del artículo asociado tras la edición
   * @param buyerId identificador del comprador asociado tras la edición
   * @return la conversación actualizada
   */
  Conversation updateConversation(Integer conversationId, Integer itemId, Integer buyerId);

  /**
   * Elimina una conversación por su identificador.
   *
   * @param conversationId identificador de la conversación a eliminar.
   */
  void deleteConversation(Integer conversationId);
}
