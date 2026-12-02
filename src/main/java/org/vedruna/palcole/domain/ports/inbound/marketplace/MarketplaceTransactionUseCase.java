package org.vedruna.palcole.domain.ports.inbound.marketplace;

import java.util.List;
import org.vedruna.palcole.domain.model.MarketplaceTransaction;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;

public interface MarketplaceTransactionUseCase {

  PageModel<MarketplaceTransaction> selectAllMarketplaceTransactions(PageableModel pageableModel);

  MarketplaceTransaction findMarketplaceTransactionById(Integer transactionId);

  MarketplaceTransaction insertMarketplaceTransaction(Integer itemId, Integer buyerId);

  void deleteMarketplaceTransaction(Integer transactionId);

  MarketplaceTransaction reserveItem(Integer itemId, Integer buyerId);

  MarketplaceTransaction completeTransaction(Integer transactionId, Integer sellerId);

  MarketplaceTransaction cancelTransaction(Integer transactionId, Integer userId);

  MarketplaceTransaction findTransactionForUser(Integer transactionId, Integer userId);

  List<MarketplaceTransaction> findTransactionsForUser(Integer userId);

  List<MarketplaceTransaction> findCompletedPurchasesForUser(Integer userId);

  List<MarketplaceTransaction> findCompletedSalesForUser(Integer userId);
}
