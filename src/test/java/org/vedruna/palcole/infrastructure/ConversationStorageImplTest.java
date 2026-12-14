package org.vedruna.palcole.infrastructure;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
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
import org.vedruna.palcole.domain.exception.academicItems.AcademicItemNotFoundException;
import org.vedruna.palcole.domain.exception.conversations.ConversationConflictException;
import org.vedruna.palcole.domain.exception.conversations.ConversationNotFoundException;
import org.vedruna.palcole.domain.exception.users.UserNotFoundException;
import org.vedruna.palcole.domain.model.Conversation;
import org.vedruna.palcole.domain.model.ConversationSummary;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;
import org.vedruna.palcole.infrastructure.adapters.outbound.converter.ConversationOutConverter;
import org.vedruna.palcole.infrastructure.adapters.outbound.converter.ConversationSummaryOutConverter;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.AcademicItemEntity;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.ConversationEntity;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.MessageEntity;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.repository.AcademicItemRepository;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.repository.ConversationRepository;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.repository.MessageRepository;
import org.vedruna.palcole.persistance.model.UserEntity;
import org.vedruna.palcole.persistance.repository.UserRepository;

/**
 * Tests unitarios de {@link ConversationStorageImpl}, adaptador de persistencia de conversaciones.
 *
 * <p>Se simulan con Mockito {@link ConversationRepository}, {@link ConversationOutConverter},
 * {@link AcademicItemRepository} y {@link UserRepository} para verificar la paginación, la
 * resolución de las referencias a artículo y comprador, y la traducción de errores.
 */
@ExtendWith(MockitoExtension.class)
class ConversationStorageImplTest {

  @Mock private ConversationRepository conversationRepository;

  @Mock private ConversationOutConverter conversationOutConverter;

  @Mock private AcademicItemRepository academicItemRepository;

  @Mock private UserRepository userRepository;

  @Mock private MessageRepository messageRepository;

  @Mock private ConversationSummaryOutConverter summaryConverter;

  @InjectMocks private ConversationStorageImpl conversationStorageImpl;

  /**
   * Crea una conversación de dominio con id, artículo, comprador fijo ({@code 2}) y fecha de inicio
   * conocida.
   *
   * @param conversationId identificador de la conversación; {@code null} para un alta
   * @param itemId identificador del artículo asociado
   * @return conversación de dominio para las pruebas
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
   * Crea una entidad de conversación con referencias mínimas a artículo y comprador.
   *
   * @param conversationId identificador de la entidad; {@code null} antes de persistir
   * @param itemId identificador del artículo referenciado
   * @return entidad de conversación para las pruebas
   */
  private ConversationEntity crearConversationEntity(Integer conversationId, Integer itemId) {
    ConversationEntity o = new ConversationEntity();
    o.setConversationId(conversationId);
    AcademicItemEntity itemRef = new AcademicItemEntity();
    itemRef.setItemId(itemId);
    o.setItem(itemRef);
    UserEntity buyerRef = new UserEntity();
    buyerRef.setUserId(2);
    o.setBuyer(buyerRef);
    o.setStartedAt(LocalDateTime.of(2026, 9, 1, 10, 0));
    return o;
  }

  /**
   * Crea un resumen de conversación de dominio para pruebas.
   *
   * @param conversationId identificador de la conversación
   * @param activityAt fecha de actividad del resumen
   * @return resumen configurado
   */
  private ConversationSummary crearSummary(Integer conversationId, LocalDateTime activityAt) {
    ConversationSummary o = new ConversationSummary();
    o.setConversationId(conversationId);
    o.setStartedAt(activityAt);
    return o;
  }

  /**
   * Crea una entidad de mensaje con la fecha de envío indicada.
   *
   * @param messageId identificador del mensaje
   * @param sentAt fecha de envío
   * @return entidad de mensaje configurada
   */
  private MessageEntity crearMessageEntity(Integer messageId, LocalDateTime sentAt) {
    MessageEntity o = new MessageEntity();
    o.setMessageId(messageId);
    o.setSentAt(sentAt);
    return o;
  }

