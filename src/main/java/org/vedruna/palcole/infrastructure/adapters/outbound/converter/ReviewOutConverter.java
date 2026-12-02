package org.vedruna.palcole.infrastructure.adapters.outbound.converter;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.vedruna.palcole.domain.model.Review;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.ReviewEntity;

@Mapper(componentModel = "spring")
public interface ReviewOutConverter {

  @Mapping(source = "transaction.transactionId", target = "transactionId")
  @Mapping(source = "reviewer.userId", target = "reviewerId")
  @Mapping(source = "reviewee.userId", target = "revieweeId")
  Review toDomain(ReviewEntity reviewEntity);
}
