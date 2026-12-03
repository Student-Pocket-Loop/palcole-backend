package org.vedruna.palcole.infrastructure;

import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.vedruna.palcole.domain.exception.academicItemImages.AcademicItemImageNotFoundException;
import org.vedruna.palcole.domain.exception.academicItems.AcademicItemNotFoundException;
import org.vedruna.palcole.domain.model.AcademicItemImage;
import org.vedruna.palcole.domain.model.AcademicItemImageUpload;
import org.vedruna.palcole.domain.ports.outbound.AcademicItemImageStorage;
import org.vedruna.palcole.domain.ports.outbound.CloudinaryImageStorage;
import org.vedruna.palcole.infrastructure.adapters.outbound.converter.AcademicItemImageOutConverter;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.AcademicItemEntity;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.AcademicItemImageEntity;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.repository.AcademicItemImageRepository;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.repository.AcademicItemRepository;

@Component
@AllArgsConstructor
public class AcademicItemImageStorageImpl implements AcademicItemImageStorage {

  private static final int MAX_IMAGES_PER_ITEM = 5;
  private static final int MAX_IMAGE_SIZE_BYTES = 10 * 1024 * 1024;
  private static final List<String> SUPPORTED_CONTENT_TYPES =
      List.of("image/jpeg", "image/png", "image/webp");

  private final AcademicItemImageRepository academicItemImageRepository;
  private final AcademicItemRepository academicItemRepository;
  private final AcademicItemImageOutConverter academicItemImageOutConverter;
  private final CloudinaryImageStorage cloudinaryImageStorage;

  @Override
  @Transactional
  @Caching(
      evict = {
        @CacheEvict(value = "academicItems", key = "#itemId"),
        @CacheEvict(value = "academicItemsPage", allEntries = true)
      })
  public List<AcademicItemImage> insertImages(
      Integer itemId, List<AcademicItemImageUpload> imageUploads) {
    AcademicItemEntity academicItem =
        academicItemRepository
            .findAcademicItemForUpdateByItemId(itemId)
            .orElseThrow(() -> new AcademicItemNotFoundException(itemId));
    if (imageUploads == null || imageUploads.isEmpty()) {
      return List.of();
    }

    long existingCount = academicItemImageRepository.countByAcademicItemItemId(itemId);
    if (existingCount + imageUploads.size() > MAX_IMAGES_PER_ITEM) {
      throw new IllegalArgumentException("Un artículo puede tener como máximo 5 imágenes");
    }
    imageUploads.forEach(this::validateUpload);

    List<AcademicItemImage> uploadedImages = new ArrayList<>();
    List<AcademicItemImageEntity> imageEntities = new ArrayList<>();
    try {
      int position =
          academicItemImageRepository
                  .findTopByAcademicItem_ItemIdOrderByPositionDesc(itemId)
                  .map(AcademicItemImageEntity::getPosition)
                  .orElse(-1)
              + 1;
      for (AcademicItemImageUpload imageUpload : imageUploads) {
        AcademicItemImage uploadedImage = cloudinaryImageStorage.upload(itemId, imageUpload);
        uploadedImages.add(uploadedImage);

        AcademicItemImageEntity imageEntity = new AcademicItemImageEntity();
        imageEntity.setAcademicItem(academicItem);
        imageEntity.setCloudinaryPublicId(uploadedImage.getCloudinaryPublicId());
        imageEntity.setImageUrl(uploadedImage.getImageUrl());
        imageEntity.setPosition(position++);
        imageEntities.add(imageEntity);
      }

      return academicItemImageRepository.saveAllAndFlush(imageEntities).stream()
          .map(academicItemImageOutConverter::toDomain)
          .toList();
    } catch (RuntimeException exception) {
      deleteUploadedImages(uploadedImages, exception);
      throw exception;
    }
  }

  @Override
  @Transactional(readOnly = true)
  public List<AcademicItemImage> selectAllByItemId(Integer itemId) {
    requireItem(itemId);
    return academicItemImageRepository.findAllByAcademicItemItemIdOrderByPosition(itemId).stream()
        .map(academicItemImageOutConverter::toDomain)
        .toList();
  }

  @Override
  @Transactional(readOnly = true)
  public AcademicItemImage findById(Integer itemId, Integer imageId) {
    requireItem(itemId);
    return academicItemImageOutConverter.toDomain(findImage(itemId, imageId));
  }

