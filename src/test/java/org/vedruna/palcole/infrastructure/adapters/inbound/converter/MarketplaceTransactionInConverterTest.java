package org.vedruna.palcole.infrastructure.adapters.inbound.converter;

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
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.vedruna.palcole.domain.model.MarketplaceTransaction;
import org.vedruna.palcole.domain.model.enums.MarketplaceTransactionStatus;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.marketplace.MarketplaceTransactionDTO;

/**
 * Tests unitarios de {@link MarketplaceTransactionInConverter}, conversor de entrada para
 * transacciones del mercado.
 */
class MarketplaceTransactionInConverterTest {

  private static final LocalDateTime CREATED_AT = LocalDateTime.of(2026, 12, 1, 10, 0);

  private final MarketplaceTransactionInConverter converter =
      Mappers.getMapper(MarketplaceTransactionInConverter.class);

  /**
   * Crea un modelo de dominio de transacción para pruebas.
   *
   * @param transactionId identificador de la transacción
   * @return transacción de dominio configurada
   */
  private MarketplaceTransaction createTransaction(Integer transactionId) {
    MarketplaceTransaction transaction = new MarketplaceTransaction();
    transaction.setTransactionId(transactionId);
    transaction.setItemId(20 + transactionId);
    transaction.setBuyerId(30);
    transaction.setSellerId(40);
    transaction.setAmount(new BigDecimal("14.50"));
    transaction.setStatus(MarketplaceTransactionStatus.RESERVADO);
    transaction.setCreatedAt(CREATED_AT);
    return transaction;
  }

  /**
   * Crea un DTO de transacción para pruebas.
   *
   * @param transactionId identificador de la transacción
   * @return DTO de transacción configurado
   */
  private MarketplaceTransactionDTO createDto(Integer transactionId) {
    MarketplaceTransactionDTO dto = new MarketplaceTransactionDTO();
    dto.setTransactionId(transactionId);
    dto.setItemId(20 + transactionId);
    dto.setBuyerId(30);
    dto.setSellerId(40);
    dto.setAmount(new BigDecimal("14.50"));
    dto.setStatus(MarketplaceTransactionStatus.RESERVADO);
    dto.setCreatedAt(CREATED_AT);
    return dto;
  }

  /** Comprueba que {@code toDto} mapea todos los campos de la transacción. */
  @Test
  @DisplayName("Convierte una transacción a DTO")
  void toDtoMapsAllFields() {
    assertEquals(createDto(1), converter.toDto(createTransaction(1)));
  }

  /** Comprueba que {@code toDto} devuelve {@code null} cuando la transacción es nula. */
  @Test
  @DisplayName("Devuelve nulo si la transacción es nula")
  void toDtoNullReturnsNull() {
    assertNull(converter.toDto(null));
  }

  /** Comprueba que {@code toPageableModel} convierte los parámetros de paginación y ordenación. */
  @Test
  @DisplayName("Convierte los parámetros de paginación y ordenación")
  void toPageableModelMapsPageAndSort() {
    PageableModel pageableModel =
        converter.toPageableModel(PageRequest.of(2, 7, Sort.by("createdAt").descending()));

    assertEquals(2, pageableModel.getPage());
    assertEquals(7, pageableModel.getSize());
    assertEquals("createdAt: DESC", pageableModel.getSort());
  }

  /**
   * Comprueba que {@code toMarketplaceTransactionsPage} mapea el contenido y conserva la
   * ordenación.
   */
  @Test
  @DisplayName("Convierte una página de transacciones y conserva la ordenación")
  void toMarketplaceTransactionsPageMapsContent() {
    PageModel<MarketplaceTransaction> pageModel =
        new PageModel<>(List.of(createTransaction(1), createTransaction(2)), 5, 3, 2, 2, 1);
    PageableModel pageableModel = new PageableModel(1, 2, "transactionId: DESC");

    Page<MarketplaceTransactionDTO> page =
        converter.toMarketplaceTransactionsPage(pageModel, pageableModel);

    assertEquals(List.of(createDto(1), createDto(2)), page.getContent());
    assertEquals(5, page.getTotalElements());
    assertEquals(3, page.getTotalPages());
    assertEquals(1, page.getNumber());
    assertEquals(2, page.getSize());
    assertEquals(Sort.by("transactionId").descending(), page.getSort());
  }

  /**
   * Comprueba que {@code toMarketplaceTransactionsPage} gestiona correctamente una página vacía sin
   * {@code PageableModel}.
   */
  @Test
  @DisplayName("Convierte una página vacía sin PageableModel")
  void toMarketplaceTransactionsPageHandlesEmptyPageAndNullPageable() {
    PageModel<MarketplaceTransaction> pageModel = new PageModel<>(List.of(), 0, 0, 0, 10, 0);

    Page<MarketplaceTransactionDTO> page = converter.toMarketplaceTransactionsPage(pageModel, null);

    assertNotNull(page);
    assertEquals(List.of(), page.getContent());
    assertEquals(PageRequest.of(0, 10), page.getPageable());
  }
}
