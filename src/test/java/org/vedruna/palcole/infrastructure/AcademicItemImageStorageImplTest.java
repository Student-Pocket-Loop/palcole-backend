package org.vedruna.palcole.infrastructure;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.vedruna.palcole.domain.model.AcademicItemImage;
import org.vedruna.palcole.domain.model.AcademicItemImageUpload;
import org.vedruna.palcole.domain.ports.outbound.CloudinaryImageStorage;
import org.vedruna.palcole.infrastructure.adapters.outbound.converter.AcademicItemImageOutConverter;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.AcademicItemEntity;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.AcademicItemImageEntity;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.repository.AcademicItemImageRepository;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.repository.AcademicItemRepository;

/**
 * Tests unitarios de {@link AcademicItemImageStorageImpl}, adaptador de persistencia y
 * almacenamiento en Cloudinary de imágenes de artículos académicos.
 */
@ExtendWith(MockitoExtension.class)
class AcademicItemImageStorageImplTest {

  @Mock private AcademicItemImageRepository academicItemImageRepository;
  @Mock private AcademicItemRepository academicItemRepository;
  @Mock private CloudinaryImageStorage cloudinaryImageStorage;

  private AcademicItemImageStorageImpl academicItemImageStorage;

  /** Inicializa el conversor MapStruct y la instancia del adaptador antes de cada prueba. */
  @BeforeEach
  void setUp() {
    AcademicItemImageOutConverter converter =
        Mappers.getMapper(AcademicItemImageOutConverter.class);
    academicItemImageStorage =
        new AcademicItemImageStorageImpl(
            academicItemImageRepository, academicItemRepository, converter, cloudinaryImageStorage);
  }

  /** Comprueba que {@code insertImages} conserva el orden secuencial de las imágenes subidas. */
  @Test
  void insertImagesPreservesOrder() {
    AcademicItemEntity item = new AcademicItemEntity();
    item.setItemId(7);
    when(academicItemRepository.findAcademicItemForUpdateByItemId(7)).thenReturn(Optional.of(item));
    when(academicItemImageRepository.countByAcademicItemItemId(7)).thenReturn(0L);
    when(academicItemImageRepository.findTopByAcademicItem_ItemIdOrderByPositionDesc(7))
        .thenReturn(Optional.empty());
    when(cloudinaryImageStorage.upload(any(), any()))
        .thenAnswer(
            invocation -> {
              AcademicItemImage image = new AcademicItemImage();
              image.setCloudinaryPublicId("images/" + System.nanoTime());
              image.setImageUrl(
                  "https://res.cloudinary.com/test/image/upload/" + image.getCloudinaryPublicId());
              return image;
            });
    when(academicItemImageRepository.saveAllAndFlush(anyList()))
        .thenAnswer(
            invocation -> {
              List<AcademicItemImageEntity> entities = invocation.getArgument(0);
              entities.get(0).setImageId(1);
              entities.get(1).setImageId(2);
              return entities;
            });

    List<AcademicItemImage> images =
        academicItemImageStorage.insertImages(7, List.of(validPng(), validPng()));

    assertEquals(2, images.size());
    assertEquals(0, images.get(0).getPosition());
    assertEquals(1, images.get(1).getPosition());
  }

  /**
   * Comprueba que {@code insertImages} rechaza superar el límite de cinco imágenes por artículo.
   */
  @Test
  void insertImagesRejectsMoreThanFiveImages() {
    AcademicItemEntity item = new AcademicItemEntity();
    item.setItemId(7);
    when(academicItemRepository.findAcademicItemForUpdateByItemId(7)).thenReturn(Optional.of(item));
    when(academicItemImageRepository.countByAcademicItemItemId(7)).thenReturn(5L);

    assertThrows(
        IllegalArgumentException.class,
        () -> academicItemImageStorage.insertImages(7, List.of(validPng())));

    verify(cloudinaryImageStorage, never()).upload(any(), any());
    verify(academicItemImageRepository, never()).saveAllAndFlush(anyList());
  }

