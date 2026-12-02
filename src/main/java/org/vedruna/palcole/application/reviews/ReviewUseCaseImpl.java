package org.vedruna.palcole.application.reviews;

import java.util.List;
import org.springframework.transaction.annotation.Transactional;
import org.vedruna.palcole.domain.model.Review;
import org.vedruna.palcole.domain.ports.inbound.reviews.ReviewUseCase;
import org.vedruna.palcole.domain.ports.outbound.ReviewStorage;

public class ReviewUseCaseImpl implements ReviewUseCase {

  private final ReviewStorage reviewStorage;

  public ReviewUseCaseImpl(ReviewStorage reviewStorage) {
    this.reviewStorage = reviewStorage;
  }

  @Override
  @Transactional
  public Review createReview(
      Integer transactionId, Integer rating, String comment, Integer reviewerId) {
    return reviewStorage.createReview(transactionId, rating, comment, reviewerId);
  }

  @Override
  @Transactional(readOnly = true)
  public List<Review> findReviewsForUser(Integer revieweeId) {
    return reviewStorage.findReviewsForUser(revieweeId);
  }
}
