package org.vedruna.palcole.application.academicItemImages;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.vedruna.palcole.domain.model.AcademicItem;
import org.vedruna.palcole.domain.model.AcademicItemImage;
import org.vedruna.palcole.domain.model.AcademicItemImageUpload;
import org.vedruna.palcole.domain.ports.inbound.academicItemImages.NewAcademicItemImageUseCase;
import org.vedruna.palcole.domain.ports.inbound.academicItems.DeleteAcademicItemUseCase;
import org.vedruna.palcole.domain.ports.inbound.academicItems.NewAcademicItemUseCase;

@ExtendWith(MockitoExtension.class)
class NewAcademicItemWithImagesUseCaseImplTest {

  @Mock private NewAcademicItemUseCase newAcademicItemUseCase;
  @Mock private NewAcademicItemImageUseCase newAcademicItemImageUseCase;
  @Mock private DeleteAcademicItemUseCase deleteAcademicItemUseCase;

  @Test
  void createsItemAndAssociatesImages() {
    AcademicItem item = new AcademicItem();
    AcademicItem createdItem = new AcademicItem();
    createdItem.setItemId(42);
    AcademicItemImageUpload imageUpload =
        new AcademicItemImageUpload(
            new byte[] {(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A}, "image/png");
    AcademicItemImage image = new AcademicItemImage();
    image.setImageId(9);
    image.setItemId(42);
    image.setPosition(0);
    when(newAcademicItemUseCase.newAcademicItem(item)).thenReturn(createdItem);
    when(newAcademicItemImageUseCase.newImages(42, List.of(imageUpload)))
        .thenReturn(List.of(image));

    AcademicItem result =
        new NewAcademicItemWithImagesUseCaseImpl(
                newAcademicItemUseCase, newAcademicItemImageUseCase, deleteAcademicItemUseCase)
            .newAcademicItem(item, List.of(imageUpload));

    assertEquals(List.of(image), result.getImages());
    verify(newAcademicItemImageUseCase).newImages(42, List.of(imageUpload));
    verify(deleteAcademicItemUseCase, never()).deleteAcademicItem(42);
  }

  @Test
  void removesItemWhenImageCreationFails() {
    AcademicItem item = new AcademicItem();
    AcademicItem createdItem = new AcademicItem();
    createdItem.setItemId(42);
    AcademicItemImageUpload imageUpload =
        new AcademicItemImageUpload(
            new byte[] {(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A}, "image/png");
    IllegalStateException imageFailure = new IllegalStateException("Cloudinary unavailable");
    when(newAcademicItemUseCase.newAcademicItem(item)).thenReturn(createdItem);
    when(newAcademicItemImageUseCase.newImages(42, List.of(imageUpload))).thenThrow(imageFailure);

    IllegalStateException result =
        assertThrows(
            IllegalStateException.class,
            () ->
                new NewAcademicItemWithImagesUseCaseImpl(
                        newAcademicItemUseCase,
                        newAcademicItemImageUseCase,
                        deleteAcademicItemUseCase)
                    .newAcademicItem(item, List.of(imageUpload)));

    assertEquals(imageFailure, result);
    verify(deleteAcademicItemUseCase).deleteAcademicItem(42);
  }

  @Test
  void rejectsMoreThanFiveImagesBeforeCreatingItem() {
    List<AcademicItemImageUpload> uploads =
        List.of(upload(), upload(), upload(), upload(), upload(), upload());

    assertThrows(
        IllegalArgumentException.class,
        () ->
            new NewAcademicItemWithImagesUseCaseImpl(
                    newAcademicItemUseCase, newAcademicItemImageUseCase, deleteAcademicItemUseCase)
                .newAcademicItem(new AcademicItem(), uploads));

    verify(newAcademicItemUseCase, never()).newAcademicItem(org.mockito.ArgumentMatchers.any());
  }

  private AcademicItemImageUpload upload() {
    return new AcademicItemImageUpload(
        new byte[] {(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A}, "image/png");
  }
}
