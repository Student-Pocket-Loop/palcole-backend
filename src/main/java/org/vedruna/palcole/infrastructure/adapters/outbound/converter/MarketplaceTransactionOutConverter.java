package org.vedruna.palcole.infrastructure.adapters.outbound.converter;

import java.util.ArrayList;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.vedruna.palcole.domain.model.MarketplaceTransaction;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.MarketplaceTransactionEntity;
import org.vedruna.palcole.infrastructure.adapters.util.PageableUtils;

@Mapper(componentModel = "spring")
public interface MarketplaceTransactionOutConverter {

  @Mapping(source = "item.itemId", target = "itemId")
  @Mapping(source = "buyer.userId", target = "buyerId")
  @Mapping(source = "seller.userId", target = "sellerId")
  MarketplaceTransaction toDomain(MarketplaceTransactionEntity transactionEntity);

  @Mapping(target = "item", ignore = true)
  @Mapping(target = "buyer", ignore = true)
  @Mapping(target = "seller", ignore = true)
  MarketplaceTransactionEntity toEntity(MarketplaceTransaction transaction);

  default Pageable toPageable(PageableModel pageableModel) {
    return PageableUtils.toPageable(pageableModel);
  }

  default PageModel<MarketplaceTransaction> toMarketplaceTransactionPageModel(
      Page<MarketplaceTransactionEntity> page) {
    List<MarketplaceTransaction> transactions = new ArrayList<>(page.getContent().size());
    for (MarketplaceTransactionEntity entity : page.getContent()) {
      transactions.add(toDomain(entity));
    }
    return new PageModel<>(
        transactions,
        page.getTotalElements(),
        page.getTotalPages(),
        page.getNumberOfElements(),
        page.getSize(),
        page.getNumber());
  }
}