  @Override
  @Transactional
  @Caching(
      evict = {
        @CacheEvict(value = "academicItems", key = "#itemId"),
        @CacheEvict(value = "academicItemsPage", allEntries = true)
      })
  public AcademicItemImage updateImage(
      Integer itemId, Integer imageId, AcademicItemImageUpload imageUpload) {
    validateUpload(imageUpload);
    AcademicItemImageEntity imageEntity = findImage(itemId, imageId);
    String previousPublicId = imageEntity.getCloudinaryPublicId();
    AcademicItemImage replacement = cloudinaryImageStorage.upload(itemId, imageUpload);
    imageEntity.setCloudinaryPublicId(replacement.getCloudinaryPublicId());
    imageEntity.setImageUrl(replacement.getImageUrl());

    try {
      AcademicItemImage updatedImage =
          academicItemImageOutConverter.toDomain(
              academicItemImageRepository.saveAndFlush(imageEntity));
      deleteCloudinaryImage(previousPublicId);
      return updatedImage;
    } catch (RuntimeException exception) {
      try {
        cloudinaryImageStorage.delete(replacement.getCloudinaryPublicId());
      } catch (RuntimeException cleanupException) {
        exception.addSuppressed(cleanupException);
      }
      throw exception;
    }
  }

  @Override
  @Transactional
  @Caching(
      evict = {
        @CacheEvict(value = "academicItems", key = "#itemId"),
        @CacheEvict(value = "academicItemsPage", allEntries = true)
      })
  public void deleteImage(Integer itemId, Integer imageId) {
    AcademicItemImageEntity imageEntity = findImage(itemId, imageId);
    deleteCloudinaryImage(imageEntity.getCloudinaryPublicId());
    academicItemImageRepository.delete(imageEntity);
  }

  @Override
  public void deleteCloudinaryImages(List<AcademicItemImage> images) {
    for (AcademicItemImage image : images) {
      deleteCloudinaryImage(image.getCloudinaryPublicId());
    }
  }

  private void requireItem(Integer itemId) {
    if (!academicItemRepository.existsById(itemId)) {
      throw new AcademicItemNotFoundException(itemId);
    }
  }

  private AcademicItemImageEntity findImage(Integer itemId, Integer imageId) {
    return academicItemImageRepository
        .findByImageIdAndAcademicItemItemId(imageId, itemId)
        .orElseThrow(() -> new AcademicItemImageNotFoundException(imageId));
  }

  private void validateUpload(AcademicItemImageUpload imageUpload) {
    if (imageUpload == null) {
      throw new IllegalArgumentException("El archivo de imagen está vacío");
    }
    byte[] content = imageUpload.getContent();
    if (content.length == 0) {
      throw new IllegalArgumentException("El archivo de imagen está vacío");
    }
    if (content.length > MAX_IMAGE_SIZE_BYTES) {
      throw new IllegalArgumentException("Cada imagen debe ocupar como máximo 10 MB");
    }
    if (!SUPPORTED_CONTENT_TYPES.contains(imageUpload.getContentType())
        || !hasMatchingSignature(content, imageUpload.getContentType())) {
      throw new IllegalArgumentException("Solo se permiten imágenes JPEG, PNG o WebP válidas");
    }
  }

  private void deleteCloudinaryImage(String cloudinaryPublicId) {
    if (cloudinaryPublicId != null) {
      cloudinaryImageStorage.delete(cloudinaryPublicId);
    }
  }

  private boolean hasMatchingSignature(byte[] content, String contentType) {
    if ("image/jpeg".equals(contentType)) {
      return content.length >= 3
          && (content[0] & 0xFF) == 0xFF
          && (content[1] & 0xFF) == 0xD8
          && (content[2] & 0xFF) == 0xFF;
    }
    if ("image/png".equals(contentType)) {
      return content.length >= 8
          && (content[0] & 0xFF) == 0x89
          && content[1] == 0x50
          && content[2] == 0x4E
          && content[3] == 0x47
          && content[4] == 0x0D
          && content[5] == 0x0A
          && content[6] == 0x1A
          && content[7] == 0x0A;
    }
    return content.length >= 12
        && content[0] == 0x52
        && content[1] == 0x49
        && content[2] == 0x46
        && content[3] == 0x46
        && content[8] == 0x57
        && content[9] == 0x45
        && content[10] == 0x42
        && content[11] == 0x50;
  }

  private void deleteUploadedImages(
      List<AcademicItemImage> uploadedImages, RuntimeException originalException) {
    for (AcademicItemImage image : uploadedImages) {
      try {
        cloudinaryImageStorage.delete(image.getCloudinaryPublicId());
      } catch (RuntimeException cleanupException) {
        originalException.addSuppressed(cleanupException);
      }
    }
  }
}
