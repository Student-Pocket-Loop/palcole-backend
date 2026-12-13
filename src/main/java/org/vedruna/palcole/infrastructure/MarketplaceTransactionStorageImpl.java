package org.vedruna.palcole.infrastructure;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import org.vedruna.palcole.domain.exception.OperationNotAllowedException;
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

/**
 * Adaptador de salida de las transacciones de marketplace. Implementa el puerto {@link
 * MarketplaceTransactionStorage} sobre los repositorios de transacciones y de artículos académicos.
 *
 * <p>Gestiona el ciclo de vida de una reserva: creación, cancelación y confirmación de recepción.
 * El estado del artículo se mantiene sincronizado con el de la transacción y todas las operaciones
 * de cambio bloquean el artículo y la transacción de forma pesimista para evitar reservas
 * concurrentes. Los cambios de estado invalidan la caché del artículo y los listados paginados,
 * incluido el de artículos disponibles.
 */
@Component
@Slf4j
@AllArgsConstructor
public class MarketplaceTransactionStorageImpl implements MarketplaceTransactionStorage {

  /** Repositorio JPA de transacciones de marketplace. */
  private final MarketplaceTransactionRepository marketplaceTransactionRepository;

  /** Conversor entre entidades de transacción y modelos de dominio. */
  private final MarketplaceTransactionOutConverter marketplaceTransactionOutConverter;

  /** Repositorio JPA de usuarios, usado para resolver el comprador. */
  private final UserRepository userRepository;

  /** Repositorio JPA de artículos académicos. */
  private final AcademicItemRepository academicItemRepository;

  /**
   * Recupera todas las transacciones de forma paginada.
   *
   * @param pageableModel página y orden solicitados por la capa de dominio
   * @return página de transacciones de dominio con sus metadatos de paginación
   */
  @Override
  public PageModel<MarketplaceTransaction> selectAllMarketplaceTransactions(
      PageableModel pageableModel) {
    Pageable pageable = marketplaceTransactionOutConverter.toPageable(pageableModel);
    return marketplaceTransactionOutConverter.toMarketplaceTransactionPageModel(
        marketplaceTransactionRepository.findAll(pageable));
  }

  /**
   * Busca una transacción por su identificador.
   *
   * @param transactionId identificador de la transacción
   * @return la transacción de dominio encontrada
   * @throws MarketplaceTransactionNotFoundException si no existe ninguna transacción con ese
   *     identificador
   */
  @Override
  public MarketplaceTransaction findMarketplaceTransactionById(Integer transactionId) {
    return marketplaceTransactionRepository
        .findById(transactionId)
        .map(marketplaceTransactionOutConverter::toDomain)
        .orElseThrow(() -> new MarketplaceTransactionNotFoundException(transactionId));
  }

  /**
   * Crea una transacción de reserva para un artículo. Delega en {@link #createReservation} e
   * invalida las cachés de artículos al modificarse su estado de venta.
   *
   * @param itemId identificador del artículo a reservar
   * @param buyerId identificador del comprador
   * @return la transacción de reserva creada
   * @throws AcademicItemNotFoundException si el artículo no existe
   * @throws UserNotFoundException si el comprador no existe
   * @throws OperationNotAllowedException si el comprador es el propietario del artículo
   * @throws MarketplaceTransactionConflictException si el artículo no es de venta o ya no está
   *     disponible
   */
  @Override
  @CacheEvict(
      value = {"academicItems", "academicItemsPage", "academicItemsAvailablePage"},
      allEntries = true)
  public MarketplaceTransaction insertMarketplaceTransaction(Integer itemId, Integer buyerId) {
    return createReservation(itemId, buyerId);
  }

