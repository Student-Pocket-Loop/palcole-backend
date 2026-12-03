package org.vedruna.palcole.application.academicItems;

import java.math.BigDecimal;
import org.vedruna.palcole.domain.model.AcademicItem;
import org.vedruna.palcole.domain.modelutils.AcademicItemSearchCriteria;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;
import org.vedruna.palcole.domain.ports.inbound.academicItems.SelectAllAcademicItemsUseCase;
import org.vedruna.palcole.domain.ports.outbound.AcademicItemStorage;

public class SelectAllAcademicItemsUseCaseImpl implements SelectAllAcademicItemsUseCase {

  private final AcademicItemStorage academicItemStorage;

  public SelectAllAcademicItemsUseCaseImpl(AcademicItemStorage academicItemStorage) {
    this.academicItemStorage = academicItemStorage;
  }

  @Override
  public PageModel<AcademicItem> selectAllAcademicItems(
      PageableModel pageableModel, AcademicItemSearchCriteria searchCriteria) {
    return academicItemStorage.selectAllAcademicItems(pageableModel, searchCriteria);
  }

  @Override
  public PageModel<AcademicItem> searchAvailableAcademicItems(
      PageableModel pageableModel, AcademicItemSearchCriteria searchCriteria) {
    BigDecimal minPrice = searchCriteria.getMinPrice();
    BigDecimal maxPrice = searchCriteria.getMaxPrice();
    if (minPrice != null && maxPrice != null && minPrice.compareTo(maxPrice) > 0) {
      throw new IllegalArgumentException(
          "El precio mínimo no puede ser superior al precio máximo.");
    }
    return academicItemStorage.searchAvailableAcademicItems(pageableModel, searchCriteria);
  }
}
