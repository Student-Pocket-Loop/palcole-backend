package org.vedruna.palcole.infrastructure.adapters.outbound.storage.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.MessageEntity;

/** Repositorio JPA para la gesti��n de entidades {@link MessageEntity}. */
@Repository
public interface MessageRepository extends JpaRepository<MessageEntity, Integer> {

  /**
   * Comprueba si una conversación ya tiene mensajes.
   *
   * @param conversationId identificador de la conversación
   * @return {@code true} si hay al menos un mensaje
   */
  boolean existsByConversation_ConversationId(Integer conversationId);

  /**
   * Obtiene el ��ltimo mensaje de una conversaci��n.
   *
   * @param conversationId identificador de la conversaci��n
   * @return el mensaje mǭs reciente, si la conversaci��n tiene alguno
   */
  Optional<MessageEntity> findTopByConversation_ConversationIdOrderByMessageIdDesc(
      Integer conversationId);

  /**
   * Obtiene los mensajes de una conversaci��n ordenados de mǭs antiguo a mǭs reciente.
   *
   * @param conversationId identificador de la conversaci��n
   * @return mensajes de la conversaci��n
   */
  List<MessageEntity> findByConversation_ConversationIdOrderByMessageIdAsc(Integer conversationId);

  /**
   * Obtiene los mensajes de una conversaci��n posteriores a un identificador.
   *
   * <p>Permite al cliente pedir solo los mensajes nuevos sin volver a descargar todo el historial.
   *
   * @param conversationId identificador de la conversaci��n
   * @param afterMessageId ��ltimo mensaje que ya tiene el cliente
   * @return mensajes posteriores, en orden ascendente
   */
  List<MessageEntity> findByConversation_ConversationIdAndMessageIdGreaterThanOrderByMessageIdAsc(
      Integer conversationId, Integer afterMessageId);
}
