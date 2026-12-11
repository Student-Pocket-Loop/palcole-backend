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

/**
 * Conversor MapStruct entre {@link MarketplaceTransactionEntity} y el modelo de dominio {@link
 * MarketplaceTransaction}.
 */
@Mapper(componentModel = "spring")
public interface MarketplaceTransactionOutConverter {

  /**
   * Convierte una entidad de transacción del marketplace en su modelo de dominio.
   *
   * @param transactionEntity entidad JPA de la transacción.
   * @return modelo de dominio {@link MarketplaceTransaction}.
   */
  @Mapping(source = "item.itemId", target = "itemId")
  @Mapping(source = "buyer.userId", target = "buyerId")
  @Mapping(source = "seller.userId", target = "sellerId")
  MarketplaceTransaction toDomain(MarketplaceTransactionEntity transactionEntity);

  /**
   * Convierte un modelo de dominio de transacción del marketplace en su entidad JPA.
   *
   * @param transaction modelo de dominio de la transacción.
   * @return entidad JPA {@link MarketplaceTransactionEntity}.
   */
  @Mapping(target = "item", ignore = true)
  @Mapping(target = "buyer", ignore = true)
  @Mapping(target = "seller", ignore = true)
  MarketplaceTransactionEntity toEntity(MarketplaceTransaction transaction);

  /**
   * Convierte el modelo de paginación del dominio al objeto {@link Pageable} de Spring Data.
   *
   * @param pageableModel configuración de paginación del dominio.
   * @return objeto {@link Pageable} equivalente.
   */
  default Pageable toPageable(PageableModel pageableModel) {
    return PageableUtils.toPageable(pageableModel);
  }

  /**
   * Convierte una página de entidades de transacción en una página de modelos de dominio.
   *
   * @param page página de entidades {@link MarketplaceTransactionEntity}.
   * @return página de modelos de dominio {@link MarketplaceTransaction}.
   */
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
