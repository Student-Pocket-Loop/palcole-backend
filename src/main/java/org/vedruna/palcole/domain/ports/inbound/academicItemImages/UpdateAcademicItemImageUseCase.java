package org.vedruna.palcole.domain.ports.inbound.academicItemImages;

import org.vedruna.palcole.domain.model.AcademicItemImage;
import org.vedruna.palcole.domain.model.AcademicItemImageUpload;

public interface UpdateAcademicItemImageUseCase {
  AcademicItemImage updateImage(
      Integer itemId, Integer imageId, AcademicItemImageUpload imageUpload);
}