  /**
   * Comprueba que {@code insertImages} rechaza archivos cuyo contenido no coincide con el tipo MIME
   * declarado.
   */
  @Test
  void insertImagesRejectsSpoofedContentType() {
    AcademicItemEntity item = new AcademicItemEntity();
    item.setItemId(7);
    when(academicItemRepository.findAcademicItemForUpdateByItemId(7)).thenReturn(Optional.of(item));
    when(academicItemImageRepository.countByAcademicItemItemId(7)).thenReturn(0L);

    AcademicItemImageUpload invalidUpload =
        new AcademicItemImageUpload(new byte[] {1, 2, 3}, "image/png");

    assertThrows(
        IllegalArgumentException.class,
        () -> academicItemImageStorage.insertImages(7, Collections.singletonList(invalidUpload)));

    verify(cloudinaryImageStorage, never()).upload(any(), any());
  }

  /**
   * Comprueba que {@code insertImages} devuelve lista vacía ante entradas nulas o vacías y falla si
   * el artículo no existe.
   */
  @Test
  void insertImagesReturnsEmptyForNullOrEmptyUploadsAndRejectsMissingItem() {
    when(academicItemRepository.findAcademicItemForUpdateByItemId(7))
        .thenReturn(Optional.of(new AcademicItemEntity()));

    assertEquals(List.of(), academicItemImageStorage.insertImages(7, null));
    assertEquals(List.of(), academicItemImageStorage.insertImages(7, List.of()));
    assertThrows(RuntimeException.class, () -> academicItemImageStorage.insertImages(8, List.of()));

    verify(academicItemImageRepository, never()).countByAcademicItemItemId(7);
  }

  /**
   * Comprueba que {@code insertImages} rechaza archivos inválidos antes de subirlos a Cloudinary.
   */
  @Test
  void insertImagesRejectsInvalidFilesBeforeUploading() {
    when(academicItemRepository.findAcademicItemForUpdateByItemId(7))
        .thenReturn(Optional.of(new AcademicItemEntity()));
    when(academicItemImageRepository.countByAcademicItemItemId(7)).thenReturn(0L);

    List<AcademicItemImageUpload> invalidUploads = new ArrayList<>();
    invalidUploads.add(null);
    invalidUploads.add(new AcademicItemImageUpload(new byte[0], "image/png"));
    invalidUploads.add(new AcademicItemImageUpload(new byte[10 * 1024 * 1024 + 1], "image/png"));
    invalidUploads.add(new AcademicItemImageUpload(new byte[] {1}, "image/gif"));
    invalidUploads.add(new AcademicItemImageUpload(new byte[] {1, 2, 3}, "image/jpeg"));
    invalidUploads.add(new AcademicItemImageUpload(new byte[] {1, 2, 3}, "image/webp"));

    for (AcademicItemImageUpload invalidUpload : invalidUploads) {
      assertThrows(
          IllegalArgumentException.class,
          () -> academicItemImageStorage.insertImages(7, Collections.singletonList(invalidUpload)));
    }

    verify(cloudinaryImageStorage, never()).upload(any(), any());
  }

  /** Comprueba que {@code insertImages} acepta firmas válidas de archivos JPEG y WebP. */
  @Test
  void insertImagesAcceptsJpegAndWebpSignatures() {
    AcademicItemEntity item = new AcademicItemEntity();
    item.setItemId(7);
    when(academicItemRepository.findAcademicItemForUpdateByItemId(7)).thenReturn(Optional.of(item));
    when(academicItemImageRepository.countByAcademicItemItemId(7)).thenReturn(0L);
    when(academicItemImageRepository.findTopByAcademicItem_ItemIdOrderByPositionDesc(7))
        .thenReturn(Optional.empty());
    when(cloudinaryImageStorage.upload(any(), any()))
        .thenAnswer(invocation -> image("uploaded-" + invocation.getArgument(1).hashCode()));
    when(academicItemImageRepository.saveAllAndFlush(anyList()))
        .thenAnswer(invocation -> invocation.getArgument(0));

    AcademicItemImageUpload jpeg =
        new AcademicItemImageUpload(
            new byte[] {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF}, "image/jpeg");
    AcademicItemImageUpload webp =
        new AcademicItemImageUpload(
            new byte[] {0x52, 0x49, 0x46, 0x46, 0, 0, 0, 0, 0x57, 0x45, 0x42, 0x50}, "image/webp");

    assertEquals(2, academicItemImageStorage.insertImages(7, List.of(jpeg, webp)).size());
  }

