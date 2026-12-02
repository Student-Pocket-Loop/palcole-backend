package org.vedruna.palcole.infrastructure.adapters.inbound.converter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.vedruna.palcole.domain.model.Review;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.reviews.ReviewDTO;

class ReviewInConverterTest {

  private static final LocalDateTime CREATED_AT = LocalDateTime.of(2026, 12, 1, 10, 0);

  private final ReviewInConverter converter = Mappers.getMapper(ReviewInConverter.class);

  @Test
  void toDtoMapsAllReviewFields() {
    Review review = new Review();
    review.setReviewId(1);
    review.setTransactionId(2);
    review.setReviewerId(3);
    review.setRevieweeId(4);
    review.setRating(5);
    review.setComment("Entrega puntual");
    review.setCreatedAt(CREATED_AT);

    ReviewDTO expected = new ReviewDTO();
    expected.setReviewId(1);
    expected.setTransactionId(2);
    expected.setReviewerId(3);
    expected.setRevieweeId(4);
    expected.setRating(5);
    expected.setComment("Entrega puntual");
    expected.setCreatedAt(CREATED_AT);

    assertEquals(expected, converter.toDto(review));
  }

  @Test
  void toDtoReturnsNullForNullReview() {
    assertNull(converter.toDto(null));
  }
}
