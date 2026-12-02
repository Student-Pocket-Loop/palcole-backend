package org.vedruna.palcole.application.reviews;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.vedruna.palcole.domain.model.Review;
import org.vedruna.palcole.domain.ports.outbound.ReviewStorage;

@ExtendWith(MockitoExtension.class)
class ReviewUseCaseImplTest {

  private static final Integer TRANSACTION_ID = 10;
  private static final Integer REVIEWER_ID = 20;
  private static final Integer REVIEWEE_ID = 30;

  @Mock private ReviewStorage reviewStorage;

  @InjectMocks private ReviewUseCaseImpl reviewUseCase;

  @Test
  void createReviewDelegatesToStorage() {
    Review expected = new Review();
    expected.setTransactionId(TRANSACTION_ID);
    expected.setReviewerId(REVIEWER_ID);
    expected.setRevieweeId(REVIEWEE_ID);
    expected.setRating(5);
    expected.setComment("Muy buena experiencia");
    when(reviewStorage.createReview(TRANSACTION_ID, 5, "Muy buena experiencia", REVIEWER_ID))
        .thenReturn(expected);

    Review result =
        reviewUseCase.createReview(TRANSACTION_ID, 5, "Muy buena experiencia", REVIEWER_ID);

    assertEquals(expected, result);
    verify(reviewStorage).createReview(TRANSACTION_ID, 5, "Muy buena experiencia", REVIEWER_ID);
  }

  @Test
  void createReviewPropagatesStorageFailure() {
    when(reviewStorage.createReview(TRANSACTION_ID, 5, "Comentario", REVIEWER_ID))
        .thenThrow(new IllegalStateException("Pedido no válido"));

    IllegalStateException exception =
        assertThrows(
            IllegalStateException.class,
            () -> reviewUseCase.createReview(TRANSACTION_ID, 5, "Comentario", REVIEWER_ID));

    assertEquals("Pedido no válido", exception.getMessage());
  }

  @Test
  void findReviewsForUserReturnsStorageResults() {
    List<Review> expected = List.of(new Review());
    when(reviewStorage.findReviewsForUser(REVIEWEE_ID)).thenReturn(expected);

    assertEquals(expected, reviewUseCase.findReviewsForUser(REVIEWEE_ID));
    verify(reviewStorage).findReviewsForUser(REVIEWEE_ID);
  }
}
