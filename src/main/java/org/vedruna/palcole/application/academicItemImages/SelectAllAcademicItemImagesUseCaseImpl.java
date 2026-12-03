package org.vedruna.palcole.application.academicItemImages;

import java.util.List;
import org.vedruna.palcole.domain.model.AcademicItemImage;
import org.vedruna.palcole.domain.ports.inbound.academicItemImages.SelectAllAcademicItemImagesUseCase;
import org.vedruna.palcole.domain.ports.outbound.AcademicItemImageStorage;

public class SelectAllAcademicItemImagesUseCaseImpl implements SelectAllAcademicItemImagesUseCase {

  private final AcademicItemImageStorage academicItemImageStorage;

  public SelectAllAcademicItemImagesUseCaseImpl(AcademicItemImageStorage academicItemImageStorage) {
    this.academicItemImageStorage = academicItemImageStorage;
  }

  @Override
  public List<AcademicItemImage> selectAllByItemId(Integer itemId) {
    return academicItemImageStorage.selectAllByItemId(itemId);
  }
}
