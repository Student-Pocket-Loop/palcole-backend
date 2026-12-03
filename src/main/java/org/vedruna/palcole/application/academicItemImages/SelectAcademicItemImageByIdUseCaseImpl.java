package org.vedruna.palcole.application.academicItemImages;

import org.vedruna.palcole.domain.model.AcademicItemImage;
import org.vedruna.palcole.domain.ports.inbound.academicItemImages.SelectAcademicItemImageByIdUseCase;
import org.vedruna.palcole.domain.ports.outbound.AcademicItemImageStorage;

public class SelectAcademicItemImageByIdUseCaseImpl implements SelectAcademicItemImageByIdUseCase {

  private final AcademicItemImageStorage academicItemImageStorage;

  public SelectAcademicItemImageByIdUseCaseImpl(AcademicItemImageStorage academicItemImageStorage) {
    this.academicItemImageStorage = academicItemImageStorage;
  }

  @Override
  public AcademicItemImage selectById(Integer itemId, Integer imageId) {
    return academicItemImageStorage.findById(itemId, imageId);
  }
}
