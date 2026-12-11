package org.vedruna.palcole.infrastructure.adapters.outbound.converter;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.vedruna.palcole.domain.model.Message;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.MessageEntity;
import org.vedruna.palcole.infrastructure.adapters.util.PageableUtils;

/** Conversor MapStruct entre {@link MessageEntity} y el modelo de dominio {@link Message}. */
@Mapper(componentModel = "spring")
public interface MessageOutConverter {

  /**
   * Convierte una entidad de mensaje en su modelo de dominio.
   *
   * @param messageEntity entidad JPA del mensaje.
   * @return modelo de dominio {@link Message}.
   */
  @Mapping(source = "conversation.conversationId", target = "conversationId")
  @Mapping(source = "sender.userId", target = "senderId")
  Message toDomain(MessageEntity messageEntity);

  /**
   * Convierte un modelo de dominio de mensaje en su entidad JPA.
   *
   * @param message modelo de dominio del mensaje.
   * @return entidad JPA {@link MessageEntity}.
   */
  @Mapping(target = "conversation", ignore = true)
  @Mapping(target = "sender", ignore = true)
  MessageEntity toEntity(Message message);

  /** Convierte el modelo de paginación del dominio al objeto Pageable de Spring Data. */
  public default Pageable toPageable(PageableModel pageableModel) {
    return PageableUtils.toPageable(pageableModel);
  }

  /** Convierte una página de entidades en una página de modelos de dominio. */
  public default PageModel<Message> toMessagePageModel(Page<MessageEntity> page) {
    return new PageModel<>(
        page.getContent().stream().map(this::toDomain).toList(),
        page.getTotalElements(),
        page.getTotalPages(),
        page.getNumberOfElements(),
        page.getSize(),
        page.getNumber());
  }
}
