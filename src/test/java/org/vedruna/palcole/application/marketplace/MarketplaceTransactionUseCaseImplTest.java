package org.vedruna.palcole.application.marketplace;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.vedruna.palcole.domain.model.MarketplaceTransaction;
import org.vedruna.palcole.domain.model.enums.MarketplaceTransactionStatus;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;
import org.vedruna.palcole.domain.ports.outbound.MarketplaceTransactionStorage;

/**
 * Tests unitarios de {@link MarketplaceTransactionUseCaseImpl}.
 *
 * <p>Cubren el ciclo de vida de las transacciones del mercadillo (consulta, reserva, finalización,
 * cancelación e historial) en la capa de aplicación, usando un mock del puerto de salida {@link
 * MarketplaceTransactionStorage}.
 */
@ExtendWith(MockitoExtension.class)
class MarketplaceTransactionUseCaseImplTest {

  /** Comprueba que la capa de aplicación delega la edición en el puerto de persistencia. */
  @Test
  void updateMarketplaceTransactionDelegatesToStorage() {
    MarketplaceTransaction updated = createTransaction();
    when(marketplaceTransactionStorage.updateMarketplaceTransaction(
            TRANSACTION_ID, ITEM_ID, BUYER_ID))
        .thenReturn(updated);

    assertEquals(
        updated,
        marketplaceTransactionUseCase.updateMarketplaceTransaction(
            TRANSACTION_ID, ITEM_ID, BUYER_ID));
  }

  private static final Integer TRANSACTION_ID = 10;
  private static final Integer ITEM_ID = 20;
  private static final Integer BUYER_ID = 30;
  private static final Integer SELLER_ID = 40;

  /** Mock del puerto de salida de persistencia de transacciones del mercadillo. */
  @Mock private MarketplaceTransactionStorage marketplaceTransactionStorage;

  /** Caso de uso bajo prueba, con el mock anterior inyectado. */
  @InjectMocks private MarketplaceTransactionUseCaseImpl marketplaceTransactionUseCase;

  /**
   * Crea una transacción de prueba en estado RESERVADO.
   *
   * @return transacción con importe 14.50 y fecha de creación 01/12/2026 10:00
   */
  private MarketplaceTransaction createTransaction() {
    MarketplaceTransaction transaction = new MarketplaceTransaction();
    transaction.setTransactionId(TRANSACTION_ID);
    transaction.setItemId(ITEM_ID);
    transaction.setBuyerId(BUYER_ID);
    transaction.setSellerId(SELLER_ID);
    transaction.setAmount(new BigDecimal("14.50"));
    transaction.setStatus(MarketplaceTransactionStatus.RESERVADO);
    transaction.setCreatedAt(LocalDateTime.of(2026, 12, 1, 10, 0));
    return transaction;
  }

  /**
   * Verifica que se devuelve la página de transacciones ordenada por fecha de creación.
   *
   * <p>Entrada: página 0 de 10 elementos con orden "createdAt,desc". El mock devuelve una página
   * con una transacción y se comprueba la igualdad con la esperada.
   */
  @Test
  @DisplayName("Test caso de uso selectAllMarketplaceTransactions Ok")
  void selectAllMarketplaceTransactionsOkTest() {
    PageableModel pageableModel = new PageableModel(0, 10, "createdAt,desc");
    PageModel<MarketplaceTransaction> expected =
        new PageModel<>(List.of(createTransaction()), 1, 1, 1, 10, 0);
    when(marketplaceTransactionStorage.selectAllMarketplaceTransactions(pageableModel))
        .thenReturn(expected);

    PageModel<MarketplaceTransaction> result =
        marketplaceTransactionUseCase.selectAllMarketplaceTransactions(pageableModel);

    assertEquals(expected, result);
    verify(marketplaceTransactionStorage).selectAllMarketplaceTransactions(pageableModel);
  }

  /**
   * Verifica el caso de error ante una paginación no válida.
   *
   * <p>El mock lanza {@link IllegalArgumentException} con el mensaje "Paginación inválida", que se
   * propaga al llamador.
   */
  @Test
  @DisplayName("Test caso de uso selectAllMarketplaceTransactions Ko")
  void selectAllMarketplaceTransactionsKoTest() {
    PageableModel pageableModel = new PageableModel(0, 10, "createdAt,desc");
    when(marketplaceTransactionStorage.selectAllMarketplaceTransactions(pageableModel))
        .thenThrow(new IllegalArgumentException("Paginación inválida"));

    IllegalArgumentException exception =
        assertThrows(
            IllegalArgumentException.class,
            () -> marketplaceTransactionUseCase.selectAllMarketplaceTransactions(pageableModel));

    assertEquals("Paginación inválida", exception.getMessage());
  }

