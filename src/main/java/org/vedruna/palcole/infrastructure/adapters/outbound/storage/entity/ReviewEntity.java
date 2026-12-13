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

  /** Identificador de la valoración. */
  @Id
  @EqualsAndHashCode.Include
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "review_id")
  Integer reviewId;

  /** Transacción completada que permite crear la valoración. */
  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "transaction_id", referencedColumnName = "transaction_id", nullable = false)
  @ToString.Exclude
  MarketplaceTransactionEntity transaction;

  /** Artículo de la transacción, fijado al crear la valoración. */
  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "item_id", nullable = false, updatable = false)
  @ToString.Exclude
  AcademicItemEntity item;

  /** Cuenta que escribe la valoración. */
  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "reviewer_id", referencedColumnName = "user_id", nullable = false)
  @ToString.Exclude
  UserEntity reviewer;

  /** Cuenta que recibe la valoración. */
  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "reviewee_id", referencedColumnName = "user_id", nullable = false)
  @ToString.Exclude
  UserEntity reviewee;

  /** Puntuación que asigna el autor a la otra parte de la transacción. */
  @Column(name = "rating", nullable = false)
  Integer rating;

  /** Comentario escrito por el autor de la valoración. */
  @Column(name = "review_comment", nullable = false, columnDefinition = "TEXT")
  String comment;

  /** Fecha y hora de creación del registro. */
  @Column(name = "created_at", nullable = false)
  LocalDateTime createdAt;

  /** Fecha y hora de borrado lógico, si la valoración se ha eliminado. */
  @Column(name = "deleted_at")
  LocalDateTime deletedAt;
}
