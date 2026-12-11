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

/**
 * Tests unitarios de {@link NewAcademicItemWithImagesUseCaseImpl}.
 *
 * <p>Cubren la creación de un artículo junto con sus imágenes, incluyendo la compensación (borrado
 * del artículo) si falla la subida y el límite máximo de imágenes. Los puertos entrantes
 * colaboradores se sustituyen por mocks de Mockito.
 */
@ExtendWith(MockitoExtension.class)
class NewAcademicItemWithImagesUseCaseImplTest {

  /** Mock del caso de uso de creación de artículos académicos. */
  @Mock private NewAcademicItemUseCase newAcademicItemUseCase;

  /** Mock del caso de uso de creación de imágenes de artículos. */
  @Mock private NewAcademicItemImageUseCase newAcademicItemImageUseCase;

  /** Mock del caso de uso de borrado de artículos, usado como compensación. */
  @Mock private DeleteAcademicItemUseCase deleteAcademicItemUseCase;

  /**
   * Verifica que se crea el artículo y se le asocian las imágenes subidas.
   *
   * <p>Entrada: artículo nuevo y una imagen PNG. El mock de creación devuelve el artículo con id 42
   * y el de imágenes devuelve la imagen asociada; se comprueba que el resultado contiene esa imagen
   * y que no se borra el artículo.
   */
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

  /**
   * Verifica que el artículo se borra si falla la creación de las imágenes.
   *
   * <p>Entrada: artículo nuevo y una imagen PNG; el caso de uso de imágenes lanza {@link
   * IllegalStateException} con el mensaje "Cloudinary unavailable". Se comprueba que la excepción
   * se propaga y que se elimina el artículo 42 como compensación.
   */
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

  /**
   * Verifica que se rechazan más de cinco imágenes antes de crear el artículo.
   *
   * <p>Entrada: seis imágenes PNG. Se espera {@link IllegalArgumentException} y que no se invoque
   * la creación del artículo.
   */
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

  /**
   * Crea una carga de imagen PNG de prueba.
   *
   * @return carga con la cabecera de un PNG y tipo MIME "image/png"
   */
  private AcademicItemImageUpload upload() {
    return new AcademicItemImageUpload(
        new byte[] {(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A}, "image/png");
  }
}
