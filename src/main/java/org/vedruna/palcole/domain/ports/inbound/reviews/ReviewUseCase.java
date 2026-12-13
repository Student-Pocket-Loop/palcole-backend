package org.vedruna.palcole.domain.ports.inbound.reviews;

import java.util.List;
import org.vedruna.palcole.domain.model.Review;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;

/**
 * Puerto de entrada que agrupa las operaciones de valoración entre usuarios del marketplace.
 *
 * <p>Define los casos de uso que implementa la capa de aplicación para crear, consultar y eliminar
 * valoraciones asociadas a transacciones completadas. Cada transacción solo puede valorarse una vez
 * por cada una de las partes y la valoración se dirige automáticamente a la parte contraria.
 */
public interface ReviewUseCase {

  /**
   * Obtiene una página con todas las valoraciones registradas.
   *
   * @param pageableModel número de página, tamaño y criterio de ordenación solicitados
   * @return la página de valoraciones junto con sus metadatos de paginación
   */
  PageModel<Review> selectAllReviews(PageableModel pageableModel);

  /**
   * Recupera una valoración por su identificador.
   *
   * @param reviewId identificador de la valoración que se desea consultar
   * @return la valoración encontrada, con su transacción, autor, destinatario, puntuación y
   *     comentario
   * @throws org.vedruna.palcole.domain.exception.reviews.ReviewNotFoundException si no existe una
   *     valoración con ese identificador
   */
  Review findReviewById(Integer reviewId);

  /**
   * Crea una valoración sobre una transacción completada.
   *
   * <p>El autor debe ser el comprador o el vendedor de la transacción, y el destinatario se deduce
   * como la parte contraria. La transacción debe estar completada y no haber sido valorada
   * previamente por el mismo autor.
   *
   * @param transactionId identificador de la transacción valorada
   * @param rating puntuación otorgada por el autor
   * @param comment comentario de la valoración
   * @param reviewerId identificador del usuario que emite la valoración
   * @return la valoración creada, con su destinatario y su fecha de creación
   * @throws
   *     org.vedruna.palcole.domain.exception.marketplace.MarketplaceTransactionNotFoundException si
   *     no existe la transacción indicada
   * @throws org.springframework.security.access.AccessDeniedException si el autor no es comprador
   *     ni vendedor de la transacción
   * @throws org.vedruna.palcole.domain.exception.reviews.ReviewConflictException si la transacción
   *     no está completada o si el autor ya la había valorado
   */
  Review createReview(Integer transactionId, Integer rating, String comment, Integer reviewerId);

  /**
   * Obtiene las valoraciones recibidas por un usuario.
   *
   * @param revieweeId identificador del usuario valorado
   * @return la lista de valoraciones activas del usuario, ordenadas de la más reciente a la más
   *     antigua; estará vacía si no ha recibido ninguna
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
   * Elimina una valoración.
   *
   * @param reviewId identificador de la valoración que se desea eliminar
   * @throws org.vedruna.palcole.domain.exception.reviews.ReviewNotFoundException si no existe una
   *     valoración con ese identificador
   */
  void deleteReview(Integer reviewId);
}
