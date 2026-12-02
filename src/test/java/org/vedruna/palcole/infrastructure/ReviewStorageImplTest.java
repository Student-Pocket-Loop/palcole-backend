package org.vedruna.palcole.infrastructure;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.vedruna.palcole.domain.exception.marketplace.MarketplaceTransactionNotFoundException;
import org.vedruna.palcole.domain.exception.reviews.ReviewConflictException;
import org.vedruna.palcole.domain.exception.reviews.ReviewNotFoundException;
import org.vedruna.palcole.domain.model.Review;
import org.vedruna.palcole.domain.model.enums.MarketplaceTransactionStatus;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;
import org.vedruna.palcole.infrastructure.adapters.outbound.converter.ReviewOutConverter;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.MarketplaceTransactionEntity;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.ReviewEntity;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.repository.MarketplaceTransactionRepository;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.repository.ReviewRepository;
import org.vedruna.palcole.persistance.model.UserEntity;

@ExtendWith(MockitoExtension.class)
class ReviewStorageImplTest {

  private static final Integer TRANSACTION_ID = 10;
  private static final Integer BUYER_ID = 20;
  private static final Integer SELLER_ID = 30;
  private static final Integer REVIEW_ID = 40;

  @Mock private ReviewRepository reviewRepository;

  @Mock private MarketplaceTransactionRepository marketplaceTransactionRepository;

  @Mock private ReviewOutConverter reviewOutConverter;

  @InjectMocks private ReviewStorageImpl reviewStorage;

  private UserEntity createUser(Integer userId) {
    UserEntity user = new UserEntity();
    user.setUserId(userId);
    return user;
  }

  private MarketplaceTransactionEntity createTransaction(MarketplaceTransactionStatus status) {
    MarketplaceTransactionEntity transaction = new MarketplaceTransactionEntity();
    transaction.setTransactionId(TRANSACTION_ID);
    transaction.setBuyer(createUser(BUYER_ID));
    transaction.setSeller(createUser(SELLER_ID));
    transaction.setStatus(status);
    return transaction;
  }

  private Review createReview(Integer reviewerId, Integer revieweeId) {
    Review review = new Review();
    review.setTransactionId(TRANSACTION_ID);
    review.setReviewerId(reviewerId);
    review.setRevieweeId(revieweeId);
    review.setRating(5);
    review.setComment("Buena experiencia");
    return review;
  }