  /**
   * Verifica la consulta de una transacción por identificador.
   *
   * <p>Entrada: id 10. El mock devuelve la transacción esperada y se comprueba su igualdad.
   */
  @Test
  @DisplayName("Test caso de uso findMarketplaceTransactionById Ok")
  void findMarketplaceTransactionByIdOkTest() {
    MarketplaceTransaction expected = createTransaction();
    when(marketplaceTransactionStorage.findMarketplaceTransactionById(TRANSACTION_ID))
        .thenReturn(expected);

    MarketplaceTransaction result =
        marketplaceTransactionUseCase.findMarketplaceTransactionById(TRANSACTION_ID);

    assertEquals(expected, result);
    verify(marketplaceTransactionStorage).findMarketplaceTransactionById(TRANSACTION_ID);
  }

  /**
   * Verifica el caso de error cuando la transacción no existe.
   *
   * <p>El mock lanza {@link IllegalStateException} con el mensaje "Transacción no encontrada", que
   * se propaga al llamador.
   */
  @Test
  @DisplayName("Test caso de uso findMarketplaceTransactionById Ko")
  void findMarketplaceTransactionByIdKoTest() {
    when(marketplaceTransactionStorage.findMarketplaceTransactionById(TRANSACTION_ID))
        .thenThrow(new IllegalStateException("Transacción no encontrada"));

    IllegalStateException exception =
        assertThrows(
            IllegalStateException.class,
            () -> marketplaceTransactionUseCase.findMarketplaceTransactionById(TRANSACTION_ID));

    assertEquals("Transacción no encontrada", exception.getMessage());
  }

  /**
   * Verifica la inserción de una transacción para un artículo y comprador.
   *
   * <p>Entrada: artículo 20 y comprador 30. El mock devuelve la transacción creada y se comprueba
   * su igualdad y la delegación en el puerto.
   */
  @Test
  @DisplayName("Test caso de uso insertMarketplaceTransaction Ok")
  void insertMarketplaceTransactionOkTest() {
    MarketplaceTransaction expected = createTransaction();
    when(marketplaceTransactionStorage.insertMarketplaceTransaction(ITEM_ID, BUYER_ID))
        .thenReturn(expected);

    MarketplaceTransaction result =
        marketplaceTransactionUseCase.insertMarketplaceTransaction(ITEM_ID, BUYER_ID);

    assertEquals(expected, result);
    verify(marketplaceTransactionStorage).insertMarketplaceTransaction(ITEM_ID, BUYER_ID);
  }

  /**
   * Verifica el caso de error al insertar cuando el artículo no está disponible.
   *
   * <p>El mock lanza {@link IllegalStateException} con el mensaje "Artículo no disponible", que se
   * propaga al llamador.
   */
  @Test
  @DisplayName("Test caso de uso insertMarketplaceTransaction Ko")
  void insertMarketplaceTransactionKoTest() {
    when(marketplaceTransactionStorage.insertMarketplaceTransaction(ITEM_ID, BUYER_ID))
        .thenThrow(new IllegalStateException("Artículo no disponible"));

    IllegalStateException exception =
        assertThrows(
            IllegalStateException.class,
            () -> marketplaceTransactionUseCase.insertMarketplaceTransaction(ITEM_ID, BUYER_ID));

    assertEquals("Artículo no disponible", exception.getMessage());
  }

  /**
   * Verifica que el borrado de una transacción delega en el puerto de salida.
   *
   * <p>Entrada: id 10. Se comprueba que se invoca una única vez el borrado en el mock.
   */
  @Test
  @DisplayName("Test caso de uso deleteMarketplaceTransaction Ok")
  void deleteMarketplaceTransactionOkTest() {
    marketplaceTransactionUseCase.deleteMarketplaceTransaction(TRANSACTION_ID);

    verify(marketplaceTransactionStorage).deleteMarketplaceTransaction(TRANSACTION_ID);
  }

  /**
   * Verifica el caso de error al borrar una reserva que ya no está activa.
   *
   * <p>El mock lanza {@link IllegalStateException} con el mensaje "La reserva ya no está activa",
   * que se propaga al llamador.
   */
  @Test
  @DisplayName("Test caso de uso deleteMarketplaceTransaction Ko")
  void deleteMarketplaceTransactionKoTest() {
    doThrow(new IllegalStateException("La reserva ya no está activa"))
        .when(marketplaceTransactionStorage)
        .deleteMarketplaceTransaction(TRANSACTION_ID);

    IllegalStateException exception =
        assertThrows(
            IllegalStateException.class,
            () -> marketplaceTransactionUseCase.deleteMarketplaceTransaction(TRANSACTION_ID));

    assertEquals("La reserva ya no está activa", exception.getMessage());
  }

