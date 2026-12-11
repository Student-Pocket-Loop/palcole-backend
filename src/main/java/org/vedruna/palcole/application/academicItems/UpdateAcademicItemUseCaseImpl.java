package org.vedruna.palcole.application.academicItems;

import org.vedruna.palcole.domain.model.AcademicItem;
import org.vedruna.palcole.domain.ports.inbound.academicItems.UpdateAcademicItemUseCase;
import org.vedruna.palcole.domain.ports.outbound.AcademicItemStorage;

/**
 * Implementación del caso de uso {@link UpdateAcademicItemUseCase}.
 *
 * <p>Servicio de aplicación que actualiza un artículo académico existente. La validación de
 * propiedad y la persistencia se delegan en el puerto de salida {@link AcademicItemStorage}.
 */
public class UpdateAcademicItemUseCaseImpl implements UpdateAcademicItemUseCase {

  /** Puerto de salida para la persistencia de artículos académicos. */
  private final AcademicItemStorage academicItemStorage;

  /**
   * Construye la implementación del caso de uso.
   *
   * @param academicItemStorage puerto de salida para la persistencia de artículos académicos
   */
  public UpdateAcademicItemUseCaseImpl(AcademicItemStorage academicItemStorage) {
    this.academicItemStorage = academicItemStorage;
  }

  /**
   * {@inheritDoc}
   *
   * <p>Delega en {@link AcademicItemStorage#updateAcademicItem(Integer, AcademicItem)}.
   *
   * @param itemId identificador del artículo a actualizar
   * @param newAcademicItem datos nuevos del artículo
   * @return el artículo actualizado
   */
  @Override
  public AcademicItem updateAcademicItem(Integer itemId, AcademicItem newAcademicItem) {
    return academicItemStorage.updateAcademicItem(itemId, newAcademicItem);
  }
}
