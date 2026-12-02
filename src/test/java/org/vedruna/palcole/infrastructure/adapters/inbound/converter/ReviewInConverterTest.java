package org.vedruna.palcole.infrastructure.adapters.inbound.converter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.vedruna.palcole.domain.model.Review;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.reviews.ReviewDTO;

class ReviewInConverterTest {

  private static final LocalDateTime CREATED_AT = LocalDateTime.of(2026, 12, 1, 10, 0);

  private final ReviewInConverter converter = Mappers.getMapper(ReviewInConverter.class);

  @Test
  void toDtoMapsAllReviewFields() {
    Review review = new Review();
    review.setReviewId(1);
    review.setTransactionId(2);
    review.setReviewerId(3);
    review.setRevieweeId(4);
    review.setRating(5);
    review.setComment("Entrega puntual");
    review.setCreatedAt(CREATED_AT);
    review.setDeletedAt(CREATED_AT.plusDays(1));

    ReviewDTO expected = new ReviewDTO();
    expected.setReviewId(1);
    expected.setTransactionId(2);
    expected.setReviewerId(3);
    expected.setRevieweeId(4);
    expected.setRating(5);
    expected.setComment("Entrega puntual");
    expected.setCreatedAt(CREATED_AT);
    expected.setDeletedAt(CREATED_AT.plusDays(1));

    assertEquals(expected, converter.toDto(review));
  }

  @Test
  void toDtoReturnsNullForNullReview() {
    assertNull(converter.toDto(null));
  }

  @Test
  void toPageableModelMapsPageAndSort() {
    PageableModel pageableModel =
        converter.toPageableModel(
            PageRequest.of(
                2, 7, org.springframework.data.domain.Sort.by("createdAt").descending()));

    assertEquals(2, pageableModel.getPage());
    assertEquals(7, pageableModel.getSize());
    assertEquals("createdAt: DESC", pageableModel.getSort());
  }

  @Test
  void toReviewsPageMapsContentAndSort() {
    Review review = new Review();
    review.setReviewId(1);
    review.setRating(5);
    PageModel<Review> pageModel = new PageModel<>(List.of(review), 5, 3, 1, 2, 1);
    PageableModel pageableModel = new PageableModel(1, 2, "reviewId: DESC");

    Page<ReviewDTO> page = converter.toReviewsPage(pageModel, pageableModel);

    assertEquals(5, page.getTotalElements());
    assertEquals(1, page.getContent().size());
    assertEquals(1, page.getContent().get(0).getReviewId());
    assertEquals(5, page.getContent().get(0).getRating());
    assertEquals(1, page.getNumber());
    assertEquals(2, page.getSize());
    assertEquals(org.springframework.data.domain.Sort.by("reviewId").descending(), page.getSort());
  }

  @Test
  void toReviewsPageHandlesEmptyContentWithoutPageableModel() {
    PageModel<Review> pageModel = new PageModel<>(List.of(), 0, 0, 0, 10, 0);

    Page<ReviewDTO> page = converter.toReviewsPage(pageModel, null);

    assertEquals(List.of(), page.getContent());
    assertEquals(PageRequest.of(0, 10), page.getPageable());
  }
}
