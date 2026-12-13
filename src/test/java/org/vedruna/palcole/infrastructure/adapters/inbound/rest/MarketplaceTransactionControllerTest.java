package org.vedruna.palcole.infrastructure.adapters.inbound.rest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.vedruna.palcole.domain.model.MarketplaceTransaction;
import org.vedruna.palcole.domain.model.enums.MarketplaceTransactionStatus;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;
import org.vedruna.palcole.domain.ports.inbound.marketplace.MarketplaceTransactionUseCase;
import org.vedruna.palcole.infrastructure.adapters.inbound.converter.MarketplaceTransactionInConverter;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.marketplace.InsertMarketplaceTransactionDTO;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.marketplace.MarketplaceTransactionDTO;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.marketplace.UpdateMarketplaceTransactionDTO;
import org.vedruna.palcole.persistance.model.UserEntity;

/**
 * Tests unitarios de {@link MarketplaceTransactionController}, controlador REST para transacciones
 * del mercado.
 */
@ExtendWith(MockitoExtension.class)
class MarketplaceTransactionControllerTest {

  /** Comprueba que la edición devuelve la reserva actualizada con HTTP 200. */
  @Test
  void updateMarketplaceTransactionReturnsTheUpdatedReservation() {
    UpdateMarketplaceTransactionDTO request = new UpdateMarketplaceTransactionDTO();
    request.setItemId(ITEM_ID);
    request.setBuyerId(BUYER_ID);
    MarketplaceTransaction updated =
        createTransaction(MarketplaceTransactionStatus.RESERVADO, null, null);
    when(marketplaceTransactionUseCase.updateMarketplaceTransaction(
            TRANSACTION_ID, ITEM_ID, BUYER_ID))
        .thenReturn(updated);

    ResponseEntity<MarketplaceTransactionDTO> response =
        marketplaceTransactionController.updateMarketplaceTransaction(TRANSACTION_ID, request);

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertEquals(createDto(MarketplaceTransactionStatus.RESERVADO, null, null), response.getBody());
  }

  private static final Integer TRANSACTION_ID = 10;
  private static final Integer ITEM_ID = 20;
  private static final Integer BUYER_ID = 30;
  private static final Integer SELLER_ID = 40;
  private static final BigDecimal AMOUNT = new BigDecimal("14.50");
  private static final LocalDateTime CREATED_AT = LocalDateTime.of(2026, 12, 1, 10, 0);

  @Mock private MarketplaceTransactionUseCase marketplaceTransactionUseCase;

  /** Conversor MapStruct real para verificar el contrato JSON de las respuestas. */
  @Spy
  private MarketplaceTransactionInConverter marketplaceTransactionInConverter =
      Mappers.getMapper(MarketplaceTransactionInConverter.class);

  @InjectMocks private MarketplaceTransactionController marketplaceTransactionController;

  /**
   * Crea una entidad de usuario con el identificador indicado.
   *
   * @param userId identificador del usuario
   * @return entidad de usuario para pruebas
   */
  private UserEntity createUser(Integer userId) {
    UserEntity user = new UserEntity();
    user.setUserId(userId);
    return user;
  }

  /**
   * Crea un modelo de dominio de transacción para pruebas.
   *
   * @param transactionId identificador de la transacción
   * @param status estado de la transacción
   * @return transacción de dominio configurada
   */
  private MarketplaceTransaction createTransaction(
      MarketplaceTransactionStatus status, LocalDateTime completedAt, LocalDateTime cancelledAt) {
    MarketplaceTransaction transaction = new MarketplaceTransaction();
    transaction.setTransactionId(TRANSACTION_ID);
    transaction.setItemId(ITEM_ID);
    transaction.setBuyerId(BUYER_ID);
    transaction.setSellerId(SELLER_ID);
    transaction.setAmount(AMOUNT);
    transaction.setStatus(status);
    transaction.setCreatedAt(CREATED_AT);
    transaction.setCompletedAt(completedAt);
    transaction.setCancelledAt(cancelledAt);
    return transaction;
  }

