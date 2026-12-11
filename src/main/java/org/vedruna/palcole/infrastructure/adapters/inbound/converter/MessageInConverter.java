package org.vedruna.palcole.infrastructure.adapters.inbound.converter;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.vedruna.palcole.domain.model.Message;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.messages.InsertMessageDTO;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.messages.MessageDTO;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.messages.UpdateMessageDTO;
import org.vedruna.palcole.infrastructure.adapters.util.PageableUtils;

/**
 * Converter MapStruct del adaptador de entrada para los mensajes.
 *
 * <p>Traduce entre los DTO de mensaje de la API y el modelo de dominio {@link Message}. Las
 * conversiones de entrada ignoran los campos que controla el servidor, como el identificador y la
 * marca temporal de envío.
 */
@Mapper(componentModel = "spring")
public interface MessageInConverter {

  /**
   * Convierte un mensaje de dominio en su DTO de respuesta.
   *
   * @param message mensaje de dominio
   * @return el DTO que se expone a través de la API
   */
  MessageDTO toDto(Message message);

  /**
   * Convierte los datos de envío de un mensaje, ignorando el identificador y la fecha de envío que
   * genera el servidor.
   *
   * @param insertMessageDTO datos del nuevo mensaje
   * @return el mensaje de dominio preparado para persistirse
   */
  @Mapping(target = "messageId", ignore = true)
  @Mapping(target = "sentAt", ignore = true)
  Message toDomainInsert(InsertMessageDTO insertMessageDTO);

  /**
   * Convierte los datos de edición de un mensaje, ignorando identificador, conversación, remitente
   * y fecha de envío, de forma que solo se actualice el contenido.
   *
   * @param updateMessageDTO nuevo contenido del mensaje
   * @return el mensaje de dominio con los campos editables
   */
  @Mapping(target = "messageId", ignore = true)
  @Mapping(target = "conversationId", ignore = true)
  @Mapping(target = "senderId", ignore = true)
  @Mapping(target = "sentAt", ignore = true)
  Message toDomainUpdate(UpdateMessageDTO updateMessageDTO);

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
   * Convierte una página de mensajes del dominio en una {@link Page} de {@link MessageDTO},
   * conservando la ordenación y el total de elementos.
   *
   * @param pageModel página de mensajes del dominio
   * @param pageableModel paginación original, puede ser {@code null}
   * @return la página de DTOs lista para serializarse
   */
  public default Page<MessageDTO> toMessagesPage(
      PageModel<Message> pageModel, PageableModel pageableModel) {
    PageRequest pr =
        PageableUtils.toPageRequest(
            pageModel.getNumber(),
            pageModel.getSize(),
            pageableModel != null ? pageableModel.getSort() : null);
    return new PageImpl<>(
        pageModel.getContent().stream().map(this::toDto).toList(),
        pr,
        pageModel.getTotalElements());
  }
}