  private void setUpNewReview(MarketplaceTransactionEntity transaction, Review expected) {
    when(marketplaceTransactionRepository.findByTransactionId(TRANSACTION_ID))
        .thenReturn(Optional.of(transaction));
    when(reviewRepository.existsByTransaction_TransactionIdAndReviewer_UserId(
            TRANSACTION_ID, expected.getReviewerId()))
        .thenReturn(false);
    when(reviewRepository.save(any(ReviewEntity.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));
    when(reviewOutConverter.toDomain(any(ReviewEntity.class))).thenReturn(expected);
  }

  @Test
  void selectAllReviewsUsesPaginationConverterAndRepository() {
    PageableModel pageableModel = new PageableModel(0, 10, "createdAt: DESC");
    Pageable pageable = PageRequest.of(0, 10);
    PageModel<Review> expected =
        new PageModel<>(List.of(createReview(BUYER_ID, SELLER_ID)), 1, 1, 1, 10, 0);
    when(reviewOutConverter.toPageable(pageableModel)).thenReturn(pageable);
    when(reviewRepository.findAll(pageable))
        .thenReturn(new PageImpl<>(List.of(new ReviewEntity()), pageable, 1));
    when(reviewOutConverter.toReviewPageModel(any())).thenReturn(expected);

    assertEquals(expected, reviewStorage.selectAllReviews(pageableModel));
    verify(reviewRepository).findAll(pageable);
  }

  @Test
  void findReviewByIdReturnsMappedReview() {
    ReviewEntity entity = new ReviewEntity();
    entity.setReviewId(REVIEW_ID);
    Review expected = createReview(BUYER_ID, SELLER_ID);
    when(reviewRepository.findById(REVIEW_ID)).thenReturn(Optional.of(entity));
    when(reviewOutConverter.toDomain(entity)).thenReturn(expected);

    assertEquals(expected, reviewStorage.findReviewById(REVIEW_ID));
  }

  @Test
  void findReviewByIdThrowsWhenMissing() {
    when(reviewRepository.findById(REVIEW_ID)).thenReturn(Optional.empty());

    assertThrows(ReviewNotFoundException.class, () -> reviewStorage.findReviewById(REVIEW_ID));
  }

  @Test
  void buyerCanReviewSellerAfterCompletedTransaction() {
    MarketplaceTransactionEntity transaction =
        createTransaction(MarketplaceTransactionStatus.COMPLETADO);
    Review expected = createReview(BUYER_ID, SELLER_ID);
    setUpNewReview(transaction, expected);

    Review result = reviewStorage.createReview(TRANSACTION_ID, 5, "Buena experiencia", BUYER_ID);

    assertEquals(expected, result);
    ArgumentCaptor<ReviewEntity> captor = ArgumentCaptor.forClass(ReviewEntity.class);
    verify(reviewRepository).save(captor.capture());
    assertEquals(transaction, captor.getValue().getTransaction());
    assertEquals(BUYER_ID, captor.getValue().getReviewer().getUserId());
    assertEquals(SELLER_ID, captor.getValue().getReviewee().getUserId());
    assertEquals(5, captor.getValue().getRating());
    assertEquals("Buena experiencia", captor.getValue().getComment());
  }

  @Test
  void sellerCanReviewBuyerAfterCompletedTransaction() {
    MarketplaceTransactionEntity transaction =
        createTransaction(MarketplaceTransactionStatus.COMPLETADO);
    Review expected = createReview(SELLER_ID, BUYER_ID);
    setUpNewReview(transaction, expected);

    Review result = reviewStorage.createReview(TRANSACTION_ID, 5, "Buena experiencia", SELLER_ID);

    assertEquals(expected, result);
    ArgumentCaptor<ReviewEntity> captor = ArgumentCaptor.forClass(ReviewEntity.class);
    verify(reviewRepository).save(captor.capture());
    assertEquals(SELLER_ID, captor.getValue().getReviewer().getUserId());
    assertEquals(BUYER_ID, captor.getValue().getReviewee().getUserId());
  }

  @Test
  void reviewRejectsTransactionsThatAreNotCompleted() {
    when(marketplaceTransactionRepository.findByTransactionId(TRANSACTION_ID))
        .thenReturn(Optional.of(createTransaction(MarketplaceTransactionStatus.RESERVADO)));

    assertThrows(
        ReviewConflictException.class,
        () -> reviewStorage.createReview(TRANSACTION_ID, 5, "Comentario", BUYER_ID));

    verify(reviewRepository, never())
        .existsByTransaction_TransactionIdAndReviewer_UserId(any(), any());
    verify(reviewRepository, never()).save(any());
  }

  @Test
  void reviewRejectsDuplicateBySameParticipant() {
    when(marketplaceTransactionRepository.findByTransactionId(TRANSACTION_ID))
        .thenReturn(Optional.of(createTransaction(MarketplaceTransactionStatus.COMPLETADO)));
    when(reviewRepository.existsByTransaction_TransactionIdAndReviewer_UserId(
            TRANSACTION_ID, BUYER_ID))
        .thenReturn(true);

    assertThrows(
        ReviewConflictException.class,
        () -> reviewStorage.createReview(TRANSACTION_ID, 5, "Comentario", BUYER_ID));

    verify(reviewRepository, never()).save(any());
  }

  @Test
  void reviewRejectsUsersOutsideTransaction() {
    when(marketplaceTransactionRepository.findByTransactionId(TRANSACTION_ID))
        .thenReturn(Optional.of(createTransaction(MarketplaceTransactionStatus.COMPLETADO)));

    assertThrows(
        AccessDeniedException.class,
        () -> reviewStorage.createReview(TRANSACTION_ID, 5, "Comentario", 99));

    verify(reviewRepository, never())
        .existsByTransaction_TransactionIdAndReviewer_UserId(any(), any());
    verify(reviewRepository, never()).save(any());
  }

  @Test
  void reviewRejectsUnknownTransaction() {
    when(marketplaceTransactionRepository.findByTransactionId(TRANSACTION_ID))
        .thenReturn(Optional.empty());

    assertThrows(
        MarketplaceTransactionNotFoundException.class,
        () -> reviewStorage.createReview(TRANSACTION_ID, 5, "Comentario", BUYER_ID));
  }

  @Test
  void findReviewsForUserMapsResultsAndEmptyList() {
    ReviewEntity firstEntity = new ReviewEntity();
    firstEntity.setReviewId(1);
    ReviewEntity secondEntity = new ReviewEntity();
    secondEntity.setReviewId(2);
    Review first = createReview(BUYER_ID, SELLER_ID);
    Review second = createReview(SELLER_ID, BUYER_ID);
    when(reviewRepository
            .findAllByReviewee_UserIdAndDeletedAtIsNullOrderByCreatedAtDescReviewIdDesc(SELLER_ID))
        .thenReturn(List.of(firstEntity, secondEntity));
    when(reviewOutConverter.toDomain(firstEntity)).thenReturn(first);
    when(reviewOutConverter.toDomain(secondEntity)).thenReturn(second);

    assertEquals(List.of(first, second), reviewStorage.findReviewsForUser(SELLER_ID));

    when(reviewRepository
            .findAllByReviewee_UserIdAndDeletedAtIsNullOrderByCreatedAtDescReviewIdDesc(BUYER_ID))
        .thenReturn(List.of());
    assertEquals(List.of(), reviewStorage.findReviewsForUser(BUYER_ID));
  }

  @Test
  void deleteReviewSetsDeletionTimestampWithoutRemovingRecord() {
    ReviewEntity entity = new ReviewEntity();
    entity.setReviewId(REVIEW_ID);
    when(reviewRepository.findById(REVIEW_ID)).thenReturn(Optional.of(entity));
    when(reviewRepository.save(entity)).thenReturn(entity);

    reviewStorage.deleteReview(REVIEW_ID);

    assertNotNull(entity.getDeletedAt());
    verify(reviewRepository).save(entity);
    verify(reviewRepository, never()).delete(any(ReviewEntity.class));
  }

  @Test
  void deletingReviewAgainDoesNotChangeTimestampOrPersistAgain() {
    ReviewEntity entity = new ReviewEntity();
    entity.setReviewId(REVIEW_ID);
    LocalDateTime deletedAt = LocalDateTime.of(2026, 12, 1, 10, 0);
    entity.setDeletedAt(deletedAt);
    when(reviewRepository.findById(REVIEW_ID)).thenReturn(Optional.of(entity));

    reviewStorage.deleteReview(REVIEW_ID);

    assertEquals(deletedAt, entity.getDeletedAt());
    verify(reviewRepository, never()).save(any(ReviewEntity.class));
  }

  @Test
  void deleteReviewThrowsWhenMissing() {
    when(reviewRepository.findById(REVIEW_ID)).thenReturn(Optional.empty());

    assertThrows(ReviewNotFoundException.class, () -> reviewStorage.deleteReview(REVIEW_ID));
    verify(reviewRepository, never()).save(any(ReviewEntity.class));
  }
}
