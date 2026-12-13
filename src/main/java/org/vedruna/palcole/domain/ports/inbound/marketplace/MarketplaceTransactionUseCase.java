package org.vedruna.palcole.domain.ports.inbound.marketplace;

import java.util.List;
import org.vedruna.palcole.domain.model.MarketplaceTransaction;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;

/**
 * Puerto de entrada que agrupa las operaciones del marketplace de artículos académicos.
 *
 * <p>Define los casos de uso que implementa la capa de aplicación para reservar un artículo,
 * completar o cancelar la transacción y consultar las compras y ventas de un usuario. El contrato
 * asume que el artículo reservado queda bloqueado para otros compradores hasta que la transacción
 * finaliza.
 */
public interface MarketplaceTransactionUseCase {

  /**
   * Sustituye el artículo y comprador de una reserva activa.
   *
   * @param transactionId identificador de la reserva
   * @param itemId identificador del artículo que quedará reservado
   * @param buyerId identificador del comprador
   * @return la reserva actualizada
   */
  MarketplaceTransaction updateMarketplaceTransaction(
      Integer transactionId, Integer itemId, Integer buyerId);

  /**
   * Obtiene una página con todas las transacciones del marketplace.
   *
   * @param pageableModel número de página, tamaño y criterio de ordenación solicitados
   * @return la página de transacciones junto con sus metadatos de paginación
   */
  PageModel<MarketplaceTransaction> selectAllMarketplaceTransactions(PageableModel pageableModel);

  /**
   * Recupera una transacción por su identificador.
   *
   * @param transactionId identificador de la transacción que se desea consultar
   * @return la transacción encontrada, con su artículo, comprador, vendedor, importe y estado
   * @throws
   *     org.vedruna.palcole.domain.exception.marketplace.MarketplaceTransactionNotFoundException si
   *     no existe una transacción con ese identificador
   */
  MarketplaceTransaction findMarketplaceTransactionById(Integer transactionId);

  /**
   * Registra una nueva reserva sobre un artículo.
   *
   * <p>El artículo debe estar publicado para venta y disponible, y el comprador no puede ser su
   * propietario. La operación deja el artículo en estado reservado y crea la transacción con estado
   * reservado y con el importe del artículo.
   *
   * @param itemId identificador del artículo que se desea reservar
   * @param buyerId identificador del usuario que actúa como comprador
   * @return la transacción creada con el estado reservado
   * @throws org.vedruna.palcole.domain.exception.academicItems.AcademicItemNotFoundException si no
   *     existe el artículo indicado
   * @throws
   *     org.vedruna.palcole.domain.exception.marketplace.MarketplaceTransactionConflictException si
   *     el artículo no es de venta o ya no está disponible
   * @throws org.vedruna.palcole.domain.exception.users.UserNotFoundException si no existe el
   *     comprador indicado
   * @throws org.springframework.security.access.AccessDeniedException si el comprador es el
   *     propietario del artículo
   */
  MarketplaceTransaction insertMarketplaceTransaction(Integer itemId, Integer buyerId);

  /**
   * Elimina una transacción activa y libera el artículo reservado.
   *
   * @param transactionId identificador de la transacción que se desea eliminar
   * @throws
   *     org.vedruna.palcole.domain.exception.marketplace.MarketplaceTransactionNotFoundException si
   *     no existe una transacción con ese identificador
   * @throws
   *     org.vedruna.palcole.domain.exception.marketplace.MarketplaceTransactionConflictException si
   *     la reserva ya no está activa
   */
  void deleteMarketplaceTransaction(Integer transactionId);

