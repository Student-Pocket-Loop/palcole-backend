package org.vedruna.palcole.infrastructure.adapters.outbound.converter;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.vedruna.palcole.domain.model.ConversationSummary;
import org.vedruna.palcole.domain.model.Message;
import org.vedruna.palcole.domain.model.enums.ListingType;
import org.vedruna.palcole.domain.model.enums.SaleStatus;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.AcademicItemEntity;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.AcademicItemImageEntity;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.ConversationEntity;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.MessageEntity;
import org.vedruna.palcole.persistance.model.UserEntity;

/**
 * Tests unitarios de {@link ConversationSummaryOutConverter}, conversor de entidades al resumen de
 * la bandeja de entrada.
 */
@ExtendWith(MockitoExtension.class)
class ConversationSummaryOutConverterTest {

  /** Mock del conversor de mensajes usado para resolver el último mensaje. */
  @Mock private MessageOutConverter messageOutConverter;

  /** Conversor bajo prueba, con el mock anterior inyectado. */
  @InjectMocks private ConversationSummaryOutConverterImpl converter;

  /**
   * Crea un usuario de prueba.
   *
   * @param userId identificador del usuario
   * @param username nombre de usuario
   * @return usuario configurado
   */
  private UserEntity crearUser(Integer userId, String username) {
    UserEntity o = new UserEntity();
    o.setUserId(userId);
    o.setUsername(username);
    return o;
  }

  /**
   * Crea una imagen de artículo de prueba.
   *
   * @param position posición de la imagen, puede ser {@code null}
   * @param imageUrl URL de la imagen
   * @return imagen configurada
   */
  private AcademicItemImageEntity crearImage(Integer position, String imageUrl) {
    AcademicItemImageEntity o = new AcademicItemImageEntity();
    o.setPosition(position);
    o.setImageUrl(imageUrl);
    return o;
  }

  /**
   * Crea un artículo de prueba con su vendedor y sus imágenes.
   *
   * @param itemId identificador del artículo
   * @param sellerId identificador del vendedor
   * @param images imágenes del artículo
   * @return artículo configurado
   */
  private AcademicItemEntity crearItem(
      Integer itemId, Integer sellerId, List<AcademicItemImageEntity> images) {
    AcademicItemEntity o = new AcademicItemEntity();
    o.setItemId(itemId);
    o.setStudent(sellerId != null ? crearUser(sellerId, "vendedor") : null);
    o.setTitle("Libro de programación");
    o.setPrice(new BigDecimal("12.50"));
    o.setListingType(ListingType.VENTA);
    o.setSaleStatus(SaleStatus.DISPONIBLE);
    o.setImages(images);
    return o;
  }

  /**
   * Crea una conversación de prueba.
   *
   * @param conversationId identificador de la conversación
   * @param buyerId identificador del comprador
   * @param sellerId identificador del vendedor
   * @return conversación configurada
   */
  private ConversationEntity crearConversation(
      Integer conversationId, Integer buyerId, Integer sellerId) {
    ConversationEntity o = new ConversationEntity();
    o.setConversationId(conversationId);
    o.setBuyer(crearUser(buyerId, "comprador"));
    o.setItem(crearItem(10, sellerId, List.of()));
    o.setStartedAt(LocalDateTime.of(2026, 9, 1, 10, 0));
    return o;
  }

  /**
   * Crea una entidad de mensaje de prueba.
   *
   * @param messageId identificador del mensaje
   * @param content contenido del mensaje
   * @return entidad de mensaje configurada
   */
  private MessageEntity crearMessageEntity(Integer messageId, String content) {
    MessageEntity o = new MessageEntity();
    o.setMessageId(messageId);
    o.setSender(crearUser(3, "lucia"));
    o.setContent(content);
    o.setSentAt(LocalDateTime.of(2026, 9, 1, 11, 0));
    return o;
  }

