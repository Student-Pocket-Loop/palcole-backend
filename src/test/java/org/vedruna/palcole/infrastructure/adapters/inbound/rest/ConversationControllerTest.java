package org.vedruna.palcole.infrastructure.adapters.inbound.rest;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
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
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.vedruna.palcole.domain.exception.conversations.ConversationNotFoundException;
import org.vedruna.palcole.domain.model.Conversation;
import org.vedruna.palcole.domain.model.ConversationSummary;
import org.vedruna.palcole.domain.model.Message;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;
import org.vedruna.palcole.domain.ports.inbound.conversations.DeleteConversationUseCase;
import org.vedruna.palcole.domain.ports.inbound.conversations.NewConversationUseCase;
import org.vedruna.palcole.domain.ports.inbound.conversations.SelectAllConversationsUseCase;
import org.vedruna.palcole.domain.ports.inbound.conversations.SelectConversationByIdUseCase;
import org.vedruna.palcole.domain.ports.inbound.conversations.SelectMyConversationsUseCase;
import org.vedruna.palcole.domain.ports.inbound.conversations.UpdateConversationUseCase;
import org.vedruna.palcole.domain.ports.inbound.messages.SelectConversationMessagesUseCase;
import org.vedruna.palcole.infrastructure.adapters.inbound.converter.ConversationInConverter;
import org.vedruna.palcole.infrastructure.adapters.inbound.converter.MessageInConverter;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.conversations.ConversationDTO;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.conversations.ConversationSummaryDTO;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.conversations.InsertConversationDTO;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.conversations.UpdateConversationDTO;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.messages.MessageDTO;
import org.vedruna.palcole.persistance.model.UserEntity;

/** Tests unitarios de {@link ConversationController}, controlador REST para conversaciones. */
@ExtendWith(MockitoExtension.class)
class ConversationControllerTest {

  @Mock private NewConversationUseCase newConversationUseCase;

  @Mock private DeleteConversationUseCase deleteConversationUseCase;

  @Mock private SelectAllConversationsUseCase selectAllConversationsUseCase;

  @Mock private SelectConversationByIdUseCase selectConversationByIdUseCase;

  @Mock private SelectMyConversationsUseCase selectMyConversationsUseCase;

  @Mock private SelectConversationMessagesUseCase selectConversationMessagesUseCase;

  @Mock private ConversationInConverter conversationInConverter;

  @Mock private MessageInConverter messageInConverter;

  /** Dependencia simulada para probar la edición. */
  @Mock private UpdateConversationUseCase updateConversationUseCase;

  @InjectMocks private ConversationController conversationController;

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
   * @return resumen de conversación configurado
   */
  private ConversationSummary crearConversationSummary(Integer conversationId, Integer itemId) {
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
    return o;
  }

  /**
   * Crea un DTO de resumen de conversación para pruebas.
   *
   * @param conversationId identificador de la conversación
   * @param itemId identificador del artículo asociado
   * @return DTO de resumen configurado
   */
  private ConversationSummaryDTO crearConversationSummaryDTO(
      Integer conversationId, Integer itemId) {
    ConversationSummaryDTO o = new ConversationSummaryDTO();
    o.setConversationId(conversationId);
    o.setItemId(itemId);
    o.setBuyerId(2);
    o.setSellerId(3);
    o.setStartedAt(LocalDateTime.of(2026, 9, 1, 10, 0));
    o.setRole("COMPRA");
    return o;
  }

  /**
   * Crea un mensaje de dominio para pruebas.
   *
   * @param messageId identificador del mensaje
   * @param content contenido del mensaje
   * @return mensaje de dominio configurado
   */
  private Message crearMessage(Integer messageId, String content) {
    Message o = new Message();
    o.setMessageId(messageId);
    o.setConversationId(1);
    o.setSenderId(2);
    o.setContent(content);
    o.setSentAt(LocalDateTime.of(2026, 9, 1, 10, 0));
    return o;
  }