  /**
   * Crea un DTO de transacción para pruebas.
   *
   * @param transactionId identificador de la transacción
   * @param status estado de la transacción
   * @return DTO de transacción configurado
   */
  private MarketplaceTransactionDTO createDto(
      MarketplaceTransactionStatus status, LocalDateTime completedAt, LocalDateTime cancelledAt) {
    MarketplaceTransactionDTO dto = new MarketplaceTransactionDTO();
    dto.setTransactionId(TRANSACTION_ID);
    dto.setItemId(ITEM_ID);
    dto.setBuyerId(BUYER_ID);
    dto.setSellerId(SELLER_ID);
    dto.setAmount(AMOUNT);
    dto.setStatus(status);
    dto.setCreatedAt(CREATED_AT);
    dto.setCompletedAt(completedAt);
    dto.setCancelledAt(cancelledAt);
    return dto;
  }

  /** Comprueba que {@code getAllMarketplaceTransactions} devuelve la página de transacciones. */
  @Test
  @DisplayName("Test controlador getAllMarketplaceTransactions Ok")
  void getAllMarketplaceTransactionsOkTest() {
    var pageable = PageRequest.of(0, 10);
    var pageableModel = new PageableModel(0, 10, "UNSORTED");
    MarketplaceTransaction transaction =
        createTransaction(MarketplaceTransactionStatus.RESERVADO, null, null);
    PageModel<MarketplaceTransaction> pageModel =
        new PageModel<>(List.of(transaction), 1, 1, 1, 10, 0);
    Page<MarketplaceTransactionDTO> expected =
        new PageImpl<>(List.of(createDto(MarketplaceTransactionStatus.RESERVADO, null, null)));
    when(marketplaceTransactionInConverter.toPageableModel(pageable)).thenReturn(pageableModel);
    when(marketplaceTransactionUseCase.selectAllMarketplaceTransactions(pageableModel))
        .thenReturn(pageModel);
    when(marketplaceTransactionInConverter.toMarketplaceTransactionsPage(pageModel, pageableModel))
        .thenReturn(expected);

    ResponseEntity<Page<MarketplaceTransactionDTO>> response =
        marketplaceTransactionController.getAllMarketplaceTransactions(pageable);

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertEquals(expected, response.getBody());
    verify(marketplaceTransactionUseCase).selectAllMarketplaceTransactions(pageableModel);
  }

  /**
   * Comprueba que {@code insertMarketplaceTransaction} crea una transacción y devuelve HTTP 201.
   */
  @Test
  @DisplayName("Test controlador insertMarketplaceTransaction Ok")
  void insertMarketplaceTransactionOkTest() {
    InsertMarketplaceTransactionDTO insertDTO = new InsertMarketplaceTransactionDTO();
    insertDTO.setItemId(ITEM_ID);
    insertDTO.setBuyerId(BUYER_ID);
    MarketplaceTransaction transaction =
        createTransaction(MarketplaceTransactionStatus.RESERVADO, null, null);
    when(marketplaceTransactionUseCase.insertMarketplaceTransaction(ITEM_ID, BUYER_ID))
        .thenReturn(transaction);

    ResponseEntity<MarketplaceTransactionDTO> response =
        marketplaceTransactionController.insertMarketplaceTransaction(insertDTO);

    assertEquals(HttpStatus.CREATED, response.getStatusCode());
    assertEquals(createDto(MarketplaceTransactionStatus.RESERVADO, null, null), response.getBody());
    verify(marketplaceTransactionUseCase).insertMarketplaceTransaction(ITEM_ID, BUYER_ID);
  }

  /**
   * Comprueba que {@code insertMarketplaceTransaction} propaga la excepción cuando falla la
   * reserva.
   */
  @Test
  @DisplayName("Test controlador insertMarketplaceTransaction Ko")
  void insertMarketplaceTransactionKoTest() {
    InsertMarketplaceTransactionDTO insertDTO = new InsertMarketplaceTransactionDTO();
    insertDTO.setItemId(ITEM_ID);
    insertDTO.setBuyerId(BUYER_ID);
    when(marketplaceTransactionUseCase.insertMarketplaceTransaction(ITEM_ID, BUYER_ID))
        .thenThrow(new IllegalStateException("Artículo no disponible"));

    IllegalStateException exception =
        assertThrows(
            IllegalStateException.class,
            () -> marketplaceTransactionController.insertMarketplaceTransaction(insertDTO));

    assertEquals("Artículo no disponible", exception.getMessage());
  }

