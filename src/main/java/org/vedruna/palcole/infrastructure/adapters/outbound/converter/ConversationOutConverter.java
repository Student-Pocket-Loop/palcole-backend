package org.vedruna.palcole.infrastructure.adapters.outbound.converter;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.vedruna.palcole.domain.model.Conversation;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.ConversationEntity;
import org.vedruna.palcole.infrastructure.adapters.util.PageableUtils;

@Mapper(componentModel = "spring")
public interface ConversationOutConverter {

  @Mapping(source = "item.itemId", target = "itemId")
  @Mapping(source = "buyer.userId", target = "buyerId")
  Conversation toDomain(ConversationEntity conversationEntity);

  @Mapping(target = "item", ignore = true)
  @Mapping(target = "buyer", ignore = true)
  ConversationEntity toEntity(Conversation conversation);

  /** Convierte el modelo de paginación del dominio al objeto Pageable de Spring Data. */
  public default Pageable toPageable(PageableModel pageableModel) {
    return PageableUtils.toPageable(pageableModel);
  }

  /** Convierte una página de entidades en una página de modelos de dominio. */
  public default PageModel<Conversation> toConversationPageModel(Page<ConversationEntity> page) {
    return new PageModel<>(
        page.getContent().stream().map(this::toDomain).toList(),
        page.getTotalElements(),
        page.getTotalPages(),
        page.getNumberOfElements(),
        page.getSize(),
        page.getNumber());
  }
}
