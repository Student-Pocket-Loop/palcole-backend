package org.vedruna.palcole.application.academicItemImages;

import java.util.List;
import org.vedruna.palcole.domain.model.AcademicItemImage;
import org.vedruna.palcole.domain.ports.inbound.academicItemImages.DeleteAcademicItemWithImagesUseCase;
import org.vedruna.palcole.domain.ports.inbound.academicItemImages.SelectAllAcademicItemImagesUseCase;
import org.vedruna.palcole.domain.ports.inbound.academicItems.DeleteAcademicItemUseCase;
import org.vedruna.palcole.domain.ports.outbound.AcademicItemImageStorage;

public class DeleteAcademicItemWithImagesUseCaseImpl
    implements DeleteAcademicItemWithImagesUseCase {

  private final SelectAllAcademicItemImagesUseCase selectAllAcademicItemImagesUseCase;
  private final DeleteAcademicItemUseCase deleteAcademicItemUseCase;
  private final AcademicItemImageStorage academicItemImageStorage;

  public DeleteAcademicItemWithImagesUseCaseImpl(
      SelectAllAcademicItemImagesUseCase selectAllAcademicItemImagesUseCase,
      DeleteAcademicItemUseCase deleteAcademicItemUseCase,
      AcademicItemImageStorage academicItemImageStorage) {
    this.selectAllAcademicItemImagesUseCase = selectAllAcademicItemImagesUseCase;
    this.deleteAcademicItemUseCase = deleteAcademicItemUseCase;
    this.academicItemImageStorage = academicItemImageStorage;
  }

  @Override
  public void deleteAcademicItem(Integer itemId) {
    List<AcademicItemImage> images = selectAllAcademicItemImagesUseCase.selectAllByItemId(itemId);
    deleteAcademicItemUseCase.deleteAcademicItem(itemId);
    academicItemImageStorage.deleteCloudinaryImages(images);
  }
}
