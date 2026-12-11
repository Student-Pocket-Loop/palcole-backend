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

/**
 * Conversor MapStruct entre {@link ConversationEntity} y el modelo de dominio {@link Conversation}.
 */
@Mapper(componentModel = "spring")
public interface ConversationOutConverter {

  /**
   * Convierte una entidad de conversación en su modelo de dominio.
   *
   * @param conversationEntity entidad JPA de la conversación.
   * @return modelo de dominio {@link Conversation}.
   */
  @Mapping(source = "item.itemId", target = "itemId")
  @Mapping(source = "buyer.userId", target = "buyerId")
  Conversation toDomain(ConversationEntity conversationEntity);

  /**
   * Convierte un modelo de dominio de conversación en su entidad JPA.
   *
   * @param conversation modelo de dominio de la conversación.
   * @return entidad JPA {@link ConversationEntity}.
   */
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
