package org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.vedruna.palcole.persistance.model.UserEntity;

/** Entidad JPA que representa una reseña asociada a una transacción en la tabla {@code reviews}. */
@Data
@Entity
@Table(
    name = "reviews",
    uniqueConstraints =
        @UniqueConstraint(
            name = "uk_reviews_transaction_reviewer",
            columnNames = {"transaction_id", "reviewer_id"}))
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class ReviewEntity {

  @Id
  @EqualsAndHashCode.Include
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "review_id")
  Integer reviewId;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "transaction_id", referencedColumnName = "transaction_id", nullable = false)
  @ToString.Exclude
  MarketplaceTransactionEntity transaction;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "reviewer_id", referencedColumnName = "user_id", nullable = false)
  @ToString.Exclude
  UserEntity reviewer;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "reviewee_id", referencedColumnName = "user_id", nullable = false)
  @ToString.Exclude
  UserEntity reviewee;

  @Column(name = "rating", nullable = false)
  Integer rating;

  @Column(name = "review_comment", nullable = false, columnDefinition = "TEXT")
  String comment;

  @Column(name = "created_at", nullable = false)
  LocalDateTime createdAt;

  @Column(name = "deleted_at")
  LocalDateTime deletedAt;
}
