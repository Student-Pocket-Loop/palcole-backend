package org.vedruna.palcole.infrastructure;

import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.vedruna.palcole.domain.exception.academicItemImages.AcademicItemImageNotFoundException;
import org.vedruna.palcole.domain.exception.academicItemImages.InvalidAcademicItemImageException;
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

/**
 * Adaptador de salida de las imágenes de artículos académicos. Implementa el puerto {@link
 * AcademicItemImageStorage} combinando la base de datos (metadatos y orden de las imágenes) con el
 * almacenamiento externo Cloudinary (binarios).
 *
 * <p>Reglas de negocio: cada artículo admite como máximo cinco imágenes; cada archivo debe pesar
 * como máximo 10 MB y ser JPEG, PNG o WebP con una firma binaria coherente con su tipo declarado.
 * Las operaciones que modifican imágenes invalidan la caché del artículo y los listados paginados,
 * incluido el de artículos disponibles. Ante fallos parciales se intenta limpiar de Cloudinary lo
 * ya subido para evitar recursos huérfanos.
 */
@Component
@AllArgsConstructor
@Slf4j
public class AcademicItemImageStorageImpl implements AcademicItemImageStorage {

  /** Número máximo de imágenes permitidas por artículo. */
  private static final int MAX_IMAGES_PER_ITEM = 5;

  /** Tamaño máximo permitido por imagen, en bytes (10 MB). */
  private static final int MAX_IMAGE_SIZE_BYTES = 10 * 1024 * 1024;

  /** Tipos MIME de imagen admitidos. */
  private static final List<String> SUPPORTED_CONTENT_TYPES =
      List.of("image/jpeg", "image/png", "image/webp");

  /** Repositorio JPA de imágenes de artículos académicos. */
  private final AcademicItemImageRepository academicItemImageRepository;

  /** Repositorio JPA de artículos académicos. */
  private final AcademicItemRepository academicItemRepository;

  /** Conversor entre entidades de imagen y modelos de dominio. */
  private final AcademicItemImageOutConverter academicItemImageOutConverter;

  /** Puerto de almacenamiento externo de imágenes (Cloudinary). */
  private final CloudinaryImageStorage cloudinaryImageStorage;

