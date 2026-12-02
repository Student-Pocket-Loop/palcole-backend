package org.vedruna.palcole.infrastructure.adapters.inbound.converter;

import java.util.ArrayList;
import java.util.List;
import org.mapstruct.Mapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.vedruna.palcole.domain.model.MarketplaceTransaction;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.marketplace.MarketplaceTransactionDTO;
import org.vedruna.palcole.infrastructure.adapters.util.PageableUtils;

@Mapper(componentModel = "spring")
public interface MarketplaceTransactionInConverter {

  MarketplaceTransactionDTO toDto(MarketplaceTransaction transaction);

  default PageableModel toPageableModel(Pageable pageable) {
    return new PageableModel(
        pageable.getPageNumber(), pageable.getPageSize(), pageable.getSort().toString());
  }

  default Page<MarketplaceTransactionDTO> toMarketplaceTransactionsPage(
      PageModel<MarketplaceTransaction> pageModel, PageableModel pageableModel) {
    List<MarketplaceTransactionDTO> transactions = new ArrayList<>(pageModel.getContent().size());
    for (MarketplaceTransaction transaction : pageModel.getContent()) {
      transactions.add(toDto(transaction));
    }
    PageRequest pageRequest =
        PageableUtils.toPageRequest(
            pageModel.getNumber(),
            pageModel.getSize(),
            pageableModel != null ? pageableModel.getSort() : null);
    return new PageImpl<>(transactions, pageRequest, pageModel.getTotalElements());
  }
}
