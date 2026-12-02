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

@Mapper(componentModel = "spring")
public interface ReviewOutConverter {

  @Mapping(source = "transaction.transactionId", target = "transactionId")
  @Mapping(source = "reviewer.userId", target = "reviewerId")
  @Mapping(source = "reviewee.userId", target = "revieweeId")
  Review toDomain(ReviewEntity reviewEntity);

  default Pageable toPageable(PageableModel pageableModel) {
    return PageableUtils.toPageable(pageableModel);
  }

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
