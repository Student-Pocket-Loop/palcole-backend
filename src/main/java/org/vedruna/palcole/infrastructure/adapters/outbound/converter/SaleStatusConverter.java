package org.vedruna.palcole.infrastructure.adapters.outbound.converter;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import java.util.Locale;
import org.vedruna.palcole.domain.model.enums.SaleStatus;

/**
 * Convierte el enum de dominio ({@code NUEVO}) al valor en minúsculas que guarda la columna ENUM de
 * MySQL ({@code nuevo}) y viceversa.
 */
@Converter
public class SaleStatusConverter implements AttributeConverter<SaleStatus, String> {

  /**
   * Convierte el estado de venta en su representación en minúsculas para la base de datos.
   *
   * @param attribute valor del enum {@link SaleStatus} o {@code null}.
   * @return cadena en minúsculas o {@code null} si el atributo es {@code null}.
   */
  @Override
  public String convertToDatabaseColumn(SaleStatus attribute) {
    return attribute == null ? null : attribute.name().toLowerCase(Locale.ROOT);
  }

  /**
   * Convierte la cadena almacenada en la base de datos en el enum {@link SaleStatus}.
   *
   * @param dbData valor de la columna en base de datos o {@code null}.
   * @return enum {@link SaleStatus} correspondiente o {@code null} si {@code dbData} es {@code
   *     null}.
   */
  @Override
  public SaleStatus convertToEntityAttribute(String dbData) {
    return dbData == null ? null : SaleStatus.valueOf(dbData.toUpperCase(Locale.ROOT));
  }
}
