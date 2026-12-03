package org.vedruna.palcole.application.academicItemImages;

import org.vedruna.palcole.domain.ports.inbound.academicItemImages.DeleteAcademicItemImageUseCase;
import org.vedruna.palcole.domain.ports.outbound.AcademicItemImageStorage;

public class DeleteAcademicItemImageUseCaseImpl implements DeleteAcademicItemImageUseCase {

  private final AcademicItemImageStorage academicItemImageStorage;

  public DeleteAcademicItemImageUseCaseImpl(AcademicItemImageStorage academicItemImageStorage) {
    this.academicItemImageStorage = academicItemImageStorage;
  }

  @Override
  public void deleteImage(Integer itemId, Integer imageId) {
    academicItemImageStorage.deleteImage(itemId, imageId);
  }
}
