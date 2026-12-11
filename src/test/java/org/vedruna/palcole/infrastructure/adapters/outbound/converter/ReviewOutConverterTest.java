package org.vedruna.palcole.infrastructure.adapters.outbound.converter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.vedruna.palcole.domain.model.Review;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.MarketplaceTransactionEntity;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.ReviewEntity;
import org.vedruna.palcole.persistance.model.UserEntity;

/** Tests unitarios de {@link ReviewOutConverter}, conversor de salida para reseñas. */
class ReviewOutConverterTest {

  private static final LocalDateTime CREATED_AT = LocalDateTime.of(2026, 12, 1, 10, 0);

  private final ReviewOutConverter converter = Mappers.getMapper(ReviewOutConverter.class);

  /**
   * Crea una entidad de reseña con todas sus relaciones configuradas para pruebas.
   *
   * @return entidad de reseña configurada
   */
  private ReviewEntity createEntity() {
    MarketplaceTransactionEntity transaction = new MarketplaceTransactionEntity();
    transaction.setTransactionId(2);
    UserEntity reviewer = new UserEntity();
    reviewer.setUserId(3);
    UserEntity reviewee = new UserEntity();
    reviewee.setUserId(4);

    ReviewEntity entity = new ReviewEntity();
    entity.setReviewId(1);
    entity.setTransaction(transaction);
    entity.setReviewer(reviewer);
    entity.setReviewee(reviewee);
    entity.setRating(5);
    entity.setComment("Entrega puntual");
    entity.setCreatedAt(CREATED_AT);
    entity.setDeletedAt(CREATED_AT.plusDays(1));
    return entity;
  }

  /** Comprueba que {@code toDomain} mapea todos los campos y relaciones de la reseña. */
  @Test
  void toDomainMapsAllFieldsAndRelations() {
    Review expected = new Review();
    expected.setReviewId(1);
    expected.setTransactionId(2);
    expected.setReviewerId(3);
    expected.setRevieweeId(4);
    expected.setRating(5);
    expected.setComment("Entrega puntual");
    expected.setCreatedAt(CREATED_AT);
    expected.setDeletedAt(CREATED_AT.plusDays(1));

    assertEquals(expected, converter.toDomain(createEntity()));
  }

  /** Comprueba que {@code toDomain} maneja correctamente relaciones ausentes como nulas. */
  @Test
  void toDomainHandlesMissingRelations() {
    ReviewEntity entity = createEntity();
    entity.setTransaction(null);
    entity.setReviewer(null);
    entity.setReviewee(null);

    Review review = converter.toDomain(entity);

    assertNull(review.getTransactionId());
    assertNull(review.getReviewerId());
    assertNull(review.getRevieweeId());
  }

  /** Comprueba que {@code toDomain} devuelve {@code null} cuando la entidad es nula. */
  @Test
  void toDomainReturnsNullForNullEntity() {
    assertNull(converter.toDomain(null));
  }

  /** Comprueba que {@code toPageable} convierte el modelo de paginación a paginación de Spring. */
  @Test
  void toPageableMapsPageableModel() {
    PageableModel pageableModel = new PageableModel(1, 5, "createdAt: DESC");

    assertEquals(
        PageRequest.of(1, 5, Sort.by("createdAt").descending()),
        converter.toPageable(pageableModel));
  }

  /** Comprueba que {@code toPageable} aplica valores por defecto cuando el modelo es nulo. */
  @Test
  void toPageableUsesDefaultsForNullModel() {
    assertEquals(PageRequest.of(0, 20), converter.toPageable(null));
  }

  /** Comprueba que {@code toReviewPageModel} mapea las entidades y los metadatos de paginación. */
  @Test
  void toReviewPageModelMapsEntitiesAndPageMetadata() {
    Pageable pageable = PageRequest.of(1, 5);
    Page<ReviewEntity> input = new PageImpl<>(List.of(createEntity()), pageable, 6);

    PageModel<Review> pageModel = converter.toReviewPageModel(input);

    assertEquals(6, pageModel.getTotalElements());
    assertEquals(2, pageModel.getTotalPages());
    assertEquals(1, pageModel.getNumberOfElements());
    assertEquals(5, pageModel.getSize());
    assertEquals(1, pageModel.getNumber());
    assertEquals(1, pageModel.getContent().get(0).getReviewId());
  }

  /** Comprueba que {@code toReviewPageModel} gestiona correctamente una página vacía. */
  @Test
  void toReviewPageModelHandlesEmptyPage() {
    Page<ReviewEntity> input = new PageImpl<>(List.of(), PageRequest.of(0, 10), 0);

    PageModel<Review> pageModel = converter.toReviewPageModel(input);

    assertEquals(List.of(), pageModel.getContent());
    assertEquals(0, pageModel.getTotalElements());
    assertEquals(10, pageModel.getSize());
  }
}
