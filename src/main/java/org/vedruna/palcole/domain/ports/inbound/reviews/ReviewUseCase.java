package org.vedruna.palcole.domain.ports.inbound.reviews;

import java.util.List;
import org.vedruna.palcole.domain.model.Review;

public interface ReviewUseCase {

  Review createReview(Integer transactionId, Integer rating, String comment, Integer reviewerId);

  List<Review> findReviewsForUser(Integer revieweeId);
}
