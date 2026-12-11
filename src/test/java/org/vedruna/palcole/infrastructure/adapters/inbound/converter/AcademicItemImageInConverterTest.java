package org.vedruna.palcole.infrastructure.adapters.inbound.converter;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.vedruna.palcole.domain.model.AcademicItemImage;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.academicItemImages.AcademicItemImageDTO;

/**
 * Tests unitarios de {@link AcademicItemImageInConverter}, conversor de entrada para imágenes de
 * artículos académicos.
 */
class AcademicItemImageInConverterTest {

  private final AcademicItemImageInConverter converter =
      Mappers.getMapper(AcademicItemImageInConverter.class);

  /**
   * Comprueba que {@code toDto} convierte un modelo de dominio de imagen en su DTO correspondiente.
   */
  @Test
  void convertsImageDomainModelToDto() {
    AcademicItemImage image = new AcademicItemImage();
    image.setImageId(8);
    image.setItemId(42);
    image.setImageUrl("https://res.cloudinary.com/test/image/upload/book.png");
    image.setPosition(2);

    AcademicItemImageDTO dto = converter.toDto(image);

    assertEquals(8, dto.getImageId());
    assertEquals(42, dto.getItemId());
    assertEquals("https://res.cloudinary.com/test/image/upload/book.png", dto.getImageUrl());
    assertEquals(2, dto.getPosition());
  }
}
