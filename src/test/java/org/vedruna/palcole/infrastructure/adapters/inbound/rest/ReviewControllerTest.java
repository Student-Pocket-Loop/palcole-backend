package org.vedruna.palcole.infrastructure.adapters.inbound.rest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.vedruna.palcole.domain.model.Review;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;
import org.vedruna.palcole.domain.ports.inbound.reviews.ReviewUseCase;
import org.vedruna.palcole.infrastructure.adapters.inbound.converter.ReviewInConverter;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.reviews.CreateReviewDTO;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.reviews.ReviewDTO;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.reviews.UpdateReviewDTO;
import org.vedruna.palcole.persistance.model.RoleEntity;
import org.vedruna.palcole.persistance.model.UserEntity;

/** Tests unitarios de {@link ReviewController}, controlador REST para reseñas. */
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

  /**
   * Crea una entidad de usuario con el identificador indicado.
   *
   * @param userId identificador del usuario
   * @return entidad de usuario para pruebas
   */
  private UserEntity createUser(Integer userId) {
    UserEntity user = new UserEntity();
    user.setUserId(userId);
    return user;
  }

  /**
   * Crea un modelo de dominio de reseña para pruebas.
   *
   * @param reviewId identificador de la reseña
   * @param rating puntuación de la reseña
   * @return reseña de dominio configurada
   */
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

  /**
   * Crea un DTO de reseña para pruebas.
   *
   * @param reviewId identificador de la reseña
   * @param rating puntuación de la reseña
   * @return DTO de reseña configurado
   */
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

  /** Comprueba que {@code getAllReviews} devuelve los resultados paginados. */
  @Test
  void getAllReviewsReturnsPaginatedResults() {
    var pageable = PageRequest.of(0, 10);
    PageableModel pageableModel = new PageableModel(0, 10, "UNSORTED");
    Review review = createReview(REVIEW_ID, 5);
    PageModel<Review> pageModel = new PageModel<>(List.of(review), 1, 1, 1, 10, 0);
    Page<ReviewDTO> expected = new PageImpl<>(List.of(createDto(REVIEW_ID, 5)), pageable, 1);
    when(reviewInConverter.toPageableModel(pageable)).thenReturn(pageableModel);
    when(reviewUseCase.selectAllReviews(pageableModel)).thenReturn(pageModel);
    when(reviewInConverter.toReviewsPage(pageModel, pageableModel)).thenReturn(expected);

    ResponseEntity<Page<ReviewDTO>> response = reviewController.getAllReviews(pageable);

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertEquals(expected, response.getBody());
    verify(reviewUseCase).selectAllReviews(pageableModel);
  }

  /**
   * Comprueba que {@code createReview} utiliza al usuario autenticado como autor y devuelve HTTP
   * 201.
   */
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

  /** Comprueba que {@code createReview} propaga los errores del caso de uso. */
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

  /** Comprueba que {@code getReviewsForUser} convierte las reseñas y gestiona listas vacías. */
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

  /** Comprueba que {@code getReviewById} devuelve la reseña solicitada. */
  @Test
  void getReviewByIdReturnsReview() {
    Review review = createReview(REVIEW_ID, 5);
    ReviewDTO expected = createDto(REVIEW_ID, 5);
    when(reviewUseCase.findReviewById(REVIEW_ID)).thenReturn(review);
    when(reviewInConverter.toDto(review)).thenReturn(expected);

    ResponseEntity<ReviewDTO> response = reviewController.getReviewById(REVIEW_ID);

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertEquals(expected, response.getBody());
    verify(reviewUseCase).findReviewById(REVIEW_ID);
  }

  /** Comprueba que {@code getReviewById} propaga la excepción cuando la reseña no existe. */
  @Test
  void getReviewByIdPropagatesNotFound() {
    when(reviewUseCase.findReviewById(REVIEW_ID))
        .thenThrow(new IllegalStateException("Valoración no encontrada"));

    IllegalStateException exception =
        assertThrows(IllegalStateException.class, () -> reviewController.getReviewById(REVIEW_ID));

    assertEquals("Valoración no encontrada", exception.getMessage());
  }

  /** Comprueba que {@code deleteReview} elimina la reseña y devuelve HTTP 204. */
  @Test
  void deleteReviewReturnsNoContent() {
    doNothing().when(reviewUseCase).deleteReview(REVIEW_ID);

    ResponseEntity<Void> response = reviewController.deleteReview(REVIEW_ID);

    assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
    verify(reviewUseCase).deleteReview(REVIEW_ID);
  }

  /** Comprueba que {@code deleteReview} propaga los fallos del caso de uso. */
  @Test
  void deleteReviewPropagatesFailures() {
    doThrow(new IllegalStateException("Valoración no encontrada"))
        .when(reviewUseCase)
        .deleteReview(REVIEW_ID);

    IllegalStateException exception =
        assertThrows(IllegalStateException.class, () -> reviewController.deleteReview(REVIEW_ID));

    assertEquals("Valoración no encontrada", exception.getMessage());
  }

  /** Comprueba que la edición administrativa devuelve HTTP 200 y la valoración actualizada. */
  @Test
  void administratorCanUpdateTheReviewFromThePanel() {
    UserEntity administrator = new UserEntity();
    administrator.setUserId(1);
    RoleEntity role = new RoleEntity();
    role.setName("ADMIN");
    administrator.setUserRol(role);
    UpdateReviewDTO update = new UpdateReviewDTO();
    update.setRating(4);
    update.setComment("Editado");
    Review updated = new Review();
    ReviewDTO expected = new ReviewDTO();
    when(reviewUseCase.updateReview(2, 4, "Editado", 1, true)).thenReturn(updated);
    when(reviewInConverter.toDto(updated)).thenReturn(expected);

    ResponseEntity<ReviewDTO> response = reviewController.updateReview(2, update, administrator);

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertEquals(expected, response.getBody());
  }
}
