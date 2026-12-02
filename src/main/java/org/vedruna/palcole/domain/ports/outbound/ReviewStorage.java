package org.vedruna.palcole.domain.ports.outbound;

import java.util.List;
import org.vedruna.palcole.domain.model.Review;

public interface ReviewStorage {

  Review createReview(Integer transactionId, Integer rating, String comment, Integer reviewerId);

  List<Review> findReviewsForUser(Integer revieweeId);
}
