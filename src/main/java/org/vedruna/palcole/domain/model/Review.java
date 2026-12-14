package org.vedruna.palcole.domain.model;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Entidad de dominio que representa una valoración dejada por un usuario sobre otro tras una
 * transacción.
 *
 * <p>Recoge quién valora, a quién valora, la transacción que motiva la valoración, la puntuación
 * otorgada, el comentario opcional y las marcas temporales de creación y de borrado lógico. Es una
 * clase mutable sin dependencias de framework.
 */
public class Review {

  /** Identificador único de la valoración; nulo mientras no se ha persistido. */
  private Integer reviewId;

  /** Identificador de la transacción sobre la que se realiza la valoración. */
  private Integer transactionId;

  /** Identificador del artículo valorado, obtenido de la transacción asociada. */
  private Integer itemId;

  /** Identificador del usuario que emite la valoración. */
  private Integer reviewerId;

  /** Identificador del usuario que recibe la valoración. */
  private Integer revieweeId;

  /** Puntuación otorgada en la valoración. */
  private Integer rating;

  /** Comentario asociado a la valoración; puede ser nulo. */
  private String comment;

  /** Fecha y hora de creación de la valoración; se inicializa al construir el objeto. */
  private LocalDateTime createdAt = LocalDateTime.now();

  /** Fecha y hora del borrado lógico de la valoración; nula mientras esté vigente. */
  private LocalDateTime deletedAt;

  /** Construye una valoración vacía con la fecha de creación actual. */
  public Review() {}

  /** Devuelve el identificador único de la valoración. */
  public Integer getReviewId() {
    return reviewId;
  }

  /** Establece el identificador único de la valoración. */
  public void setReviewId(Integer reviewId) {
    this.reviewId = reviewId;
  }

  /** Devuelve el identificador de la transacción valorada. */
  public Integer getTransactionId() {
    return transactionId;
  }

  /** Establece el identificador de la transacción valorada. */
  public void setTransactionId(Integer transactionId) {
    this.transactionId = transactionId;
  }

  /** Devuelve el identificador del artículo valorado. */
  public Integer getItemId() {
    return itemId;
  }

  /** Establece el identificador del artículo valorado. */
  public void setItemId(Integer itemId) {
    this.itemId = itemId;
  }

  /** Devuelve el identificador del usuario que emite la valoración. */
  public Integer getReviewerId() {
    return reviewerId;
  }

  /** Establece el identificador del usuario que emite la valoración. */
  public void setReviewerId(Integer reviewerId) {
    this.reviewerId = reviewerId;
  }

  /** Devuelve el identificador del usuario que recibe la valoración. */
  public Integer getRevieweeId() {
    return revieweeId;
  }

  /** Establece el identificador del usuario que recibe la valoración. */
  public void setRevieweeId(Integer revieweeId) {
    this.revieweeId = revieweeId;
  }

  /** Devuelve la puntuación de la valoración. */
  public Integer getRating() {
    return rating;
  }

  /** Establece la puntuación de la valoración. */
  public void setRating(Integer rating) {
    this.rating = rating;
  }

  /** Devuelve el comentario de la valoración. */
  public String getComment() {
    return comment;
  }

  /** Establece el comentario de la valoración. */
  public void setComment(String comment) {
    this.comment = comment;
  }

  /** Devuelve la fecha y hora de creación de la valoración. */
  public LocalDateTime getCreatedAt() {
    return createdAt;
  }

  /** Establece la fecha y hora de creación de la valoración. */
  public void setCreatedAt(LocalDateTime createdAt) {
    this.createdAt = createdAt;
  }

  /** Devuelve la fecha y hora del borrado lógico de la valoración. */
  public LocalDateTime getDeletedAt() {
    return deletedAt;
  }

  /** Establece la fecha y hora del borrado lógico de la valoración. */
  public void setDeletedAt(LocalDateTime deletedAt) {
    this.deletedAt = deletedAt;
  }

  /**
   * Compara esta valoración con otro objeto comprobando que sean del mismo tipo y que todos sus
   * campos coincidan.
   *
   * @param o objeto con el que se compara
   * @return {@code true} si ambas valoraciones son equivalentes; {@code false} en caso contrario
   */
  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;
    Review review = (Review) o;
    return Objects.equals(reviewId, review.reviewId)
        && Objects.equals(transactionId, review.transactionId)
        && Objects.equals(itemId, review.itemId)
        && Objects.equals(reviewerId, review.reviewerId)
        && Objects.equals(revieweeId, review.revieweeId)
        && Objects.equals(rating, review.rating)
        && Objects.equals(comment, review.comment)
        && Objects.equals(createdAt, review.createdAt)
        && Objects.equals(deletedAt, review.deletedAt);
  }

  /**
   * Calcula un código hash coherente con {@link #equals(Object)} a partir de todos los campos de la
   * valoración.
   *
   * @return el código hash de la valoración
   */
  @Override
  public int hashCode() {
    return Objects.hash(
        reviewId,
        transactionId,
        itemId,
        reviewerId,
        revieweeId,
        rating,
        comment,
        createdAt,
        deletedAt);
  }
}
