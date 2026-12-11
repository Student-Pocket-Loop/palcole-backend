package org.vedruna.palcole.infrastructure.adapters.inbound.rest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;
import org.vedruna.palcole.domain.model.AcademicItemImage;
import org.vedruna.palcole.domain.model.AcademicItemImageUpload;
import org.vedruna.palcole.domain.ports.inbound.academicItemImages.DeleteAcademicItemImageUseCase;
import org.vedruna.palcole.domain.ports.inbound.academicItemImages.NewAcademicItemImageUseCase;
import org.vedruna.palcole.domain.ports.inbound.academicItemImages.SelectAcademicItemImageByIdUseCase;
import org.vedruna.palcole.domain.ports.inbound.academicItemImages.SelectAllAcademicItemImagesUseCase;
import org.vedruna.palcole.domain.ports.inbound.academicItemImages.UpdateAcademicItemImageUseCase;
import org.vedruna.palcole.infrastructure.adapters.inbound.converter.AcademicItemImageInConverter;
import org.vedruna.palcole.infrastructure.adapters.inbound.converter.AcademicItemImageUploadConverter;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.academicItemImages.AcademicItemImageDTO;

/**
 * Tests unitarios de {@link AcademicItemImageController}, controlador REST para la gestión de
 * imágenes de artículos académicos.
 */
@ExtendWith(MockitoExtension.class)
class AcademicItemImageControllerTest {

  @Mock private NewAcademicItemImageUseCase newAcademicItemImageUseCase;
  @Mock private SelectAllAcademicItemImagesUseCase selectAllAcademicItemImagesUseCase;
  @Mock private SelectAcademicItemImageByIdUseCase selectAcademicItemImageByIdUseCase;
  @Mock private UpdateAcademicItemImageUseCase updateAcademicItemImageUseCase;
  @Mock private DeleteAcademicItemImageUseCase deleteAcademicItemImageUseCase;
  @Mock private AcademicItemImageInConverter academicItemImageInConverter;
  @Mock private AcademicItemImageUploadConverter academicItemImageUploadConverter;

  @InjectMocks private AcademicItemImageController academicItemImageController;

  /** Comprueba que {@code addImages} sube las imágenes y devuelve HTTP 201 con los DTOs creados. */
  @Test
  void addImagesReturnsCreatedImages() {
    Integer itemId = 12;
    MockMultipartFile file =
        new MockMultipartFile("images", "book.png", "image/png", new byte[] {1, 2, 3});
    AcademicItemImageUpload upload = new AcademicItemImageUpload(new byte[] {1, 2, 3}, "image/png");
    AcademicItemImage image = createImage(21, itemId);
    AcademicItemImageDTO dto = createDto(21, itemId);
    when(academicItemImageUploadConverter.toUpload(file)).thenReturn(upload);
    when(newAcademicItemImageUseCase.newImages(itemId, List.of(upload))).thenReturn(List.of(image));
    when(academicItemImageInConverter.toDto(image)).thenReturn(dto);

    ResponseEntity<List<AcademicItemImageDTO>> response =
        academicItemImageController.addImages(itemId, List.of(file));

    assertEquals(HttpStatus.CREATED, response.getStatusCode());
    assertEquals(List.of(dto), response.getBody());
    verify(newAcademicItemImageUseCase).newImages(itemId, List.of(upload));
  }

  /** Comprueba que {@code getImages} devuelve todas las imágenes asociadas al artículo. */
  @Test
  void getImagesReturnsAllImagesForItem() {
    Integer itemId = 12;
    AcademicItemImage image = createImage(21, itemId);
    AcademicItemImageDTO dto = createDto(21, itemId);
    when(selectAllAcademicItemImagesUseCase.selectAllByItemId(itemId)).thenReturn(List.of(image));
    when(academicItemImageInConverter.toDto(image)).thenReturn(dto);

    ResponseEntity<List<AcademicItemImageDTO>> response =
        academicItemImageController.getImages(itemId);

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertEquals(List.of(dto), response.getBody());
  }

  /** Comprueba que {@code getImage} devuelve la imagen solicitada del artículo. */
  @Test
  void getImageReturnsTheRequestedImage() {
    Integer itemId = 12;
    Integer imageId = 21;
    AcademicItemImage image = createImage(imageId, itemId);
    AcademicItemImageDTO dto = createDto(imageId, itemId);
    when(selectAcademicItemImageByIdUseCase.selectById(itemId, imageId)).thenReturn(image);
    when(academicItemImageInConverter.toDto(image)).thenReturn(dto);

    ResponseEntity<AcademicItemImageDTO> response =
        academicItemImageController.getImage(itemId, imageId);

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertEquals(dto, response.getBody());
  }

  /** Comprueba que {@code replaceImage} sustituye la imagen y devuelve el DTO actualizado. */
  @Test
  void replaceImageReturnsUpdatedImage() {
    Integer itemId = 12;
    Integer imageId = 21;
    MockMultipartFile file =
        new MockMultipartFile("image", "replacement.png", "image/png", new byte[] {4, 5, 6});
    AcademicItemImageUpload upload = new AcademicItemImageUpload(new byte[] {4, 5, 6}, "image/png");
    AcademicItemImage updatedImage = createImage(imageId, itemId);
    AcademicItemImageDTO dto = createDto(imageId, itemId);
    when(academicItemImageUploadConverter.toUpload(file)).thenReturn(upload);
    when(updateAcademicItemImageUseCase.updateImage(itemId, imageId, upload))
        .thenReturn(updatedImage);
    when(academicItemImageInConverter.toDto(updatedImage)).thenReturn(dto);

    ResponseEntity<AcademicItemImageDTO> response =
        academicItemImageController.replaceImage(itemId, imageId, file);

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertEquals(dto, response.getBody());
    verify(updateAcademicItemImageUseCase).updateImage(itemId, imageId, upload);
  }

  /** Comprueba que {@code deleteImage} elimina la imagen y devuelve HTTP 204. */
  @Test
  void deleteImageReturnsNoContent() {
    ResponseEntity<Void> response = academicItemImageController.deleteImage(12, 21);

    assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
    assertNull(response.getBody());
    verify(deleteAcademicItemImageUseCase).deleteImage(12, 21);
  }

  /**
   * Crea un modelo de dominio de imagen para pruebas.
   *
   * @param imageId identificador de la imagen
   * @param itemId identificador del artículo
   * @return imagen de dominio configurada
   */
  private AcademicItemImage createImage(Integer imageId, Integer itemId) {
    AcademicItemImage image = new AcademicItemImage();
    image.setImageId(imageId);
    image.setItemId(itemId);
    image.setImageUrl("https://res.cloudinary.com/test/image/upload/book.png");
    image.setPosition(0);
    return image;
  }

  /**
   * Crea un DTO de imagen para pruebas.
   *
   * @param imageId identificador de la imagen
   * @param itemId identificador del artículo
   * @return DTO de imagen configurado
   */
  private AcademicItemImageDTO createDto(Integer imageId, Integer itemId) {
    AcademicItemImageDTO dto = new AcademicItemImageDTO();
    dto.setImageId(imageId);
    dto.setItemId(itemId);
    dto.setImageUrl("https://res.cloudinary.com/test/image/upload/book.png");
    dto.setPosition(0);
    return dto;
  }
}
