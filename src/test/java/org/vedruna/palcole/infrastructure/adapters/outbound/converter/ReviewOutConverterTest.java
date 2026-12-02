package org.vedruna.palcole.infrastructure.adapters.outbound.converter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.vedruna.palcole.domain.model.Review;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.MarketplaceTransactionEntity;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.ReviewEntity;
import org.vedruna.palcole.persistance.model.UserEntity;

class ReviewOutConverterTest {

  private static final LocalDateTime CREATED_AT = LocalDateTime.of(2026, 12, 1, 10, 0);

  private final ReviewOutConverter converter = Mappers.getMapper(ReviewOutConverter.class);

  private ReviewEntity createEntity() {
    MarketplaceTransactionEntity transaction = new MarketplaceTransactionEntity();
    transaction.setTransactionId(2);
    UserEntity reviewer = new UserEntity();
    reviewer.setUserId(3);
    UserEntity reviewee = new UserEntity();
    reviewee.setUserId(4);

    ReviewEntity entity = new ReviewEntity();
    entity.setReviewId(1);
    entity.setTransaction(transaction);
    entity.setReviewer(reviewer);
    entity.setReviewee(reviewee);
    entity.setRating(5);
    entity.setComment("Entrega puntual");
    entity.setCreatedAt(CREATED_AT);
    return entity;
  }

  @Test
  void toDomainMapsAllFieldsAndRelations() {
    Review expected = new Review();
    expected.setReviewId(1);
    expected.setTransactionId(2);
    expected.setReviewerId(3);
    expected.setRevieweeId(4);
    expected.setRating(5);
    expected.setComment("Entrega puntual");
    expected.setCreatedAt(CREATED_AT);

    assertEquals(expected, converter.toDomain(createEntity()));
  }

  @Test
  void toDomainHandlesMissingRelations() {
    ReviewEntity entity = createEntity();
    entity.setTransaction(null);
    entity.setReviewer(null);
    entity.setReviewee(null);

    Review review = converter.toDomain(entity);

    assertNull(review.getTransactionId());
    assertNull(review.getReviewerId());
    assertNull(review.getRevieweeId());
  }

  @Test
  void toDomainReturnsNullForNullEntity() {
    assertNull(converter.toDomain(null));
  }
}