  /**
   * Comprueba que {@code deleteMarketplaceTransaction} cancela la transacción y devuelve HTTP 204.
   */
  @Test
  @DisplayName("Test controlador deleteMarketplaceTransaction Ok")
  void deleteMarketplaceTransactionOkTest() {
    ResponseEntity<Void> response =
        marketplaceTransactionController.deleteMarketplaceTransaction(TRANSACTION_ID);

    assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
    verify(marketplaceTransactionUseCase).deleteMarketplaceTransaction(TRANSACTION_ID);
  }

  /**
   * Comprueba que {@code deleteMarketplaceTransaction} propaga la excepción cuando falla la
   * cancelación.
   */
  @Test
  @DisplayName("Test controlador deleteMarketplaceTransaction Ko")
  void deleteMarketplaceTransactionKoTest() {
    doThrow(new IllegalStateException("La reserva ya no está activa"))
        .when(marketplaceTransactionUseCase)
        .deleteMarketplaceTransaction(TRANSACTION_ID);

    IllegalStateException exception =
        assertThrows(
            IllegalStateException.class,
            () -> marketplaceTransactionController.deleteMarketplaceTransaction(TRANSACTION_ID));

    assertEquals("La reserva ya no está activa", exception.getMessage());
  }

  /** Comprueba que {@code reserveItem} reserva el artículo y devuelve HTTP 201. */
  @Test
  @DisplayName("Test controlador reserveItem Ok")
  void reserveItemOkTest() {
    MarketplaceTransaction transaction =
        createTransaction(MarketplaceTransactionStatus.RESERVADO, null, null);
    MarketplaceTransactionDTO expected =
        createDto(MarketplaceTransactionStatus.RESERVADO, null, null);
    when(marketplaceTransactionUseCase.reserveItem(ITEM_ID, BUYER_ID)).thenReturn(transaction);

    ResponseEntity<MarketplaceTransactionDTO> response =
        marketplaceTransactionController.reserveItem(ITEM_ID, createUser(BUYER_ID));

    assertNotNull(response);
    assertEquals(HttpStatus.CREATED, response.getStatusCode());
    assertEquals(expected, response.getBody());
    verify(marketplaceTransactionUseCase).reserveItem(ITEM_ID, BUYER_ID);
  }

  /** Comprueba que {@code reserveItem} propaga la excepción cuando falla la reserva. */
  @Test
  @DisplayName("Test controlador reserveItem Ko")
  void reserveItemKoTest() {
    when(marketplaceTransactionUseCase.reserveItem(ITEM_ID, BUYER_ID))
        .thenThrow(new IllegalStateException("Artículo no disponible"));

    IllegalStateException exception =
        assertThrows(
            IllegalStateException.class,
            () -> marketplaceTransactionController.reserveItem(ITEM_ID, createUser(BUYER_ID)));

    assertEquals("Artículo no disponible", exception.getMessage());
  }

  /** Comprueba que {@code getMyTransactions} devuelve las transacciones del usuario autenticado. */
  @Test
  @DisplayName("Test controlador getMyTransactions Ok")
  void getMyTransactionsOkTest() {
    MarketplaceTransaction reserved =
        createTransaction(MarketplaceTransactionStatus.RESERVADO, null, null);
    MarketplaceTransaction completed =
        createTransaction(
            MarketplaceTransactionStatus.COMPLETADO, LocalDateTime.of(2026, 12, 1, 11, 0), null);
    when(marketplaceTransactionUseCase.findTransactionsForUser(BUYER_ID))
        .thenReturn(List.of(reserved, completed));

    ResponseEntity<List<MarketplaceTransactionDTO>> response =
        marketplaceTransactionController.getMyTransactions(createUser(BUYER_ID));

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertEquals(
        List.of(
            createDto(MarketplaceTransactionStatus.RESERVADO, null, null),
            createDto(
                MarketplaceTransactionStatus.COMPLETADO,
                LocalDateTime.of(2026, 12, 1, 11, 0),
                null)),
        response.getBody());
    verify(marketplaceTransactionUseCase).findTransactionsForUser(BUYER_ID);
  }

