package org.vedruna.palcole.infrastructure;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.vedruna.palcole.domain.exception.OperationNotAllowedException;
import org.vedruna.palcole.domain.exception.marketplace.MarketplaceTransactionNotFoundException;
import org.vedruna.palcole.domain.exception.reviews.ReviewConflictException;
import org.vedruna.palcole.domain.exception.reviews.ReviewNotFoundException;
import org.vedruna.palcole.domain.model.Review;
import org.vedruna.palcole.domain.model.enums.MarketplaceTransactionStatus;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;
import org.vedruna.palcole.domain.ports.outbound.ReviewStorage;
import org.vedruna.palcole.infrastructure.adapters.outbound.converter.ReviewOutConverter;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.MarketplaceTransactionEntity;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.ReviewEntity;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.repository.MarketplaceTransactionRepository;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.repository.ReviewRepository;
import org.vedruna.palcole.persistance.model.UserEntity;

/**
 * Adaptador de salida de las valoraciones. Implementa el puerto {@link ReviewStorage} sobre el
 * repositorio JPA {@link ReviewRepository}, el repositorio de transacciones de marketplace y el
 * conversor {@link ReviewOutConverter}.
 *
 * <p>Aplica las reglas de negocio de las reseñas: solo el comprador o el vendedor de una
 * transacción completada pueden valorarla, cada usuario puede valorar cada pedido una única vez y
 * las bajas son lógicas mediante la marca {@code deletedAt}.
 */
@Component
@AllArgsConstructor
@Slf4j
@Transactional
public class ReviewStorageImpl implements ReviewStorage {

  /** Repositorio JPA de valoraciones. */
  private final ReviewRepository reviewRepository;

  /** Repositorio JPA de transacciones de marketplace. */
  private final MarketplaceTransactionRepository marketplaceTransactionRepository;

  /** Conversor entre entidades de persistencia y modelos de dominio de valoración. */
  private final ReviewOutConverter reviewOutConverter;

  /**
   * Recupera todas las valoraciones de forma paginada.
   *
   * @param pageableModel página y orden solicitados por la capa de dominio
   * @return página de valoraciones de dominio con sus metadatos de paginación
   */
  @Override
  public PageModel<Review> selectAllReviews(PageableModel pageableModel) {
    Pageable pageable = reviewOutConverter.toPageable(pageableModel);
    Page<ReviewEntity> page = reviewRepository.findAll(pageable);
    return reviewOutConverter.toReviewPageModel(page);
  }

  /**
   * Busca una valoración por su identificador.
   *
   * @param reviewId identificador de la valoración
   * @return la valoración de dominio encontrada
   * @throws ReviewNotFoundException si no existe ninguna valoración con ese identificador
   */
  @Override
  public Review findReviewById(Integer reviewId) {
    return reviewRepository
        .findById(reviewId)
        .map(reviewOutConverter::toDomain)
        .orElseThrow(() -> new ReviewNotFoundException(reviewId));
  }

  /**
   * Crea una valoración sobre una transacción de marketplace.
   *
   * <p>Reglas de negocio: el autor debe ser el comprador o el vendedor de la transacción; la
   * transacción debe estar en estado {@link MarketplaceTransactionStatus#COMPLETADO}; y un mismo
   * usuario no puede valorar dos veces el mismo pedido. El autor valora siempre a la contraparte y
   * la fecha de creación se fija en el momento actual.
   *
   * <p>El artículo se copia de la transacción asociada al crear la valoración.
   *
   * @param transactionId identificador de la transacción valorada
   * @param rating puntuación otorgada
   * @param comment comentario de la valoración
   * @param reviewerId identificador del usuario que valora
   * @return la valoración persistida convertida a dominio
   * @throws MarketplaceTransactionNotFoundException si la transacción no existe
   * @throws OperationNotAllowedException si el usuario no es comprador ni vendedor de la
   *     transacción
   * @throws ReviewConflictException si la transacción no está completada o ya fue valorada por el
   *     usuario
   */
  @Override
  public Review createReview(
      Integer transactionId, Integer rating, String comment, Integer reviewerId) {
    MarketplaceTransactionEntity transaction =
        marketplaceTransactionRepository
            .findByTransactionId(transactionId)
            .orElseThrow(() -> new MarketplaceTransactionNotFoundException(transactionId));

    Integer buyerId = transaction.getBuyer().getUserId();
    Integer sellerId = transaction.getSeller().getUserId();
    UserEntity reviewer;
    UserEntity reviewee;
    if (buyerId.equals(reviewerId)) {
      reviewer = transaction.getBuyer();
      reviewee = transaction.getSeller();
    } else if (sellerId.equals(reviewerId)) {
      reviewer = transaction.getSeller();
      reviewee = transaction.getBuyer();
    } else {
      throw new OperationNotAllowedException(
          "Solo el comprador o el vendedor pueden valorar el pedido.");
    }

    if (transaction.getStatus() != MarketplaceTransactionStatus.COMPLETADO) {
      throw new ReviewConflictException("Solo se pueden valorar pedidos entregados.");
    }
    if (reviewRepository.existsByTransaction_TransactionIdAndReviewer_UserId(
        transactionId, reviewerId)) {
      throw new ReviewConflictException("Ya has valorado este pedido.");
    }

    ReviewEntity reviewEntity = new ReviewEntity();
    reviewEntity.setTransaction(transaction);
    reviewEntity.setItem(transaction.getItem());
    reviewEntity.setReviewer(reviewer);
    reviewEntity.setReviewee(reviewee);
    reviewEntity.setRating(rating);
    reviewEntity.setComment(comment);
    reviewEntity.setCreatedAt(LocalDateTime.now());
    ReviewEntity created = reviewRepository.save(reviewEntity);
    log.debug("Valoración {} creada para la transacción {}", created.getReviewId(), transactionId);
    return reviewOutConverter.toDomain(created);
  }

