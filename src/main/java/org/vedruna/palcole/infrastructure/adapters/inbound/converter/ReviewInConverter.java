package org.vedruna.palcole.infrastructure.adapters.inbound.converter;

import org.mapstruct.Mapper;
import org.vedruna.palcole.domain.model.Review;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.reviews.ReviewDTO;

@Mapper(componentModel = "spring")
public interface ReviewInConverter {

  ReviewDTO toDto(Review review);
}
