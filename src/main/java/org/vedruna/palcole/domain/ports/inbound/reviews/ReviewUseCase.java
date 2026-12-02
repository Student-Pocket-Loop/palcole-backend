package org.vedruna.palcole.domain.ports.inbound.reviews;

import java.util.List;
import org.vedruna.palcole.domain.model.Review;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;

public interface ReviewUseCase {

  PageModel<Review> selectAllReviews(PageableModel pageableModel);

  Review findReviewById(Integer reviewId);

  Review createReview(Integer transactionId, Integer rating, String comment, Integer reviewerId);

  List<Review> findReviewsForUser(Integer revieweeId);

  void deleteReview(Integer reviewId);
}
