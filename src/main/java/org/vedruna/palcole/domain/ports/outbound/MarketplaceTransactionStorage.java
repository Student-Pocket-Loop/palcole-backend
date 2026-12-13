package org.vedruna.palcole.domain.ports.outbound;

import java.util.List;
import org.vedruna.palcole.domain.model.MarketplaceTransaction;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;

/** Puerto de salida para el almacenamiento y gestión de transacciones del marketplace. */
public interface MarketplaceTransactionStorage {

  /**
   * Obtiene una página con todas las transacciones del marketplace.
   *
   * @param pageableModel configuración de paginación y ordenación.
   * @return página de transacciones del marketplace.
   */
  PageModel<MarketplaceTransaction> selectAllMarketplaceTransactions(PageableModel pageableModel);

  /**
   * Busca una transacción del marketplace por su identificador.
   *
   * @param transactionId identificador de la transacción.
   * @return la transacción encontrada.
   */
  MarketplaceTransaction findMarketplaceTransactionById(Integer transactionId);

  /**
   * Registra una nueva transacción para un artículo y un comprador.
   *
   * @param itemId identificador del artículo académico.
   * @param buyerId identificador del usuario comprador.
   * @return la transacción creada.
   */
  MarketplaceTransaction insertMarketplaceTransaction(Integer itemId, Integer buyerId);

  /**
   * Guarda los nuevos datos de una reserva activa y sincroniza los artículos afectados.
   *
   * @param transactionId identificador de la reserva
   * @param itemId identificador del artículo que quedará reservado
   * @param buyerId identificador del comprador
   * @return la reserva actualizada
   */
  MarketplaceTransaction updateMarketplaceTransaction(
      Integer transactionId, Integer itemId, Integer buyerId);

  /**
   * Elimina una transacción del marketplace por su identificador.
   *
   * @param transactionId identificador de la transacción a eliminar.
   */
  void deleteMarketplaceTransaction(Integer transactionId);

  /**
   * Reserva un artículo del marketplace para un comprador.
   *
   * @param itemId identificador del artículo a reservar.
   * @param buyerId identificador del usuario comprador.
   * @return la transacción creada en estado reservado.
   */
  MarketplaceTransaction reserveItem(Integer itemId, Integer buyerId);

  /**
   * Completa una transacción cuando el comprador confirma la recepción.
   *
   * @param transactionId identificador de la transacción.
   * @param buyerId identificador del usuario comprador.
   * @return la transacción actualizada como completada.
   */
  MarketplaceTransaction completeTransaction(Integer transactionId, Integer buyerId);

  /**
   * Cancela una transacción por petición de uno de los participantes.
   *
   * @param transactionId identificador de la transacción.
   * @param userId identificador del usuario que solicita la cancelación.
   * @return la transacción actualizada como cancelada.
   */
  MarketplaceTransaction cancelTransaction(Integer transactionId, Integer userId);

  /**
   * Busca una transacción concreta en la que participe el usuario indicado.
   *
   * @param transactionId identificador de la transacción.
   * @param userId identificador del usuario participante.
   * @return la transacción encontrada.
   */
  MarketplaceTransaction findTransactionForUser(Integer transactionId, Integer userId);

  /**
   * Obtiene todas las transacciones en las que participa un usuario.
   *
   * @param userId identificador del usuario.
   * @return lista de transacciones del usuario.
   */
  List<MarketplaceTransaction> findTransactionsForUser(Integer userId);

  /**
   * Obtiene las compras completadas de un usuario.
   *
   * @param userId identificador del usuario comprador.
   * @return lista de transacciones de compra completadas.
   */
  List<MarketplaceTransaction> findCompletedPurchasesForUser(Integer userId);

  /**
   * Obtiene las ventas completadas de un usuario.
   *
   * @param userId identificador del usuario vendedor.
   * @return lista de transacciones de venta completadas.
   */
  List<MarketplaceTransaction> findCompletedSalesForUser(Integer userId);
}
