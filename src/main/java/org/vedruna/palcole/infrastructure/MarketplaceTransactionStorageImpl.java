package org.vedruna.palcole.infrastructure;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;
import org.vedruna.palcole.domain.exception.academicItems.AcademicItemNotFoundException;
import org.vedruna.palcole.domain.exception.marketplace.MarketplaceTransactionConflictException;
import org.vedruna.palcole.domain.exception.marketplace.MarketplaceTransactionNotFoundException;
import org.vedruna.palcole.domain.model.MarketplaceTransaction;
import org.vedruna.palcole.domain.model.enums.ListingType;
import org.vedruna.palcole.domain.model.enums.MarketplaceTransactionStatus;
import org.vedruna.palcole.domain.model.enums.SaleStatus;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;
import org.vedruna.palcole.domain.ports.outbound.MarketplaceTransactionStorage;
import org.vedruna.palcole.infrastructure.adapters.outbound.converter.MarketplaceTransactionOutConverter;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.AcademicItemEntity;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.MarketplaceTransactionEntity;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.repository.AcademicItemRepository;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.repository.MarketplaceTransactionRepository;
import org.vedruna.palcole.persistance.exception.UserNotFoundException;
import org.vedruna.palcole.persistance.model.UserEntity;
import org.vedruna.palcole.persistance.repository.UserRepository;

@Component
@AllArgsConstructor
public class MarketplaceTransactionStorageImpl implements MarketplaceTransactionStorage {

  private final MarketplaceTransactionRepository marketplaceTransactionRepository;
  private final MarketplaceTransactionOutConverter marketplaceTransactionOutConverter;
  private final UserRepository userRepository;
  private final AcademicItemRepository academicItemRepository;

  @Override
  public PageModel<MarketplaceTransaction> selectAllMarketplaceTransactions(
      PageableModel pageableModel) {
    Pageable pageable = marketplaceTransactionOutConverter.toPageable(pageableModel);
    return marketplaceTransactionOutConverter.toMarketplaceTransactionPageModel(
        marketplaceTransactionRepository.findAll(pageable));
  }

  @Override
  public MarketplaceTransaction findMarketplaceTransactionById(Integer transactionId) {
    return marketplaceTransactionRepository
        .findById(transactionId)
        .map(marketplaceTransactionOutConverter::toDomain)
        .orElseThrow(() -> new MarketplaceTransactionNotFoundException(transactionId));
  }

  @Override
  @CacheEvict(
      value = {"academicItems", "academicItemsPage"},
      allEntries = true)
  public MarketplaceTransaction insertMarketplaceTransaction(Integer itemId, Integer buyerId) {
    return createReservation(itemId, buyerId);
  }

  @Override
  @CacheEvict(
      value = {"academicItems", "academicItemsPage"},
      allEntries = true)
  public void deleteMarketplaceTransaction(Integer transactionId) {
    MarketplaceTransactionEntity transaction = findTransactionEntity(transactionId);
    AcademicItemEntity item = lockItem(transaction.getItem().getItemId());
    transaction = lockTransaction(transactionId);
    requireReserved(transaction, item);

    item.setSaleStatus(SaleStatus.DISPONIBLE);
    transaction.setStatus(MarketplaceTransactionStatus.CANCELADO);
    transaction.setCancelledAt(LocalDateTime.now());
    academicItemRepository.saveAndFlush(item);
    marketplaceTransactionRepository.save(transaction);
  }

  @Override
  @CacheEvict(
      value = {"academicItems", "academicItemsPage"},
      allEntries = true)
  public MarketplaceTransaction reserveItem(Integer itemId, Integer buyerId) {
    return createReservation(itemId, buyerId);
  }

  @Override
  @CacheEvict(
      value = {"academicItems", "academicItemsPage"},
      allEntries = true)
  public MarketplaceTransaction completeTransaction(Integer transactionId, Integer sellerId) {
    MarketplaceTransactionEntity transaction = findTransactionEntity(transactionId);
    AcademicItemEntity item = lockItem(transaction.getItem().getItemId());
    transaction = lockTransaction(transactionId);

    if (!transaction.getSeller().getUserId().equals(sellerId)) {
      throw new AccessDeniedException("Solo el vendedor puede confirmar la entrega.");
    }
    requireReserved(transaction, item);

    item.setSaleStatus(SaleStatus.ENTREGADO);
    transaction.setStatus(MarketplaceTransactionStatus.COMPLETADO);
    transaction.setCompletedAt(LocalDateTime.now());
    academicItemRepository.saveAndFlush(item);
    return marketplaceTransactionOutConverter.toDomain(
        marketplaceTransactionRepository.save(transaction));
  }

  @Override
  @CacheEvict(
      value = {"academicItems", "academicItemsPage"},
      allEntries = true)
  public MarketplaceTransaction cancelTransaction(Integer transactionId, Integer userId) {
    MarketplaceTransactionEntity transaction = findTransactionEntity(transactionId);
    AcademicItemEntity item = lockItem(transaction.getItem().getItemId());
    transaction = lockTransaction(transactionId);

    Integer buyerId = transaction.getBuyer().getUserId();
    Integer sellerId = transaction.getSeller().getUserId();
    if (!buyerId.equals(userId) && !sellerId.equals(userId)) {
      throw new AccessDeniedException("Solo el comprador o el vendedor pueden cancelar.");
    }
    requireReserved(transaction, item);

    item.setSaleStatus(SaleStatus.DISPONIBLE);
    transaction.setStatus(MarketplaceTransactionStatus.CANCELADO);
    transaction.setCancelledAt(LocalDateTime.now());
    academicItemRepository.saveAndFlush(item);
    return marketplaceTransactionOutConverter.toDomain(
        marketplaceTransactionRepository.save(transaction));
  }

