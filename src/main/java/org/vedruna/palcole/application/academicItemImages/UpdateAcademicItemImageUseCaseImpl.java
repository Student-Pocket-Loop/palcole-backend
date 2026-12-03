package org.vedruna.palcole.application.academicItemImages;

import org.vedruna.palcole.domain.model.AcademicItemImage;
import org.vedruna.palcole.domain.model.AcademicItemImageUpload;
import org.vedruna.palcole.domain.ports.inbound.academicItemImages.UpdateAcademicItemImageUseCase;
import org.vedruna.palcole.domain.ports.outbound.AcademicItemImageStorage;

public class UpdateAcademicItemImageUseCaseImpl implements UpdateAcademicItemImageUseCase {

  private final AcademicItemImageStorage academicItemImageStorage;

  public UpdateAcademicItemImageUseCaseImpl(AcademicItemImageStorage academicItemImageStorage) {
    this.academicItemImageStorage = academicItemImageStorage;
  }

  @Override
  public AcademicItemImage updateImage(
      Integer itemId, Integer imageId, AcademicItemImageUpload imageUpload) {
    return academicItemImageStorage.updateImage(itemId, imageId, imageUpload);
  }
}
