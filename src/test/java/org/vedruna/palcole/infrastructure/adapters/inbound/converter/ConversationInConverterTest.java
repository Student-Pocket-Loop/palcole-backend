package org.vedruna.palcole.infrastructure.adapters.inbound.converter;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.vedruna.palcole.domain.model.Conversation;
import org.vedruna.palcole.domain.model.ConversationSummary;
import org.vedruna.palcole.domain.model.Message;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.conversations.ConversationDTO;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.conversations.ConversationSummaryDTO;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.conversations.InsertConversationDTO;

/** Tests unitarios de {@link ConversationInConverter}, conversor de entrada para conversaciones. */
class ConversationInConverterTest {

  private final ConversationInConverter converter =
      Mappers.getMapper(ConversationInConverter.class);

  /**
   * Crea una conversación de dominio para pruebas.
   *
   * @param conversationId identificador de la conversación
   * @param itemId identificador del artículo asociado
   * @return conversación de dominio configurada
   */
  private Conversation crearConversation(Integer conversationId, Integer itemId) {
    Conversation o = new Conversation();
    o.setConversationId(conversationId);
    o.setItemId(itemId);
    o.setBuyerId(2);
    o.setStartedAt(LocalDateTime.of(2026, 9, 1, 10, 0));
    return o;
  }

  /**
   * Crea un DTO de conversación para pruebas.
   *
   * @param conversationId identificador de la conversación
   * @param itemId identificador del artículo asociado
   * @return DTO de conversación configurado
   */
  private ConversationDTO crearConversationDTO(Integer conversationId, Integer itemId) {
    ConversationDTO o = new ConversationDTO();
    o.setConversationId(conversationId);
    o.setItemId(itemId);
    o.setBuyerId(2);
    o.setStartedAt(LocalDateTime.of(2026, 9, 1, 10, 0));
    return o;
  }

  /**
   * Crea un DTO de alta de conversación para pruebas.
   *
   * @param itemId identificador del artículo asociado
   * @return DTO de inserción configurado
   */
  private InsertConversationDTO crearInsertConversationDTO(Integer itemId) {
    InsertConversationDTO o = new InsertConversationDTO();
    o.setItemId(itemId);
    o.setBuyerId(2);
    return o;
  }

  /**
   * Crea un resumen de conversación de dominio para pruebas.
   *
   * @param conversationId identificador de la conversación
   * @param itemId identificador del artículo asociado
   * @param conMensaje indica si el resumen debe incluir un último mensaje
   * @return resumen de conversación configurado
   */
  private ConversationSummary crearConversationSummary(
      Integer conversationId, Integer itemId, boolean conMensaje) {
    ConversationSummary o = new ConversationSummary();
    o.setConversationId(conversationId);
    o.setItemId(itemId);
    o.setBuyerId(2);
    o.setSellerId(3);
    o.setStartedAt(LocalDateTime.of(2026, 9, 1, 10, 0));
    o.setRole("COMPRA");
    o.setOtherUserId(3);
    o.setOtherUsername("lucia");
    o.setItemTitle("Libro de programación");
    o.setItemPrice(new BigDecimal("12.50"));
    o.setItemImageUrl("https://imagen.test/libro.jpg");

    if (conMensaje) {
      Message lastMessage = new Message();
      lastMessage.setMessageId(7);
      lastMessage.setConversationId(conversationId);
      lastMessage.setSenderId(3);
      lastMessage.setContent("Hola");
      lastMessage.setSentAt(LocalDateTime.of(2026, 9, 1, 11, 0));
      o.setLastMessage(lastMessage);
    }

    return o;
  }