  /**
   * Comprueba que el resumen de un comprador marca el rol {@code COMPRA} y resuelve al vendedor
   * como interlocutor y la imagen con menor posición.
   */
  @Test
  @DisplayName("Test converter summary Ok (comprador)")
  void toSummaryCompraOkTest() {

    // INPUT
    ConversationEntity conversationInput = crearConversation(1, 2, 3);
    conversationInput
        .getItem()
        .setImages(List.of(crearImage(2, "https://imagen.test/b.jpg"), crearImage(1, "a.jpg")));
    MessageEntity lastMessageInput = crearMessageEntity(7, "Hola");
    Integer userIdInput = 2;

    // ESPERADO
    Message lastMessageEsperado = new Message();
    lastMessageEsperado.setMessageId(7);
    lastMessageEsperado.setContent("Hola");

    // MOCKS
    when(messageOutConverter.toDomain(lastMessageInput)).thenReturn(lastMessageEsperado);

    // EJECUCIÓN
    ConversationSummary res = converter.toSummary(conversationInput, lastMessageInput, userIdInput);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertEquals(1, res.getConversationId());
          assertEquals(10, res.getItemId());
          assertEquals(2, res.getBuyerId());
          assertEquals(3, res.getSellerId());
          assertEquals("COMPRA", res.getRole());
          assertEquals(3, res.getOtherUserId());
          assertEquals("vendedor", res.getOtherUsername());
          assertEquals("Libro de programación", res.getItemTitle());
          assertEquals(new BigDecimal("12.50"), res.getItemPrice());
          assertEquals(ListingType.VENTA, res.getItemListingType());
          assertEquals(SaleStatus.DISPONIBLE, res.getItemSaleStatus());
          assertEquals("a.jpg", res.getItemImageUrl());
          assertEquals(lastMessageEsperado, res.getLastMessage());
        });
  }

  /**
   * Comprueba que el resumen de un vendedor marca el rol {@code VENTA} y resuelve al comprador como
   * interlocutor.
   */
  @Test
  @DisplayName("Test converter summary Ok (vendedor)")
  void toSummaryVentaOkTest() {

    // INPUT
    ConversationEntity conversationInput = crearConversation(1, 2, 3);
    Integer userIdInput = 3;

    // EJECUCIÓN
    ConversationSummary res = converter.toSummary(conversationInput, null, userIdInput);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertEquals("VENTA", res.getRole());
          assertEquals(2, res.getOtherUserId());
          assertEquals("comprador", res.getOtherUsername());
          assertNull(res.getItemImageUrl());
          assertNull(res.getLastMessage());
        });
  }

  /** Comprueba que la imagen principal es {@code null} cuando el artículo no tiene imágenes. */
  @Test
  @DisplayName("Test converter summary sin imágenes")
  void toSummaryWithoutImagesTest() {

    // INPUT
    ConversationEntity conversationInput = crearConversation(1, 2, 3);

    // EJECUCIÓN
    ConversationSummary res = converter.toSummary(conversationInput, null, 2);

    // VALIDACIONES
    assertNull(res.getItemImageUrl());
  }

  /** Comprueba que se ignoran las imágenes sin posición al elegir la imagen principal. */
  @Test
  @DisplayName("Test converter summary con posiciones nulas")
  void toSummaryWithNullPositionsTest() {

    // INPUT
    ConversationEntity primeraConversation = crearConversation(1, 2, 3);
    primeraConversation
        .getItem()
        .setImages(List.of(crearImage(null, "sin-posicion.jpg"), crearImage(1, "primera.jpg")));

    ConversationEntity segundaConversation = crearConversation(2, 2, 3);
    segundaConversation
        .getItem()
        .setImages(List.of(crearImage(1, "primera.jpg"), crearImage(null, "sin-posicion.jpg")));

    // EJECUCIÓN
    ConversationSummary resPrimera = converter.toSummary(primeraConversation, null, 2);
    ConversationSummary resSegunda = converter.toSummary(segundaConversation, null, 2);

    // VALIDACIONES
    assertAll(
        () -> {
          assertEquals("primera.jpg", resPrimera.getItemImageUrl());
          assertEquals("primera.jpg", resSegunda.getItemImageUrl());
        });
  }

  /** Comprueba que el interlocutor queda a {@code null} si el vendedor no existe. */
  @Test
  @DisplayName("Test converter summary sin vendedor")
  void toSummaryWithoutSellerTest() {

    // INPUT
    ConversationEntity conversationInput = crearConversation(1, 2, null);

    // EJECUCIÓN
    ConversationSummary res = converter.toSummary(conversationInput, null, 2);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertEquals("COMPRA", res.getRole());
          assertNull(res.getOtherUserId());
          assertNull(res.getOtherUsername());
        });
  }

  /** Comprueba que una conversación nula no rompe el relleno del participante. */
  @Test
  @DisplayName("Test converter summary conversación nula")
  void toSummaryNullConversationTest() {

    // EJECUCIÓN
    ConversationSummary res = converter.toSummary(null, null, 2);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertNull(res.getConversationId());
          assertNull(res.getRole());
          assertNull(res.getOtherUserId());
        });
  }

  /** Comprueba que {@code toSummary} devuelve {@code null} cuando todas las entradas son nulas. */
  @Test
  @DisplayName("Test converter summary todo nulo")
  void toSummaryAllNullTest() {

    // EJECUCIÓN
    ConversationSummary res = converter.toSummary(null, null, null);

    // VALIDACIONES
    assertNull(res);
  }
}
