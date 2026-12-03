package org.vedruna.palcole.domain.ports.inbound.academicItemImages;

import org.vedruna.palcole.domain.model.AcademicItemImage;

public interface SelectAcademicItemImageByIdUseCase {
  AcademicItemImage selectById(Integer itemId, Integer imageId);
}
