package org.vedruna.palcole.application.academicItems;

import org.vedruna.palcole.domain.model.AcademicItem;
import org.vedruna.palcole.domain.ports.inbound.academicItems.SelectAcademicItemByIdUseCase;
import org.vedruna.palcole.domain.ports.outbound.AcademicItemStorage;

/**
 * Implementación del caso de uso {@link SelectAcademicItemByIdUseCase}.
 *
 * <p>Servicio de aplicación que recupera un artículo académico por su identificador delegando la
 * consulta en el puerto de salida {@link AcademicItemStorage}.
 */
public class SelectAcademicItemByIdUseCaseImpl implements SelectAcademicItemByIdUseCase {

  /** Puerto de salida para la persistencia de artículos académicos. */
  private final AcademicItemStorage academicItemStorage;

  /**
   * Construye la implementación del caso de uso.
   *
   * @param academicItemStorage puerto de salida para la persistencia de artículos académicos
   */
  public SelectAcademicItemByIdUseCaseImpl(AcademicItemStorage academicItemStorage) {
    this.academicItemStorage = academicItemStorage;
  }

  /**
   * {@inheritDoc}
   *
   * <p>Consulta el artículo mediante {@link AcademicItemStorage#findAcademicItemById(Integer)}.
   *
   * @param itemId identificador del artículo
   * @return el artículo encontrado
   */
  @Override
  public AcademicItem selectAcademicItemById(Integer itemId) {
    return academicItemStorage.findAcademicItemById(itemId);
  }
}
