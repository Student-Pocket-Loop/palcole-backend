package org.vedruna.palcole.domain.ports.outbound;

import java.util.List;
import org.vedruna.palcole.domain.model.Message;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;

/** Puerto de salida para el almacenamiento y consulta de mensajes. */
public interface MessageStorage {

  /**
   * Obtiene una página con todos los mensajes registrados.
   *
   * @param pageableModel configuración de paginación y ordenación.
   * @return página de mensajes.
   */
  PageModel<Message> selectAllMessages(PageableModel pageableModel);

  /**
   * Obtiene los mensajes de una conversación, opcionalmente solo los posteriores a un mensaje.
   *
   * @param conversationId identificador de la conversación.
   * @param afterMessageId último mensaje que ya tiene el cliente, o {@code null} para pedir todo.
   * @return mensajes en orden ascendente.
   */
  List<Message> selectMessagesByConversation(Integer conversationId, Integer afterMessageId);

  /**
   * Busca un mensaje por su identificador.
   *
   * @param messageId identificador del mensaje.
   * @return el mensaje encontrado.
   */
  Message findMessageById(Integer messageId);

  /**
   * Actualiza un mensaje existente.
   *
   * @param messageId identificador del mensaje a actualizar.
   * @param newMessage nuevos datos del mensaje.
   * @return el mensaje actualizado.
   */
  Message updateMessage(Integer messageId, Message newMessage);

  /**
   * Registra un nuevo mensaje.
   *
   * @param newMessage datos del mensaje a crear.
   * @return el mensaje creado.
   */
  Message insertMessage(Message newMessage);

  /**
   * Elimina un mensaje por su identificador.
   *
   * @param messageId identificador del mensaje a eliminar.
   */
  void deleteMessage(Integer messageId);
}