  /**
   * Comprueba que {@code selectAllByItemId} y {@code findById} devuelven las imágenes mapeadas y
   * lanzan excepción cuando falta el artículo o la imagen.
   */
  @Test
  void selectAndFindImagesReturnMappedImagesAndReportMissingItemsOrImages() {
    AcademicItemEntity item = new AcademicItemEntity();
    item.setItemId(7);
    AcademicItemImageEntity entity = imageEntity(item, 3, 0, "image-3");
    when(academicItemRepository.existsById(7)).thenReturn(true);
    when(academicItemImageRepository.findAllByAcademicItemItemIdOrderByPosition(7))
        .thenReturn(List.of(entity));
    when(academicItemImageRepository.findByImageIdAndAcademicItemItemId(3, 7))
        .thenReturn(Optional.of(entity));
    when(academicItemRepository.existsById(8)).thenReturn(false);
    when(academicItemRepository.existsById(9)).thenReturn(true);
    when(academicItemImageRepository.findByImageIdAndAcademicItemItemId(99, 9))
        .thenReturn(Optional.empty());

    assertEquals(1, academicItemImageStorage.selectAllByItemId(7).size());
    assertEquals(3, academicItemImageStorage.findById(7, 3).getImageId());
    assertThrows(RuntimeException.class, () -> academicItemImageStorage.selectAllByItemId(8));
    assertThrows(RuntimeException.class, () -> academicItemImageStorage.findById(9, 99));
  }

  /**
   * Comprueba que {@code insertImages} intenta limpiar las imágenes subidas a Cloudinary si falla
   * el guardado en base de datos.
   */
  @Test
  void insertImagesCleansUpCloudinaryUploadsWhenSavingFails() {
    AcademicItemEntity item = new AcademicItemEntity();
    item.setItemId(7);
    when(academicItemRepository.findAcademicItemForUpdateByItemId(7)).thenReturn(Optional.of(item));
    when(academicItemImageRepository.countByAcademicItemItemId(7)).thenReturn(0L);
    when(academicItemImageRepository.findTopByAcademicItem_ItemIdOrderByPositionDesc(7))
        .thenReturn(Optional.of(imageEntity(item, 1, 2, "old-image")));
    when(cloudinaryImageStorage.upload(any(), any())).thenReturn(image("uploaded-image"));
    IllegalStateException saveFailure = new IllegalStateException("database failure");
    IllegalStateException cleanupFailure = new IllegalStateException("cleanup failure");
    when(academicItemImageRepository.saveAllAndFlush(anyList())).thenThrow(saveFailure);
    org.mockito.Mockito.doThrow(cleanupFailure)
        .when(cloudinaryImageStorage)
        .delete("uploaded-image");

    IllegalStateException thrown =
        assertThrows(
            IllegalStateException.class,
            () -> academicItemImageStorage.insertImages(7, List.of(validPng())));

    assertEquals(saveFailure, thrown);
    assertEquals(List.of(cleanupFailure), List.of(thrown.getSuppressed()));
  }

  /**
   * Comprueba que {@code updateImage} persiste la nueva imagen y elimina la anterior de Cloudinary.
   */
  @Test
  void updateImagePersistsReplacementThenDeletesPreviousCloudinaryImage() {
    AcademicItemEntity item = new AcademicItemEntity();
    item.setItemId(7);
    AcademicItemImageEntity entity = imageEntity(item, 3, 0, "previous-image");
    when(academicItemImageRepository.findByImageIdAndAcademicItemItemId(3, 7))
        .thenReturn(Optional.of(entity));
    when(cloudinaryImageStorage.upload(any(), any())).thenReturn(image("replacement-image"));
    when(academicItemImageRepository.saveAndFlush(entity)).thenReturn(entity);

    AcademicItemImage updated = academicItemImageStorage.updateImage(7, 3, validPng());

    assertEquals("replacement-image", updated.getCloudinaryPublicId());
    verify(cloudinaryImageStorage).delete("previous-image");
  }

