package org.vedruna.palcole.domain.ports.inbound.academicItemImages;

import java.util.List;
import org.vedruna.palcole.domain.model.AcademicItemImage;

public interface SelectAllAcademicItemImagesUseCase {
  List<AcademicItemImage> selectAllByItemId(Integer itemId);
}
