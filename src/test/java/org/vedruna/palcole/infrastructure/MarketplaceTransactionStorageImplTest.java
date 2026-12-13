package org.vedruna.palcole.infrastructure;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.AccessDeniedException;
import org.vedruna.palcole.domain.exception.marketplace.MarketplaceTransactionConflictException;
import org.vedruna.palcole.domain.exception.marketplace.MarketplaceTransactionNotFoundException;
import org.vedruna.palcole.domain.model.MarketplaceTransaction;
import org.vedruna.palcole.domain.model.enums.ListingType;
import org.vedruna.palcole.domain.model.enums.MarketplaceTransactionStatus;
import org.vedruna.palcole.domain.model.enums.SaleStatus;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;
import org.vedruna.palcole.infrastructure.adapters.outbound.converter.MarketplaceTransactionOutConverter;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.AcademicItemEntity;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.MarketplaceTransactionEntity;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.repository.AcademicItemRepository;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.repository.MarketplaceTransactionRepository;
import org.vedruna.palcole.persistance.model.UserEntity;
import org.vedruna.palcole.persistance.repository.UserRepository;

/**
 * Tests unitarios de {@link MarketplaceTransactionStorageImpl}, adaptador de persistencia de
 * transacciones del mercado.
 */
@ExtendWith(MockitoExtension.class)
class MarketplaceTransactionStorageImplTest {

  private static final Integer TRANSACTION_ID = 7;
  private static final Integer ITEM_ID = 1;
  private static final Integer BUYER_ID = 2;
  private static final Integer SELLER_ID = 3;
  private static final BigDecimal AMOUNT = new BigDecimal("12.50");
  private static final LocalDateTime CREATED_AT = LocalDateTime.of(2026, 12, 1, 10, 0);

  @Mock private AcademicItemRepository academicItemRepository;

  @Mock private MarketplaceTransactionRepository marketplaceTransactionRepository;

  @Mock private MarketplaceTransactionOutConverter marketplaceTransactionOutConverter;

  @Mock private UserRepository userRepository;

  @InjectMocks private MarketplaceTransactionStorageImpl marketplaceTransactionStorage;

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
   * Crea una entidad de artículo académico con estado de venta y tipo de anuncio indicados.
   *
   * @param saleStatus estado de venta del artículo
   * @param listingType tipo de anuncio
   * @return entidad de artículo para pruebas
   */
  private AcademicItemEntity createItem(SaleStatus saleStatus, ListingType listingType) {
    AcademicItemEntity item = new AcademicItemEntity();
    item.setItemId(ITEM_ID);
    item.setStudent(createUser(SELLER_ID));
    item.setPrice(AMOUNT);
    item.setListingType(listingType);
    item.setSaleStatus(saleStatus);
    return item;
  }

  /**
   * Crea un modelo de dominio de transacción del mercado para pruebas.
   *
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
   * Crea una entidad de persistencia de transacción del mercado para pruebas.
   *
   * @param status estado de la transacción
   * @return entidad de transacción configurada
   */
  private MarketplaceTransactionEntity createTransactionEntity(
      MarketplaceTransactionStatus status, AcademicItemEntity item) {
    MarketplaceTransactionEntity transaction = new MarketplaceTransactionEntity();
    transaction.setTransactionId(TRANSACTION_ID);
    transaction.setItem(item);
    transaction.setBuyer(createUser(BUYER_ID));
    transaction.setSeller(createUser(SELLER_ID));
    transaction.setAmount(AMOUNT);
    transaction.setStatus(status);
    transaction.setCreatedAt(CREATED_AT);
    return transaction;
  }

