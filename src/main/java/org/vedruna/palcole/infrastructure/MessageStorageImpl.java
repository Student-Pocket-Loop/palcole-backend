package org.vedruna.palcole.infrastructure;

import lombok.AllArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import org.vedruna.palcole.domain.exception.messages.MessageNotFoundException;
import org.vedruna.palcole.domain.model.Message;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;
import org.vedruna.palcole.domain.ports.outbound.MessageStorage;
import org.vedruna.palcole.infrastructure.adapters.outbound.converter.MessageOutConverter;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.MessageEntity;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.repository.MessageRepository;

@Component
@AllArgsConstructor
public class MessageStorageImpl implements MessageStorage {

  private final MessageRepository messageRepository;
  private final MessageOutConverter messageOutConverter;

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
    return messageOutConverter.toDomain(
        messageRepository.save(messageOutConverter.toEntity(newMessage)));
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