  /** Comprueba que {@code getMyTransactions} propaga la excepción cuando falla la consulta. */
  @Test
  @DisplayName("Test controlador getMyTransactions Ko")
  void getMyTransactionsKoTest() {
    when(marketplaceTransactionUseCase.findTransactionsForUser(BUYER_ID))
        .thenThrow(new IllegalStateException("Error consultando historial"));

    IllegalStateException exception =
        assertThrows(
            IllegalStateException.class,
            () -> marketplaceTransactionController.getMyTransactions(createUser(BUYER_ID)));

    assertEquals("Error consultando historial", exception.getMessage());
  }

  /**
   * Comprueba que {@code getMyPurchases} devuelve únicamente el historial de compras completadas.
   */
  @Test
  void getMyPurchasesReturnsOnlyCompletedPurchaseHistory() {
    MarketplaceTransaction completed =
        createTransaction(
            MarketplaceTransactionStatus.COMPLETADO, LocalDateTime.of(2026, 12, 1, 11, 0), null);
    when(marketplaceTransactionUseCase.findCompletedPurchasesForUser(BUYER_ID))
        .thenReturn(List.of(completed));

    ResponseEntity<List<MarketplaceTransactionDTO>> response =
        marketplaceTransactionController.getMyPurchases(createUser(BUYER_ID));

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertEquals(
        List.of(
            createDto(
                MarketplaceTransactionStatus.COMPLETADO,
                LocalDateTime.of(2026, 12, 1, 11, 0),
                null)),
        response.getBody());
    verify(marketplaceTransactionUseCase).findCompletedPurchasesForUser(BUYER_ID);
  }

  /** Comprueba que {@code getMySales} devuelve únicamente el historial de ventas completadas. */
  @Test
  void getMySalesReturnsOnlyCompletedSalesHistory() {
    MarketplaceTransaction completed =
        createTransaction(
            MarketplaceTransactionStatus.COMPLETADO, LocalDateTime.of(2026, 12, 1, 11, 0), null);
    when(marketplaceTransactionUseCase.findCompletedSalesForUser(SELLER_ID))
        .thenReturn(List.of(completed));

    ResponseEntity<List<MarketplaceTransactionDTO>> response =
        marketplaceTransactionController.getMySales(createUser(SELLER_ID));

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertEquals(
        List.of(
            createDto(
                MarketplaceTransactionStatus.COMPLETADO,
                LocalDateTime.of(2026, 12, 1, 11, 0),
                null)),
        response.getBody());
    verify(marketplaceTransactionUseCase).findCompletedSalesForUser(SELLER_ID);
  }

  /** Comprueba que {@code getTransaction} devuelve la transacción solicitada al participante. */
  @Test
  @DisplayName("Test controlador getTransaction Ok")
  void getTransactionOkTest() {
    MarketplaceTransaction transaction =
        createTransaction(
            MarketplaceTransactionStatus.COMPLETADO, LocalDateTime.of(2026, 12, 1, 11, 0), null);
    MarketplaceTransactionDTO expected =
        createDto(
            MarketplaceTransactionStatus.COMPLETADO, LocalDateTime.of(2026, 12, 1, 11, 0), null);
    when(marketplaceTransactionUseCase.findMarketplaceTransactionById(TRANSACTION_ID))
        .thenReturn(transaction);

    ResponseEntity<MarketplaceTransactionDTO> response =
        marketplaceTransactionController.getTransaction(TRANSACTION_ID);

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertEquals(expected, response.getBody());
    verify(marketplaceTransactionUseCase).findMarketplaceTransactionById(TRANSACTION_ID);
  }

