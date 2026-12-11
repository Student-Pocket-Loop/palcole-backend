package org.vedruna.palcole.infrastructure.adapters.outbound.converter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.vedruna.palcole.domain.model.AcademicItemImage;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.AcademicItemEntity;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.AcademicItemImageEntity;

/**
 * Tests unitarios de {@link AcademicItemImageOutConverter}, conversor de salida para imágenes de
 * artículos académicos.
 */
class AcademicItemImageOutConverterTest {

  private final AcademicItemImageOutConverter converter =
      Mappers.getMapper(AcademicItemImageOutConverter.class);

  /**
   * Comprueba que {@code toDomain} convierte una entidad de imagen a dominio incluyendo el
   * identificador del artículo.
   */
  @Test
  void convertsImageEntityToDomainWithItemId() {
    AcademicItemEntity item = new AcademicItemEntity();
    item.setItemId(42);
    AcademicItemImageEntity entity = new AcademicItemImageEntity();
    entity.setImageId(8);
    entity.setAcademicItem(item);
    entity.setCloudinaryPublicId("palcole/academic-items/42/image-id");
    entity.setImageUrl("https://res.cloudinary.com/test/image/upload/image-id.png");
    entity.setPosition(2);

    AcademicItemImage image = converter.toDomain(entity);

    assertEquals(8, image.getImageId());
    assertEquals(42, image.getItemId());
    assertEquals("palcole/academic-items/42/image-id", image.getCloudinaryPublicId());
    assertEquals("https://res.cloudinary.com/test/image/upload/image-id.png", image.getImageUrl());
    assertEquals(2, image.getPosition());
  }

  /**
   * Comprueba que {@code toEntity} convierte una imagen de dominio a entidad sin asignar la
   * relación padre.
   */
  @Test
  void convertsImageDomainToEntityWithoutSettingParentRelation() {
    AcademicItemImage image = new AcademicItemImage();
    image.setImageId(8);
    image.setItemId(42);
    image.setCloudinaryPublicId("palcole/academic-items/42/image-id");
    image.setImageUrl("https://res.cloudinary.com/test/image/upload/image-id.png");
    image.setPosition(2);

    AcademicItemImageEntity entity = converter.toEntity(image);

    assertEquals(8, entity.getImageId());
    assertEquals("palcole/academic-items/42/image-id", entity.getCloudinaryPublicId());
    assertEquals("https://res.cloudinary.com/test/image/upload/image-id.png", entity.getImageUrl());
    assertEquals(2, entity.getPosition());
    assertNull(entity.getAcademicItem());
  }
}
