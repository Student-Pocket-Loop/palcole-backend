package org.vedruna.palcole.infrastructure.adapters.outbound.converter;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.vedruna.palcole.domain.model.enums.ListingType;

/** Tests unitarios de {@link ListingTypeConverter}, conversor JPA para el tipo de anuncio. */
class ListingTypeConverterTest {

  private final ListingTypeConverter listingTypeConverter = new ListingTypeConverter();

  /** Comprueba que {@code convertToDatabaseColumn} convierte los valores del enumerado a texto. */
  @Test
  @DisplayName("Test converter convertToDatabaseColumn Ok")
  void convertToDatabaseColumnOkTest() {

    // INPUT
    ListingType attributeInput = ListingType.values()[0];

    // ESPERADO
    String dbDataEsperado = attributeInput.name().toLowerCase();

    // EJECUCIÓN
    String res = listingTypeConverter.convertToDatabaseColumn(attributeInput);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertEquals(dbDataEsperado, res);
        });
  }

  /**
   * Comprueba que {@code convertToDatabaseColumn} devuelve {@code null} cuando el valor es nulo.
   */
  @Test
  @DisplayName("Test converter convertToDatabaseColumn Null")
  void convertToDatabaseColumnNullTest() {

    // INPUT
    ListingType attributeInput = null;

    // EJECUCIÓN
    String res = listingTypeConverter.convertToDatabaseColumn(attributeInput);

    // VALIDACIONES
    assertNull(res);
  }

  /**
   * Comprueba que {@code convertToEntityAttribute} convierte valores de texto válidos al enumerado.
   */
  @Test
  @DisplayName("Test converter convertToEntityAttribute Ok")
  void convertToEntityAttributeOkTest() {

    // INPUT
    ListingType enumEsperado = ListingType.values()[0];
    String dbDataInput = enumEsperado.name().toLowerCase();

    // EJECUCIÓN
    ListingType res = listingTypeConverter.convertToEntityAttribute(dbDataInput);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertEquals(enumEsperado, res);
        });
  }

  /**
   * Comprueba que {@code convertToEntityAttribute} devuelve {@code null} cuando el texto es nulo.
   */
  @Test
  @DisplayName("Test converter convertToEntityAttribute Null")
  void convertToEntityAttributeNullTest() {

    // INPUT
    String dbDataInput = null;

    // EJECUCIÓN
    ListingType res = listingTypeConverter.convertToEntityAttribute(dbDataInput);

    // VALIDACIONES
    assertNull(res);
  }

  /** Comprueba que {@code convertToEntityAttribute} lanza excepción ante un valor desconocido. */
  @Test
  @DisplayName("Test converter convertToEntityAttribute Ko")
  void convertToEntityAttributeKoTest() {

    // INPUT
    String dbDataInput = "VALOR_INEXISTENTE";

    // EJECUCIÓN Y VALIDACIONES
    assertThrows(
        IllegalArgumentException.class,
        () -> listingTypeConverter.convertToEntityAttribute(dbDataInput));
  }
}