  /**
   * Sube una o varias imágenes asociadas a un artículo académico.
   *
   * <p>Bloquea el artículo de forma pesimista, valida el límite de cinco imágenes y el formato de
   * cada archivo, sube los binarios a Cloudinary y persiste las entidades con posiciones
   * consecutivas a partir de la última existente. Si se produce un error después de subir alguna
   * imagen, se eliminan de Cloudinary las ya subidas antes de propagar la excepción. Invalida las
   * cachés del artículo.
   *
   * @param itemId identificador del artículo
   * @param imageUploads imágenes a subir; si es {@code null} o está vacía no hace nada
   * @return lista de imágenes persistidas convertidas a dominio, en el orden de subida
   * @throws AcademicItemNotFoundException si el artículo no existe
   * @throws InvalidAcademicItemImageException si se supera el límite de imágenes o alguna no es
   *     válida
   */
  @Override
  @Transactional
  @Caching(
      evict = {
        @CacheEvict(value = "academicItems", key = "#itemId"),
        @CacheEvict(value = "academicItemsPage", allEntries = true),
        @CacheEvict(value = "academicItemsAvailablePage", allEntries = true)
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
    log.debug(
        "Solicitud de subida de {} imágenes para el artículo {}", imageUploads.size(), itemId);
    if (existingCount + imageUploads.size() > MAX_IMAGES_PER_ITEM) {
      throw new InvalidAcademicItemImageException("Un artículo puede tener como máximo 5 imágenes");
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

  /**
   * Recupera todas las imágenes de un artículo ordenadas por posición. La consulta es de solo
   * lectura.
   *
   * @param itemId identificador del artículo
   * @return lista de imágenes de dominio en orden de visualización
   * @throws AcademicItemNotFoundException si el artículo no existe
   */
  @Override
  @Transactional(readOnly = true)
  public List<AcademicItemImage> selectAllByItemId(Integer itemId) {
    requireItem(itemId);
    return academicItemImageRepository.findAllByAcademicItemItemIdOrderByPosition(itemId).stream()
        .map(academicItemImageOutConverter::toDomain)
        .toList();
  }

  /**
   * Busca una imagen concreta de un artículo. La consulta es de solo lectura.
   *
   * @param itemId identificador del artículo
   * @param imageId identificador de la imagen
   * @return la imagen de dominio encontrada
   * @throws AcademicItemNotFoundException si el artículo no existe
   * @throws AcademicItemImageNotFoundException si la imagen no existe o no pertenece al artículo
   */
  @Override
  @Transactional(readOnly = true)
  public AcademicItemImage findById(Integer itemId, Integer imageId) {
    requireItem(itemId);
    return academicItemImageOutConverter.toDomain(findImage(itemId, imageId));
  }

  /**
   * Reemplaza el binario de una imagen existente subiendo uno nuevo a Cloudinary.
   *
   * <p>Valida el nuevo archivo, sube la imagen, actualiza la entidad y, solo tras guardar
   * correctamente, elimina de Cloudinary la imagen anterior. Si la persistencia falla se elimina la
   * imagen recién subida y se propaga el error, añadiendo cualquier fallo de limpieza como
   * excepción suprimida. Invalida las cachés del artículo.
   *
   * @param itemId identificador del artículo
   * @param imageId identificador de la imagen a reemplazar
   * @param imageUpload nuevo archivo de imagen
   * @return la imagen actualizada convertida a dominio
   * @throws AcademicItemImageNotFoundException si la imagen no existe o no pertenece al artículo
   * @throws InvalidAcademicItemImageException si el archivo no es válido
   */
  @Override
  @Transactional
  @Caching(
      evict = {
        @CacheEvict(value = "academicItems", key = "#itemId"),
        @CacheEvict(value = "academicItemsPage", allEntries = true),
        @CacheEvict(value = "academicItemsAvailablePage", allEntries = true)
      })
  public AcademicItemImage updateImage(
      Integer itemId, Integer imageId, AcademicItemImageUpload imageUpload) {
    log.debug("Solicitud de sustitución de imagen {} del artículo {}", imageId, itemId);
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

  /**
   * Elimina una imagen de un artículo, borrando primero el binario de Cloudinary y después el
   * registro. Invalida las cachés del artículo.
   *
   * @param itemId identificador del artículo
   * @param imageId identificador de la imagen a eliminar
   * @throws AcademicItemImageNotFoundException si la imagen no existe o no pertenece al artículo
   */
  @Override
  @Transactional
  @Caching(
      evict = {
        @CacheEvict(value = "academicItems", key = "#itemId"),
        @CacheEvict(value = "academicItemsPage", allEntries = true),
        @CacheEvict(value = "academicItemsAvailablePage", allEntries = true)
      })
  public void deleteImage(Integer itemId, Integer imageId) {
    AcademicItemImageEntity imageEntity = findImage(itemId, imageId);
    deleteCloudinaryImage(imageEntity.getCloudinaryPublicId());
    log.debug("Imagen {} del artículo {} eliminada del almacenamiento", imageId, itemId);
    academicItemImageRepository.delete(imageEntity);
  }

  /**
   * Elimina de Cloudinary los binarios correspondientes a una lista de imágenes de dominio.
   *
   * @param images imágenes cuyos binarios se van a eliminar
   */
  @Override
  public void deleteCloudinaryImages(List<AcademicItemImage> images) {
    for (AcademicItemImage image : images) {
      deleteCloudinaryImage(image.getCloudinaryPublicId());
    }
  }

  /**
   * Comprueba que el artículo exista.
   *
   * @param itemId identificador del artículo
   * @throws AcademicItemNotFoundException si el artículo no existe
   */
  private void requireItem(Integer itemId) {
    if (!academicItemRepository.existsById(itemId)) {
      throw new AcademicItemNotFoundException(itemId);
    }
  }

  /**
   * Recupera la entidad JPA de una imagen asegurando que pertenece al artículo indicado.
   *
   * @param itemId identificador del artículo
   * @param imageId identificador de la imagen
   * @return la entidad de persistencia de la imagen
   * @throws AcademicItemImageNotFoundException si la imagen no existe o no pertenece al artículo
   */
  private AcademicItemImageEntity findImage(Integer itemId, Integer imageId) {
    return academicItemImageRepository
        .findByImageIdAndAcademicItemItemId(imageId, itemId)
        .orElseThrow(() -> new AcademicItemImageNotFoundException(imageId));
  }

  /**
   * Valida una subida de imagen: contenido no vacío, tamaño máximo y tipo MIME admitido con firma
   * binaria coherente.
   *
   * @param imageUpload archivo a validar
   * @throws InvalidAcademicItemImageException si el archivo está vacío, supera 10 MB o no es una
   *     imagen JPEG, PNG o WebP válida
   */
  private void validateUpload(AcademicItemImageUpload imageUpload) {
    if (imageUpload == null) {
      throw new InvalidAcademicItemImageException("El archivo de imagen está vacío");
    }
    byte[] content = imageUpload.getContent();
    if (content.length == 0) {
      throw new InvalidAcademicItemImageException("El archivo de imagen está vacío");
    }
    if (content.length > MAX_IMAGE_SIZE_BYTES) {
      throw new InvalidAcademicItemImageException("Cada imagen debe ocupar como máximo 10 MB");
    }
    if (!SUPPORTED_CONTENT_TYPES.contains(imageUpload.getContentType())
        || !hasMatchingSignature(content, imageUpload.getContentType())) {
      throw new InvalidAcademicItemImageException(
          "Solo se permiten imágenes JPEG, PNG o WebP válidas");
    }
  }

  /**
   * Elimina de Cloudinary una imagen si su identificador público no es nulo.
   *
   * @param cloudinaryPublicId identificador público de la imagen en Cloudinary
   */
  private void deleteCloudinaryImage(String cloudinaryPublicId) {
    if (cloudinaryPublicId != null) {
      cloudinaryImageStorage.delete(cloudinaryPublicId);
    }
  }

  /**
   * Comprueba que los primeros bytes del contenido coincidan con la firma binaria esperada para el
   * tipo MIME indicado.
   *
   * @param content contenido binario de la imagen
   * @param contentType tipo MIME declarado
   * @return {@code true} si la firma corresponde a JPEG, PNG o WebP según el tipo
   */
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

  /**
   * Intenta eliminar de Cloudinary todas las imágenes ya subidas cuando falla la operación
   * principal. Los errores de limpieza se añaden como excepciones suprimidas a la original.
   *
   * @param uploadedImages imágenes ya subidas que deben limpiarse
   * @param originalException excepción original que se va a propagar
   */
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
