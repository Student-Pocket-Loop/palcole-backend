package org.vedruna.palcole.infrastructure;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.vedruna.palcole.domain.exception.OperationNotAllowedException;
import org.vedruna.palcole.domain.exception.conversations.ConversationNotFoundException;
import org.vedruna.palcole.domain.exception.messages.MessageNotFoundException;
import org.vedruna.palcole.domain.exception.users.UserNotFoundException;
import org.vedruna.palcole.domain.model.Message;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;
import org.vedruna.palcole.domain.ports.outbound.MessageStorage;
import org.vedruna.palcole.infrastructure.adapters.outbound.converter.MessageOutConverter;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.ConversationEntity;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.MessageEntity;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.repository.ConversationRepository;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.repository.MessageRepository;
import org.vedruna.palcole.persistance.model.UserEntity;
import org.vedruna.palcole.persistance.repository.UserRepository;

/**
 * Adaptador de salida de los mensajes. Implementa el puerto {@link MessageStorage} sobre el
 * repositorio JPA {@link MessageRepository}, el repositorio de conversaciones y el repositorio de
 * usuarios.
 *
 * <p>Al crear un mensaje resuelve la conversación y el remitente, y fija la fecha de envío si no
 * viene informada. Cachea las lecturas e invalida las cachés en las escrituras.
 */
@Component
@AllArgsConstructor
public class MessageStorageImpl implements MessageStorage {

  /** Repositorio JPA de mensajes. */
  private final MessageRepository messageRepository;

  /** Conversor entre entidades de mensaje y modelos de dominio. */
  private final MessageOutConverter messageOutConverter;

  /** Repositorio JPA de conversaciones. */
  private final ConversationRepository conversationRepository;

  /** Repositorio JPA de usuarios, usado para resolver el remitente. */
  private final UserRepository userRepository;

  /**
   * Recupera todos los mensajes de forma paginada. El resultado se cachea por página, tamaño y
   * orden.
   *
   * @param pageableModel página y orden solicitados por la capa de dominio
   * @return página de mensajes de dominio con sus metadatos de paginación
   */
  @Override
  @Cacheable(
      value = "messagesPage",
      key = "#pageableModel.page + '-' + #pageableModel.size + '-' + #pageableModel.sort")
  public PageModel<Message> selectAllMessages(PageableModel pageableModel) {
    Pageable pageable = messageOutConverter.toPageable(pageableModel);
    Page<MessageEntity> messagePage = messageRepository.findAll(pageable);
    return messageOutConverter.toMessagePageModel(messagePage);
  }

  /**
   * Obtiene los mensajes de una conversación, con soporte para traer solo los nuevos.
   *
   * <p>No se cachea porque el cliente consulta este método periódicamente y necesita ver los
   * mensajes recién enviados.
   *
   * @param conversationId identificador de la conversación
   * @param afterMessageId último mensaje que ya tiene el cliente, o {@code null} para pedir todo
   * @return mensajes en orden ascendente
   */
  @Override
  public List<Message> selectMessagesByConversation(
      Integer conversationId, Integer afterMessageId) {
    List<MessageEntity> messages =
        afterMessageId == null || afterMessageId <= 0
            ? messageRepository.findByConversation_ConversationIdOrderByMessageIdAsc(conversationId)
            : messageRepository
                .findByConversation_ConversationIdAndMessageIdGreaterThanOrderByMessageIdAsc(
                    conversationId, afterMessageId);

    List<Message> domainMessages = new ArrayList<>();

    for (MessageEntity message : messages) {
      domainMessages.add(messageOutConverter.toDomain(message));
    }

    return domainMessages;
  }

  /**
   * Busca un mensaje por su identificador. El resultado se cachea por identificador.
   *
   * @param messageId identificador del mensaje
   * @return el mensaje de dominio encontrado
   * @throws MessageNotFoundException si no existe ningún mensaje con ese identificador
   */
  @Override
  @Cacheable(value = "messages", key = "#messageId")
  public Message findMessageById(Integer messageId) {
    MessageEntity messageEntity =
        messageRepository
            .findById(messageId)
            .orElseThrow(() -> new MessageNotFoundException(messageId));
    return messageOutConverter.toDomain(messageEntity);
  }

  /**
   * Actualiza el contenido de un mensaje e invalida las cachés del mensaje y del listado.
   *
   * @param messageId identificador del mensaje a actualizar
   * @param newMessage datos de dominio con el nuevo contenido
   * @return el mensaje actualizado convertido a dominio
   * @throws MessageNotFoundException si el mensaje no existe
   */
  @Override
  @Caching(
      evict = {
        @CacheEvict(value = "messages", key = "#messageId"),
        @CacheEvict(value = "messagesPage", allEntries = true)
      })
  public Message updateMessage(Integer messageId, Message newMessage) {
    MessageEntity messageEntity =
        messageRepository
            .findById(messageId)
            .orElseThrow(() -> new MessageNotFoundException(messageId));

    messageEntity.setContent(newMessage.getContent());

    return messageOutConverter.toDomain(messageRepository.save(messageEntity));
  }

  /**
   * Crea un mensaje nuevo resolviendo la conversación y el remitente.
   *
   * <p>Si la fecha de envío no viene informada se fija en el momento actual. Invalida la caché del
   * listado paginado.
   *
   * <p>Bloquea la conversación y vuelve a comprobar al remitente antes de guardar el mensaje.
   *
   * @param newMessage datos de dominio del mensaje a crear
   * @return el mensaje persistido convertido a dominio
   * @throws ConversationNotFoundException si la conversación indicada no existe
   * @throws UserNotFoundException si el remitente no existe
   * @throws OperationNotAllowedException si quien figura como remitente no participa en el chat
   */
  @Override
  @Transactional
  @CacheEvict(value = "messagesPage", allEntries = true)
  public Message insertMessage(Message newMessage) {
    MessageEntity messageEntity = messageOutConverter.toEntity(newMessage);

    Integer conversationId = newMessage.getConversationId();
    ConversationEntity conversationEntity =
        conversationRepository
            .findForUpdateByConversationId(conversationId)
            .orElseThrow(() -> new ConversationNotFoundException(conversationId));

    Integer senderId = newMessage.getSenderId();
    UserEntity senderEntity =
        userRepository.findById(senderId).orElseThrow(() -> new UserNotFoundException(senderId));

    // La conversación puede haber cambiado desde la comprobación del controlador.
    if (!senderId.equals(conversationEntity.getBuyer().getUserId())
        && !senderId.equals(conversationEntity.getItem().getStudent().getUserId())) {
      throw new OperationNotAllowedException("El remitente debe participar en la conversación.");
    }

    messageEntity.setConversation(conversationEntity);
    messageEntity.setSender(senderEntity);
    if (messageEntity.getSentAt() == null) {
      messageEntity.setSentAt(LocalDateTime.now());
    }

    return messageOutConverter.toDomain(messageRepository.save(messageEntity));
  }

  /**
   * Elimina un mensaje existente e invalida las cachés del mensaje y del listado.
   *
   * @param messageId identificador del mensaje a eliminar
   * @throws MessageNotFoundException si no existe ningún mensaje con ese identificador
   */
  @Override
  @Caching(
      evict = {
        @CacheEvict(value = "messages", key = "#messageId"),
        @CacheEvict(value = "messagesPage", allEntries = true)
      })
  public void deleteMessage(Integer messageId) {
    if (!messageRepository.existsById(messageId)) {
      throw new MessageNotFoundException(messageId);
    }
    messageRepository.deleteById(messageId);
  }
}
