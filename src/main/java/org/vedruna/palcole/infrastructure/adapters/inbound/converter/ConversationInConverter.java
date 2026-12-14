package org.vedruna.palcole.infrastructure.adapters.inbound.converter;

import java.util.ArrayList;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.vedruna.palcole.domain.model.Conversation;
import org.vedruna.palcole.domain.model.ConversationSummary;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.conversations.ConversationDTO;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.conversations.ConversationSummaryDTO;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.conversations.InsertConversationDTO;
import org.vedruna.palcole.infrastructure.adapters.util.PageableUtils;

/**
 * Converter MapStruct del adaptador de entrada para las conversaciones.
 *
 * <p>Traduce entre los DTO de conversación de la API y el modelo de dominio {@link Conversation}.
 * En el alta se ignoran el identificador y la fecha de inicio, que gestiona el servidor.
 */
@Mapper(componentModel = "spring")
public interface ConversationInConverter {

  /**
   * Convierte una conversación de dominio en su DTO de respuesta.
   *
   * @param conversation conversación de dominio
   * @return el DTO que se expone a través de la API
   */
  ConversationDTO toDto(Conversation conversation);

  /**
   * Convierte un resumen de dominio en el DTO de la bandeja de entrada.
   *
   * <p>MapStruct anida el interlocutor, el artículo y el último mensaje a partir de los campos
   * planos del resumen.
   *
   * @param summary resumen de la conversación
   * @return DTO listo para serializarse
   */
  @Mapping(source = "otherUserId", target = "otherUser.userId")
  @Mapping(source = "otherUsername", target = "otherUser.username")
  @Mapping(source = "itemId", target = "item.itemId")
  @Mapping(source = "itemTitle", target = "item.title")
  @Mapping(source = "itemPrice", target = "item.price")
  @Mapping(source = "itemListingType", target = "item.listingType")
  @Mapping(source = "itemSaleStatus", target = "item.saleStatus")
  @Mapping(source = "itemImageUrl", target = "item.imageUrl")
  @Mapping(source = "lastMessage", target = "lastMessage")
  ConversationSummaryDTO toSummaryDto(ConversationSummary summary);

  /**
   * Convierte los datos de apertura de una conversación, ignorando el identificador y la fecha de
   * inicio que genera el servidor.
   *
   * @param insertConversationDTO datos de la nueva conversación
   * @return la conversación de dominio preparada para persistirse
   */
  @Mapping(target = "conversationId", ignore = true)
  @Mapping(target = "startedAt", ignore = true)
  Conversation toDomainInsert(InsertConversationDTO insertConversationDTO);

  /**
   * Adapta la paginación de Spring Data al modelo de paginación del dominio.
   *
   * @param pageable paginación recibida en la petición HTTP
   * @return el modelo de paginación del dominio
   */
  public default PageableModel toPageableModel(Pageable pageable) {
    return new PageableModel(
        pageable.getPageNumber(), pageable.getPageSize(), pageable.getSort().toString());
  }

  /**
   * Convierte una página de conversaciones del dominio en una {@link Page} de {@link
   * ConversationDTO}, conservando la ordenación y el total de elementos.
   *
   * @param pageModel página de conversaciones del dominio
   * @param pageableModel paginación original, puede ser {@code null}
   * @return la página de DTOs lista para serializarse
   */
  public default Page<ConversationDTO> toConversationsPage(
      PageModel<Conversation> pageModel, PageableModel pageableModel) {
    PageRequest pr =
        PageableUtils.toPageRequest(
            pageModel.getNumber(),
            pageModel.getSize(),
            pageableModel != null ? pageableModel.getSort() : null);
    List<ConversationDTO> dtos = new ArrayList<>();

    for (Conversation conversation : pageModel.getContent()) {
      dtos.add(toDto(conversation));
    }

    return new PageImpl<>(dtos, pr, pageModel.getTotalElements());
  }
}