  /**
   * Reasigna el comprador y, si cambia el artículo, mueve la reserva y actualiza vendedor e
   * importe.
   *
   * @param transactionId identificador de la reserva
   * @param itemId artículo que quedará reservado
   * @param buyerId comprador que recibirá la reserva
   * @return la reserva revisada en estado reservado
   * @throws MarketplaceTransactionConflictException si la reserva no está activa o el destino no
   *     está disponible
   */
  @Override
  @CacheEvict(
      value = {"academicItems", "academicItemsPage", "academicItemsAvailablePage"},
      allEntries = true)
  public MarketplaceTransaction updateMarketplaceTransaction(
      Integer transactionId, Integer itemId, Integer buyerId) {
    MarketplaceTransactionEntity transaction = lockTransaction(transactionId);
    requireActive(transaction);
    Integer previousItemId = transaction.getItem().getItemId();

    // Todos los cambios bloquean primero la reserva y después los artículos por ID.
    AcademicItemEntity firstItem = lockItem(Math.min(previousItemId, itemId));
    AcademicItemEntity secondItem =
        previousItemId.equals(itemId) ? firstItem : lockItem(Math.max(previousItemId, itemId));
    AcademicItemEntity previousItem = previousItemId <= itemId ? firstItem : secondItem;
    AcademicItemEntity replacementItem = previousItemId <= itemId ? secondItem : firstItem;
    requireReserved(transaction, previousItem);
    requireDifferentBuyer(replacementItem, buyerId);
    if (!previousItemId.equals(itemId)) {
      requireAvailableSale(replacementItem);
    }

    transaction.setBuyer(findBuyer(buyerId));
    if (!previousItemId.equals(itemId)) {
      previousItem.setSaleStatus(SaleStatus.DISPONIBLE);
      replacementItem.setSaleStatus(SaleStatus.RESERVADO);
      transaction.setItem(replacementItem);
      transaction.setSeller(replacementItem.getStudent());
      transaction.setAmount(reservationAmount(replacementItem));
    }

    MarketplaceTransaction updated =
        marketplaceTransactionOutConverter.toDomain(
            marketplaceTransactionRepository.save(transaction));
    log.debug("Reserva {} editada para el artículo {}", transactionId, itemId);
    return updated;
  }

  /**
   * Cancela una reserva y devuelve el artículo al estado disponible.
   *
   * <p>Solo puede cancelarse una reserva activa (transacción y artículo en estado RESERVADO). La
   * operación bloquea primero la transacción y después el artículo. Invalida las cachés de
   * artículos.
   *
   * @param transactionId identificador de la transacción a eliminar/cancelar
   * @throws MarketplaceTransactionNotFoundException si la transacción no existe
   * @throws AcademicItemNotFoundException si el artículo asociado no existe
   * @throws MarketplaceTransactionConflictException si la reserva ya no está activa
   */
  @Override
  @CacheEvict(
      value = {"academicItems", "academicItemsPage", "academicItemsAvailablePage"},
      allEntries = true)
  public void deleteMarketplaceTransaction(Integer transactionId) {
    MarketplaceTransactionEntity transaction = lockTransaction(transactionId);
    AcademicItemEntity item = lockItem(transaction.getItem().getItemId());
    requireReserved(transaction, item);

    item.setSaleStatus(SaleStatus.DISPONIBLE);
    transaction.setStatus(MarketplaceTransactionStatus.CANCELADO);
    transaction.setCancelledAt(LocalDateTime.now());
    academicItemRepository.saveAndFlush(item);
    marketplaceTransactionRepository.save(transaction);
    log.debug("Reserva {} cancelada desde administración", transactionId);
  }

  /**
   * Reserva un artículo para un comprador. Delega en {@link #createReservation} e invalida las
   * cachés de artículos.
   *
   * @param itemId identificador del artículo a reservar
   * @param buyerId identificador del comprador
   * @return la transacción de reserva creada
   * @throws AcademicItemNotFoundException si el artículo no existe
   * @throws UserNotFoundException si el comprador no existe
   * @throws OperationNotAllowedException si el comprador es el propietario del artículo
   * @throws MarketplaceTransactionConflictException si el artículo no es de venta o ya no está
   *     disponible
   */
  @Override
  @CacheEvict(
      value = {"academicItems", "academicItemsPage", "academicItemsAvailablePage"},
      allEntries = true)
  public MarketplaceTransaction reserveItem(Integer itemId, Integer buyerId) {
    return createReservation(itemId, buyerId);
  }

