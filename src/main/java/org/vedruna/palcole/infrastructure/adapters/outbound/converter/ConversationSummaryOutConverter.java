package org.vedruna.palcole.infrastructure.adapters.outbound.converter;

import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.vedruna.palcole.domain.model.ConversationSummary;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.AcademicItemEntity;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.AcademicItemImageEntity;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.ConversationEntity;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.MessageEntity;
import org.vedruna.palcole.persistance.model.UserEntity;

/**
 * Conversor MapStruct entre la entidad de conversación y el resumen de dominio de la bandeja de
 * entrada.
 *
 * <p>Mapea los campos planos directamente y resuelve en un {@link AfterMapping} los datos que
 * dependen del usuario autenticado: su rol en la conversación, el interlocutor y la imagen
 * principal del artículo.
 */
@Mapper(componentModel = "spring", uses = MessageOutConverter.class)
public interface ConversationSummaryOutConverter {

  /**
   * Compone el resumen de una conversación para la bandeja de entrada.
   *
   * @param conversation entidad de la conversación
   * @param lastMessage último mensaje de la conversación, o {@code null} si no tiene
   * @param userId identificador del usuario autenticado
   * @return resumen de dominio listo para la capa de aplicación
   */
  @Mapping(source = "conversation.conversationId", target = "conversationId")
  @Mapping(source = "conversation.item.itemId", target = "itemId")
  @Mapping(source = "conversation.buyer.userId", target = "buyerId")
  @Mapping(source = "conversation.item.student.userId", target = "sellerId")
  @Mapping(source = "conversation.startedAt", target = "startedAt")
  @Mapping(source = "conversation.item.title", target = "itemTitle")
  @Mapping(source = "conversation.item.price", target = "itemPrice")
  @Mapping(source = "conversation.item.listingType", target = "itemListingType")
  @Mapping(source = "conversation.item.saleStatus", target = "itemSaleStatus")
  @Mapping(source = "lastMessage", target = "lastMessage")
  @Mapping(target = "role", ignore = true)
  @Mapping(target = "otherUserId", ignore = true)
  @Mapping(target = "otherUsername", ignore = true)
  @Mapping(target = "itemImageUrl", ignore = true)
  ConversationSummary toSummary(
      ConversationEntity conversation, MessageEntity lastMessage, Integer userId);

  /**
   * Completa los campos del resumen que dependen del usuario autenticado.
   *
   * @param conversation entidad de la conversación
   * @param userId identificador del usuario autenticado
   * @param summary resumen en construcción
   */
  @AfterMapping
  default void fillParticipant(
      ConversationEntity conversation, Integer userId, @MappingTarget ConversationSummary summary) {
    if (conversation == null) {
      return;
    }

    UserEntity buyer = conversation.getBuyer();
    UserEntity seller = conversation.getItem().getStudent();
    boolean isBuyer =
        buyer != null && buyer.getUserId() != null && buyer.getUserId().equals(userId);
    UserEntity otherUser = isBuyer ? seller : buyer;

    summary.setRole(isBuyer ? "COMPRA" : "VENTA");
    summary.setOtherUserId(otherUser != null ? otherUser.getUserId() : null);
    summary.setOtherUsername(otherUser != null ? otherUser.getUsername() : null);
    summary.setItemImageUrl(mainImageUrl(conversation.getItem()));
  }

  /**
   * Obtiene la URL de la imagen principal de un artículo.
   *
   * @param item artículo académico
   * @return URL de la imagen con menor posición, o {@code null} si no tiene imágenes
   */
  default String mainImageUrl(AcademicItemEntity item) {
    if (item.getImages() == null || item.getImages().isEmpty()) {
      return null;
    }

    AcademicItemImageEntity mainImage = null;

    for (AcademicItemImageEntity image : item.getImages()) {
      if (mainImage == null || isBefore(image, mainImage)) {
        mainImage = image;
      }
    }

    return mainImage != null ? mainImage.getImageUrl() : null;
  }

  /**
   * Indica si una imagen debe mostrarse antes que otra según su posición.
   *
   * @param image imagen candidata
   * @param current imagen principal actual
   * @return {@code true} si la candidata tiene una posición menor o la actual no tiene posición
   */
  default boolean isBefore(AcademicItemImageEntity image, AcademicItemImageEntity current) {
    if (image.getPosition() == null) {
      return false;
    }

    return current.getPosition() == null || image.getPosition() < current.getPosition();
  }
}