  @Override
  public MarketplaceTransaction findTransactionForUser(Integer transactionId, Integer userId) {
    MarketplaceTransaction transaction = findMarketplaceTransactionById(transactionId);
    if (!transaction.getBuyerId().equals(userId) && !transaction.getSellerId().equals(userId)) {
      throw new AccessDeniedException("No tienes acceso a esta transacción.");
    }
    return transaction;
  }

  @Override
  public List<MarketplaceTransaction> findTransactionsForUser(Integer userId) {
    List<MarketplaceTransactionEntity> entities =
        marketplaceTransactionRepository.findAllByBuyer_UserIdOrSeller_UserId(
            userId,
            userId,
            Sort.by(Sort.Order.desc("createdAt"), Sort.Order.desc("transactionId")));
    return toDomainList(entities);
  }

  @Override
  public List<MarketplaceTransaction> findCompletedPurchasesForUser(Integer userId) {
    List<MarketplaceTransactionEntity> entities =
        marketplaceTransactionRepository.findAllByBuyer_UserIdAndStatus(
            userId,
            MarketplaceTransactionStatus.COMPLETADO,
            Sort.by(Sort.Order.desc("completedAt"), Sort.Order.desc("transactionId")));
    return toDomainList(entities);
  }

  @Override
  public List<MarketplaceTransaction> findCompletedSalesForUser(Integer userId) {
    List<MarketplaceTransactionEntity> entities =
        marketplaceTransactionRepository.findAllBySeller_UserIdAndStatus(
            userId,
            MarketplaceTransactionStatus.COMPLETADO,
            Sort.by(Sort.Order.desc("completedAt"), Sort.Order.desc("transactionId")));
    return toDomainList(entities);
  }

  private List<MarketplaceTransaction> toDomainList(List<MarketplaceTransactionEntity> entities) {
    List<MarketplaceTransaction> transactions = new ArrayList<>(entities.size());
    for (MarketplaceTransactionEntity entity : entities) {
      transactions.add(marketplaceTransactionOutConverter.toDomain(entity));
    }
    return transactions;
  }

  private MarketplaceTransaction createReservation(Integer itemId, Integer buyerId) {
    AcademicItemEntity item = lockItem(itemId);
    Integer sellerId = item.getStudent().getUserId();
    if (sellerId.equals(buyerId)) {
      throw new AccessDeniedException("No puedes reservar tu propio artículo.");
    }
    if (item.getListingType() != ListingType.VENTA) {
      throw new MarketplaceTransactionConflictException(
          "Solo se pueden reservar artículos publicados para venta.");
    }
    if (item.getSaleStatus() != SaleStatus.DISPONIBLE) {
      throw new MarketplaceTransactionConflictException(
          "El artículo ya no está disponible para reservar.");
    }

    UserEntity buyer =
        userRepository.findById(buyerId).orElseThrow(() -> new UserNotFoundException(buyerId));
    item.setSaleStatus(SaleStatus.RESERVADO);
    MarketplaceTransactionEntity transaction = new MarketplaceTransactionEntity();
    transaction.setItem(item);
    transaction.setBuyer(buyer);
    transaction.setSeller(item.getStudent());
    transaction.setAmount(item.getPrice() == null ? BigDecimal.ZERO : item.getPrice());
    transaction.setStatus(MarketplaceTransactionStatus.RESERVADO);
    transaction.setCreatedAt(LocalDateTime.now());

    academicItemRepository.saveAndFlush(item);
    return marketplaceTransactionOutConverter.toDomain(
        marketplaceTransactionRepository.save(transaction));
  }

  private MarketplaceTransactionEntity findTransactionEntity(Integer transactionId) {
    return marketplaceTransactionRepository
        .findById(transactionId)
        .orElseThrow(() -> new MarketplaceTransactionNotFoundException(transactionId));
  }

  private MarketplaceTransactionEntity lockTransaction(Integer transactionId) {
    return marketplaceTransactionRepository
        .findByTransactionId(transactionId)
        .orElseThrow(() -> new MarketplaceTransactionNotFoundException(transactionId));
  }

  private AcademicItemEntity lockItem(Integer itemId) {
    return academicItemRepository
        .findAcademicItemForUpdateByItemId(itemId)
        .orElseThrow(() -> new AcademicItemNotFoundException(itemId));
  }

  private void requireReserved(MarketplaceTransactionEntity transaction, AcademicItemEntity item) {
    if (transaction.getStatus() != MarketplaceTransactionStatus.RESERVADO
        || item.getSaleStatus() != SaleStatus.RESERVADO) {
      throw new MarketplaceTransactionConflictException(
          "La reserva ya no está activa y no se puede modificar.");
    }
  }
}
