package org.vedruna.palcole.application.marketplace;

import java.util.List;
import org.springframework.transaction.annotation.Transactional;
import org.vedruna.palcole.domain.model.MarketplaceTransaction;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;
import org.vedruna.palcole.domain.ports.inbound.marketplace.MarketplaceTransactionUseCase;
import org.vedruna.palcole.domain.ports.outbound.MarketplaceTransactionStorage;

public class MarketplaceTransactionUseCaseImpl implements MarketplaceTransactionUseCase {

  private final MarketplaceTransactionStorage marketplaceTransactionStorage;

  public MarketplaceTransactionUseCaseImpl(
      MarketplaceTransactionStorage marketplaceTransactionStorage) {
    this.marketplaceTransactionStorage = marketplaceTransactionStorage;
  }

  @Override
  @Transactional(readOnly = true)
  public PageModel<MarketplaceTransaction> selectAllMarketplaceTransactions(
      PageableModel pageableModel) {
    return marketplaceTransactionStorage.selectAllMarketplaceTransactions(pageableModel);
  }

  @Override
  @Transactional(readOnly = true)
  public MarketplaceTransaction findMarketplaceTransactionById(Integer transactionId) {
    return marketplaceTransactionStorage.findMarketplaceTransactionById(transactionId);
  }

  @Override
  @Transactional
  public MarketplaceTransaction insertMarketplaceTransaction(Integer itemId, Integer buyerId) {
    return marketplaceTransactionStorage.insertMarketplaceTransaction(itemId, buyerId);
  }

  @Override
  @Transactional
  public void deleteMarketplaceTransaction(Integer transactionId) {
    marketplaceTransactionStorage.deleteMarketplaceTransaction(transactionId);
  }

  @Override
  @Transactional
  public MarketplaceTransaction reserveItem(Integer itemId, Integer buyerId) {
    return marketplaceTransactionStorage.reserveItem(itemId, buyerId);
  }

  @Override
  @Transactional
  public MarketplaceTransaction completeTransaction(Integer transactionId, Integer sellerId) {
    return marketplaceTransactionStorage.completeTransaction(transactionId, sellerId);
  }

  @Override
  @Transactional
  public MarketplaceTransaction cancelTransaction(Integer transactionId, Integer userId) {
    return marketplaceTransactionStorage.cancelTransaction(transactionId, userId);
  }

  @Override
  @Transactional(readOnly = true)
  public MarketplaceTransaction findTransactionForUser(Integer transactionId, Integer userId) {
    return marketplaceTransactionStorage.findTransactionForUser(transactionId, userId);
  }

  @Override
  @Transactional(readOnly = true)
  public List<MarketplaceTransaction> findTransactionsForUser(Integer userId) {
    return marketplaceTransactionStorage.findTransactionsForUser(userId);
  }

  @Override
  @Transactional(readOnly = true)
  public List<MarketplaceTransaction> findCompletedPurchasesForUser(Integer userId) {
    return marketplaceTransactionStorage.findCompletedPurchasesForUser(userId);
  }

  @Override
  @Transactional(readOnly = true)
  public List<MarketplaceTransaction> findCompletedSalesForUser(Integer userId) {
    return marketplaceTransactionStorage.findCompletedSalesForUser(userId);
  }
}
