package org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.vedruna.palcole.domain.model.enums.MarketplaceTransactionStatus;
import org.vedruna.palcole.persistance.model.UserEntity;

/**
 * Entidad JPA que representa una transacción del marketplace en la tabla {@code
 * marketplace_transactions}.
 */
@Data
@Entity
@Table(name = "marketplace_transactions")
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class MarketplaceTransactionEntity {

  /** Identificador de la transacción del mercadillo. */
  @Id
  @EqualsAndHashCode.Include
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "transaction_id")
  Integer transactionId;

  /** Artículo que queda reservado por la transacción. */
  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "item_id", referencedColumnName = "item_id", nullable = false)
  @ToString.Exclude
  @EqualsAndHashCode.Exclude
  AcademicItemEntity item;

  /** Cuenta compradora asociada al registro. */
  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "buyer_id", referencedColumnName = "user_id", nullable = false)
  @ToString.Exclude
  @EqualsAndHashCode.Exclude
  UserEntity buyer;

  /** Cuenta vendedora de la transacción. */
  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "seller_id", referencedColumnName = "user_id", nullable = false)
  @ToString.Exclude
  @EqualsAndHashCode.Exclude
  UserEntity seller;

  /** Importe registrado en la reserva. */
  @Column(name = "amount", nullable = false, precision = 8, scale = 2)
  BigDecimal amount;

  /** Estado actual de la transacción del mercadillo. */
  @Enumerated(EnumType.STRING)
  @Column(name = "status", nullable = false, length = 20)
  MarketplaceTransactionStatus status;

  /** Fecha y hora de creación del registro. */
  @Column(name = "created_at", nullable = false)
  LocalDateTime createdAt;

  /** Fecha y hora de confirmación de la entrega, si se produjo. */
  @Column(name = "completed_at")
  LocalDateTime completedAt;

  /** Fecha y hora de cancelación de la reserva, si se produjo. */
  @Column(name = "cancelled_at")
  LocalDateTime cancelledAt;
}
