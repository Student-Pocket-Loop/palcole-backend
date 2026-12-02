package org.vedruna.palcole.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;
import org.vedruna.palcole.domain.model.enums.MarketplaceTransactionStatus;

public class MarketplaceTransaction {

  private Integer transactionId;
  private Integer itemId;
  private Integer buyerId;
  private Integer sellerId;
  private BigDecimal amount;
  private MarketplaceTransactionStatus status;
  private LocalDateTime createdAt = LocalDateTime.now();
  private LocalDateTime completedAt;
  private LocalDateTime cancelledAt;

  public MarketplaceTransaction() {}

  public Integer getTransactionId() {
    return transactionId;
  }

  public void setTransactionId(Integer transactionId) {
    this.transactionId = transactionId;
  }

  public Integer getItemId() {
    return itemId;
  }

  public void setItemId(Integer itemId) {
    this.itemId = itemId;
  }

  public Integer getBuyerId() {
    return buyerId;
  }

  public void setBuyerId(Integer buyerId) {
    this.buyerId = buyerId;
  }

  public Integer getSellerId() {
    return sellerId;
  }

  public void setSellerId(Integer sellerId) {
    this.sellerId = sellerId;
  }

  public BigDecimal getAmount() {
    return amount;
  }

  public void setAmount(BigDecimal amount) {
    this.amount = amount;
  }

  public MarketplaceTransactionStatus getStatus() {
    return status;
  }

  public void setStatus(MarketplaceTransactionStatus status) {
    this.status = status;
  }

  public LocalDateTime getCreatedAt() {
    return createdAt;
  }

  public void setCreatedAt(LocalDateTime createdAt) {
    this.createdAt = createdAt;
  }

  public LocalDateTime getCompletedAt() {
    return completedAt;
  }

  public void setCompletedAt(LocalDateTime completedAt) {
    this.completedAt = completedAt;
  }

  public LocalDateTime getCancelledAt() {
    return cancelledAt;
  }

  public void setCancelledAt(LocalDateTime cancelledAt) {
    this.cancelledAt = cancelledAt;
  }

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