  /**
   * Reserva un artículo para un comprador, con el mismo contrato que el alta de transacción.
   *
   * @param itemId identificador del artículo que se desea reservar
   * @param buyerId identificador del usuario que actúa como comprador
   * @return la transacción creada con el estado reservado
   * @throws org.vedruna.palcole.domain.exception.academicItems.AcademicItemNotFoundException si no
   *     existe el artículo indicado
   * @throws
   *     org.vedruna.palcole.domain.exception.marketplace.MarketplaceTransactionConflictException si
   *     el artículo no es de venta o ya no está disponible
   * @throws org.springframework.security.access.AccessDeniedException si el comprador es el
   *     propietario del artículo
   */
  MarketplaceTransaction reserveItem(Integer itemId, Integer buyerId);

  /**
   * Confirma la recepción del artículo de una transacción reservada.
   *
   * <p>Marca el artículo como entregado y la transacción como completada, registrando la fecha de
   * finalización. Solo el comprador puede confirmar la recepción.
   *
   * @param transactionId identificador de la transacción que se desea completar
   * @param buyerId identificador del comprador que confirma la recepción
   * @return la transacción completada
   * @throws
   *     org.vedruna.palcole.domain.exception.marketplace.MarketplaceTransactionNotFoundException si
   *     no existe una transacción con ese identificador
   * @throws
   *     org.vedruna.palcole.domain.exception.marketplace.MarketplaceTransactionConflictException si
   *     la reserva ya no está activa
   * @throws org.springframework.security.access.AccessDeniedException si el usuario no es el
   *     comprador de la transacción
   */
  MarketplaceTransaction completeTransaction(Integer transactionId, Integer buyerId);

  /**
   * Cancela una transacción reservada y devuelve el artículo al estado disponible.
   *
   * <p>La cancelación puede realizarla tanto el comprador como el vendedor y registra la fecha de
   * cancelación en la transacción.
   *
   * @param transactionId identificador de la transacción que se desea cancelar
   * @param userId identificador del usuario que solicita la cancelación
   * @return la transacción cancelada
   * @throws
   *     org.vedruna.palcole.domain.exception.marketplace.MarketplaceTransactionNotFoundException si
   *     no existe una transacción con ese identificador
   * @throws
   *     org.vedruna.palcole.domain.exception.marketplace.MarketplaceTransactionConflictException si
   *     la reserva ya no está activa
   * @throws org.springframework.security.access.AccessDeniedException si el usuario no es el
   *     comprador ni el vendedor de la transacción
   */
  MarketplaceTransaction cancelTransaction(Integer transactionId, Integer userId);

  /**
   * Recupera una transacción comprobando que el usuario participa en ella.
   *
   * @param transactionId identificador de la transacción que se desea consultar
   * @param userId identificador del usuario que solicita la consulta
   * @return la transacción encontrada
   * @throws
   *     org.vedruna.palcole.domain.exception.marketplace.MarketplaceTransactionNotFoundException si
   *     no existe una transacción con ese identificador
   * @throws org.springframework.security.access.AccessDeniedException si el usuario no es el
   *     comprador ni el vendedor de la transacción
   */
  MarketplaceTransaction findTransactionForUser(Integer transactionId, Integer userId);

  /**
   * Obtiene todas las transacciones en las que participa un usuario, como comprador o como
   * vendedor, ordenadas de la más reciente a la más antigua.
   *
   * @param userId identificador del usuario cuyas transacciones se desean consultar
   * @return la lista de transacciones del usuario; estará vacía si no participa en ninguna
   */
  List<MarketplaceTransaction> findTransactionsForUser(Integer userId);

  /**
   * Obtiene las compras completadas por un usuario.
   *
   * @param userId identificador del usuario que actúa como comprador
   * @return la lista de transacciones completadas en las que el usuario es comprador, ordenadas de
   *     la más reciente a la más antigua
   */
  List<MarketplaceTransaction> findCompletedPurchasesForUser(Integer userId);

  /**
   * Obtiene las ventas completadas por un usuario.
   *
   * @param userId identificador del usuario que actúa como vendedor
   * @return la lista de transacciones completadas en las que el usuario es vendedor, ordenadas de
   *     la más reciente a la más antigua
   */
  List<MarketplaceTransaction> findCompletedSalesForUser(Integer userId);
}
