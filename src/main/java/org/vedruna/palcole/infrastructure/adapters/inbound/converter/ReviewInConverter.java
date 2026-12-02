package org.vedruna.palcole.infrastructure.adapters.inbound.converter;

import java.util.ArrayList;
import java.util.List;
import org.mapstruct.Mapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.vedruna.palcole.domain.model.Review;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.reviews.ReviewDTO;
import org.vedruna.palcole.infrastructure.adapters.util.PageableUtils;

@Mapper(componentModel = "spring")
public interface ReviewInConverter {

  ReviewDTO toDto(Review review);

  default PageableModel toPageableModel(Pageable pageable) {
    return new PageableModel(
        pageable.getPageNumber(), pageable.getPageSize(), pageable.getSort().toString());
  }

  default Page<ReviewDTO> toReviewsPage(PageModel<Review> pageModel, PageableModel pageableModel) {
    List<ReviewDTO> reviews = new ArrayList<>(pageModel.getContent().size());
    for (Review review : pageModel.getContent()) {
      reviews.add(toDto(review));
    }
    PageRequest pageRequest =
        PageableUtils.toPageRequest(
            pageModel.getNumber(),
            pageModel.getSize(),
            pageableModel != null ? pageableModel.getSort() : null);
    return new PageImpl<>(reviews, pageRequest, pageModel.getTotalElements());
  }
}