  /**
   * Confirma la recepción de un artículo reservado. Solo el comprador puede completarla.
   *
   * <p>Marca el artículo como {@link SaleStatus#ENTREGADO} y la transacción como {@link
   * MarketplaceTransactionStatus#COMPLETADO}, registrando la fecha de finalización. La operación
   * bloquea el artículo y la transacción e invalida las cachés de artículos.
   *
   * @param transactionId identificador de la transacción
   * @param buyerId identificador del comprador que confirma la recepción
   * @return la transacción completada convertida a dominio
   * @throws MarketplaceTransactionNotFoundException si la transacción no existe
   * @throws AcademicItemNotFoundException si el artículo asociado no existe
   * @throws OperationNotAllowedException si el usuario no es el comprador
   * @throws MarketplaceTransactionConflictException si la reserva ya no está activa
   */
  @Override
  @CacheEvict(
      value = {"academicItems", "academicItemsPage", "academicItemsAvailablePage"},
      allEntries = true)
  public MarketplaceTransaction completeTransaction(Integer transactionId, Integer buyerId) {
    MarketplaceTransactionEntity transaction = lockTransaction(transactionId);
    AcademicItemEntity item = lockItem(transaction.getItem().getItemId());

    if (!transaction.getBuyer().getUserId().equals(buyerId)) {
      throw new OperationNotAllowedException("Solo el comprador puede confirmar la recepción.");
    }
    requireReserved(transaction, item);

    item.setSaleStatus(SaleStatus.ENTREGADO);
    transaction.setStatus(MarketplaceTransactionStatus.COMPLETADO);
    transaction.setCompletedAt(LocalDateTime.now());
    academicItemRepository.saveAndFlush(item);
    log.debug("Recepción confirmada para la transacción {}", transactionId);
    return marketplaceTransactionOutConverter.toDomain(
        marketplaceTransactionRepository.save(transaction));
  }

  /**
   * Cancela una reserva activa a petición del comprador o del vendedor.
   *
   * <p>Devuelve el artículo a {@link SaleStatus#DISPONIBLE} y marca la transacción como {@link
   * MarketplaceTransactionStatus#CANCELADO}, registrando la fecha de cancelación. La operación
   * bloquea el artículo y la transacción e invalida las cachés de artículos.
   *
   * @param transactionId identificador de la transacción
   * @param userId identificador del usuario que solicita la cancelación
   * @return la transacción cancelada convertida a dominio
   * @throws MarketplaceTransactionNotFoundException si la transacción no existe
   * @throws AcademicItemNotFoundException si el artículo asociado no existe
   * @throws OperationNotAllowedException si el usuario no es comprador ni vendedor
   * @throws MarketplaceTransactionConflictException si la reserva ya no está activa
   */
  @Override
  @CacheEvict(
      value = {"academicItems", "academicItemsPage", "academicItemsAvailablePage"},
      allEntries = true)
  public MarketplaceTransaction cancelTransaction(Integer transactionId, Integer userId) {
    MarketplaceTransactionEntity transaction = lockTransaction(transactionId);
    AcademicItemEntity item = lockItem(transaction.getItem().getItemId());

    Integer buyerId = transaction.getBuyer().getUserId();
    Integer sellerId = transaction.getSeller().getUserId();
    if (!buyerId.equals(userId) && !sellerId.equals(userId)) {
      throw new OperationNotAllowedException("Solo el comprador o el vendedor pueden cancelar.");
    }
    requireReserved(transaction, item);

    item.setSaleStatus(SaleStatus.DISPONIBLE);
    transaction.setStatus(MarketplaceTransactionStatus.CANCELADO);
    transaction.setCancelledAt(LocalDateTime.now());
    academicItemRepository.saveAndFlush(item);
    log.debug("Reserva {} cancelada por un participante", transactionId);
    return marketplaceTransactionOutConverter.toDomain(
        marketplaceTransactionRepository.save(transaction));
  }

  /**
   * Recupera una transacción comprobando que el usuario sea parte de ella (comprador o vendedor).
   *
   * @param transactionId identificador de la transacción
   * @param userId identificador del usuario que consulta
   * @return la transacción de dominio si el usuario tiene acceso
   * @throws MarketplaceTransactionNotFoundException si la transacción no existe
   * @throws OperationNotAllowedException si el usuario no es comprador ni vendedor
   */
  @Override
  public MarketplaceTransaction findTransactionForUser(Integer transactionId, Integer userId) {
    MarketplaceTransaction transaction = findMarketplaceTransactionById(transactionId);
    if (!transaction.getBuyerId().equals(userId) && !transaction.getSellerId().equals(userId)) {
      throw new OperationNotAllowedException("No tienes acceso a esta transacción.");
    }
    return transaction;
  }

