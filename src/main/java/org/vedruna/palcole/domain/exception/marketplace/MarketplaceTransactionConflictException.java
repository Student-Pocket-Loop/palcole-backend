package org.vedruna.palcole.domain.exception.marketplace;

import org.vedruna.palcole.domain.exception.ResourceAlreadyExistsException;

/**
 * Excepción de dominio que indica un conflicto en la creación o el desarrollo de una transacción
 * del mercado.
 *
 * <p>Se lanza cuando la operación solicitada entra en conflicto con el estado actual de la
 * transacción o con una transacción ya existente para el mismo artículo. El manejador global la
 * traduce a una respuesta HTTP 409 (Conflict).
 */
public class MarketplaceTransactionConflictException extends ResourceAlreadyExistsException {

  /**
   * Crea la excepción con un mensaje que describe el conflicto detectado.
   *
   * @param message mensaje descriptivo del conflicto
   */
  public MarketplaceTransactionConflictException(String message) {
    super(message);
  }
}
