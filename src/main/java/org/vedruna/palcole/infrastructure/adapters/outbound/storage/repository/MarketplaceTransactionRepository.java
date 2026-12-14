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

/** Repositorio JPA para la gestión de entidades {@link MarketplaceTransactionEntity}. */
@Repository
public interface MarketplaceTransactionRepository
    extends JpaRepository<MarketplaceTransactionEntity, Integer> {

  /**
   * Elimina las transacciones de un artículo que tienen el estado indicado.
   *
   * @param itemId identificador del artículo
   * @param status estado de las transacciones que se eliminan
   */
  void deleteAllByItem_ItemIdAndStatus(Integer itemId, MarketplaceTransactionStatus status);

  /**
   * Obtiene una transacción bloqueando su fila para escritura pesimista.
   *
   * @param transactionId identificador de la transacción.
   * @return transacción encontrada, si existe.
   */
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  Optional<MarketplaceTransactionEntity> findByTransactionId(Integer transactionId);

  /**
   * Lista todas las transacciones en las que el usuario participa como comprador o vendedor.
   *
   * @param buyerId identificador del comprador.
   * @param sellerId identificador del vendedor.
   * @param sort criterio de ordenación.
   * @return lista de transacciones encontradas.
   */
  List<MarketplaceTransactionEntity> findAllByBuyer_UserIdOrSeller_UserId(
      Integer buyerId, Integer sellerId, Sort sort);

  /**
   * Lista las transacciones de un comprador filtradas por estado.
   *
   * @param buyerId identificador del comprador.
   * @param status estado de la transacción.
   * @param sort criterio de ordenación.
   * @return lista de transacciones del comprador con el estado indicado.
   */
  List<MarketplaceTransactionEntity> findAllByBuyer_UserIdAndStatus(
      Integer buyerId, MarketplaceTransactionStatus status, Sort sort);

  /**
   * Lista las transacciones de un vendedor filtradas por estado.
   *
   * @param sellerId identificador del vendedor.
   * @param status estado de la transacción.
   * @param sort criterio de ordenación.
   * @return lista de transacciones del vendedor con el estado indicado.
   */
  List<MarketplaceTransactionEntity> findAllBySeller_UserIdAndStatus(
      Integer sellerId, MarketplaceTransactionStatus status, Sort sort);
}
