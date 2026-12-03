package org.vedruna.palcole.domain.ports.inbound.academicItemImages;

import java.util.List;
import org.vedruna.palcole.domain.model.AcademicItemImage;
import org.vedruna.palcole.domain.model.AcademicItemImageUpload;

public interface NewAcademicItemImageUseCase {
  List<AcademicItemImage> newImages(Integer itemId, List<AcademicItemImageUpload> imageUploads);
}
