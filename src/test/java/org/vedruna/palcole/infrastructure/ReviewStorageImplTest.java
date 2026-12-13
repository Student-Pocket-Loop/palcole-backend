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
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.AcademicItemEntity;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.MarketplaceTransactionEntity;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.ReviewEntity;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.repository.MarketplaceTransactionRepository;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.repository.ReviewRepository;
import org.vedruna.palcole.persistance.model.UserEntity;

/** Tests unitarios de {@link ReviewStorageImpl}, adaptador de persistencia de reseñas. */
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
   * Crea una entidad de transacción con el estado indicado.
   *
   * @param status estado de la transacción
   * @return entidad de transacción para pruebas
   */
  private MarketplaceTransactionEntity createTransaction(MarketplaceTransactionStatus status) {
    MarketplaceTransactionEntity transaction = new MarketplaceTransactionEntity();
    transaction.setTransactionId(TRANSACTION_ID);
    AcademicItemEntity item = new AcademicItemEntity();
    item.setItemId(12);
    transaction.setItem(item);
    transaction.setBuyer(createUser(BUYER_ID));
    transaction.setSeller(createUser(SELLER_ID));
    transaction.setStatus(status);
    return transaction;
  }

  /**
   * Crea una reseña de dominio entre autor y destinatario.
   *
   * @param reviewerId identificador del autor de la reseña
   * @param revieweeId identificador del usuario reseñado
   * @return reseña de dominio para pruebas
   */
  private Review createReview(Integer reviewerId, Integer revieweeId) {
    Review review = new Review();
    review.setTransactionId(TRANSACTION_ID);
    review.setReviewerId(reviewerId);
    review.setRevieweeId(revieweeId);
    review.setRating(5);
    review.setComment("Buena experiencia");
    return review;
  }

  /**
   * Configura los mocks necesarios para simular la creación de una reseña válida.
   *
   * @param transaction transacción asociada
   * @param expected reseña esperada tras el mapeo
   */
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

  /** Comprueba que {@code selectAllReviews} utiliza el conversor de paginación y el repositorio. */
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

  /** Comprueba que {@code findReviewById} devuelve la reseña mapeada cuando existe. */
  @Test
  void findReviewByIdReturnsMappedReview() {
    ReviewEntity entity = new ReviewEntity();
    entity.setReviewId(REVIEW_ID);
    Review expected = createReview(BUYER_ID, SELLER_ID);
    when(reviewRepository.findById(REVIEW_ID)).thenReturn(Optional.of(entity));
    when(reviewOutConverter.toDomain(entity)).thenReturn(expected);

    assertEquals(expected, reviewStorage.findReviewById(REVIEW_ID));
  }

  /**
   * Comprueba que {@code findReviewById} lanza {@link ReviewNotFoundException} cuando no existe.
   */
  @Test
  void findReviewByIdThrowsWhenMissing() {
    when(reviewRepository.findById(REVIEW_ID)).thenReturn(Optional.empty());

    assertThrows(ReviewNotFoundException.class, () -> reviewStorage.findReviewById(REVIEW_ID));
  }

  /** Comprueba que el comprador puede reseñar al vendedor tras completarse la transacción. */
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
    assertEquals(transaction.getItem(), captor.getValue().getItem());
    assertEquals(BUYER_ID, captor.getValue().getReviewer().getUserId());
    assertEquals(SELLER_ID, captor.getValue().getReviewee().getUserId());
    assertEquals(5, captor.getValue().getRating());
    assertEquals("Buena experiencia", captor.getValue().getComment());
  }

  /** Comprueba que el vendedor puede reseñar al comprador tras completarse la transacción. */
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

  /** Comprueba que no se permiten reseñas sobre transacciones que no están completadas. */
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

  /** Comprueba que no se permiten reseñas duplicadas del mismo participante en una transacción. */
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

  /** Comprueba que se deniega el acceso a usuarios ajenos a la transacción. */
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

  /**
   * Comprueba que se lanza {@link MarketplaceTransactionNotFoundException} si la transacción no
   * existe.
   */
  @Test
  void reviewRejectsUnknownTransaction() {
    when(marketplaceTransactionRepository.findByTransactionId(TRANSACTION_ID))
        .thenReturn(Optional.empty());

    assertThrows(
        MarketplaceTransactionNotFoundException.class,
        () -> reviewStorage.createReview(TRANSACTION_ID, 5, "Comentario", BUYER_ID));
  }

  /**
   * Comprueba que {@code findReviewsForUser} mapea las reseñas activas y devuelve lista vacía si no
   * hay resultados.
   */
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

  /**
   * Comprueba que {@code deleteReview} realiza un borrado lógico asignando la fecha de eliminación.
   */
  @Test
  void deleteReviewSetsDeletionTimestampWithoutRemovingRecord() {
    ReviewEntity entity = new ReviewEntity();
    entity.setReviewId(REVIEW_ID);
    when(reviewRepository.findForUpdateByReviewId(REVIEW_ID)).thenReturn(Optional.of(entity));
    when(reviewRepository.save(entity)).thenReturn(entity);

    reviewStorage.deleteReview(REVIEW_ID);

    assertNotNull(entity.getDeletedAt());
    verify(reviewRepository).save(entity);
    verify(reviewRepository, never()).delete(any(ReviewEntity.class));
  }

  /**
   * Comprueba que volver a borrar una reseña ya eliminada no modifica su fecha ni vuelve a
   * persistirla.
   */
  @Test
  void deletingReviewAgainDoesNotChangeTimestampOrPersistAgain() {
    ReviewEntity entity = new ReviewEntity();
    entity.setReviewId(REVIEW_ID);
    LocalDateTime deletedAt = LocalDateTime.of(2026, 12, 1, 10, 0);
    entity.setDeletedAt(deletedAt);
    when(reviewRepository.findForUpdateByReviewId(REVIEW_ID)).thenReturn(Optional.of(entity));

    reviewStorage.deleteReview(REVIEW_ID);

    assertEquals(deletedAt, entity.getDeletedAt());
    verify(reviewRepository, never()).save(any(ReviewEntity.class));
  }

  /**
   * Comprueba que {@code deleteReview} lanza {@link ReviewNotFoundException} si la reseña no
   * existe.
   */
  @Test
  void deleteReviewThrowsWhenMissing() {
    when(reviewRepository.findForUpdateByReviewId(REVIEW_ID)).thenReturn(Optional.empty());

    assertThrows(ReviewNotFoundException.class, () -> reviewStorage.deleteReview(REVIEW_ID));
    verify(reviewRepository, never()).save(any(ReviewEntity.class));
  }

  /**
   * Comprueba que el autor puede editar la puntuación y el comentario conservando las relaciones
   * originales.
   */
  @Test
  void authorUpdatesOnlyRatingAndComment() {
    ReviewEntity entity = new ReviewEntity();
    entity.setReviewer(createUser(BUYER_ID));
    entity.setReviewee(createUser(SELLER_ID));
    MarketplaceTransactionEntity transaction =
        createTransaction(MarketplaceTransactionStatus.COMPLETADO);
    entity.setTransaction(transaction);
    entity.setItem(transaction.getItem());
    Review expected = createReview(BUYER_ID, SELLER_ID);
    when(reviewRepository.findForUpdateByReviewId(REVIEW_ID)).thenReturn(Optional.of(entity));
    when(reviewRepository.save(entity)).thenReturn(entity);
    when(reviewOutConverter.toDomain(entity)).thenReturn(expected);

    assertEquals(expected, reviewStorage.updateReview(REVIEW_ID, 4, "Editado", BUYER_ID, false));
    assertEquals(4, entity.getRating());
    assertEquals("Editado", entity.getComment());
    assertEquals(BUYER_ID, entity.getReviewer().getUserId());
    assertEquals(SELLER_ID, entity.getReviewee().getUserId());
    assertEquals(transaction, entity.getTransaction());
    assertEquals(transaction.getItem(), entity.getItem());
  }

  /** Comprueba que un usuario ajeno no puede editar la valoración. */
  @Test
  void anotherUserCannotEditTheReview() {
    ReviewEntity entity = new ReviewEntity();
    entity.setReviewer(createUser(BUYER_ID));
    when(reviewRepository.findForUpdateByReviewId(REVIEW_ID)).thenReturn(Optional.of(entity));

    assertThrows(
        AccessDeniedException.class,
        () -> reviewStorage.updateReview(REVIEW_ID, 4, "Editado", SELLER_ID, false));
    verify(reviewRepository, never()).save(any());
  }

  /** Comprueba que un administrador tampoco puede editar una valoración eliminada lógicamente. */
  @Test
  void administratorCannotEditADeletedReview() {
    ReviewEntity entity = new ReviewEntity();
    entity.setDeletedAt(LocalDateTime.now());
    when(reviewRepository.findForUpdateByReviewId(REVIEW_ID)).thenReturn(Optional.of(entity));

    assertThrows(
        ReviewConflictException.class,
        () -> reviewStorage.updateReview(REVIEW_ID, 4, "Editado", SELLER_ID, true));
    verify(reviewRepository, never()).save(any());
  }
}
