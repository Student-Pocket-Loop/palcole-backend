package org.vedruna.palcole.infrastructure.adapters.outbound.storage.repository;

import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.stereotype.Repository;
import org.vedruna.palcole.domain.model.enums.MarketplaceTransactionStatus;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.MarketplaceTransactionEntity;

@Repository
public interface MarketplaceTransactionRepository
    extends JpaRepository<MarketplaceTransactionEntity, Integer> {

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  Optional<MarketplaceTransactionEntity> findByTransactionId(Integer transactionId);

  List<MarketplaceTransactionEntity> findAllByBuyer_UserIdOrSeller_UserId(
      Integer buyerId, Integer sellerId, Sort sort);

  List<MarketplaceTransactionEntity> findAllByBuyer_UserIdAndStatus(
      Integer buyerId, MarketplaceTransactionStatus status, Sort sort);

  List<MarketplaceTransactionEntity> findAllBySeller_UserIdAndStatus(
      Integer sellerId, MarketplaceTransactionStatus status, Sort sort);
}