  /**
   * Recupera todas las transacciones en las que participa un usuario, como comprador o vendedor,
   * ordenadas por fecha de creación descendente y, en caso de empate, por identificador
   * descendente.
   *
   * @param userId identificador del usuario
   * @return lista de transacciones de dominio del usuario
   */
  @Override
  public List<MarketplaceTransaction> findTransactionsForUser(Integer userId) {
    List<MarketplaceTransactionEntity> entities =
        marketplaceTransactionRepository.findAllByBuyer_UserIdOrSeller_UserId(
            userId,
            userId,
            Sort.by(Sort.Order.desc("createdAt"), Sort.Order.desc("transactionId")));
    return toDomainList(entities);
  }

  /**
   * Recupera las compras completadas por un usuario, ordenadas por fecha de finalización
   * descendente.
   *
   * @param userId identificador del comprador
   * @return lista de compras completadas convertidas a dominio
   */
  @Override
  public List<MarketplaceTransaction> findCompletedPurchasesForUser(Integer userId) {
    List<MarketplaceTransactionEntity> entities =
        marketplaceTransactionRepository.findAllByBuyer_UserIdAndStatus(
            userId,
            MarketplaceTransactionStatus.COMPLETADO,
            Sort.by(Sort.Order.desc("completedAt"), Sort.Order.desc("transactionId")));
    return toDomainList(entities);
  }

  /**
   * Recupera las ventas completadas por un usuario, ordenadas por fecha de finalización
   * descendente.
   *
   * @param userId identificador del vendedor
   * @return lista de ventas completadas convertidas a dominio
   */
  @Override
  public List<MarketplaceTransaction> findCompletedSalesForUser(Integer userId) {
    List<MarketplaceTransactionEntity> entities =
        marketplaceTransactionRepository.findAllBySeller_UserIdAndStatus(
            userId,
            MarketplaceTransactionStatus.COMPLETADO,
            Sort.by(Sort.Order.desc("completedAt"), Sort.Order.desc("transactionId")));
    return toDomainList(entities);
  }

  /**
   * Convierte una lista de entidades de transacción en una lista de modelos de dominio.
   *
   * @param entities entidades de persistencia a convertir
   * @return lista de transacciones de dominio en el mismo orden
   */
  private List<MarketplaceTransaction> toDomainList(List<MarketplaceTransactionEntity> entities) {
    List<MarketplaceTransaction> transactions = new ArrayList<>(entities.size());
    for (MarketplaceTransactionEntity entity : entities) {
      transactions.add(marketplaceTransactionOutConverter.toDomain(entity));
    }
    return transactions;
  }

  /**
   * Crea una reserva sobre un artículo disponible para venta.
   *
   * <p>Reglas de negocio: el comprador no puede ser el propietario; el artículo debe estar
   * publicado como {@link ListingType#VENTA}; y debe encontrarse en estado {@link
   * SaleStatus#DISPONIBLE}. El importe de la transacción toma el precio del artículo (o cero si es
   * nulo) y el artículo pasa a {@link SaleStatus#RESERVADO}. El artículo se bloquea de forma
   * pesimista antes de comprobar su estado.
   *
   * @param itemId identificador del artículo
   * @param buyerId identificador del comprador
   * @return la transacción de reserva persistida convertida a dominio
   * @throws AcademicItemNotFoundException si el artículo no existe
   * @throws UserNotFoundException si el comprador no existe
   * @throws OperationNotAllowedException si el comprador es el propietario del artículo
   * @throws MarketplaceTransactionConflictException si el artículo no es de venta o ya no está
   *     disponible
   */
  private MarketplaceTransaction createReservation(Integer itemId, Integer buyerId) {
    AcademicItemEntity item = lockItem(itemId);
    requireDifferentBuyer(item, buyerId);
    requireAvailableSale(item);

    UserEntity buyer = findBuyer(buyerId);
    item.setSaleStatus(SaleStatus.RESERVADO);
    MarketplaceTransactionEntity transaction = new MarketplaceTransactionEntity();
    transaction.setItem(item);
    transaction.setBuyer(buyer);
    transaction.setSeller(item.getStudent());
    transaction.setAmount(reservationAmount(item));
    transaction.setStatus(MarketplaceTransactionStatus.RESERVADO);
    transaction.setCreatedAt(LocalDateTime.now());

    academicItemRepository.saveAndFlush(item);
    log.debug("Reserva creada para el artículo {}", itemId);
    return marketplaceTransactionOutConverter.toDomain(
        marketplaceTransactionRepository.save(transaction));
  }

