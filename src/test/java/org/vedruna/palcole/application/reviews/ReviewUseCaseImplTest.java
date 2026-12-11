package org.vedruna.palcole.application.reviews;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.vedruna.palcole.domain.model.Review;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;
import org.vedruna.palcole.domain.ports.outbound.ReviewStorage;

/**
 * Tests unitarios de {@link ReviewUseCaseImpl}.
 *
 * <p>Cubren las operaciones de reseñas (listado, consulta, creación, consulta por usuario y
 * borrado) en la capa de aplicación, usando un mock del puerto de salida {@link ReviewStorage}.
 */
@ExtendWith(MockitoExtension.class)
class ReviewUseCaseImplTest {

  private static final Integer TRANSACTION_ID = 10;
  private static final Integer REVIEWER_ID = 20;
  private static final Integer REVIEWEE_ID = 30;
  private static final Integer REVIEW_ID = 40;

  /** Mock del puerto de salida de persistencia de reseñas. */
  @Mock private ReviewStorage reviewStorage;

  /** Caso de uso bajo prueba, con el mock anterior inyectado. */
  @InjectMocks private ReviewUseCaseImpl reviewUseCase;

  /**
   * Verifica que el listado paginado delega en el puerto y devuelve su resultado.
   *
   * <p>Entrada: página 0 de 10 elementos sin orden. El mock devuelve una página con una reseña y se
   * comprueba la igualdad con la esperada.
   */
  @Test
  void selectAllReviewsDelegatesToStorage() {
    PageableModel pageableModel = new PageableModel(0, 10, "UNSORTED");
    PageModel<Review> expected = new PageModel<>(List.of(new Review()), 1, 1, 1, 10, 0);
    when(reviewStorage.selectAllReviews(pageableModel)).thenReturn(expected);

    assertEquals(expected, reviewUseCase.selectAllReviews(pageableModel));
    verify(reviewStorage).selectAllReviews(pageableModel);
  }

  /**
   * Verifica que la consulta por id delega en el puerto.
   *
   * <p>Entrada: id 40. El mock devuelve la reseña esperada y se comprueba su igualdad.
   */
  @Test
  void findReviewByIdDelegatesToStorage() {
    Review expected = new Review();
    when(reviewStorage.findReviewById(REVIEW_ID)).thenReturn(expected);

    assertEquals(expected, reviewUseCase.findReviewById(REVIEW_ID));
    verify(reviewStorage).findReviewById(REVIEW_ID);
  }

  /**
   * Verifica que la creación de una reseña delega con todos sus datos en el puerto.
   *
   * <p>Entrada: transacción 10, valoración 5, comentario "Muy buena experiencia" y reseñador 20. El
   * mock devuelve la reseña creada y se comprueba su igualdad.
   */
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

  /**
   * Verifica que los fallos del puerto al crear una reseña se propagan.
   *
   * <p>El mock lanza {@link IllegalStateException} con el mensaje "Pedido no válido", que se
   * propaga al llamador.
   */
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

  /**
   * Verifica que se devuelven las reseñas recibidas por un usuario.
   *
   * <p>Entrada: usuario reseñado 30. El mock devuelve una lista con una reseña y se comprueba su
   * igualdad y la delegación en el puerto.
   */
  @Test
  void findReviewsForUserReturnsStorageResults() {
    List<Review> expected = List.of(new Review());
    when(reviewStorage.findReviewsForUser(REVIEWEE_ID)).thenReturn(expected);

    assertEquals(expected, reviewUseCase.findReviewsForUser(REVIEWEE_ID));
    verify(reviewStorage).findReviewsForUser(REVIEWEE_ID);
  }

  /**
   * Verifica que el borrado de una reseña delega en el puerto.
   *
   * <p>Entrada: id 40. El mock no lanza error y se comprueba que se invoca el borrado una única
   * vez.
   */
  @Test
  void deleteReviewDelegatesToStorage() {
    doNothing().when(reviewStorage).deleteReview(REVIEW_ID);

    reviewUseCase.deleteReview(REVIEW_ID);

    verify(reviewStorage).deleteReview(REVIEW_ID);
  }
}
