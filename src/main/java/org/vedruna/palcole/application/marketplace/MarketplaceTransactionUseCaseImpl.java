package org.vedruna.palcole.application.marketplace;

import java.util.List;
import org.springframework.transaction.annotation.Transactional;
import org.vedruna.palcole.domain.model.MarketplaceTransaction;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;
import org.vedruna.palcole.domain.ports.inbound.marketplace.MarketplaceTransactionUseCase;
import org.vedruna.palcole.domain.ports.outbound.MarketplaceTransactionStorage;

/**
 * Implementación del caso de uso {@link MarketplaceTransactionUseCase} para la gestión de
 * transacciones del marketplace.
 *
 * <p>Delega las operaciones transaccionales al puerto de salida {@link
 * MarketplaceTransactionStorage}.
 */
public class MarketplaceTransactionUseCaseImpl implements MarketplaceTransactionUseCase {

  /** Puerto de persistencia del ciclo de vida de las reservas. */
  private final MarketplaceTransactionStorage marketplaceTransactionStorage;

  /**
   * Crea una nueva instancia del caso de uso de transacciones del marketplace.
   *
   * @param marketplaceTransactionStorage puerto de salida para el almacenamiento de transacciones.
   */
  public MarketplaceTransactionUseCaseImpl(
      MarketplaceTransactionStorage marketplaceTransactionStorage) {
    this.marketplaceTransactionStorage = marketplaceTransactionStorage;
  }

  /**
   * Obtiene una página con todas las transacciones del marketplace.
   *
   * @param pageableModel configuración de paginación y ordenación.
   * @return página de transacciones encontradas.
   */
  @Override
  @Transactional(readOnly = true)
  public PageModel<MarketplaceTransaction> selectAllMarketplaceTransactions(
      PageableModel pageableModel) {
    return marketplaceTransactionStorage.selectAllMarketplaceTransactions(pageableModel);
  }

  /**
   * Busca una transacción del marketplace por su identificador.
   *
   * @param transactionId identificador de la transacción.
   * @return la transacción encontrada.
   */
  @Override
  @Transactional(readOnly = true)
  public MarketplaceTransaction findMarketplaceTransactionById(Integer transactionId) {
    return marketplaceTransactionStorage.findMarketplaceTransactionById(transactionId);
  }

  /**
   * Registra una nueva transacción en el marketplace para un artículo y comprador.
   *
   * @param itemId identificador del artículo académico.
   * @param buyerId identificador del usuario comprador.
   * @return la transacción creada.
   */
  @Override
  @Transactional
  public MarketplaceTransaction insertMarketplaceTransaction(Integer itemId, Integer buyerId) {
    return marketplaceTransactionStorage.insertMarketplaceTransaction(itemId, buyerId);
  }

  /** {@inheritDoc} */
  @Override
  @Transactional
  public MarketplaceTransaction updateMarketplaceTransaction(
      Integer transactionId, Integer itemId, Integer buyerId) {
    return marketplaceTransactionStorage.updateMarketplaceTransaction(
        transactionId, itemId, buyerId);
  }

  /**
   * Elimina una transacción del marketplace por su identificador.
   *
   * @param transactionId identificador de la transacción a eliminar.
   */
  @Override
  @Transactional
  public void deleteMarketplaceTransaction(Integer transactionId) {
    marketplaceTransactionStorage.deleteMarketplaceTransaction(transactionId);
  }

  /**
   * Reserva un artículo del marketplace para un comprador iniciando una transacción.
   *
   * @param itemId identificador del artículo a reservar.
   * @param buyerId identificador del usuario comprador.
   * @return la transacción en estado reservado.
   */
  @Override
  @Transactional
  public MarketplaceTransaction reserveItem(Integer itemId, Integer buyerId) {
    return marketplaceTransactionStorage.reserveItem(itemId, buyerId);
  }

  /**
   * Marca una transacción como completada cuando el comprador confirma la recepción.
   *
   * @param transactionId identificador de la transacción.
   * @param buyerId identificador del usuario comprador.
   * @return la transacción actualizada como completada.
   */
  @Override
  @Transactional
  public MarketplaceTransaction completeTransaction(Integer transactionId, Integer buyerId) {
    return marketplaceTransactionStorage.completeTransaction(transactionId, buyerId);
  }

  /**
   * Cancela una transacción existente por petición de uno de los participantes.
   *
   * @param transactionId identificador de la transacción.
   * @param userId identificador del usuario que solicita la cancelación.
   * @return la transacción actualizada como cancelada.
   */
  @Override
  @Transactional
  public MarketplaceTransaction cancelTransaction(Integer transactionId, Integer userId) {
    return marketplaceTransactionStorage.cancelTransaction(transactionId, userId);
  }

  /**
   * Busca una transacción concreta verificando la participación de un usuario.
   *
   * @param transactionId identificador de la transacción.
   * @param userId identificador del usuario participante.
   * @return la transacción encontrada para el usuario.
   */
  @Override
  @Transactional(readOnly = true)
  public MarketplaceTransaction findTransactionForUser(Integer transactionId, Integer userId) {
    return marketplaceTransactionStorage.findTransactionForUser(transactionId, userId);
  }

  /**
   * Obtiene todas las transacciones en las que participa un usuario.
   *
   * @param userId identificador del usuario.
   * @return lista de transacciones del usuario.
   */
  @Override
  @Transactional(readOnly = true)
  public List<MarketplaceTransaction> findTransactionsForUser(Integer userId) {
    return marketplaceTransactionStorage.findTransactionsForUser(userId);
  }

  /**
   * Obtiene las compras completadas de un usuario.
   *
   * @param userId identificador del usuario comprador.
   * @return lista de transacciones de compra completadas.
   */
  @Override
  @Transactional(readOnly = true)
  public List<MarketplaceTransaction> findCompletedPurchasesForUser(Integer userId) {
    return marketplaceTransactionStorage.findCompletedPurchasesForUser(userId);
  }

  /**
   * Obtiene las ventas completadas de un usuario.
   *
   * @param userId identificador del usuario vendedor.
   * @return lista de transacciones de venta completadas.
   */
  @Override
  @Transactional(readOnly = true)
  public List<MarketplaceTransaction> findCompletedSalesForUser(Integer userId) {
    return marketplaceTransactionStorage.findCompletedSalesForUser(userId);
  }
}