  /**
   * Comprueba que comprador y vendedor son cuentas distintas.
   *
   * @param item artículo de la reserva
   * @param buyerId identificador del comprador
   * @throws OperationNotAllowedException si el comprador es el dueño del artículo
   */
  private void requireDifferentBuyer(AcademicItemEntity item, Integer buyerId) {
    if (item.getStudent().getUserId().equals(buyerId)) {
      throw new OperationNotAllowedException("No puedes reservar tu propio artículo.");
    }
  }

  /**
   * Comprueba que el artículo es una publicación de venta disponible.
   *
   * @param item artículo que se quiere reservar
   * @throws MarketplaceTransactionConflictException si no cumple las condiciones de reserva
   */
  private void requireAvailableSale(AcademicItemEntity item) {
    if (item.getListingType() != ListingType.VENTA) {
      throw new MarketplaceTransactionConflictException(
          "Solo se pueden reservar artículos publicados para venta.");
    }
    if (item.getSaleStatus() != SaleStatus.DISPONIBLE) {
      throw new MarketplaceTransactionConflictException(
          "El artículo ya no está disponible para reservar.");
    }
  }

  /**
   * Resuelve la cuenta asignada como compradora.
   *
   * @param buyerId identificador del comprador
   * @return entidad del comprador
   */
  private UserEntity findBuyer(Integer buyerId) {
    return userRepository.findById(buyerId).orElseThrow(() -> new UserNotFoundException(buyerId));
  }

  /**
   * Obtiene el importe que se registra en la reserva.
   *
   * @param item artículo reservado
   * @return precio del artículo o cero si no tiene precio informado
   */
  private BigDecimal reservationAmount(AcademicItemEntity item) {
    return item.getPrice() == null ? BigDecimal.ZERO : item.getPrice();
  }

  /**
   * Recupera la entidad JPA de una transacción aplicando un bloqueo pesimista de escritura.
   *
   * @param transactionId identificador de la transacción
   * @return la entidad de persistencia bloqueada
   * @throws MarketplaceTransactionNotFoundException si no existe ninguna transacción con ese
   *     identificador
   */
  private MarketplaceTransactionEntity lockTransaction(Integer transactionId) {
    return marketplaceTransactionRepository
        .findByTransactionId(transactionId)
        .orElseThrow(() -> new MarketplaceTransactionNotFoundException(transactionId));
  }

  /**
   * Recupera la entidad JPA de un artículo aplicando un bloqueo pesimista de escritura.
   *
   * @param itemId identificador del artículo
   * @return la entidad de persistencia del artículo bloqueada
   * @throws AcademicItemNotFoundException si no existe ningún artículo con ese identificador
   */
  private AcademicItemEntity lockItem(Integer itemId) {
    return academicItemRepository
        .findAcademicItemForUpdateByItemId(itemId)
        .orElseThrow(() -> new AcademicItemNotFoundException(itemId));
  }

  /**
   * Comprueba que la transacción y el artículo sigan en estado {@link
   * MarketplaceTransactionStatus#RESERVADO} y {@link SaleStatus#RESERVADO} respectivamente.
   *
   * @param transaction entidad de la transacción
   * @param item entidad del artículo
   * @throws MarketplaceTransactionConflictException si la reserva ya no está activa
   */
  private void requireReserved(MarketplaceTransactionEntity transaction, AcademicItemEntity item) {
    requireActive(transaction);
    if (item.getSaleStatus() != SaleStatus.RESERVADO) {
      throw new MarketplaceTransactionConflictException("El artículo ya no figura como reservado.");
    }
  }

  /**
   * Restringe los cambios a las transacciones que siguen reservadas.
   *
   * @param transaction entidad bloqueada que se quiere modificar
   * @throws MarketplaceTransactionConflictException si la reserva ya finalizó
   */
  private void requireActive(MarketplaceTransactionEntity transaction) {
    if (transaction.getStatus() != MarketplaceTransactionStatus.RESERVADO) {
      throw new MarketplaceTransactionConflictException(
          "La reserva ya no está activa y no se puede modificar.");
    }
  }
}
