package org.vedruna.palcole.domain.model.enums;

/**
 * Estados posibles del ciclo de venta de un artículo académico.
 *
 * <p>Indica la disponibilidad del artículo desde que se publica hasta que se entrega al comprador.
 */
public enum SaleStatus {
  /** El artículo está publicado y disponible para su compra o reserva. */
  DISPONIBLE,

  /** El artículo está reservado por un comprador y no admite nuevas reservas. */
  RESERVADO,

  /** El artículo ya ha sido entregado al comprador y deja de estar disponible. */
  ENTREGADO
}
