package org.vedruna.palcole.infrastructure.adapters.inbound.converter;

import org.mapstruct.Mapper;
import org.vedruna.palcole.domain.model.AcademicItemImage;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.academicItemImages.AcademicItemImageDTO;

@Mapper(componentModel = "spring")
public interface AcademicItemImageInConverter {
  AcademicItemImageDTO toDto(AcademicItemImage academicItemImage);
}