  /**
   * Comprueba que {@code updateImage} limpia la imagen de reemplazo en Cloudinary si falla la
   * persistencia.
   */
  @Test
  void updateImageCleansUpReplacementWhenPersistenceFails() {
    AcademicItemEntity item = new AcademicItemEntity();
    item.setItemId(7);
    AcademicItemImageEntity entity = imageEntity(item, 3, 0, "previous-image");
    when(academicItemImageRepository.findByImageIdAndAcademicItemItemId(3, 7))
        .thenReturn(Optional.of(entity));
    when(cloudinaryImageStorage.upload(any(), any())).thenReturn(image("replacement-image"));
    IllegalStateException saveFailure = new IllegalStateException("database failure");
    IllegalStateException cleanupFailure = new IllegalStateException("cleanup failure");
    when(academicItemImageRepository.saveAndFlush(entity)).thenThrow(saveFailure);
    org.mockito.Mockito.doThrow(cleanupFailure)
        .when(cloudinaryImageStorage)
        .delete("replacement-image");

    IllegalStateException thrown =
        assertThrows(
            IllegalStateException.class,
            () -> academicItemImageStorage.updateImage(7, 3, validPng()));

    assertEquals(saveFailure, thrown);
    assertEquals(List.of(cleanupFailure), List.of(thrown.getSuppressed()));
    verify(cloudinaryImageStorage, never()).delete("previous-image");
  }

  /**
   * Comprueba que {@code deleteImage} y {@code deleteCloudinaryImages} omiten referencias nulas a
   * Cloudinary.
   */
  @Test
  void deleteImageAndBulkDeleteSkipMissingCloudinaryReferences() {
    AcademicItemEntity item = new AcademicItemEntity();
    item.setItemId(7);
    AcademicItemImageEntity entity = imageEntity(item, 3, 0, null);
    when(academicItemImageRepository.findByImageIdAndAcademicItemItemId(3, 7))
        .thenReturn(Optional.of(entity));
    AcademicItemImage withReference = image("cloudinary-image");
    AcademicItemImage withoutReference = image(null);

    academicItemImageStorage.deleteImage(7, 3);
    academicItemImageStorage.deleteCloudinaryImages(List.of(withReference, withoutReference));

    verify(academicItemImageRepository).delete(entity);
    verify(cloudinaryImageStorage).delete("cloudinary-image");
    verify(cloudinaryImageStorage, never()).delete(null);
  }

  /**
   * Comprueba que {@code deleteCloudinaryImages} se detiene si falla la eliminación en Cloudinary.
   */
  @Test
  void deleteCloudinaryImagesStopsWhenCloudinaryDeletionFails() {
    AcademicItemImage image = image("cloudinary-image");
    org.mockito.Mockito.doThrow(new IllegalStateException("delete failed"))
        .when(cloudinaryImageStorage)
        .delete("cloudinary-image");

    assertThrows(
        IllegalStateException.class,
        () -> academicItemImageStorage.deleteCloudinaryImages(List.of(image)));
  }

  /**
   * Crea una carga de imagen PNG válida para pruebas.
   *
   * @return objeto de carga con cabecera PNG válida
   */
  private AcademicItemImageUpload validPng() {
    return new AcademicItemImageUpload(
        new byte[] {(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A}, "image/png");
  }

  /**
   * Crea un modelo de dominio de imagen con el identificador público indicado.
   *
   * @param publicId identificador público en Cloudinary
   * @return imagen de dominio para pruebas
   */
  private AcademicItemImage image(String publicId) {
    AcademicItemImage image = new AcademicItemImage();
    image.setCloudinaryPublicId(publicId);
    image.setImageUrl(publicId == null ? null : "https://res.cloudinary.com/test/" + publicId);
    return image;
  }

  /**
   * Crea una entidad de imagen de artículo académico para pruebas.
   *
   * @param item entidad del artículo asociado
   * @param imageId identificador de la imagen
   * @param position posición de ordenación
   * @param publicId identificador público en Cloudinary
   * @return entidad de imagen configurada
   */
  private AcademicItemImageEntity imageEntity(
      AcademicItemEntity item, Integer imageId, Integer position, String publicId) {
    AcademicItemImageEntity entity = new AcademicItemImageEntity();
    entity.setAcademicItem(item);
    entity.setImageId(imageId);
    entity.setPosition(position);
    entity.setCloudinaryPublicId(publicId);
    entity.setImageUrl(publicId == null ? null : "https://res.cloudinary.com/test/" + publicId);
    return entity;
  }
}
