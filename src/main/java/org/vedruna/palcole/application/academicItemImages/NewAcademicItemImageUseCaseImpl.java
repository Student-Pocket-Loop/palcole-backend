package org.vedruna.palcole.application.academicItemImages;

import java.util.List;
import org.vedruna.palcole.domain.model.AcademicItemImage;
import org.vedruna.palcole.domain.model.AcademicItemImageUpload;
import org.vedruna.palcole.domain.ports.inbound.academicItemImages.NewAcademicItemImageUseCase;
import org.vedruna.palcole.domain.ports.outbound.AcademicItemImageStorage;

public class NewAcademicItemImageUseCaseImpl implements NewAcademicItemImageUseCase {

  private final AcademicItemImageStorage academicItemImageStorage;

  public NewAcademicItemImageUseCaseImpl(AcademicItemImageStorage academicItemImageStorage) {
    this.academicItemImageStorage = academicItemImageStorage;
  }

  @Override
  public List<AcademicItemImage> newImages(
      Integer itemId, List<AcademicItemImageUpload> imageUploads) {
    return academicItemImageStorage.insertImages(itemId, imageUploads);
  }
}