  /**
   * Comprueba que {@code selectAllConversations} devuelve la página convertida al dominio.
   *
   * <p>Entrada: paginación {@code (0, 10, "UNSORTED")}. Resultado esperado: {@link PageModel} con
   * las dos conversaciones simuladas y sus metadatos de paginación.
   */
  @Test
  @DisplayName("Test storage selectAllConversations Ok")
  void selectAllConversationsOkTest() {

    // INPUT
    PageableModel pageableModelInput = new PageableModel(0, 10, "UNSORTED");

    // ESPERADO
    PageModel<Conversation> pageModelEsperado =
        new PageModel<>(
            List.of(crearConversation(1, 10), crearConversation(2, 20)), 2, 1, 2, 10, 0);

    // MOCKS
    Pageable pageableMock = PageRequest.of(0, 10);
    Page<ConversationEntity> pageEntityMock =
        new PageImpl<>(
            List.of(crearConversationEntity(1, 10), crearConversationEntity(2, 20)),
            pageableMock,
            2);
    PageModel<Conversation> pageModelMock =
        new PageModel<>(
            List.of(crearConversation(1, 10), crearConversation(2, 20)), 2, 1, 2, 10, 0);

    when(conversationOutConverter.toPageable(pageableModelInput)).thenReturn(pageableMock);
    when(conversationRepository.findAll(pageableMock)).thenReturn(pageEntityMock);
    when(conversationOutConverter.toConversationPageModel(pageEntityMock))
        .thenReturn(pageModelMock);

    // EJECUCIÓN
    PageModel<Conversation> res =
        conversationStorageImpl.selectAllConversations(pageableModelInput);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertEquals(2, res.getContent().size());
          assertEquals(pageModelEsperado, res);
        });
  }

  /**
   * Verifica que un orden inválido se propaga sin convertir la página.
   *
   * <p>Entrada: paginación con {@code "INVALID_SORT"}; el repositorio lanza {@link
   * IllegalArgumentException}. Resultado esperado: la excepción con el mensaje {@code "Propiedad de
   * ordenación inválida"} y sin llamada a {@code toConversationPageModel}.
   */
  @Test
  @DisplayName("Test storage selectAllConversations Ko")
  void selectAllConversationsKoTest() {

    // INPUT
    PageableModel pageableModelInput = new PageableModel(0, 10, "INVALID_SORT");

    // MOCKS
    Pageable pageableMock = PageRequest.of(0, 10);

    when(conversationOutConverter.toPageable(pageableModelInput)).thenReturn(pageableMock);
    when(conversationRepository.findAll(pageableMock))
        .thenThrow(new IllegalArgumentException("Propiedad de ordenación inválida"));

    // EJECUCIÓN Y VALIDACIONES
    IllegalArgumentException ex =
        assertThrows(
            IllegalArgumentException.class,
            () -> conversationStorageImpl.selectAllConversations(pageableModelInput));

    assertEquals("Propiedad de ordenación inválida", ex.getMessage());
    verify(conversationOutConverter, never()).toConversationPageModel(any());
  }

  /**
   * Comprueba que {@code findConversationById} convierte la entidad localizada al dominio.
   *
   * <p>Entrada: id {@code 1}. Resultado esperado: conversación de dominio con id 1 y artículo 10.
   */
  @Test
  @DisplayName("Test storage findConversationById Ok")
  void findConversationByIdOkTest() {

    // INPUT
    Integer conversationIdInput = 1;

    // ESPERADO
    Conversation conversationEsperado = crearConversation(1, 10);

    // MOCKS
    ConversationEntity conversationEntityMock = crearConversationEntity(1, 10);
    Conversation conversationMock = crearConversation(1, 10);

    when(conversationRepository.findById(conversationIdInput))
        .thenReturn(Optional.of(conversationEntityMock));
    when(conversationOutConverter.toDomain(conversationEntityMock)).thenReturn(conversationMock);

    // EJECUCIÓN
    Conversation res = conversationStorageImpl.findConversationById(conversationIdInput);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertEquals(conversationEsperado, res);
        });
  }

  /**
   * Verifica el error al buscar una conversación inexistente.
   *
   * <p>Entrada: id {@code 99}. Resultado esperado: {@link ConversationNotFoundException} con el
   * mensaje {@code "No se encuentra la conversación con id: 99"} y sin conversión.
   */
  @Test
  @DisplayName("Test storage findConversationById Ko")
  void findConversationByIdKoTest() {

    // INPUT
    Integer conversationIdInput = 99;

    // MOCKS
    when(conversationRepository.findById(conversationIdInput)).thenReturn(Optional.empty());

    // EJECUCIÓN Y VALIDACIONES
    ConversationNotFoundException ex =
        assertThrows(
            ConversationNotFoundException.class,
            () -> conversationStorageImpl.findConversationById(conversationIdInput));

    assertEquals("No se encuentra la conversación con id: 99", ex.getMessage());
    verify(conversationOutConverter, never()).toDomain(any(ConversationEntity.class));
  }

  /**
   * Comprueba que {@code insertConversation} resuelve artículo y comprador, guarda y convierte.
   *
   * <p>Entrada: conversación sin id sobre el artículo 10 y el comprador 2. Resultado esperado:
   * conversación con id {@code 3}, y la entidad persistida con las referencias resueltas.
   */
  @Test
  @DisplayName("Test storage insertConversation Ok")
  void insertConversationOkTest() {

    // INPUT
    Conversation newConversationInput = crearConversation(null, 10);

    // ESPERADO
    Conversation conversationEsperado = crearConversation(3, 10);

    // MOCKS
    ConversationEntity conversationEntityNuevoMock = crearConversationEntity(null, 10);
    ConversationEntity conversationEntityGuardadoMock = crearConversationEntity(3, 10);
    Conversation conversationCreadoMock = crearConversation(3, 10);

    AcademicItemEntity itemEntityMock = new AcademicItemEntity();
    UserEntity buyerEntityMock = new UserEntity();
    when(conversationOutConverter.toEntity(newConversationInput))
        .thenReturn(conversationEntityNuevoMock);
    when(academicItemRepository.findById(10)).thenReturn(Optional.of(itemEntityMock));
    when(userRepository.findById(2)).thenReturn(Optional.of(buyerEntityMock));
    when(conversationRepository.save(conversationEntityNuevoMock))
        .thenReturn(conversationEntityGuardadoMock);
    when(conversationOutConverter.toDomain(conversationEntityGuardadoMock))
        .thenReturn(conversationCreadoMock);

    // EJECUCIÓN
    Conversation res = conversationStorageImpl.insertConversation(newConversationInput);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertEquals(conversationEsperado, res);
          assertEquals(itemEntityMock, conversationEntityNuevoMock.getItem());
          assertEquals(buyerEntityMock, conversationEntityNuevoMock.getBuyer());
        });
  }

  /**
   * Verifica que un conflicto de integridad al guardar la conversación se propaga.
   *
   * <p>Entrada: conversación válida; {@code save} lanza {@link DataIntegrityViolationException}.
   * Resultado esperado: la excepción con el mensaje {@code "Conflicto con los datos existentes"} y
   * sin conversión a dominio.
   */
  @Test
  @DisplayName("Test storage insertConversation Ko")
  void insertConversationKoTest() {

    // INPUT
    Conversation newConversationInput = crearConversation(null, 10);

    // MOCKS
    ConversationEntity conversationEntityNuevoMock = crearConversationEntity(null, 10);

    AcademicItemEntity itemEntityMock = new AcademicItemEntity();
    UserEntity buyerEntityMock = new UserEntity();
    when(conversationOutConverter.toEntity(newConversationInput))
        .thenReturn(conversationEntityNuevoMock);
    when(academicItemRepository.findById(10)).thenReturn(Optional.of(itemEntityMock));
    when(userRepository.findById(2)).thenReturn(Optional.of(buyerEntityMock));
    when(conversationRepository.save(conversationEntityNuevoMock))
        .thenThrow(new DataIntegrityViolationException("Conflicto con los datos existentes"));

    // EJECUCIÓN Y VALIDACIONES
    DataIntegrityViolationException ex =
        assertThrows(
            DataIntegrityViolationException.class,
            () -> conversationStorageImpl.insertConversation(newConversationInput));

    assertEquals("Conflicto con los datos existentes", ex.getMessage());
    verify(conversationOutConverter, never()).toDomain(any(ConversationEntity.class));
  }

  /**
   * Verifica que no se guarda la conversación si el artículo no existe.
   *
   * <p>Entrada: conversación sobre el artículo 10, ausente en el repositorio. Resultado esperado:
   * {@link AcademicItemNotFoundException} y ninguna llamada a {@code save}.
   */
  @Test
  @DisplayName("Test storage insertConversation Ko (item inexistente)")
  void insertConversationKoItemNotFoundTest() {

    // INPUT
    Conversation newConversationInput = crearConversation(null, 10);

    // MOCKS
    ConversationEntity conversationEntityNuevoMock = crearConversationEntity(null, 10);

    when(conversationOutConverter.toEntity(newConversationInput))
        .thenReturn(conversationEntityNuevoMock);
    when(academicItemRepository.findById(10)).thenReturn(Optional.empty());

    // EJECUCIÓN Y VALIDACIONES
    AcademicItemNotFoundException ex =
        assertThrows(
            AcademicItemNotFoundException.class,
            () -> conversationStorageImpl.insertConversation(newConversationInput));

    assertNotNull(ex.getMessage());
    verify(conversationRepository, never()).save(any(ConversationEntity.class));
  }

  /**
   * Verifica que no se guarda la conversación si el comprador no existe.
   *
   * <p>Entrada: artículo 10 existente y comprador 2 ausente. Resultado esperado: {@link
   * UserNotFoundException} y ninguna llamada a {@code save}.
   */
  @Test
  @DisplayName("Test storage insertConversation Ko (buyer inexistente)")
  void insertConversationKoBuyerNotFoundTest() {

    // INPUT
    Conversation newConversationInput = crearConversation(null, 10);

    // MOCKS
    ConversationEntity conversationEntityNuevoMock = crearConversationEntity(null, 10);

    AcademicItemEntity itemEntityMock = new AcademicItemEntity();
    when(conversationOutConverter.toEntity(newConversationInput))
        .thenReturn(conversationEntityNuevoMock);
    when(academicItemRepository.findById(10)).thenReturn(Optional.of(itemEntityMock));
    when(userRepository.findById(2)).thenReturn(Optional.empty());

    // EJECUCIÓN Y VALIDACIONES
    UserNotFoundException ex =
        assertThrows(
            UserNotFoundException.class,
            () -> conversationStorageImpl.insertConversation(newConversationInput));

    assertNotNull(ex.getMessage());
    verify(conversationRepository, never()).save(any(ConversationEntity.class));
  }

  /**
   * Comprueba que {@code deleteConversation} elimina la conversación existente.
   *
   * <p>Entrada: id {@code 1}. Resultado esperado: se verifican {@code existsById} y {@code
   * deleteById} con ese identificador.
   */
  @Test
  @DisplayName("Test storage deleteConversation Ok")
  void deleteConversationOkTest() {

    // INPUT
    Integer conversationIdInput = 1;

    // MOCKS
    when(conversationRepository.existsById(conversationIdInput)).thenReturn(true);
    doNothing().when(conversationRepository).deleteById(conversationIdInput);

    // EJECUCIÓN
    conversationStorageImpl.deleteConversation(conversationIdInput);

    // VALIDACIONES
    verify(conversationRepository).existsById(conversationIdInput);
    verify(conversationRepository).deleteById(conversationIdInput);
  }

  /**
   * Verifica que eliminar una conversación inexistente lanza la excepción de dominio.
   *
   * <p>Entrada: id {@code 99}. Resultado esperado: {@link ConversationNotFoundException} con el
   * mensaje {@code "No se encuentra la conversación con id: 99"} y sin borrado.
   */
  @Test
  @DisplayName("Test storage deleteConversation Ko")
  void deleteConversationKoTest() {

    // INPUT
    Integer conversationIdInput = 99;

    // MOCKS
    when(conversationRepository.existsById(conversationIdInput)).thenReturn(false);

    // EJECUCIÓN Y VALIDACIONES
    ConversationNotFoundException ex =
        assertThrows(
            ConversationNotFoundException.class,
            () -> conversationStorageImpl.deleteConversation(conversationIdInput));

    assertEquals("No se encuentra la conversación con id: 99", ex.getMessage());
    verify(conversationRepository, never()).deleteById(any());
  }

  /**
   * Comprueba que {@code findConversationByItemAndBuyer} devuelve la conversación existente.
   *
   * <p>Entrada: artículo 10 y comprador 2 existentes, con una conversación ya abierta. Resultado
   * esperado: {@code Optional} con la conversación de dominio.
   */
  @Test
  @DisplayName("Test storage findConversationByItemAndBuyer Ok")
  void findConversationByItemAndBuyerOkTest() {

    // INPUT
    Integer itemIdInput = 10;
    Integer buyerIdInput = 2;

    // ESPERADO
    Conversation conversationEsperado = crearConversation(1, 10);

    // MOCKS
    AcademicItemEntity itemMock = new AcademicItemEntity();
    itemMock.setItemId(10);
    UserEntity buyerMock = new UserEntity();
    buyerMock.setUserId(2);
    ConversationEntity conversationEntityMock = crearConversationEntity(1, 10);

    when(academicItemRepository.findAcademicItemForUpdateByItemId(itemIdInput))
        .thenReturn(Optional.of(itemMock));
    when(userRepository.findById(buyerIdInput)).thenReturn(Optional.of(buyerMock));
    when(conversationRepository.findByItemAndBuyer(itemMock, buyerMock))
        .thenReturn(Optional.of(conversationEntityMock));
    when(conversationOutConverter.toDomain(conversationEntityMock))
        .thenReturn(conversationEsperado);

    // EJECUCIÓN
    Optional<Conversation> res =
        conversationStorageImpl.findConversationByItemAndBuyer(itemIdInput, buyerIdInput);

    // VALIDACIONES
    assertAll(
        () -> {
          assertTrue(res.isPresent());
          assertEquals(conversationEsperado, res.get());
        });
    verify(conversationOutConverter).toDomain(conversationEntityMock);
  }

  /** Comprueba que la búsqueda devuelve vacío cuando todavía no hay conversación. */
  @Test
  @DisplayName("Test storage findConversationByItemAndBuyer vacío")
  void findConversationByItemAndBuyerEmptyTest() {

    // MOCKS
    AcademicItemEntity itemMock = new AcademicItemEntity();
    itemMock.setItemId(10);
    UserEntity buyerMock = new UserEntity();
    buyerMock.setUserId(2);

    when(academicItemRepository.findAcademicItemForUpdateByItemId(10))
        .thenReturn(Optional.of(itemMock));
    when(userRepository.findById(2)).thenReturn(Optional.of(buyerMock));
    when(conversationRepository.findByItemAndBuyer(itemMock, buyerMock))
        .thenReturn(Optional.empty());

    // EJECUCIÓN
    Optional<Conversation> res = conversationStorageImpl.findConversationByItemAndBuyer(10, 2);

    // VALIDACIONES
    assertFalse(res.isPresent());
    verify(conversationOutConverter, never()).toDomain(any(ConversationEntity.class));
  }

  /** Comprueba que la búsqueda falla si el artículo no existe. */
  @Test
  @DisplayName("Test storage findConversationByItemAndBuyer Ko (item inexistente)")
  void findConversationByItemAndBuyerItemNotFoundTest() {

    // MOCKS
    when(academicItemRepository.findAcademicItemForUpdateByItemId(10)).thenReturn(Optional.empty());

    // EJECUCIÓN Y VALIDACIONES
    AcademicItemNotFoundException ex =
        assertThrows(
            AcademicItemNotFoundException.class,
            () -> conversationStorageImpl.findConversationByItemAndBuyer(10, 2));

    assertNotNull(ex.getMessage());
    verify(userRepository, never()).findById(any());
    verify(conversationRepository, never()).findByItemAndBuyer(any(), any());
  }

  /** Comprueba que la búsqueda falla si el comprador no existe. */
  @Test
  @DisplayName("Test storage findConversationByItemAndBuyer Ko (buyer inexistente)")
  void findConversationByItemAndBuyerBuyerNotFoundTest() {

    // MOCKS
    AcademicItemEntity itemMock = new AcademicItemEntity();
    itemMock.setItemId(10);

    when(academicItemRepository.findAcademicItemForUpdateByItemId(10))
        .thenReturn(Optional.of(itemMock));
    when(userRepository.findById(2)).thenReturn(Optional.empty());

    // EJECUCIÓN Y VALIDACIONES
    UserNotFoundException ex =
        assertThrows(
            UserNotFoundException.class,
            () -> conversationStorageImpl.findConversationByItemAndBuyer(10, 2));

    assertNotNull(ex.getMessage());
    verify(conversationRepository, never()).findByItemAndBuyer(any(), any());
  }

  /**
   * Comprueba que {@code selectConversationsByUser} une compras y ventas sin duplicados y ordena
   * por actividad reciente.
   *
   * <p>Entrada: usuario 2 comprador de las conversaciones 1 y 2 y vendedor de las conversaciones 2
   * y 3. Resultado esperado: tres resúmenes ordenados de más a menos reciente (2, 3, 1).
   */
  @Test
  @DisplayName("Test storage selectConversationsByUser Ok")
  void selectConversationsByUserOkTest() {

    // INPUT
    Integer userIdInput = 2;

    // MOCKS
    UserEntity userMock = new UserEntity();
    userMock.setUserId(2);
    ConversationEntity chat1 = crearConversationEntity(1, 10);
    ConversationEntity chat2 = crearConversationEntity(2, 20);
    ConversationEntity chat3 = crearConversationEntity(3, 30);
    MessageEntity last1 = crearMessageEntity(5, LocalDateTime.of(2026, 9, 1, 10, 0));
    MessageEntity last2 = crearMessageEntity(9, LocalDateTime.of(2026, 9, 1, 12, 0));
    MessageEntity last3 = crearMessageEntity(13, LocalDateTime.of(2026, 9, 1, 11, 0));
    ConversationSummary summary1 = crearSummary(1, LocalDateTime.of(2026, 9, 1, 10, 0));
    ConversationSummary summary2 = crearSummary(2, LocalDateTime.of(2026, 9, 1, 12, 0));
    ConversationSummary summary3 = crearSummary(3, LocalDateTime.of(2026, 9, 1, 11, 0));

    when(userRepository.findById(userIdInput)).thenReturn(Optional.of(userMock));
    when(conversationRepository.findByBuyer(userMock)).thenReturn(List.of(chat1, chat2));
    when(conversationRepository.findByItemStudent(userMock)).thenReturn(List.of(chat2, chat3));
    when(messageRepository.findTopByConversation_ConversationIdOrderByMessageIdDesc(1))
        .thenReturn(Optional.of(last1));
    when(messageRepository.findTopByConversation_ConversationIdOrderByMessageIdDesc(2))
        .thenReturn(Optional.of(last2));
    when(messageRepository.findTopByConversation_ConversationIdOrderByMessageIdDesc(3))
        .thenReturn(Optional.of(last3));
    when(summaryConverter.toSummary(chat1, last1, userIdInput)).thenReturn(summary1);
    when(summaryConverter.toSummary(chat2, last2, userIdInput)).thenReturn(summary2);
    when(summaryConverter.toSummary(chat3, last3, userIdInput)).thenReturn(summary3);

    // EJECUCIÓN
    List<ConversationSummary> res = conversationStorageImpl.selectConversationsByUser(userIdInput);

    // VALIDACIONES
    assertAll(
        () -> {
          assertEquals(3, res.size());
          assertEquals(List.of(summary2, summary3, summary1), res);
        });
  }

  /** Comprueba que las conversaciones sin mensajes usan su fecha de inicio para ordenarse. */
  @Test
  @DisplayName("Test storage selectConversationsByUser sin mensajes")
  void selectConversationsByUserWithoutMessagesTest() {

    // INPUT
    Integer userIdInput = 2;

    // MOCKS
    UserEntity userMock = new UserEntity();
    userMock.setUserId(2);
    ConversationEntity chat1 = crearConversationEntity(1, 10);
    ConversationEntity chat2 = crearConversationEntity(2, 20);
    ConversationSummary summary1 = crearSummary(1, LocalDateTime.of(2026, 9, 1, 10, 0));
    ConversationSummary summary2 = crearSummary(2, LocalDateTime.of(2026, 9, 1, 12, 0));

    when(userRepository.findById(userIdInput)).thenReturn(Optional.of(userMock));
    when(conversationRepository.findByBuyer(userMock)).thenReturn(List.of(chat1, chat2));
    when(conversationRepository.findByItemStudent(userMock)).thenReturn(List.of());
    when(messageRepository.findTopByConversation_ConversationIdOrderByMessageIdDesc(1))
        .thenReturn(Optional.empty());
    when(messageRepository.findTopByConversation_ConversationIdOrderByMessageIdDesc(2))
        .thenReturn(Optional.empty());
    when(summaryConverter.toSummary(chat1, null, userIdInput)).thenReturn(summary1);
    when(summaryConverter.toSummary(chat2, null, userIdInput)).thenReturn(summary2);

    // EJECUCIÓN
    List<ConversationSummary> res = conversationStorageImpl.selectConversationsByUser(userIdInput);

    // VALIDACIONES
    assertEquals(List.of(summary2, summary1), res);
  }

  /** Comprueba que las conversaciones sin actividad quedan al final del listado. */
  @Test
  @DisplayName("Test storage selectConversationsByUser actividad nula")
  void selectConversationsByUserNullActivityTest() {

    // INPUT
    Integer userIdInput = 2;

    // MOCKS
    UserEntity userMock = new UserEntity();
    userMock.setUserId(2);
    ConversationEntity chat1 = crearConversationEntity(1, 10);
    ConversationEntity chat2 = crearConversationEntity(2, 20);
    ConversationSummary summary1 = crearSummary(1, LocalDateTime.of(2026, 9, 1, 10, 0));
    ConversationSummary summary2 = crearSummary(2, null);

    when(userRepository.findById(userIdInput)).thenReturn(Optional.of(userMock));
    when(conversationRepository.findByBuyer(userMock)).thenReturn(List.of(chat1, chat2));
    when(conversationRepository.findByItemStudent(userMock)).thenReturn(List.of());
    when(summaryConverter.toSummary(chat1, null, userIdInput)).thenReturn(summary1);
    when(summaryConverter.toSummary(chat2, null, userIdInput)).thenReturn(summary2);

    // EJECUCIÓN
    List<ConversationSummary> res = conversationStorageImpl.selectConversationsByUser(userIdInput);

    // VALIDACIONES
    assertEquals(List.of(summary1, summary2), res);
  }

  /** Comprueba que un usuario sin conversaciones devuelve una lista vacía. */
  @Test
  @DisplayName("Test storage selectConversationsByUser vacío")
  void selectConversationsByUserEmptyTest() {

    // INPUT
    Integer userIdInput = 2;

    // MOCKS
    UserEntity userMock = new UserEntity();
    userMock.setUserId(2);

    when(userRepository.findById(userIdInput)).thenReturn(Optional.of(userMock));
    when(conversationRepository.findByBuyer(userMock)).thenReturn(List.of());
    when(conversationRepository.findByItemStudent(userMock)).thenReturn(List.of());

    // EJECUCIÓN
    List<ConversationSummary> res = conversationStorageImpl.selectConversationsByUser(userIdInput);

    // VALIDACIONES
    assertTrue(res.isEmpty());
    verify(messageRepository, never())
        .findTopByConversation_ConversationIdOrderByMessageIdDesc(any());
  }

  /** Comprueba que el listado falla si el usuario no existe. */
  @Test
  @DisplayName("Test storage selectConversationsByUser Ko (usuario inexistente)")
  void selectConversationsByUserUserNotFoundTest() {

    // MOCKS
    when(userRepository.findById(99)).thenReturn(Optional.empty());

    // EJECUCIÓN Y VALIDACIONES
    UserNotFoundException ex =
        assertThrows(
            UserNotFoundException.class,
            () -> conversationStorageImpl.selectConversationsByUser(99));

    assertNotNull(ex.getMessage());
    verify(conversationRepository, never()).findByBuyer(any());
  }

  /**
   * Comprueba que se conserva el identificador de la conversación al cambiar el artículo y
   * comprador.
   */
  @Test
  void updateConversationKeepsTheIdAndChangesTheItemAndBuyer() {
    ConversationEntity entity = crearConversationEntity(1, 10);
    AcademicItemEntity target = new AcademicItemEntity();
    target.setItemId(11);
    UserEntity buyer = new UserEntity();
    buyer.setUserId(2);
    Conversation expected = crearConversation(1, 11);
    when(academicItemRepository.findAcademicItemForUpdateByItemId(11))
        .thenReturn(Optional.of(target));
    when(conversationRepository.findForUpdateByConversationId(1)).thenReturn(Optional.of(entity));
    when(userRepository.findById(2)).thenReturn(Optional.of(buyer));
    when(conversationRepository.save(entity)).thenReturn(entity);
    when(conversationOutConverter.toDomain(entity)).thenReturn(expected);

    assertEquals(expected, conversationStorageImpl.updateConversation(1, 11, 2));
    assertEquals(target, entity.getItem());
    assertEquals(buyer, entity.getBuyer());
    assertEquals(1, entity.getConversationId());
  }

  /** Comprueba que la edición se rechaza si el chat ya tiene mensajes. */
  @Test
  void updateConversationRejectsAnExistingMessage() {
    when(academicItemRepository.findAcademicItemForUpdateByItemId(11))
        .thenReturn(Optional.of(new AcademicItemEntity()));
    when(conversationRepository.findForUpdateByConversationId(1))
        .thenReturn(Optional.of(crearConversationEntity(1, 10)));
    when(messageRepository.existsByConversation_ConversationId(1)).thenReturn(true);

    assertThrows(
        ConversationConflictException.class,
        () -> conversationStorageImpl.updateConversation(1, 11, 2));
    verify(conversationRepository, never()).save(any());
  }

  /**
   * Comprueba que la edición se rechaza si ya hay otro chat para la pareja de artículo y comprador.
   */
  @Test
  void updateConversationRejectsAnExistingConversationForTheNewPair() {
    AcademicItemEntity target = new AcademicItemEntity();
    UserEntity buyer = new UserEntity();
    when(academicItemRepository.findAcademicItemForUpdateByItemId(11))
        .thenReturn(Optional.of(target));
    when(conversationRepository.findForUpdateByConversationId(1))
        .thenReturn(Optional.of(crearConversationEntity(1, 10)));
    when(userRepository.findById(2)).thenReturn(Optional.of(buyer));
    when(conversationRepository.existsByItemAndBuyerAndConversationIdNot(target, buyer, 1))
        .thenReturn(true);

    assertThrows(
        ConversationConflictException.class,
        () -> conversationStorageImpl.updateConversation(1, 11, 2));
    verify(conversationRepository, never()).save(any());
  }
}
