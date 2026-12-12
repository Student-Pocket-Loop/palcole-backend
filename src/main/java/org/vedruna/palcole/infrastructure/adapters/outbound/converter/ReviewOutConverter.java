package org.vedruna.palcole.infrastructure.adapters.outbound.converter;

import java.util.ArrayList;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.vedruna.palcole.domain.model.Review;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.ReviewEntity;
import org.vedruna.palcole.infrastructure.adapters.util.PageableUtils;

/** Conversor MapStruct entre {@link ReviewEntity} y el modelo de dominio {@link Review}. */
@Mapper(componentModel = "spring")
public interface ReviewOutConverter {

  /**
   * Convierte una entidad de reseña en su modelo de dominio.
   *
   * @param reviewEntity entidad JPA de la reseña.
   * @return modelo de dominio {@link Review}.
   */
  @Mapping(source = "transaction.transactionId", target = "transactionId")
  @Mapping(source = "transaction.item.itemId", target = "itemId")
  @Mapping(source = "reviewer.userId", target = "reviewerId")
  @Mapping(source = "reviewee.userId", target = "revieweeId")
  Review toDomain(ReviewEntity reviewEntity);

  /**
   * Convierte el modelo de paginación del dominio al objeto {@link Pageable} de Spring Data.
   *
   * @param pageableModel configuración de paginación del dominio.
   * @return objeto {@link Pageable} equivalente.
   */
  default Pageable toPageable(PageableModel pageableModel) {
    return PageableUtils.toPageable(pageableModel);
  }

  /**
   * Convierte una página de entidades de reseña en una página de modelos de dominio.
   *
   * @param page página de entidades {@link ReviewEntity}.
   * @return página de modelos de dominio {@link Review}.
   */
  default PageModel<Review> toReviewPageModel(Page<ReviewEntity> page) {
    List<Review> reviews = new ArrayList<>(page.getContent().size());
    for (ReviewEntity entity : page.getContent()) {
      reviews.add(toDomain(entity));
    }
    return new PageModel<>(
        reviews,
        page.getTotalElements(),
        page.getTotalPages(),
        page.getNumberOfElements(),
        page.getSize(),
        page.getNumber());
  }
}