  /** Comprueba que {@code toDto} convierte correctamente una conversación de dominio a DTO. */
  @Test
  @DisplayName("Test converter inbound toDto Ok")
  void toDtoOkTest() {

    // INPUT
    Conversation conversationInput = crearConversation(1, 10);

    // ESPERADO
    ConversationDTO dtoEsperado = crearConversationDTO(1, 10);

    // EJECUCIÓN
    ConversationDTO res = converter.toDto(conversationInput);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertEquals(dtoEsperado, res);
        });
  }

  /** Comprueba que {@code toDto} devuelve {@code null} cuando la conversación es nula. */
  @Test
  @DisplayName("Test converter inbound toDto Null")
  void toDtoNullTest() {

    // INPUT
    Conversation conversationInput = null;

    // EJECUCIÓN
    ConversationDTO res = converter.toDto(conversationInput);

    // VALIDACIONES
    assertNull(res);
  }

  /** Comprueba que {@code toDomain} convierte un DTO de inserción en conversación de dominio. */
  @Test
  @DisplayName("Test converter inbound toDomainInsert Ok")
  void toDomainInsertOkTest() {

    // INPUT
    InsertConversationDTO dtoInput = crearInsertConversationDTO(10);

    // EJECUCIÓN
    Conversation res = converter.toDomainInsert(dtoInput);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertNull(res.getConversationId());
          assertEquals(dtoInput.getItemId(), res.getItemId());
          assertEquals(dtoInput.getBuyerId(), res.getBuyerId());
          assertNotNull(res.getStartedAt());
        });
  }

  /** Comprueba que {@code toDomain} devuelve {@code null} cuando el DTO de inserción es nulo. */
  @Test
  @DisplayName("Test converter inbound toDomainInsert Null")
  void toDomainInsertNullTest() {

    // INPUT
    InsertConversationDTO dtoInput = null;

    // EJECUCIÓN
    Conversation res = converter.toDomainInsert(dtoInput);

    // VALIDACIONES
    assertNull(res);
  }

  /** Comprueba que {@code toPageableModel} convierte una paginación sin ordenación. */
  @Test
  @DisplayName("Test converter inbound toPageableModel Ok (sin ordenar)")
  void toPageableModelUnsortedOkTest() {

    // INPUT
    Pageable pageableInput = PageRequest.of(1, 5);

    // EJECUCIÓN
    PageableModel res = converter.toPageableModel(pageableInput);

    // VALIDACIONES
    assertAll(
        () -> {
          assertEquals(1, res.getPage());
          assertEquals(5, res.getSize());
          assertEquals("UNSORTED", res.getSort());
        });
  }

  /** Comprueba que {@code toPageableModel} convierte una paginación con ordenación. */
  @Test
  @DisplayName("Test converter inbound toPageableModel Ok (ordenado)")
  void toPageableModelSortedOkTest() {

    // INPUT
    Pageable pageableInput = PageRequest.of(0, 10, Sort.by("conversationId").ascending());

    // EJECUCIÓN
    PageableModel res = converter.toPageableModel(pageableInput);

    // VALIDACIONES
    assertAll(
        () -> {
          assertEquals(0, res.getPage());
          assertEquals(10, res.getSize());
          assertEquals("conversationId: ASC", res.getSort());
        });
  }

  /** Comprueba que {@code toConversationsPage} convierte una página sin ordenación. */
  @Test
  @DisplayName("Test converter inbound toConversationsPage Ok (sin ordenar)")
  void toConversationsPageUnsortedOkTest() {

    // INPUT
    PageModel<Conversation> pageModelInput =
        new PageModel<>(
            List.of(crearConversation(1, 10), crearConversation(2, 20)), 2, 1, 2, 10, 0);
    PageableModel pageableModelInput = new PageableModel(0, 10, "UNSORTED");

    // ESPERADO
    Page<ConversationDTO> pageEsperado =
        new PageImpl<>(
            List.of(crearConversationDTO(1, 10), crearConversationDTO(2, 20)),
            PageRequest.of(0, 10),
            2);

    // EJECUCIÓN
    Page<ConversationDTO> res = converter.toConversationsPage(pageModelInput, pageableModelInput);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertEquals(2, res.getContent().size());
          assertEquals(2, res.getTotalElements());
          assertEquals(pageEsperado, res);
        });
  }

  /** Comprueba que {@code toConversationsPage} convierte una página con orden ascendente. */
  @Test
  @DisplayName("Test converter inbound toConversationsPage Ok (orden ascendente)")
  void toConversationsPageAscOkTest() {

    // INPUT
    PageModel<Conversation> pageModelInput =
        new PageModel<>(List.of(crearConversation(1, 10)), 1, 1, 1, 10, 0);
    PageableModel pageableModelInput = new PageableModel(0, 10, "conversationId: ASC");

    // ESPERADO
    Page<ConversationDTO> pageEsperado =
        new PageImpl<>(
            List.of(crearConversationDTO(1, 10)),
            PageRequest.of(0, 10, Sort.by("conversationId").ascending()),
            1);

    // EJECUCIÓN
    Page<ConversationDTO> res = converter.toConversationsPage(pageModelInput, pageableModelInput);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertEquals(pageEsperado, res);
          assertEquals(Sort.by("conversationId").ascending(), res.getPageable().getSort());
        });
  }

  /** Comprueba que {@code toConversationsPage} convierte una página con orden descendente. */
  @Test
  @DisplayName("Test converter inbound toConversationsPage Ok (orden descendente)")
  void toConversationsPageDescOkTest() {

    // INPUT
    PageModel<Conversation> pageModelInput =
        new PageModel<>(List.of(crearConversation(1, 10)), 1, 1, 1, 10, 0);
    PageableModel pageableModelInput = new PageableModel(0, 10, "conversationId: DESC");

    // ESPERADO
    Page<ConversationDTO> pageEsperado =
        new PageImpl<>(
            List.of(crearConversationDTO(1, 10)),
            PageRequest.of(0, 10, Sort.by("conversationId").descending()),
            1);

    // EJECUCIÓN
    Page<ConversationDTO> res = converter.toConversationsPage(pageModelInput, pageableModelInput);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertEquals(pageEsperado, res);
          assertEquals(Sort.by("conversationId").descending(), res.getPageable().getSort());
        });
  }

  /**
   * Comprueba que {@code toSummaryDto} convierte el resumen, anidando interlocutor, artículo y
   * último mensaje.
   */
  @Test
  @DisplayName("Test converter inbound toSummaryDto Ok")
  void toSummaryDtoOkTest() {

    // INPUT
    ConversationSummary summaryInput = crearConversationSummary(1, 10, true);

    // EJECUCIÓN
    ConversationSummaryDTO res = converter.toSummaryDto(summaryInput);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertEquals(1, res.getConversationId());
          assertEquals(10, res.getItemId());
          assertEquals(2, res.getBuyerId());
          assertEquals(3, res.getSellerId());
          assertEquals("COMPRA", res.getRole());
          assertEquals(3, res.getOtherUser().getUserId());
          assertEquals("lucia", res.getOtherUser().getUsername());
          assertEquals(10, res.getItem().getItemId());
          assertEquals("Libro de programación", res.getItem().getTitle());
          assertEquals(new BigDecimal("12.50"), res.getItem().getPrice());
          assertEquals("https://imagen.test/libro.jpg", res.getItem().getImageUrl());
          assertEquals(7, res.getLastMessage().getMessageId());
          assertEquals(3, res.getLastMessage().getSenderId());
          assertEquals("Hola", res.getLastMessage().getContent());
        });
  }

  /** Comprueba que {@code toSummaryDto} deja el último mensaje a {@code null} si no hay ninguno. */
  @Test
  @DisplayName("Test converter inbound toSummaryDto sin mensaje")
  void toSummaryDtoWithoutLastMessageTest() {

    // INPUT
    ConversationSummary summaryInput = crearConversationSummary(1, 10, false);

    // EJECUCIÓN
    ConversationSummaryDTO res = converter.toSummaryDto(summaryInput);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertEquals("lucia", res.getOtherUser().getUsername());
          assertEquals("Libro de programación", res.getItem().getTitle());
          assertNull(res.getLastMessage());
        });
  }

  /** Comprueba que {@code toSummaryDto} devuelve {@code null} cuando el resumen es nulo. */
  @Test
  @DisplayName("Test converter inbound toSummaryDto Null")
  void toSummaryDtoNullTest() {

    // INPUT
    ConversationSummary summaryInput = null;

    // EJECUCIÓN
    ConversationSummaryDTO res = converter.toSummaryDto(summaryInput);

    // VALIDACIONES
    assertNull(res);
  }
}