  /**
   * Configura los mocks necesarios para simular la reserva de un artículo.
   *
   * @param item entidad del artículo a reservar
   */
  private void setUpReservation(AcademicItemEntity item) {
    when(academicItemRepository.findAcademicItemForUpdateByItemId(ITEM_ID))
        .thenReturn(Optional.of(item));
    when(userRepository.findById(BUYER_ID)).thenReturn(Optional.of(createUser(BUYER_ID)));
    when(marketplaceTransactionRepository.save(any(MarketplaceTransactionEntity.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));
    when(marketplaceTransactionOutConverter.toDomain(any(MarketplaceTransactionEntity.class)))
        .thenReturn(createTransaction(MarketplaceTransactionStatus.RESERVADO, null, null));
  }

  /** Comprueba que {@code selectAllMarketplaceTransactions} usa la paginación y el conversor. */
  @Test
  void selectAllMarketplaceTransactionsUsesPageAndConverter() {
    PageableModel pageableModel = new PageableModel(0, 10, "createdAt,desc");
    var pageable = PageRequest.of(0, 10);
    MarketplaceTransactionEntity entity =
        createTransactionEntity(
            MarketplaceTransactionStatus.RESERVADO,
            createItem(SaleStatus.RESERVADO, ListingType.VENTA));
    PageModel<MarketplaceTransaction> expected =
        new PageModel<>(
            List.of(createTransaction(MarketplaceTransactionStatus.RESERVADO, null, null)),
            1,
            1,
            1,
            10,
            0);
    when(marketplaceTransactionOutConverter.toPageable(pageableModel)).thenReturn(pageable);
    when(marketplaceTransactionRepository.findAll(pageable))
        .thenReturn(new PageImpl<>(List.of(entity), pageable, 1));
    when(marketplaceTransactionOutConverter.toMarketplaceTransactionPageModel(any()))
        .thenReturn(expected);

    PageModel<MarketplaceTransaction> result =
        marketplaceTransactionStorage.selectAllMarketplaceTransactions(pageableModel);

    assertEquals(expected, result);
    verify(marketplaceTransactionRepository).findAll(pageable);
  }

  /** Comprueba que {@code findMarketplaceTransactionById} devuelve el modelo de dominio mapeado. */
  @Test
  void findMarketplaceTransactionByIdReturnsDomainModel() {
    MarketplaceTransactionEntity entity =
        createTransactionEntity(
            MarketplaceTransactionStatus.RESERVADO,
            createItem(SaleStatus.RESERVADO, ListingType.VENTA));
    MarketplaceTransaction expected =
        createTransaction(MarketplaceTransactionStatus.RESERVADO, null, null);
    when(marketplaceTransactionRepository.findById(TRANSACTION_ID)).thenReturn(Optional.of(entity));
    when(marketplaceTransactionOutConverter.toDomain(entity)).thenReturn(expected);

    assertEquals(
        expected, marketplaceTransactionStorage.findMarketplaceTransactionById(TRANSACTION_ID));
  }

  /**
   * Comprueba que {@code findMarketplaceTransactionById} lanza excepción cuando la transacción no
   * existe.
   */
  @Test
  void findMarketplaceTransactionByIdThrowsWhenMissing() {
    when(marketplaceTransactionRepository.findById(TRANSACTION_ID)).thenReturn(Optional.empty());

    assertThrows(
        MarketplaceTransactionNotFoundException.class,
        () -> marketplaceTransactionStorage.findMarketplaceTransactionById(TRANSACTION_ID));
  }

  /** Comprueba que {@code findCompletedPurchases} filtra por comprador y estado completado. */
  @Test
  void findCompletedPurchasesFiltersByBuyerAndCompletedStatus() {
    MarketplaceTransactionEntity entity =
        createTransactionEntity(
            MarketplaceTransactionStatus.COMPLETADO,
            createItem(SaleStatus.ENTREGADO, ListingType.VENTA));
    MarketplaceTransaction expected =
        createTransaction(MarketplaceTransactionStatus.COMPLETADO, CREATED_AT, null);
    Sort sort = Sort.by(Sort.Order.desc("completedAt"), Sort.Order.desc("transactionId"));
    when(marketplaceTransactionRepository.findAllByBuyer_UserIdAndStatus(
            BUYER_ID, MarketplaceTransactionStatus.COMPLETADO, sort))
        .thenReturn(List.of(entity));
    when(marketplaceTransactionOutConverter.toDomain(entity)).thenReturn(expected);

    assertEquals(
        List.of(expected), marketplaceTransactionStorage.findCompletedPurchasesForUser(BUYER_ID));
    verify(marketplaceTransactionRepository)
        .findAllByBuyer_UserIdAndStatus(BUYER_ID, MarketplaceTransactionStatus.COMPLETADO, sort);
  }

  /** Comprueba que {@code findCompletedSales} filtra por vendedor y estado completado. */
  @Test
  void findCompletedSalesFiltersBySellerAndCompletedStatus() {
    MarketplaceTransactionEntity entity =
        createTransactionEntity(
            MarketplaceTransactionStatus.COMPLETADO,
            createItem(SaleStatus.ENTREGADO, ListingType.VENTA));
    MarketplaceTransaction expected =
        createTransaction(MarketplaceTransactionStatus.COMPLETADO, CREATED_AT, null);
    Sort sort = Sort.by(Sort.Order.desc("completedAt"), Sort.Order.desc("transactionId"));
    when(marketplaceTransactionRepository.findAllBySeller_UserIdAndStatus(
            SELLER_ID, MarketplaceTransactionStatus.COMPLETADO, sort))
        .thenReturn(List.of(entity));
    when(marketplaceTransactionOutConverter.toDomain(entity)).thenReturn(expected);

    assertEquals(
        List.of(expected), marketplaceTransactionStorage.findCompletedSalesForUser(SELLER_ID));
    verify(marketplaceTransactionRepository)
        .findAllBySeller_UserIdAndStatus(SELLER_ID, MarketplaceTransactionStatus.COMPLETADO, sort);
  }

  /**
   * Comprueba que {@code reserveItem} bloquea y actualiza el artículo y persiste la transacción.
   */
  @Test
  void reserveItemLocksAndUpdatesListingAndPersistsTransaction() {
    AcademicItemEntity item = createItem(SaleStatus.DISPONIBLE, ListingType.VENTA);
    setUpReservation(item);

    MarketplaceTransaction result = marketplaceTransactionStorage.reserveItem(ITEM_ID, BUYER_ID);

    assertEquals(createTransaction(MarketplaceTransactionStatus.RESERVADO, null, null), result);
    assertEquals(SaleStatus.RESERVADO, item.getSaleStatus());
    verify(academicItemRepository).saveAndFlush(item);
    ArgumentCaptor<MarketplaceTransactionEntity> transactionCaptor =
        ArgumentCaptor.forClass(MarketplaceTransactionEntity.class);
    verify(marketplaceTransactionRepository).save(transactionCaptor.capture());
    assertEquals(BUYER_ID, transactionCaptor.getValue().getBuyer().getUserId());
    assertEquals(SELLER_ID, transactionCaptor.getValue().getSeller().getUserId());
    assertEquals(AMOUNT, transactionCaptor.getValue().getAmount());
    assertEquals(MarketplaceTransactionStatus.RESERVADO, transactionCaptor.getValue().getStatus());
  }

  /** Comprueba que {@code insertMarketplaceTransaction} delega en el flujo de reserva. */
  @Test
  void insertMarketplaceTransactionUsesReservationFlow() {
    AcademicItemEntity item = createItem(SaleStatus.DISPONIBLE, ListingType.VENTA);
    setUpReservation(item);

    MarketplaceTransaction result =
        marketplaceTransactionStorage.insertMarketplaceTransaction(ITEM_ID, BUYER_ID);

    assertEquals(MarketplaceTransactionStatus.RESERVADO, result.getStatus());
    assertEquals(SaleStatus.RESERVADO, item.getSaleStatus());
  }

  /** Comprueba que {@code reserveItem} rechaza que el propietario reserve su propio artículo. */
  @Test
  void reserveItemRejectsTheOwner() {
    when(academicItemRepository.findAcademicItemForUpdateByItemId(ITEM_ID))
        .thenReturn(Optional.of(createItem(SaleStatus.DISPONIBLE, ListingType.VENTA)));

    assertThrows(
        AccessDeniedException.class,
        () -> marketplaceTransactionStorage.reserveItem(ITEM_ID, SELLER_ID));

    verify(userRepository, never()).findById(any());
    verify(academicItemRepository, never()).saveAndFlush(any());
  }

  /** Comprueba que {@code reserveItem} rechaza artículos que no están disponibles. */
  @Test
  void reserveItemRejectsUnavailableListing() {
    when(academicItemRepository.findAcademicItemForUpdateByItemId(ITEM_ID))
        .thenReturn(Optional.of(createItem(SaleStatus.RESERVADO, ListingType.VENTA)));

    assertThrows(
        MarketplaceTransactionConflictException.class,
        () -> marketplaceTransactionStorage.reserveItem(ITEM_ID, BUYER_ID));

    verify(userRepository, never()).findById(any());
    verify(academicItemRepository, never()).saveAndFlush(any());
  }

  /** Comprueba que {@code reserveItem} rechaza artículos que no son de tipo venta. */
  @Test
  void reserveItemRejectsNonSaleListing() {
    when(academicItemRepository.findAcademicItemForUpdateByItemId(ITEM_ID))
        .thenReturn(Optional.of(createItem(SaleStatus.DISPONIBLE, ListingType.INTERCAMBIO)));

    assertThrows(
        MarketplaceTransactionConflictException.class,
        () -> marketplaceTransactionStorage.reserveItem(ITEM_ID, BUYER_ID));

    verify(userRepository, never()).findById(any());
    verify(academicItemRepository, never()).saveAndFlush(any());
  }

  /** Comprueba que {@code completeTransaction} marca el artículo como entregado. */
  @Test
  void completeTransactionMarksListingAsDelivered() {
    AcademicItemEntity item = createItem(SaleStatus.RESERVADO, ListingType.VENTA);
    MarketplaceTransactionEntity entity =
        createTransactionEntity(MarketplaceTransactionStatus.RESERVADO, item);
    MarketplaceTransaction completed =
        createTransaction(
            MarketplaceTransactionStatus.COMPLETADO, LocalDateTime.of(2026, 12, 1, 11, 0), null);
    when(marketplaceTransactionRepository.findByTransactionId(TRANSACTION_ID))
        .thenReturn(Optional.of(entity));
    when(marketplaceTransactionRepository.save(entity)).thenReturn(entity);
    when(academicItemRepository.findAcademicItemForUpdateByItemId(ITEM_ID))
        .thenReturn(Optional.of(item));
    when(marketplaceTransactionOutConverter.toDomain(entity)).thenReturn(completed);

    MarketplaceTransaction result =
        marketplaceTransactionStorage.completeTransaction(TRANSACTION_ID, SELLER_ID);

    assertEquals(completed, result);
    assertEquals(SaleStatus.ENTREGADO, item.getSaleStatus());
    assertEquals(MarketplaceTransactionStatus.COMPLETADO, entity.getStatus());
    assertNotNull(entity.getCompletedAt());
    verify(academicItemRepository).saveAndFlush(item);
    verify(marketplaceTransactionRepository).save(entity);
  }

  /** Comprueba que {@code cancelTransaction} libera el artículo reservado. */
  @Test
  void cancelTransactionReleasesListing() {
    AcademicItemEntity item = createItem(SaleStatus.RESERVADO, ListingType.VENTA);
    MarketplaceTransactionEntity entity =
        createTransactionEntity(MarketplaceTransactionStatus.RESERVADO, item);
    MarketplaceTransaction cancelled =
        createTransaction(
            MarketplaceTransactionStatus.CANCELADO, null, LocalDateTime.of(2026, 12, 1, 11, 0));
    when(marketplaceTransactionRepository.findByTransactionId(TRANSACTION_ID))
        .thenReturn(Optional.of(entity));
    when(marketplaceTransactionRepository.save(entity)).thenReturn(entity);
    when(academicItemRepository.findAcademicItemForUpdateByItemId(ITEM_ID))
        .thenReturn(Optional.of(item));
    when(marketplaceTransactionOutConverter.toDomain(entity)).thenReturn(cancelled);

    MarketplaceTransaction result =
        marketplaceTransactionStorage.cancelTransaction(TRANSACTION_ID, BUYER_ID);

    assertEquals(cancelled, result);
    assertEquals(SaleStatus.DISPONIBLE, item.getSaleStatus());
    assertEquals(MarketplaceTransactionStatus.CANCELADO, entity.getStatus());
    assertNotNull(entity.getCancelledAt());
    verify(academicItemRepository).saveAndFlush(item);
    verify(marketplaceTransactionRepository).save(entity);
  }

  /**
   * Comprueba que {@code deleteMarketplaceTransaction} cancela la transacción sin eliminar el
   * historial.
   */
  @Test
  void deleteMarketplaceTransactionCancelsWithoutDeletingHistory() {
    AcademicItemEntity item = createItem(SaleStatus.RESERVADO, ListingType.VENTA);
    MarketplaceTransactionEntity entity =
        createTransactionEntity(MarketplaceTransactionStatus.RESERVADO, item);
    when(marketplaceTransactionRepository.findByTransactionId(TRANSACTION_ID))
        .thenReturn(Optional.of(entity));
    when(marketplaceTransactionRepository.save(entity)).thenReturn(entity);
    when(academicItemRepository.findAcademicItemForUpdateByItemId(ITEM_ID))
        .thenReturn(Optional.of(item));

    marketplaceTransactionStorage.deleteMarketplaceTransaction(TRANSACTION_ID);

    assertEquals(SaleStatus.DISPONIBLE, item.getSaleStatus());
    assertEquals(MarketplaceTransactionStatus.CANCELADO, entity.getStatus());
    assertNotNull(entity.getCancelledAt());
    verify(academicItemRepository).saveAndFlush(item);
    verify(marketplaceTransactionRepository).save(entity);
  }

  /** Comprueba que {@code completeTransaction} rechaza a usuarios distintos del vendedor. */
  @Test
  void completeTransactionRejectsNonSeller() {
    AcademicItemEntity item = createItem(SaleStatus.RESERVADO, ListingType.VENTA);
    MarketplaceTransactionEntity entity =
        createTransactionEntity(MarketplaceTransactionStatus.RESERVADO, item);
    when(academicItemRepository.findAcademicItemForUpdateByItemId(ITEM_ID))
        .thenReturn(Optional.of(item));
    when(marketplaceTransactionRepository.findByTransactionId(TRANSACTION_ID))
        .thenReturn(Optional.of(entity));

    assertThrows(
        AccessDeniedException.class,
        () -> marketplaceTransactionStorage.completeTransaction(TRANSACTION_ID, BUYER_ID));

    assertEquals(SaleStatus.RESERVADO, item.getSaleStatus());
    verify(academicItemRepository, never()).saveAndFlush(any());
    verify(marketplaceTransactionRepository, never()).save(any());
  }

  /** Comprueba que {@code cancelTransaction} rechaza a usuarios ajenos a la transacción. */
  @Test
  void cancelTransactionRejectsNonParticipant() {
    AcademicItemEntity item = createItem(SaleStatus.RESERVADO, ListingType.VENTA);
    MarketplaceTransactionEntity entity =
        createTransactionEntity(MarketplaceTransactionStatus.RESERVADO, item);
    when(academicItemRepository.findAcademicItemForUpdateByItemId(ITEM_ID))
        .thenReturn(Optional.of(item));
    when(marketplaceTransactionRepository.findByTransactionId(TRANSACTION_ID))
        .thenReturn(Optional.of(entity));

    assertThrows(
        AccessDeniedException.class,
        () -> marketplaceTransactionStorage.cancelTransaction(TRANSACTION_ID, 99));

    verify(academicItemRepository, never()).saveAndFlush(any());
    verify(marketplaceTransactionRepository, never()).save(any());
  }

  /** Comprueba que cambiar de artículo libera el original y reserva el destino. */
  @Test
  void updateMarketplaceTransactionMovesTheReservation() {
    AcademicItemEntity previous = createItem(SaleStatus.RESERVADO, ListingType.VENTA);
    AcademicItemEntity replacement = createItem(SaleStatus.DISPONIBLE, ListingType.VENTA);
    replacement.setItemId(2);
    replacement.setStudent(createUser(4));
    replacement.setPrice(new BigDecimal("19.90"));
    MarketplaceTransactionEntity entity =
        createTransactionEntity(MarketplaceTransactionStatus.RESERVADO, previous);
    MarketplaceTransaction expected =
        createTransaction(MarketplaceTransactionStatus.RESERVADO, null, null);
    when(marketplaceTransactionRepository.findByTransactionId(TRANSACTION_ID))
        .thenReturn(Optional.of(entity));
    when(academicItemRepository.findAcademicItemForUpdateByItemId(ITEM_ID))
        .thenReturn(Optional.of(previous));
    when(academicItemRepository.findAcademicItemForUpdateByItemId(2))
        .thenReturn(Optional.of(replacement));
    when(userRepository.findById(5)).thenReturn(Optional.of(createUser(5)));
    when(marketplaceTransactionRepository.save(entity)).thenReturn(entity);
    when(marketplaceTransactionOutConverter.toDomain(entity)).thenReturn(expected);

    assertEquals(
        expected, marketplaceTransactionStorage.updateMarketplaceTransaction(TRANSACTION_ID, 2, 5));

    assertEquals(SaleStatus.DISPONIBLE, previous.getSaleStatus());
    assertEquals(SaleStatus.RESERVADO, replacement.getSaleStatus());
    assertEquals(replacement, entity.getItem());
    assertEquals(5, entity.getBuyer().getUserId());
    assertEquals(4, entity.getSeller().getUserId());
    assertEquals(new BigDecimal("19.90"), entity.getAmount());
    assertEquals(CREATED_AT, entity.getCreatedAt());
  }

  /** Comprueba que cambiar solo el comprador conserva el importe reservado. */
  @Test
  void updateMarketplaceTransactionKeepsAmountForTheSameItem() {
    AcademicItemEntity item = createItem(SaleStatus.RESERVADO, ListingType.VENTA);
    MarketplaceTransactionEntity entity =
        createTransactionEntity(MarketplaceTransactionStatus.RESERVADO, item);
    item.setPrice(new BigDecimal("22.00"));
    when(marketplaceTransactionRepository.findByTransactionId(TRANSACTION_ID))
        .thenReturn(Optional.of(entity));
    when(academicItemRepository.findAcademicItemForUpdateByItemId(ITEM_ID))
        .thenReturn(Optional.of(item));
    when(userRepository.findById(5)).thenReturn(Optional.of(createUser(5)));
    when(marketplaceTransactionRepository.save(entity)).thenReturn(entity);

    marketplaceTransactionStorage.updateMarketplaceTransaction(TRANSACTION_ID, ITEM_ID, 5);

    assertEquals(5, entity.getBuyer().getUserId());
    assertEquals(AMOUNT, entity.getAmount());
    assertEquals(SaleStatus.RESERVADO, item.getSaleStatus());
  }

  /** Comprueba que un artículo ocupado no altera la reserva anterior. */
  @Test
  void updateMarketplaceTransactionRejectsAnUnavailableReplacement() {
    AcademicItemEntity previous = createItem(SaleStatus.RESERVADO, ListingType.VENTA);
    AcademicItemEntity replacement = createItem(SaleStatus.RESERVADO, ListingType.VENTA);
    replacement.setItemId(2);
    MarketplaceTransactionEntity entity =
        createTransactionEntity(MarketplaceTransactionStatus.RESERVADO, previous);
    when(marketplaceTransactionRepository.findByTransactionId(TRANSACTION_ID))
        .thenReturn(Optional.of(entity));
    when(academicItemRepository.findAcademicItemForUpdateByItemId(ITEM_ID))
        .thenReturn(Optional.of(previous));
    when(academicItemRepository.findAcademicItemForUpdateByItemId(2))
        .thenReturn(Optional.of(replacement));

    assertThrows(
        MarketplaceTransactionConflictException.class,
        () -> marketplaceTransactionStorage.updateMarketplaceTransaction(TRANSACTION_ID, 2, 5));
    assertEquals(SaleStatus.RESERVADO, previous.getSaleStatus());
    verify(marketplaceTransactionRepository, never()).save(any());
  }

  /** Comprueba que las compras completadas conservan su historial. */
  @Test
  void updateMarketplaceTransactionRejectsCompletedTrades() {
    AcademicItemEntity item = createItem(SaleStatus.ENTREGADO, ListingType.VENTA);
    MarketplaceTransactionEntity entity =
        createTransactionEntity(MarketplaceTransactionStatus.COMPLETADO, item);
    when(marketplaceTransactionRepository.findByTransactionId(TRANSACTION_ID))
        .thenReturn(Optional.of(entity));
    assertThrows(
        MarketplaceTransactionConflictException.class,
        () ->
            marketplaceTransactionStorage.updateMarketplaceTransaction(TRANSACTION_ID, ITEM_ID, 5));
    verify(marketplaceTransactionRepository, never()).save(any());
  }
}
