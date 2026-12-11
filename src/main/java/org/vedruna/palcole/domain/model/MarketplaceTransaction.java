package org.vedruna.palcole.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;
import org.vedruna.palcole.domain.model.enums.MarketplaceTransactionStatus;

/**
 * Entidad de dominio que representa una transacción del mercado de artículos entre un comprador y
 * un vendedor.
 *
 * <p>Registra el artículo objeto de la operación, las partes implicadas, el importe acordado, el
 * estado de la transacción y las marcas temporales de creación, finalización y cancelación. Es una
 * clase mutable sin dependencias de framework.
 */
public class MarketplaceTransaction {

  /** Identificador único de la transacción; nulo mientras no se ha persistido. */
  private Integer transactionId;

  /** Identificador del artículo objeto de la transacción. */
  private Integer itemId;

  /** Identificador del usuario comprador. */
  private Integer buyerId;

  /** Identificador del usuario vendedor. */
  private Integer sellerId;

  /** Importe económico acordado para la transacción. */
  private BigDecimal amount;

  /** Estado actual de la transacción dentro de su ciclo de vida. */
  private MarketplaceTransactionStatus status;

  /** Fecha y hora de creación de la transacción; se inicializa al construir el objeto. */
  private LocalDateTime createdAt = LocalDateTime.now();

  /** Fecha y hora de finalización; nula mientras la transacción no se completa. */
  private LocalDateTime completedAt;

  /** Fecha y hora de cancelación; nula mientras la transacción no se cancela. */
  private LocalDateTime cancelledAt;

  /** Construye una transacción vacía con la fecha de creación actual. */
  public MarketplaceTransaction() {}

  /** Devuelve el identificador único de la transacción. */
  public Integer getTransactionId() {
    return transactionId;
  }

  /** Establece el identificador único de la transacción. */
  public void setTransactionId(Integer transactionId) {
    this.transactionId = transactionId;
  }

  /** Devuelve el identificador del artículo de la transacción. */
  public Integer getItemId() {
    return itemId;
  }

  /** Establece el identificador del artículo de la transacción. */
  public void setItemId(Integer itemId) {
    this.itemId = itemId;
  }

  /** Devuelve el identificador del usuario comprador. */
  public Integer getBuyerId() {
    return buyerId;
  }

  /** Establece el identificador del usuario comprador. */
  public void setBuyerId(Integer buyerId) {
    this.buyerId = buyerId;
  }

  /** Devuelve el identificador del usuario vendedor. */
  public Integer getSellerId() {
    return sellerId;
  }

  /** Establece el identificador del usuario vendedor. */
  public void setSellerId(Integer sellerId) {
    this.sellerId = sellerId;
  }

  /** Devuelve el importe acordado de la transacción. */
  public BigDecimal getAmount() {
    return amount;
  }

  /** Establece el importe acordado de la transacción. */
  public void setAmount(BigDecimal amount) {
    this.amount = amount;
  }

  /** Devuelve el estado actual de la transacción. */
  public MarketplaceTransactionStatus getStatus() {
    return status;
  }

  /** Establece el estado actual de la transacción. */
  public void setStatus(MarketplaceTransactionStatus status) {
    this.status = status;
  }

  /** Devuelve la fecha y hora de creación de la transacción. */
  public LocalDateTime getCreatedAt() {
    return createdAt;
  }

  /** Establece la fecha y hora de creación de la transacción. */
  public void setCreatedAt(LocalDateTime createdAt) {
    this.createdAt = createdAt;
  }

  /** Devuelve la fecha y hora de finalización de la transacción. */
  public LocalDateTime getCompletedAt() {
    return completedAt;
  }

  /** Establece la fecha y hora de finalización de la transacción. */
  public void setCompletedAt(LocalDateTime completedAt) {
    this.completedAt = completedAt;
  }

  /** Devuelve la fecha y hora de cancelación de la transacción. */
  public LocalDateTime getCancelledAt() {
    return cancelledAt;
  }

  /** Establece la fecha y hora de cancelación de la transacción. */
  public void setCancelledAt(LocalDateTime cancelledAt) {
    this.cancelledAt = cancelledAt;
  }

  /**
   * Compara esta transacción con otro objeto comprobando que sean del mismo tipo y que todos sus
   * campos coincidan.
   *
   * @param o objeto con el que se compara
   * @return {@code true} si ambas transacciones son equivalentes; {@code false} en caso contrario
   */
  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;
    MarketplaceTransaction that = (MarketplaceTransaction) o;
    return Objects.equals(transactionId, that.transactionId)
        && Objects.equals(itemId, that.itemId)
        && Objects.equals(buyerId, that.buyerId)
        && Objects.equals(sellerId, that.sellerId)
        && Objects.equals(amount, that.amount)
        && status == that.status
        && Objects.equals(createdAt, that.createdAt)
        && Objects.equals(completedAt, that.completedAt)
        && Objects.equals(cancelledAt, that.cancelledAt);
  }

  /**
   * Calcula un código hash coherente con {@link #equals(Object)} a partir de todos los campos de la
   * transacción.
   *
   * @return el código hash de la transacción
   */
  @Override
  public int hashCode() {
    return Objects.hash(
        transactionId,
        itemId,
        buyerId,
        sellerId,
        amount,
        status,
        createdAt,
        completedAt,
        cancelledAt);
  }
}
