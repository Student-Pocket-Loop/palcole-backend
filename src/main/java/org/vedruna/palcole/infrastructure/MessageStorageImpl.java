package org.vedruna.palcole.infrastructure;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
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

@Component
@AllArgsConstructor
public class MessageStorageImpl implements MessageStorage {

  private final MessageRepository messageRepository;
  private final MessageOutConverter messageOutConverter;
  private final ConversationRepository conversationRepository;
  private final UserRepository userRepository;

  @Override
  @Cacheable(
      value = "messagesPage",
      key = "#pageableModel.page + '-' + #pageableModel.size + '-' + #pageableModel.sort")
  public PageModel<Message> selectAllMessages(PageableModel pageableModel) {
    Pageable pageable = messageOutConverter.toPageable(pageableModel);
    Page<MessageEntity> messagePage = messageRepository.findAll(pageable);
    return messageOutConverter.toMessagePageModel(messagePage);
  }

  @Override
  @Cacheable(value = "messages", key = "#messageId")
  public Message findMessageById(Integer messageId) {
    MessageEntity messageEntity =
        messageRepository
            .findById(messageId)
            .orElseThrow(() -> new MessageNotFoundException(messageId));
    return messageOutConverter.toDomain(messageEntity);
  }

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

  @Override
  @CacheEvict(value = "messagesPage", allEntries = true)
  public Message insertMessage(Message newMessage) {
    MessageEntity messageEntity = messageOutConverter.toEntity(newMessage);

    Integer conversationId = newMessage.getConversationId();
    ConversationEntity conversationEntity =
        conversationRepository
            .findById(conversationId)
            .orElseThrow(() -> new ConversationNotFoundException(conversationId));

    Integer senderId = newMessage.getSenderId();
    UserEntity senderEntity =
        userRepository.findById(senderId).orElseThrow(() -> new UserNotFoundException(senderId));

    messageEntity.setConversation(conversationEntity);
    messageEntity.setSender(senderEntity);
    if (messageEntity.getSentAt() == null) {
      messageEntity.setSentAt(LocalDateTime.now());
    }

    return messageOutConverter.toDomain(messageRepository.save(messageEntity));
  }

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