  /**
   * Crea un DTO de mensaje para pruebas.
   *
   * @param messageId identificador del mensaje
   * @param content contenido del mensaje
   * @return DTO de mensaje configurado
   */
  private MessageDTO crearMessageDTO(Integer messageId, String content) {
    MessageDTO o = new MessageDTO();
    o.setMessageId(messageId);
    o.setConversationId(1);
    o.setSenderId(2);
    o.setContent(content);
    o.setSentAt(LocalDateTime.of(2026, 9, 1, 10, 0));
    return o;
  }

  /** Comprueba que {@code getAll} devuelve la página de conversaciones correctamente. */
  @Test
  @DisplayName("Test controlador getAll Ok")
  void getAllOkTest() {

    // INPUT
    Pageable pageableInput = PageRequest.of(0, 10);

    // ESPERADO
    List<ConversationDTO> lista = List.of(crearConversationDTO(1, 10), crearConversationDTO(2, 20));

    Pageable pageableEsperado = PageRequest.of(0, 10);

    Page<ConversationDTO> pageEsperado = new PageImpl<>(lista, pageableEsperado, 2);

    ResponseEntity<Page<ConversationDTO>> resEsperado = ResponseEntity.ok(pageEsperado);

    // MOCKS
    // CONVERTER MOCK (Pageable -> PageableModel)
    PageableModel pageableModelMock = new PageableModel(0, 10, "UNSORTED");

    when(conversationInConverter.toPageableModel(pageableInput)).thenReturn(pageableModelMock);

    // USE CASE MOCK
    PageModel<Conversation> pageModelMock =
        new PageModel<>(
            List.of(crearConversation(1, 10), crearConversation(2, 20)), 2, 1, 2, 10, 0);

    when(selectAllConversationsUseCase.selectAllConversations(pageableModelMock))
        .thenReturn(pageModelMock);

    // CONVERTER MOCK (PageModel -> Page de DTOs)
    Page<ConversationDTO> pageDtoMock =
        new PageImpl<>(
            List.of(crearConversationDTO(1, 10), crearConversationDTO(2, 20)),
            PageRequest.of(0, 10),
            2);

    when(conversationInConverter.toConversationsPage(pageModelMock, pageableModelMock))
        .thenReturn(pageDtoMock);

    // EJECUCIÓN
    ResponseEntity<Page<ConversationDTO>> res =
        conversationController.getAllConversations(pageableInput);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertEquals(HttpStatus.OK, res.getStatusCode());
          assertEquals(2, res.getBody().getContent().size());
          assertEquals(pageEsperado, res.getBody());
          assertEquals(resEsperado, res);
        });
  }

  /** Comprueba que {@code getAll} propaga la excepción ante una ordenación inválida. */
  @Test
  @DisplayName("Test controlador getAll Ko")
  void getAllKoTest() {

    // INPUT
    Pageable pageableInput = PageRequest.of(0, 10);

    // MOCKS
    PageableModel pageableModelMock = new PageableModel(0, 10, "UNSORTED");

    when(conversationInConverter.toPageableModel(pageableInput)).thenReturn(pageableModelMock);
    when(selectAllConversationsUseCase.selectAllConversations(pageableModelMock))
        .thenThrow(new IllegalArgumentException("Propiedad de ordenación inválida"));

    // EJECUCIÓN Y VALIDACIONES
    IllegalArgumentException ex =
        assertThrows(
            IllegalArgumentException.class,
            () -> conversationController.getAllConversations(pageableInput));

    assertEquals("Propiedad de ordenación inválida", ex.getMessage());
    verify(conversationInConverter, never()).toConversationsPage(any(), any());
  }

  /** Comprueba que {@code insertIntoConversation} crea una conversación y devuelve HTTP 201. */
  @Test
  @DisplayName("Test controlador insertIntoConversation Ok")
  void insertIntoConversationOkTest() {

    // INPUT
    InsertConversationDTO insertConversationDTOInput = crearInsertConversationDTO(10);

    // ESPERADO
    ConversationDTO dtoEsperado = crearConversationDTO(3, 10);

    ResponseEntity<ConversationDTO> resEsperado =
        ResponseEntity.status(HttpStatus.CREATED).body(dtoEsperado);

    // MOCKS
    Conversation conversationNuevoMock = crearConversation(null, 10);
    Conversation conversationCreadoMock = crearConversation(3, 10);

    when(conversationInConverter.toDomainInsert(insertConversationDTOInput))
        .thenReturn(conversationNuevoMock);
    when(newConversationUseCase.newConversation(conversationNuevoMock))
        .thenReturn(conversationCreadoMock);
    when(conversationInConverter.toDto(conversationCreadoMock))
        .thenReturn(crearConversationDTO(3, 10));

    // EJECUCIÓN
    ResponseEntity<ConversationDTO> res =
        conversationController.insertIntoConversation(insertConversationDTOInput);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertEquals(HttpStatus.CREATED, res.getStatusCode());
          assertEquals(dtoEsperado, res.getBody());
          assertEquals(resEsperado, res);
        });
  }

  /** Comprueba que {@code insertIntoConversation} propaga la excepción cuando falla la creación. */
  @Test
  @DisplayName("Test controlador insertIntoConversation Ko")
  void insertIntoConversationKoTest() {

    // INPUT
    InsertConversationDTO insertConversationDTOInput = crearInsertConversationDTO(10);

    // MOCKS
    Conversation conversationNuevoMock = crearConversation(null, 10);

    when(conversationInConverter.toDomainInsert(insertConversationDTOInput))
        .thenReturn(conversationNuevoMock);
    when(newConversationUseCase.newConversation(conversationNuevoMock))
        .thenThrow(new DataIntegrityViolationException("Conflicto con los datos existentes"));

    // EJECUCIÓN Y VALIDACIONES
    DataIntegrityViolationException ex =
        assertThrows(
            DataIntegrityViolationException.class,
            () -> conversationController.insertIntoConversation(insertConversationDTOInput));

    assertNotNull(ex.getMessage());
    verify(conversationInConverter, never()).toDto(any(Conversation.class));
  }

  /**
   * Comprueba que {@code getConversationById} devuelve la conversación solicitada cuando existe.
   */
  @Test
  @DisplayName("Test controlador getConversationById Ok")
  void getConversationByIdOkTest() {

    // INPUT
    Integer conversationIdInput = 1;

    // ESPERADO
    ConversationDTO dtoEsperado = crearConversationDTO(1, 10);

    ResponseEntity<ConversationDTO> resEsperado = ResponseEntity.ok(dtoEsperado);

    // MOCKS
    Conversation conversationMock = crearConversation(1, 10);

    when(selectConversationByIdUseCase.selectConversationById(conversationIdInput))
        .thenReturn(conversationMock);
    when(conversationInConverter.toDto(conversationMock)).thenReturn(crearConversationDTO(1, 10));

    // EJECUCIÓN
    ResponseEntity<ConversationDTO> res =
        conversationController.getConversationById(conversationIdInput);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertEquals(HttpStatus.OK, res.getStatusCode());
          assertEquals(dtoEsperado, res.getBody());
          assertEquals(resEsperado, res);
        });
  }

  /**
   * Comprueba que {@code getConversationById} propaga la excepción cuando la conversación no
   * existe.
   */
  @Test
  @DisplayName("Test controlador getConversationById Ko")
  void getConversationByIdKoTest() {

    // INPUT
    Integer conversationIdInput = 99;

    // MOCKS
    when(selectConversationByIdUseCase.selectConversationById(conversationIdInput))
        .thenThrow(new ConversationNotFoundException(99));

    // EJECUCIÓN Y VALIDACIONES
    ConversationNotFoundException ex =
        assertThrows(
            ConversationNotFoundException.class,
            () -> conversationController.getConversationById(conversationIdInput));

    assertEquals("No se encuentra la conversación con id: 99", ex.getMessage());
    verify(conversationInConverter, never()).toDto(any(Conversation.class));
  }

  /** Comprueba que {@code deleteConversation} elimina la conversación y devuelve HTTP 204. */
  @Test
  @DisplayName("Test controlador deleteConversation Ok")
  void deleteConversationOkTest() {

    // INPUT
    Integer conversationIdInput = 1;

    // ESPERADO
    ResponseEntity<Void> resEsperado = ResponseEntity.noContent().build();

    // MOCKS
    doNothing().when(deleteConversationUseCase).deleteConversation(conversationIdInput);

    // EJECUCIÓN
    ResponseEntity<Void> res = conversationController.deleteConversation(conversationIdInput);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertEquals(HttpStatus.NO_CONTENT, res.getStatusCode());
          assertNull(res.getBody());
          assertEquals(resEsperado, res);
        });
    verify(deleteConversationUseCase).deleteConversation(conversationIdInput);
  }

  /**
   * Comprueba que {@code deleteConversation} propaga la excepción cuando la conversación no existe.
   */
  @Test
  @DisplayName("Test controlador deleteConversation Ko")
  void deleteConversationKoTest() {

    // INPUT
    Integer conversationIdInput = 99;

    // MOCKS
    doThrow(new ConversationNotFoundException(99))
        .when(deleteConversationUseCase)
        .deleteConversation(conversationIdInput);

    // EJECUCIÓN Y VALIDACIONES
    ConversationNotFoundException ex =
        assertThrows(
            ConversationNotFoundException.class,
            () -> conversationController.deleteConversation(conversationIdInput));

    assertEquals("No se encuentra la conversación con id: 99", ex.getMessage());
  }

  /**
   * Comprueba que {@code getMyConversations} devuelve los resúmenes del usuario autenticado.
   *
   * <p>Entrada: usuario 2 con dos conversaciones. Resultado esperado: HTTP 200 con los dos DTOs
   * convertidos.
   */
  @Test
  @DisplayName("Test controlador getMyConversations Ok")
  void getMyConversationsOkTest() {

    // INPUT
    UserEntity currentUser = new UserEntity();
    currentUser.setUserId(2);

    // ESPERADO
    ConversationSummaryDTO dto1 = crearConversationSummaryDTO(1, 10);
    ConversationSummaryDTO dto2 = crearConversationSummaryDTO(2, 20);

    // MOCKS
    ConversationSummary summary1 = crearConversationSummary(1, 10);
    ConversationSummary summary2 = crearConversationSummary(2, 20);

    when(selectMyConversationsUseCase.selectMyConversations(2))
        .thenReturn(List.of(summary1, summary2));
    when(conversationInConverter.toSummaryDto(summary1)).thenReturn(dto1);
    when(conversationInConverter.toSummaryDto(summary2)).thenReturn(dto2);

    // EJECUCIÓN
    ResponseEntity<List<ConversationSummaryDTO>> res =
        conversationController.getMyConversations(currentUser);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertEquals(HttpStatus.OK, res.getStatusCode());
          assertEquals(List.of(dto1, dto2), res.getBody());
        });
    verify(selectMyConversationsUseCase).selectMyConversations(2);
  }

  /**
   * Comprueba que {@code getMyConversations} devuelve una lista vacía cuando el usuario no tiene
   * conversaciones.
   */
  @Test
  @DisplayName("Test controlador getMyConversations vacío")
  void getMyConversationsEmptyTest() {

    // INPUT
    UserEntity currentUser = new UserEntity();
    currentUser.setUserId(2);

    // MOCKS
    when(selectMyConversationsUseCase.selectMyConversations(2)).thenReturn(List.of());

    // EJECUCIÓN
    ResponseEntity<List<ConversationSummaryDTO>> res =
        conversationController.getMyConversations(currentUser);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertEquals(HttpStatus.OK, res.getStatusCode());
          assertNotNull(res.getBody());
          assertTrue(res.getBody().isEmpty());
        });
    verify(conversationInConverter, never()).toSummaryDto(any(ConversationSummary.class));
  }

  /** Comprueba que {@code getMyConversations} propaga el error del caso de uso. */
  @Test
  @DisplayName("Test controlador getMyConversations Ko")
  void getMyConversationsKoTest() {

    // INPUT
    UserEntity currentUser = new UserEntity();
    currentUser.setUserId(99);

    // MOCKS
    when(selectMyConversationsUseCase.selectMyConversations(99))
        .thenThrow(new IllegalArgumentException("Usuario no válido"));

    // EJECUCIÓN Y VALIDACIONES
    IllegalArgumentException ex =
        assertThrows(
            IllegalArgumentException.class,
            () -> conversationController.getMyConversations(currentUser));

    assertEquals("Usuario no válido", ex.getMessage());
  }

  /**
   * Comprueba que {@code getConversationMessages} devuelve los mensajes nuevos de la conversación.
   *
   * <p>Entrada: conversación 1 y {@code afterMessageId = 5}. Resultado esperado: HTTP 200 con los
   * dos mensajes convertidos.
   */
  @Test
  @DisplayName("Test controlador getConversationMessages Ok")
  void getConversationMessagesOkTest() {

    // INPUT
    Integer conversationIdInput = 1;
    Integer afterMessageIdInput = 5;

    // ESPERADO
    MessageDTO dto1 = crearMessageDTO(6, "Hola");
    MessageDTO dto2 = crearMessageDTO(7, "¿Sigue disponible?");

    // MOCKS
    Message message1 = crearMessage(6, "Hola");
    Message message2 = crearMessage(7, "¿Sigue disponible?");

    when(selectConversationMessagesUseCase.selectMessages(conversationIdInput, afterMessageIdInput))
        .thenReturn(List.of(message1, message2));
    when(messageInConverter.toDto(message1)).thenReturn(dto1);
    when(messageInConverter.toDto(message2)).thenReturn(dto2);

    // EJECUCIÓN
    ResponseEntity<List<MessageDTO>> res =
        conversationController.getConversationMessages(conversationIdInput, afterMessageIdInput);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertEquals(HttpStatus.OK, res.getStatusCode());
          assertEquals(List.of(dto1, dto2), res.getBody());
        });
    verify(selectConversationMessagesUseCase)
        .selectMessages(conversationIdInput, afterMessageIdInput);
  }

  /**
   * Comprueba que {@code getConversationMessages} devuelve todo el historial cuando no se indica
   * {@code afterMessageId}.
   */
  @Test
  @DisplayName("Test controlador getConversationMessages sin afterMessageId")
  void getConversationMessagesWithoutAfterTest() {

    // INPUT
    Integer conversationIdInput = 1;

    // ESPERADO
    MessageDTO dto1 = crearMessageDTO(1, "Hola");

    // MOCKS
    Message message1 = crearMessage(1, "Hola");

    when(selectConversationMessagesUseCase.selectMessages(conversationIdInput, null))
        .thenReturn(List.of(message1));
    when(messageInConverter.toDto(message1)).thenReturn(dto1);

    // EJECUCIÓN
    ResponseEntity<List<MessageDTO>> res =
        conversationController.getConversationMessages(conversationIdInput, null);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertEquals(HttpStatus.OK, res.getStatusCode());
          assertEquals(List.of(dto1), res.getBody());
        });
  }

  /**
   * Comprueba que {@code getConversationMessages} propaga el error si la conversación no existe.
   */
  @Test
  @DisplayName("Test controlador getConversationMessages Ko")
  void getConversationMessagesKoTest() {

    // INPUT
    Integer conversationIdInput = 99;

    // MOCKS
    when(selectConversationMessagesUseCase.selectMessages(conversationIdInput, null))
        .thenThrow(new ConversationNotFoundException(99));

    // EJECUCIÓN Y VALIDACIONES
    ConversationNotFoundException ex =
        assertThrows(
            ConversationNotFoundException.class,
            () -> conversationController.getConversationMessages(conversationIdInput, null));

    assertEquals("No se encuentra la conversación con id: 99", ex.getMessage());
    verify(messageInConverter, never()).toDto(any(Message.class));
  }

  /** Comprueba que la edición devuelve HTTP 200 y la conversación actualizada. */
  @Test
  void updateReturnsTheUpdatedRecord() {
    UpdateConversationDTO update = new UpdateConversationDTO();
    update.setItemId(3);
    update.setBuyerId(4);
    Conversation updated = new Conversation();
    ConversationDTO expected = new ConversationDTO();
    when(updateConversationUseCase.updateConversation(2, 3, 4)).thenReturn(updated);
    when(conversationInConverter.toDto(updated)).thenReturn(expected);

    ResponseEntity<ConversationDTO> response = conversationController.updateConversation(2, update);

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertEquals(expected, response.getBody());
  }
}
