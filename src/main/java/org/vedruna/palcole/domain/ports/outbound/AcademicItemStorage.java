package org.vedruna.palcole.domain.ports.outbound;

import org.vedruna.palcole.domain.model.AcademicItem;
import org.vedruna.palcole.domain.modelutils.AcademicItemSearchCriteria;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;

public interface AcademicItemStorage {

  PageModel<AcademicItem> selectAllAcademicItems(
      PageableModel pageableModel, AcademicItemSearchCriteria searchCriteria);

  PageModel<AcademicItem> selectAvailableAcademicItems(
      PageableModel pageableModel,
      AcademicItemSearchCriteria searchCriteria,
      Integer excludedStudentId);

  AcademicItem findAcademicItemById(Integer itemId);

  AcademicItem updateAcademicItem(Integer itemId, AcademicItem newAcademicItem);

  AcademicItem insertAcademicItem(AcademicItem newAcademicItem);

  void deleteAcademicItem(Integer itemId);
}
