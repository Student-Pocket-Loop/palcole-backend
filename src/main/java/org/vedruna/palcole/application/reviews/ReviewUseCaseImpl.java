package org.vedruna.palcole.application.reviews;

import java.util.List;
import org.springframework.transaction.annotation.Transactional;
import org.vedruna.palcole.domain.model.Review;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;
import org.vedruna.palcole.domain.ports.inbound.reviews.ReviewUseCase;
import org.vedruna.palcole.domain.ports.outbound.ReviewStorage;

/**
 * Implementación del caso de uso {@link ReviewUseCase} para la gestión de reseñas.
 *
 * <p>Delega las operaciones transaccionales al puerto de salida {@link ReviewStorage}.
 */
public class ReviewUseCaseImpl implements ReviewUseCase {

  /** Puerto de persistencia de valoraciones de transacciones completas. */
  private final ReviewStorage reviewStorage;

  /**
   * Crea una nueva instancia del caso de uso de reseñas.
   *
   * @param reviewStorage puerto de salida para el almacenamiento de reseñas.
   */
  public ReviewUseCaseImpl(ReviewStorage reviewStorage) {
    this.reviewStorage = reviewStorage;
  }

  /**
   * Obtiene una página con todas las reseñas registradas.
   *
   * @param pageableModel configuración de paginación y ordenación.
   * @return página de reseñas encontradas.
   */
  @Override
  @Transactional(readOnly = true)
  public PageModel<Review> selectAllReviews(PageableModel pageableModel) {
    return reviewStorage.selectAllReviews(pageableModel);
  }

  /**
   * Busca una reseña por su identificador.
   *
   * @param reviewId identificador de la reseña.
   * @return la reseña encontrada.
   */
  @Override
  @Transactional(readOnly = true)
  public Review findReviewById(Integer reviewId) {
    return reviewStorage.findReviewById(reviewId);
  }

  /**
   * Crea una nueva reseña asociada a una transacción completada.
   *
   * @param transactionId identificador de la transacción valorada.
   * @param rating puntuación otorgada.
   * @param comment comentario opcional de la reseña.
   * @param reviewerId identificador del usuario que emite la reseña.
   * @return la reseña creada.
   */
  @Override
  @Transactional
  public Review createReview(
      Integer transactionId, Integer rating, String comment, Integer reviewerId) {
    return reviewStorage.createReview(transactionId, rating, comment, reviewerId);
  }

  /**
   * Obtiene todas las reseñas recibidas por un usuario.
   *
   * @param revieweeId identificador del usuario valorado.
   * @return lista de reseñas recibidas por el usuario.
   */
  @Override
  @Transactional(readOnly = true)
  public List<Review> findReviewsForUser(Integer revieweeId) {
    return reviewStorage.findReviewsForUser(revieweeId);
  }

  /** {@inheritDoc} */
  @Override
  @Transactional
  public Review updateReview(
      Integer reviewId, Integer rating, String comment, Integer userId, boolean administrator) {
    return reviewStorage.updateReview(reviewId, rating, comment, userId, administrator);
  }

  /**
   * Elimina una reseña por su identificador.
   *
   * @param reviewId identificador de la reseña a eliminar.
   */
  @Override
  @Transactional
  public void deleteReview(Integer reviewId) {
    reviewStorage.deleteReview(reviewId);
  }
}
