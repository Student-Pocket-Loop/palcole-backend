package org.vedruna.palcole.domain.ports.outbound;

import java.util.List;
import org.vedruna.palcole.domain.model.Review;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;

/** Puerto de salida para el almacenamiento y consulta de reseñas. */
public interface ReviewStorage {

  /**
   * Obtiene una página con todas las reseñas registradas.
   *
   * @param pageableModel configuración de paginación y ordenación.
   * @return página de reseñas.
   */
  PageModel<Review> selectAllReviews(PageableModel pageableModel);

  /**
   * Busca una reseña por su identificador.
   *
   * @param reviewId identificador de la reseña.
   * @return la reseña encontrada.
   */
  Review findReviewById(Integer reviewId);

  /**
   * Crea una nueva reseña asociada a una transacción completada.
   *
   * @param transactionId identificador de la transacción valorada.
   * @param rating puntuación otorgada.
   * @param comment comentario de la reseña.
   * @param reviewerId identificador del usuario que emite la reseña.
   * @return la reseña creada.
   */
  Review createReview(Integer transactionId, Integer rating, String comment, Integer reviewerId);

  /**
   * Obtiene todas las reseñas recibidas por un usuario.
   *
   * @param revieweeId identificador del usuario valorado.
   * @return lista de reseñas del usuario.
   */
  List<Review> findReviewsForUser(Integer revieweeId);

  /**
   * Actualiza la puntuación y el comentario de una valoración activa.
   *
   * @param reviewId identificador de la valoración que se edita
   * @param rating nueva puntuación
   * @param comment nuevo comentario
   * @param userId identificador de quien solicita la edición
   * @param administrator indica si quien solicita la edición tiene el rol ADMIN
   * @return la valoración actualizada
   */
  Review updateReview(
      Integer reviewId, Integer rating, String comment, Integer userId, boolean administrator);

  /**
   * Elimina una reseña por su identificador.
   *
   * @param reviewId identificador de la reseña a eliminar.
   */
  void deleteReview(Integer reviewId);
}
