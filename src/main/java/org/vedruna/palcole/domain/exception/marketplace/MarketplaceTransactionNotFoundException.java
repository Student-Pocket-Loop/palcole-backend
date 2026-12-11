package org.vedruna.palcole.domain.exception.marketplace;

import org.vedruna.palcole.domain.exception.ResourceNotFoundException;

/**
 * Excepción de dominio que indica que la transacción del mercado solicitada no existe.
 *
 * <p>Se lanza cuando se busca una transacción por su identificador y no hay ningún registro
 * asociado.
 */
public class MarketplaceTransactionNotFoundException extends ResourceNotFoundException {

  /**
   * Crea la excepción para la transacción indicada.
   *
   * @param transactionId identificador de la transacción que no se ha encontrado
   */
  public MarketplaceTransactionNotFoundException(Integer transactionId) {
    super("No se encuentra la transacción con id: " + transactionId);
  }
}
