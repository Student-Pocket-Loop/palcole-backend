package org.vedruna.palcole.infrastructure.adapters.outbound.converter;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
import org.vedruna.palcole.domain.model.MarketplaceTransaction;
import org.vedruna.palcole.domain.model.enums.MarketplaceTransactionStatus;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.AcademicItemEntity;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.MarketplaceTransactionEntity;
import org.vedruna.palcole.persistance.model.UserEntity;

class MarketplaceTransactionOutConverterTest {

  private static final LocalDateTime CREATED_AT = LocalDateTime.of(2026, 12, 1, 10, 0);

  private final MarketplaceTransactionOutConverter converter =
      Mappers.getMapper(MarketplaceTransactionOutConverter.class);

  private MarketplaceTransactionEntity createEntity(Integer transactionId) {
    MarketplaceTransactionEntity entity = new MarketplaceTransactionEntity();
    entity.setTransactionId(transactionId);
    AcademicItemEntity item = new AcademicItemEntity();
    item.setItemId(20 + transactionId);
    entity.setItem(item);
    UserEntity buyer = new UserEntity();
    buyer.setUserId(30);
    entity.setBuyer(buyer);
    UserEntity seller = new UserEntity();
    seller.setUserId(40);
    entity.setSeller(seller);
    entity.setAmount(new BigDecimal("14.50"));
    entity.setStatus(MarketplaceTransactionStatus.RESERVADO);
    entity.setCreatedAt(CREATED_AT);
    return entity;
  }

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

  @Test
  @DisplayName("Convierte la entidad y sus relaciones a modelo de dominio")
  void toDomainMapsAllFields() {
    assertEquals(createTransaction(1), converter.toDomain(createEntity(1)));
  }

  @Test
  @DisplayName("Convierte a nulos las relaciones ausentes")
  void toDomainHandlesNullRelations() {
    MarketplaceTransactionEntity entity = createEntity(1);
    entity.setItem(null);
    entity.setBuyer(null);
    entity.setSeller(null);

    MarketplaceTransaction transaction = converter.toDomain(entity);

    assertNull(transaction.getItemId());
    assertNull(transaction.getBuyerId());
    assertNull(transaction.getSellerId());
  }

  @Test
  @DisplayName("Devuelve nulo si la entidad es nula")
  void toDomainNullReturnsNull() {
    assertNull(converter.toDomain(null));
  }

  @Test
  @DisplayName("Convierte el modelo de dominio a entidad sin relaciones")
  void toEntityMapsFieldsAndIgnoresRelations() {
    MarketplaceTransactionEntity entity = converter.toEntity(createTransaction(1));

    assertEquals(1, entity.getTransactionId());
    assertEquals(new BigDecimal("14.50"), entity.getAmount());
    assertEquals(MarketplaceTransactionStatus.RESERVADO, entity.getStatus());
    assertEquals(CREATED_AT, entity.getCreatedAt());
    assertNull(entity.getItem());
    assertNull(entity.getBuyer());
    assertNull(entity.getSeller());
  }

  @Test
  @DisplayName("Devuelve nulo si el modelo de dominio es nulo")
  void toEntityNullReturnsNull() {
    assertNull(converter.toEntity(null));
  }

  @Test
  @DisplayName("Convierte PageableModel a paginación Spring")
  void toPageableMapsPageableModel() {
    assertEquals(
        PageRequest.of(1, 5, Sort.by("createdAt").descending()),
        converter.toPageable(new PageableModel(1, 5, "createdAt:DESC")));
  }

  @Test
  @DisplayName("Usa paginación predeterminada si PageableModel es nulo")
  void toPageableNullUsesDefaults() {
    assertEquals(PageRequest.of(0, 20), converter.toPageable(null));
  }

  @Test
  @DisplayName("Convierte una página de entidades a modelos de dominio")
  void toMarketplaceTransactionPageModelMapsContent() {
    Pageable pageable = PageRequest.of(0, 10);
    Page<MarketplaceTransactionEntity> input =
        new PageImpl<>(List.of(createEntity(1), createEntity(2)), pageable, 2);

    PageModel<MarketplaceTransaction> pageModel =
        converter.toMarketplaceTransactionPageModel(input);

    assertEquals(
        new PageModel<>(List.of(createTransaction(1), createTransaction(2)), 2, 1, 2, 10, 0),
        pageModel);
  }

  @Test
  @DisplayName("Convierte una página vacía")
  void toMarketplaceTransactionPageModelHandlesEmptyPage() {
    Pageable pageable = PageRequest.of(1, 5);
    Page<MarketplaceTransactionEntity> input = new PageImpl<>(List.of(), pageable, 0);

    PageModel<MarketplaceTransaction> pageModel =
        converter.toMarketplaceTransactionPageModel(input);

    assertEquals(new PageModel<>(List.of(), 0, 0, 0, 5, 1), pageModel);
  }
}
