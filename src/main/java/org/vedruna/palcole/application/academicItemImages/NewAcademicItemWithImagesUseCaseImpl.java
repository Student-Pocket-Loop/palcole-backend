package org.vedruna.palcole.application.academicItemImages;

import java.util.List;
import org.vedruna.palcole.domain.model.AcademicItem;
import org.vedruna.palcole.domain.model.AcademicItemImage;
import org.vedruna.palcole.domain.model.AcademicItemImageUpload;
import org.vedruna.palcole.domain.ports.inbound.academicItemImages.NewAcademicItemImageUseCase;
import org.vedruna.palcole.domain.ports.inbound.academicItemImages.NewAcademicItemWithImagesUseCase;
import org.vedruna.palcole.domain.ports.inbound.academicItems.DeleteAcademicItemUseCase;
import org.vedruna.palcole.domain.ports.inbound.academicItems.NewAcademicItemUseCase;

public class NewAcademicItemWithImagesUseCaseImpl implements NewAcademicItemWithImagesUseCase {

  private final NewAcademicItemUseCase newAcademicItemUseCase;
  private final NewAcademicItemImageUseCase newAcademicItemImageUseCase;
  private final DeleteAcademicItemUseCase deleteAcademicItemUseCase;

  public NewAcademicItemWithImagesUseCaseImpl(
      NewAcademicItemUseCase newAcademicItemUseCase,
      NewAcademicItemImageUseCase newAcademicItemImageUseCase,
      DeleteAcademicItemUseCase deleteAcademicItemUseCase) {
    this.newAcademicItemUseCase = newAcademicItemUseCase;
    this.newAcademicItemImageUseCase = newAcademicItemImageUseCase;
    this.deleteAcademicItemUseCase = deleteAcademicItemUseCase;
  }

  @Override
  public AcademicItem newAcademicItem(
      AcademicItem academicItem, List<AcademicItemImageUpload> imageUploads) {
    if (imageUploads != null && imageUploads.size() > 5) {
      throw new IllegalArgumentException("Un artículo puede tener como máximo 5 imágenes");
    }

    AcademicItem createdItem = newAcademicItemUseCase.newAcademicItem(academicItem);
    if (imageUploads == null || imageUploads.isEmpty()) {
      return createdItem;
    }

    try {
      List<AcademicItemImage> images =
          newAcademicItemImageUseCase.newImages(createdItem.getItemId(), imageUploads);
      createdItem.setImages(images);
      return createdItem;
    } catch (RuntimeException exception) {
      try {
        deleteAcademicItemUseCase.deleteAcademicItem(createdItem.getItemId());
      } catch (RuntimeException cleanupException) {
        exception.addSuppressed(cleanupException);
      }
      throw exception;
    }
  }
}