  /**
   * Verifica la reserva de un artículo por parte de un comprador.
   *
   * <p>Entrada: artículo 20 y comprador 30. El mock devuelve la transacción reservada y se
   * comprueba su igualdad y la delegación en el puerto.
   */
  @Test
  @DisplayName("Test caso de uso reserveItem Ok")
  void reserveItemOkTest() {
    MarketplaceTransaction expected = createTransaction();
    when(marketplaceTransactionStorage.reserveItem(ITEM_ID, BUYER_ID)).thenReturn(expected);

    MarketplaceTransaction result = marketplaceTransactionUseCase.reserveItem(ITEM_ID, BUYER_ID);

    assertEquals(expected, result);
    verify(marketplaceTransactionStorage).reserveItem(ITEM_ID, BUYER_ID);
  }

  /**
   * Verifica el caso de error al reservar un artículo no disponible.
   *
   * <p>El mock lanza {@link IllegalStateException} con el mensaje "Artículo no disponible", que se
   * propaga al llamador.
   */
  @Test
  @DisplayName("Test caso de uso reserveItem Ko")
  void reserveItemKoTest() {
    when(marketplaceTransactionStorage.reserveItem(ITEM_ID, BUYER_ID))
        .thenThrow(new IllegalStateException("Artículo no disponible"));

    IllegalStateException exception =
        assertThrows(
            IllegalStateException.class,
            () -> marketplaceTransactionUseCase.reserveItem(ITEM_ID, BUYER_ID));

    assertEquals("Artículo no disponible", exception.getMessage());
  }

  /**
   * Verifica la finalización de una transacción por parte del vendedor.
   *
   * <p>Entrada: transacción 10 y vendedor 40. El mock devuelve la transacción completada y se
   * comprueba su igualdad y la delegación en el puerto.
   */
  @Test
  @DisplayName("Test caso de uso completeTransaction Ok")
  void completeTransactionOkTest() {
    MarketplaceTransaction expected = createTransaction();
    when(marketplaceTransactionStorage.completeTransaction(TRANSACTION_ID, SELLER_ID))
        .thenReturn(expected);

    MarketplaceTransaction result =
        marketplaceTransactionUseCase.completeTransaction(TRANSACTION_ID, SELLER_ID);

    assertEquals(expected, result);
    verify(marketplaceTransactionStorage).completeTransaction(TRANSACTION_ID, SELLER_ID);
  }

  /**
   * Verifica el caso de error al completar una reserva que ya no está activa.
   *
   * <p>El mock lanza {@link IllegalStateException} con el mensaje "La reserva ya no está activa",
   * que se propaga al llamador.
   */
  @Test
  @DisplayName("Test caso de uso completeTransaction Ko")
  void completeTransactionKoTest() {
    when(marketplaceTransactionStorage.completeTransaction(TRANSACTION_ID, SELLER_ID))
        .thenThrow(new IllegalStateException("La reserva ya no está activa"));

    IllegalStateException exception =
        assertThrows(
            IllegalStateException.class,
            () -> marketplaceTransactionUseCase.completeTransaction(TRANSACTION_ID, SELLER_ID));

    assertEquals("La reserva ya no está activa", exception.getMessage());
  }

  /**
   * Verifica la cancelación de una transacción por parte del comprador.
   *
   * <p>Entrada: transacción 10 y comprador 30. El mock devuelve la transacción cancelada y se
   * comprueba su igualdad y la delegación en el puerto.
   */
  @Test
  @DisplayName("Test caso de uso cancelTransaction Ok")
  void cancelTransactionOkTest() {
    MarketplaceTransaction expected = createTransaction();
    when(marketplaceTransactionStorage.cancelTransaction(TRANSACTION_ID, BUYER_ID))
        .thenReturn(expected);

    MarketplaceTransaction result =
        marketplaceTransactionUseCase.cancelTransaction(TRANSACTION_ID, BUYER_ID);

    assertEquals(expected, result);
    verify(marketplaceTransactionStorage).cancelTransaction(TRANSACTION_ID, BUYER_ID);
  }

  /**
   * Verifica el caso de error cuando el usuario no participa en la transacción.
   *
   * <p>El mock lanza {@link IllegalStateException} con el mensaje "El usuario no participa", que se
   * propaga al llamador.
   */
  @Test
  @DisplayName("Test caso de uso cancelTransaction Ko")
  void cancelTransactionKoTest() {
    when(marketplaceTransactionStorage.cancelTransaction(TRANSACTION_ID, BUYER_ID))
        .thenThrow(new IllegalStateException("El usuario no participa"));

    IllegalStateException exception =
        assertThrows(
            IllegalStateException.class,
            () -> marketplaceTransactionUseCase.cancelTransaction(TRANSACTION_ID, BUYER_ID));

    assertEquals("El usuario no participa", exception.getMessage());
  }

