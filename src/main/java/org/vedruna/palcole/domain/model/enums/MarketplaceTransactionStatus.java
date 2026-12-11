package org.vedruna.palcole.domain.model.enums;

/**
 * Estados posibles del ciclo de vida de una transacción del mercado.
 *
 * <p>Describe si la operación entre comprador y vendedor sigue pendiente, ha concluido con éxito o
 * ha sido anulada.
 */
public enum MarketplaceTransactionStatus {
  /** La transacción está iniciada y pendiente de completarse. */
  RESERVADO,

  /** La transacción ha finalizado correctamente y el artículo se ha entregado. */
  COMPLETADO,

  /** La transacción ha sido anulada antes de completarse. */
  CANCELADO
}
