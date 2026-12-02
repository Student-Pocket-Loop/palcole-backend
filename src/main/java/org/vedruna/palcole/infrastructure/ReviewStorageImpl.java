package org.vedruna.palcole.infrastructure;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;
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

@Component
@AllArgsConstructor
public class ReviewStorageImpl implements ReviewStorage {

  private final ReviewRepository reviewRepository;
  private final MarketplaceTransactionRepository marketplaceTransactionRepository;
  private final ReviewOutConverter reviewOutConverter;

  @Override
  public PageModel<Review> selectAllReviews(PageableModel pageableModel) {
    Pageable pageable = reviewOutConverter.toPageable(pageableModel);
    Page<ReviewEntity> page = reviewRepository.findAll(pageable);
    return reviewOutConverter.toReviewPageModel(page);
  }

  @Override
  public Review findReviewById(Integer reviewId) {
    return reviewRepository
        .findById(reviewId)
        .map(reviewOutConverter::toDomain)
        .orElseThrow(() -> new ReviewNotFoundException(reviewId));
  }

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
      throw new AccessDeniedException("Solo el comprador o el vendedor pueden valorar el pedido.");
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
    reviewEntity.setReviewer(reviewer);
    reviewEntity.setReviewee(reviewee);
    reviewEntity.setRating(rating);
    reviewEntity.setComment(comment);
    reviewEntity.setCreatedAt(LocalDateTime.now());
    return reviewOutConverter.toDomain(reviewRepository.save(reviewEntity));
  }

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

  @Override
  public void deleteReview(Integer reviewId) {
    ReviewEntity review =
        reviewRepository
            .findById(reviewId)
            .orElseThrow(() -> new ReviewNotFoundException(reviewId));
    if (review.getDeletedAt() == null) {
      review.setDeletedAt(LocalDateTime.now());
      reviewRepository.save(review);
    }
  }
}