  /**
   * Verifica la consulta de una transacción visible para un usuario concreto.
   *
   * <p>Entrada: transacción 10 y usuario 30. El mock devuelve la transacción y se comprueba su
   * igualdad y la delegación en el puerto.
   */
  @Test
  @DisplayName("Test caso de uso findTransactionForUser Ok")
  void findTransactionForUserOkTest() {
    MarketplaceTransaction expected = createTransaction();
    when(marketplaceTransactionStorage.findTransactionForUser(TRANSACTION_ID, BUYER_ID))
        .thenReturn(expected);

    MarketplaceTransaction result =
        marketplaceTransactionUseCase.findTransactionForUser(TRANSACTION_ID, BUYER_ID);

    assertEquals(expected, result);
    verify(marketplaceTransactionStorage).findTransactionForUser(TRANSACTION_ID, BUYER_ID);
  }

  /**
   * Verifica el caso de error cuando la transacción no se encuentra para el usuario.
   *
   * <p>El mock lanza {@link IllegalStateException} con el mensaje "Transacción no encontrada", que
   * se propaga al llamador.
   */
  @Test
  @DisplayName("Test caso de uso findTransactionForUser Ko")
  void findTransactionForUserKoTest() {
    when(marketplaceTransactionStorage.findTransactionForUser(TRANSACTION_ID, BUYER_ID))
        .thenThrow(new IllegalStateException("Transacción no encontrada"));

    IllegalStateException exception =
        assertThrows(
            IllegalStateException.class,
            () -> marketplaceTransactionUseCase.findTransactionForUser(TRANSACTION_ID, BUYER_ID));

    assertEquals("Transacción no encontrada", exception.getMessage());
  }

  /**
   * Verifica que se devuelve el historial de transacciones de un usuario.
   *
   * <p>Entrada: usuario 30. El mock devuelve una lista con una transacción y se comprueba su
   * igualdad y la delegación en el puerto.
   */
  @Test
  @DisplayName("Test caso de uso findTransactionsForUser Ok")
  void findTransactionsForUserOkTest() {
    List<MarketplaceTransaction> expected = List.of(createTransaction());
    when(marketplaceTransactionStorage.findTransactionsForUser(BUYER_ID)).thenReturn(expected);

    List<MarketplaceTransaction> result =
        marketplaceTransactionUseCase.findTransactionsForUser(BUYER_ID);

    assertEquals(expected, result);
    verify(marketplaceTransactionStorage).findTransactionsForUser(BUYER_ID);
  }

  /**
   * Verifica el caso de error al consultar el historial de transacciones.
   *
   * <p>El mock lanza {@link IllegalStateException} con el mensaje "Error consultando el historial",
   * que se propaga al llamador.
   */
  @Test
  @DisplayName("Test caso de uso findTransactionsForUser Ko")
  void findTransactionsForUserKoTest() {
    when(marketplaceTransactionStorage.findTransactionsForUser(BUYER_ID))
        .thenThrow(new IllegalStateException("Error consultando el historial"));

    IllegalStateException exception =
        assertThrows(
            IllegalStateException.class,
            () -> marketplaceTransactionUseCase.findTransactionsForUser(BUYER_ID));

    assertEquals("Error consultando el historial", exception.getMessage());
  }

  /**
   * Verifica que se devuelven las compras completadas de un usuario.
   *
   * <p>Entrada: comprador 30. El mock devuelve una lista con una transacción y se comprueba su
   * igualdad y la delegación en el puerto.
   */
  @Test
  @DisplayName("Test caso de uso findCompletedPurchasesForUser Ok")
  void findCompletedPurchasesForUserOkTest() {
    List<MarketplaceTransaction> expected = List.of(createTransaction());
    when(marketplaceTransactionStorage.findCompletedPurchasesForUser(BUYER_ID))
        .thenReturn(expected);

    List<MarketplaceTransaction> result =
        marketplaceTransactionUseCase.findCompletedPurchasesForUser(BUYER_ID);

    assertEquals(expected, result);
    verify(marketplaceTransactionStorage).findCompletedPurchasesForUser(BUYER_ID);
  }

  /**
   * Verifica que se devuelven las ventas completadas de un vendedor.
   *
   * <p>Entrada: vendedor 40. El mock devuelve una lista con una transacción y se comprueba su
   * igualdad y la delegación en el puerto.
   */
  @Test
  @DisplayName("Test caso de uso findCompletedSalesForUser Ok")
  void findCompletedSalesForUserOkTest() {
    List<MarketplaceTransaction> expected = List.of(createTransaction());
    when(marketplaceTransactionStorage.findCompletedSalesForUser(SELLER_ID)).thenReturn(expected);

    List<MarketplaceTransaction> result =
        marketplaceTransactionUseCase.findCompletedSalesForUser(SELLER_ID);

    assertEquals(expected, result);
    verify(marketplaceTransactionStorage).findCompletedSalesForUser(SELLER_ID);
  }
}
