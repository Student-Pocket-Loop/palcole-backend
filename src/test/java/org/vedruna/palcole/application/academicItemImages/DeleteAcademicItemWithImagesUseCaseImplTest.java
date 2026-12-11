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

/**
 * Tests unitarios de {@link DeleteAcademicItemWithImagesUseCaseImpl}.
 *
 * <p>Cubren el borrado de un artículo junto con sus imágenes de Cloudinary, usando mocks de los
 * puertos entrantes colaboradores y del puerto de salida {@link AcademicItemImageStorage}.
 */
@ExtendWith(MockitoExtension.class)
class DeleteAcademicItemWithImagesUseCaseImplTest {

  /** Mock del caso de uso de consulta de imágenes de un artículo. */
  @Mock private SelectAllAcademicItemImagesUseCase selectAllAcademicItemImagesUseCase;

  /** Mock del caso de uso de borrado de artículos académicos. */
  @Mock private DeleteAcademicItemUseCase deleteAcademicItemUseCase;

  /** Mock del puerto de salida de borrado de imágenes en Cloudinary. */
  @Mock private AcademicItemImageStorage academicItemImageStorage;

  /**
   * Verifica que se borra el artículo y sus imágenes asociadas en Cloudinary.
   *
   * <p>Entrada: artículo 42 con una imagen cuyo identificador público es "academic-items/8". Se
   * comprueba que se borra el artículo y que se eliminan las imágenes devueltas por el caso de uso
   * de consulta.
   */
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