  /**
   * Comprueba que {@code getTransaction} propaga la excepción cuando la transacción no existe o no
   * es accesible.
   */
  @Test
  @DisplayName("Test controlador getTransaction Ko")
  void getTransactionKoTest() {
    when(marketplaceTransactionUseCase.findMarketplaceTransactionById(TRANSACTION_ID))
        .thenThrow(new IllegalStateException("Transacción no encontrada"));

    IllegalStateException exception =
        assertThrows(
            IllegalStateException.class,
            () -> marketplaceTransactionController.getTransaction(TRANSACTION_ID));

    assertEquals("Transacción no encontrada", exception.getMessage());
  }

  /**
   * Comprueba que {@code completeTransaction} completa la transacción y devuelve el DTO
   * actualizado.
   */
  @Test
  @DisplayName("Test controlador completeTransaction Ok")
  void completeTransactionOkTest() {
    MarketplaceTransaction transaction =
        createTransaction(
            MarketplaceTransactionStatus.COMPLETADO, LocalDateTime.of(2026, 12, 1, 11, 0), null);
    MarketplaceTransactionDTO expected =
        createDto(
            MarketplaceTransactionStatus.COMPLETADO, LocalDateTime.of(2026, 12, 1, 11, 0), null);
    when(marketplaceTransactionUseCase.completeTransaction(TRANSACTION_ID, SELLER_ID))
        .thenReturn(transaction);

    ResponseEntity<MarketplaceTransactionDTO> response =
        marketplaceTransactionController.completeTransaction(TRANSACTION_ID, createUser(SELLER_ID));

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertEquals(expected, response.getBody());
    verify(marketplaceTransactionUseCase).completeTransaction(TRANSACTION_ID, SELLER_ID);
  }

  /** Comprueba que {@code completeTransaction} propaga la excepción cuando falla el cierre. */
  @Test
  @DisplayName("Test controlador completeTransaction Ko")
  void completeTransactionKoTest() {
    when(marketplaceTransactionUseCase.completeTransaction(TRANSACTION_ID, SELLER_ID))
        .thenThrow(new IllegalStateException("La reserva ya no está activa"));

    IllegalStateException exception =
        assertThrows(
            IllegalStateException.class,
            () ->
                marketplaceTransactionController.completeTransaction(
                    TRANSACTION_ID, createUser(SELLER_ID)));

    assertEquals("La reserva ya no está activa", exception.getMessage());
  }

  /**
   * Comprueba que {@code cancelTransaction} cancela la transacción y devuelve el DTO actualizado.
   */
  @Test
  @DisplayName("Test controlador cancelTransaction Ok")
  void cancelTransactionOkTest() {
    LocalDateTime cancelledAt = LocalDateTime.of(2026, 12, 1, 11, 0);
    MarketplaceTransaction transaction =
        createTransaction(MarketplaceTransactionStatus.CANCELADO, null, cancelledAt);
    MarketplaceTransactionDTO expected =
        createDto(MarketplaceTransactionStatus.CANCELADO, null, cancelledAt);
    when(marketplaceTransactionUseCase.cancelTransaction(TRANSACTION_ID, BUYER_ID))
        .thenReturn(transaction);

    ResponseEntity<MarketplaceTransactionDTO> response =
        marketplaceTransactionController.cancelTransaction(TRANSACTION_ID, createUser(BUYER_ID));

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertEquals(expected, response.getBody());
    verify(marketplaceTransactionUseCase).cancelTransaction(TRANSACTION_ID, BUYER_ID);
  }

  /** Comprueba que {@code cancelTransaction} propaga la excepción cuando falla la cancelación. */
  @Test
  @DisplayName("Test controlador cancelTransaction Ko")
  void cancelTransactionKoTest() {
    when(marketplaceTransactionUseCase.cancelTransaction(TRANSACTION_ID, BUYER_ID))
        .thenThrow(new IllegalStateException("El usuario no participa"));

    IllegalStateException exception =
        assertThrows(
            IllegalStateException.class,
            () ->
                marketplaceTransactionController.cancelTransaction(
                    TRANSACTION_ID, createUser(BUYER_ID)));

    assertEquals("El usuario no participa", exception.getMessage());
  }
}
