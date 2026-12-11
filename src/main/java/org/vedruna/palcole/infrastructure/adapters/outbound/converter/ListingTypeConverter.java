package org.vedruna.palcole.infrastructure.adapters.outbound.converter;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import java.util.Locale;
import org.vedruna.palcole.domain.model.enums.ListingType;

/**
 * Convierte el enum de dominio ({@code NUEVO}) al valor en minúsculas que guarda la columna ENUM de
 * MySQL ({@code nuevo}) y viceversa.
 */
@Converter
public class ListingTypeConverter implements AttributeConverter<ListingType, String> {

  /**
   * Convierte el tipo de publicación en su representación en minúsculas para la base de datos.
   *
   * @param attribute valor del enum {@link ListingType} o {@code null}.
   * @return cadena en minúsculas o {@code null} si el atributo es {@code null}.
   */
  @Override
  public String convertToDatabaseColumn(ListingType attribute) {
    return attribute == null ? null : attribute.name().toLowerCase(Locale.ROOT);
  }

  /**
   * Convierte la cadena almacenada en la base de datos en el enum {@link ListingType}.
   *
   * @param dbData valor de la columna en base de datos o {@code null}.
   * @return enum {@link ListingType} correspondiente o {@code null} si {@code dbData} es {@code
   *     null}.
   */
  @Override
  public ListingType convertToEntityAttribute(String dbData) {
    return dbData == null ? null : ListingType.valueOf(dbData.toUpperCase(Locale.ROOT));
  }
}
