package org.vedruna.palcole.infrastructure.adapters.outbound.storage.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.ReviewEntity;

/** Repositorio JPA para la gestión de entidades {@link ReviewEntity}. */
@Repository
public interface ReviewRepository extends JpaRepository<ReviewEntity, Integer> {

  /**
   * Comprueba si ya existe una reseña realizada por un usuario concreto para una transacción.
   *
   * @param transactionId identificador de la transacción.
   * @param reviewerId identificador del autor de la reseña.
   * @return {@code true} si la reseña ya existe; {@code false} en caso contrario.
   */
  boolean existsByTransaction_TransactionIdAndReviewer_UserId(
      Integer transactionId, Integer reviewerId);

  /**
   * Lista las reseñas activas recibidas por un usuario, ordenadas de más reciente a más antigua.
   *
   * @param revieweeId identificador del usuario evaluado.
   * @return lista de reseñas no eliminadas del usuario.
   */
  List<ReviewEntity> findAllByReviewee_UserIdAndDeletedAtIsNullOrderByCreatedAtDescReviewIdDesc(
      Integer revieweeId);
}
