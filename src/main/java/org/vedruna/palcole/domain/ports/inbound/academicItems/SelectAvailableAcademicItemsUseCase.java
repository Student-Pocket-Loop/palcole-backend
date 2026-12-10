package org.vedruna.palcole.domain.ports.inbound.academicItems;

import org.vedruna.palcole.domain.model.AcademicItem;
import org.vedruna.palcole.domain.modelutils.AcademicItemSearchCriteria;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;

public interface SelectAvailableAcademicItemsUseCase {
  PageModel<AcademicItem> selectAvailableAcademicItems(
      PageableModel pageableModel,
      AcademicItemSearchCriteria searchCriteria,
      Integer excludedStudentId);
}
