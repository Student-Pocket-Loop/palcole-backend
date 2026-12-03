package org.vedruna.palcole.domain.ports.inbound.academicItemImages;

import java.util.List;
import org.vedruna.palcole.domain.model.AcademicItem;
import org.vedruna.palcole.domain.model.AcademicItemImageUpload;

public interface NewAcademicItemWithImagesUseCase {
  AcademicItem newAcademicItem(
      AcademicItem academicItem, List<AcademicItemImageUpload> imageUploads);
}
