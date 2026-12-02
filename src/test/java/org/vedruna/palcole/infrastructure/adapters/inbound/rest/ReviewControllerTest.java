package org.vedruna.palcole.infrastructure.adapters.inbound.rest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.vedruna.palcole.domain.model.Review;
import org.vedruna.palcole.domain.ports.inbound.reviews.ReviewUseCase;
import org.vedruna.palcole.infrastructure.adapters.inbound.converter.ReviewInConverter;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.reviews.CreateReviewDTO;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.reviews.ReviewDTO;
import org.vedruna.palcole.persistance.model.UserEntity;

@ExtendWith(MockitoExtension.class)
class ReviewControllerTest {

  private static final Integer TRANSACTION_ID = 10;
  private static final Integer REVIEWER_ID = 20;
  private static final Integer REVIEWEE_ID = 30;
  private static final Integer OTHER_USER_ID = 21;
  private static final Integer REVIEW_ID = 40;
  private static final LocalDateTime CREATED_AT = LocalDateTime.of(2026, 12, 1, 10, 0);

  @Mock private ReviewUseCase reviewUseCase;

  @Mock private ReviewInConverter reviewInConverter;

  @InjectMocks private ReviewController reviewController;

  private UserEntity createUser(Integer userId) {
    UserEntity user = new UserEntity();
    user.setUserId(userId);
    return user;
  }

  private Review createReview(Integer reviewId, Integer rating) {
    Review review = new Review();
    review.setReviewId(reviewId);
    review.setTransactionId(TRANSACTION_ID);
    review.setReviewerId(REVIEWER_ID);
    review.setRevieweeId(REVIEWEE_ID);
    review.setRating(rating);
    review.setComment("Buena experiencia");
    review.setCreatedAt(CREATED_AT);
    return review;
  }

  private ReviewDTO createDto(Integer reviewId, Integer rating) {
    ReviewDTO dto = new ReviewDTO();
    dto.setReviewId(reviewId);
    dto.setTransactionId(TRANSACTION_ID);
    dto.setReviewerId(REVIEWER_ID);
    dto.setRevieweeId(REVIEWEE_ID);
    dto.setRating(rating);
    dto.setComment("Buena experiencia");
    dto.setCreatedAt(CREATED_AT);
    return dto;
  }

  @Test
  void createReviewUsesAuthenticatedReviewerAndReturnsCreated() {
    CreateReviewDTO input = new CreateReviewDTO();
    input.setTransactionId(TRANSACTION_ID);
    input.setRating(5);
    input.setComment("Buena experiencia");
    Review created = createReview(REVIEW_ID, 5);
    ReviewDTO expected = createDto(REVIEW_ID, 5);
    when(reviewUseCase.createReview(TRANSACTION_ID, 5, "Buena experiencia", REVIEWER_ID))
        .thenReturn(created);
    when(reviewInConverter.toDto(created)).thenReturn(expected);

    ResponseEntity<ReviewDTO> response =
        reviewController.createReview(input, createUser(REVIEWER_ID));

    assertEquals(HttpStatus.CREATED, response.getStatusCode());
    assertEquals(expected, response.getBody());
    verify(reviewUseCase).createReview(TRANSACTION_ID, 5, "Buena experiencia", REVIEWER_ID);
  }

  @Test
  void createReviewPropagatesUseCaseErrors() {
    CreateReviewDTO input = new CreateReviewDTO();
    input.setTransactionId(TRANSACTION_ID);
    input.setRating(5);
    input.setComment("Buena experiencia");
    when(reviewUseCase.createReview(TRANSACTION_ID, 5, "Buena experiencia", REVIEWER_ID))
        .thenThrow(new IllegalStateException("Pedido pendiente"));

    IllegalStateException exception =
        assertThrows(
            IllegalStateException.class,
            () -> reviewController.createReview(input, createUser(REVIEWER_ID)));

    assertEquals("Pedido pendiente", exception.getMessage());
  }

  @Test
  void getReviewsForUserConvertsReviewsAndHandlesEmptyResults() {
    Review first = createReview(REVIEW_ID, 5);
    Review second = createReview(REVIEW_ID + 1, 4);
    ReviewDTO firstDto = createDto(REVIEW_ID, 5);
    ReviewDTO secondDto = createDto(REVIEW_ID + 1, 4);
    when(reviewUseCase.findReviewsForUser(REVIEWEE_ID)).thenReturn(List.of(first, second));
    when(reviewInConverter.toDto(first)).thenReturn(firstDto);
    when(reviewInConverter.toDto(second)).thenReturn(secondDto);

    ResponseEntity<List<ReviewDTO>> response = reviewController.getReviewsForUser(REVIEWEE_ID);

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertEquals(List.of(firstDto, secondDto), response.getBody());
    verify(reviewUseCase).findReviewsForUser(REVIEWEE_ID);

    when(reviewUseCase.findReviewsForUser(OTHER_USER_ID)).thenReturn(List.of());
    assertEquals(List.of(), reviewController.getReviewsForUser(OTHER_USER_ID).getBody());
  }
}