  /**
   * Recupera las valoraciones activas (no eliminadas) recibidas por un usuario, ordenadas por fecha
   * de creación descendente y, en caso de empate, por identificador descendente.
   *
   * @param revieweeId identificador del usuario valorado
   * @return lista de valoraciones de dominio recibidas por el usuario
   */
  @Override
  public List<Review> findReviewsForUser(Integer revieweeId) {
    List<ReviewEntity> entities =
        reviewRepository.findAllByReviewee_UserIdAndDeletedAtIsNullOrderByCreatedAtDescReviewIdDesc(
            revieweeId);
    List<Review> reviews = new ArrayList<>(entities.size());
    for (ReviewEntity entity : entities) {
      reviews.add(reviewOutConverter.toDomain(entity));
    }
    return reviews;
  }

  /**
   * Edita una valoración activa tras comprobar los permisos.
   *
   * @param reviewId identificador de la valoración que se edita
   * @param rating nueva puntuación
   * @param comment nuevo comentario
   * @param userId identificador de quien solicita la edición
   * @param administrator indica si quien solicita la edición tiene el rol ADMIN
   * @return la valoración actualizada
   * @throws OperationNotAllowedException si quien solicita la edición carece de permisos
   * @throws ReviewConflictException si la valoración está eliminada
   * @throws ReviewNotFoundException si la valoración no existe
   */
  @Override
  public Review updateReview(
      Integer reviewId, Integer rating, String comment, Integer userId, boolean administrator) {
    ReviewEntity review = findReviewForUpdate(reviewId);
    if (!administrator && !review.getReviewer().getUserId().equals(userId)) {
      throw new OperationNotAllowedException(
          "Solo el autor o un administrador pueden editar la valoración.");
    }
    if (review.getDeletedAt() != null) {
      throw new ReviewConflictException("La valoración está eliminada.");
    }

    review.setRating(rating);
    review.setComment(comment);
    ReviewEntity updated = reviewRepository.save(review);
    log.debug("Valoración {} editada", reviewId);
    return reviewOutConverter.toDomain(updated);
  }

  /**
   * Realiza una baja lógica de la valoración asignando la fecha de borrado. Si ya estaba eliminada
   * la operación no hace nada.
   *
   * @param reviewId identificador de la valoración a eliminar
   * @throws ReviewNotFoundException si no existe ninguna valoración con ese identificador
   */
  @Override
  public void deleteReview(Integer reviewId) {
    ReviewEntity review = findReviewForUpdate(reviewId);
    if (review.getDeletedAt() == null) {
      review.setDeletedAt(LocalDateTime.now());
      reviewRepository.save(review);
      log.debug("Valoración {} retirada", reviewId);
    }
  }

  /**
   * Busca y bloquea la valoración para serializar su edición y borrado lógico.
   *
   * @param reviewId identificador de la valoración
   * @return la entidad bloqueada para escritura
   * @throws ReviewNotFoundException si la valoración no existe
   */
  private ReviewEntity findReviewForUpdate(Integer reviewId) {
    return reviewRepository
        .findForUpdateByReviewId(reviewId)
        .orElseThrow(() -> new ReviewNotFoundException(reviewId));
  }
}
