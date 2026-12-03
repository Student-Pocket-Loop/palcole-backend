package org.vedruna.palcole.application.academicItemImages;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.vedruna.palcole.domain.model.AcademicItemImage;
import org.vedruna.palcole.domain.ports.inbound.academicItemImages.SelectAllAcademicItemImagesUseCase;
import org.vedruna.palcole.domain.ports.inbound.academicItems.DeleteAcademicItemUseCase;
import org.vedruna.palcole.domain.ports.outbound.AcademicItemImageStorage;

@ExtendWith(MockitoExtension.class)
class DeleteAcademicItemWithImagesUseCaseImplTest {

  @Mock private SelectAllAcademicItemImagesUseCase selectAllAcademicItemImagesUseCase;
  @Mock private DeleteAcademicItemUseCase deleteAcademicItemUseCase;
  @Mock private AcademicItemImageStorage academicItemImageStorage;

  @Test
  void deletesItemAndItsCloudinaryImages() {
    AcademicItemImage image = new AcademicItemImage();
    image.setImageId(8);
    image.setCloudinaryPublicId("academic-items/8");
    when(selectAllAcademicItemImagesUseCase.selectAllByItemId(42)).thenReturn(List.of(image));

    new DeleteAcademicItemWithImagesUseCaseImpl(
            selectAllAcademicItemImagesUseCase, deleteAcademicItemUseCase, academicItemImageStorage)
        .deleteAcademicItem(42);

    verify(deleteAcademicItemUseCase).deleteAcademicItem(42);
    verify(academicItemImageStorage).deleteCloudinaryImages(List.of(image));
  }
}
