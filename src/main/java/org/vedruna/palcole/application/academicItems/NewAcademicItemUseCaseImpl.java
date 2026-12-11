package org.vedruna.palcole.application.academicItems;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.vedruna.palcole.domain.model.AcademicItem;
import org.vedruna.palcole.domain.model.enums.ListingType;
import org.vedruna.palcole.domain.model.enums.SaleStatus;
import org.vedruna.palcole.domain.ports.inbound.academicItems.NewAcademicItemUseCase;
import org.vedruna.palcole.domain.ports.outbound.AcademicItemStorage;

/**
 * Implementación del caso de uso {@link NewAcademicItemUseCase}.
 *
 * <p>Servicio de aplicación que publica un nuevo artículo académico. Antes de delegar la inserción
 * en el puerto de salida {@link AcademicItemStorage}, normaliza los campos opcionales y fija el
 * estado inicial del artículo.
 *
 * <p>Reglas de negocio aplicadas:
 *
 * <ul>
 *   <li>Si no se indica precio, se asigna {@link BigDecimal#ZERO}.
 *   <li>Si no se indica tipo de publicación, se asume {@link ListingType#VENTA}.
 *   <li>Todo artículo nuevo se marca como {@link SaleStatus#DISPONIBLE}.
 *   <li>La fecha de publicación se establece al instante actual.
 * </ul>
 */
public class NewAcademicItemUseCaseImpl implements NewAcademicItemUseCase {

  /** Puerto de salida para la persistencia de artículos académicos. */
  private final AcademicItemStorage academicItemStorage;

  /**
   * Construye la implementación del caso de uso.
   *
   * @param academicItemStorage puerto de salida para la persistencia de artículos académicos
   */
  public NewAcademicItemUseCaseImpl(AcademicItemStorage academicItemStorage) {
    this.academicItemStorage = academicItemStorage;
  }

  /**
   * {@inheritDoc}
   *
   * <p>Aplica los valores por defecto descritos en la clase, sobrescribe el estado y la fecha de
   * publicación recibidos y persiste el artículo.
   *
   * @param newAcademicItem datos del artículo a crear
   * @return el artículo persistido
   */
  @Override
  public AcademicItem newAcademicItem(AcademicItem newAcademicItem) {
    if (newAcademicItem.getPrice() == null) {
      newAcademicItem.setPrice(BigDecimal.ZERO);
    }
    if (newAcademicItem.getListingType() == null) {
      newAcademicItem.setListingType(ListingType.VENTA);
    }
    newAcademicItem.setSaleStatus(SaleStatus.DISPONIBLE);
    newAcademicItem.setPublishedAt(LocalDateTime.now());
    return academicItemStorage.insertAcademicItem(newAcademicItem);
  }
}
