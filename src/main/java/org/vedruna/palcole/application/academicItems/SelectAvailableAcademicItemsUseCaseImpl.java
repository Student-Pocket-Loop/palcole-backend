package org.vedruna.palcole.application.academicItems;

import org.vedruna.palcole.domain.model.AcademicItem;
import org.vedruna.palcole.domain.modelutils.AcademicItemSearchCriteria;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;
import org.vedruna.palcole.domain.ports.inbound.academicItems.SelectAvailableAcademicItemsUseCase;
import org.vedruna.palcole.domain.ports.outbound.AcademicItemStorage;

public class SelectAvailableAcademicItemsUseCaseImpl
    implements SelectAvailableAcademicItemsUseCase {

  private final AcademicItemStorage academicItemStorage;

  public SelectAvailableAcademicItemsUseCaseImpl(AcademicItemStorage academicItemStorage) {
    this.academicItemStorage = academicItemStorage;
  }

  @Override
  public PageModel<AcademicItem> selectAvailableAcademicItems(
      PageableModel pageableModel,
      AcademicItemSearchCriteria searchCriteria,
      Integer excludedStudentId) {
    return academicItemStorage.selectAvailableAcademicItems(
        pageableModel, searchCriteria, excludedStudentId);
  }
}
