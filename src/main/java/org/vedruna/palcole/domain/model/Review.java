package org.vedruna.palcole.domain.model;

import java.time.LocalDateTime;
import java.util.Objects;

public class Review {

  private Integer reviewId;
  private Integer transactionId;
  private Integer reviewerId;
  private Integer revieweeId;
  private Integer rating;
  private String comment;
  private LocalDateTime createdAt = LocalDateTime.now();
  private LocalDateTime deletedAt;

  public Review() {}

  public Integer getReviewId() {
    return reviewId;
  }

  public void setReviewId(Integer reviewId) {
    this.reviewId = reviewId;
  }

  public Integer getTransactionId() {
    return transactionId;
  }

  public void setTransactionId(Integer transactionId) {
    this.transactionId = transactionId;
  }

  public Integer getReviewerId() {
    return reviewerId;
  }

  public void setReviewerId(Integer reviewerId) {
    this.reviewerId = reviewerId;
  }

  public Integer getRevieweeId() {
    return revieweeId;
  }

  public void setRevieweeId(Integer revieweeId) {
    this.revieweeId = revieweeId;
  }

  public Integer getRating() {
    return rating;
  }

  public void setRating(Integer rating) {
    this.rating = rating;
  }

  public String getComment() {
    return comment;
  }

  public void setComment(String comment) {
    this.comment = comment;
  }

  public LocalDateTime getCreatedAt() {
    return createdAt;
  }

  public void setCreatedAt(LocalDateTime createdAt) {
    this.createdAt = createdAt;
  }

  public LocalDateTime getDeletedAt() {
    return deletedAt;
  }

  public void setDeletedAt(LocalDateTime deletedAt) {
    this.deletedAt = deletedAt;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;
    Review review = (Review) o;
    return Objects.equals(reviewId, review.reviewId)
        && Objects.equals(transactionId, review.transactionId)
        && Objects.equals(reviewerId, review.reviewerId)
        && Objects.equals(revieweeId, review.revieweeId)
        && Objects.equals(rating, review.rating)
        && Objects.equals(comment, review.comment)
        && Objects.equals(createdAt, review.createdAt)
        && Objects.equals(deletedAt, review.deletedAt);
  }

  @Override
  public int hashCode() {
    return Objects.hash(
        reviewId, transactionId, reviewerId, revieweeId, rating, comment, createdAt, deletedAt);
  }
}
