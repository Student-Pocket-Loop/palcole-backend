package org.vedruna.palcole.application.academicItems;

import org.vedruna.palcole.domain.ports.inbound.academicItems.DeleteAcademicItemUseCase;
import org.vedruna.palcole.domain.ports.outbound.AcademicItemStorage;

/**
 * Implementación del caso de uso {@link DeleteAcademicItemUseCase}.
 *
 * <p>Servicio de aplicación que elimina un artículo académico. El borrado se delega en el puerto de
 * salida {@link AcademicItemStorage}, que gestiona las relaciones asociadas.
 */
public class DeleteAcademicItemUseCaseImpl implements DeleteAcademicItemUseCase {

  /** Puerto de salida para la persistencia de artículos académicos. */
  private final AcademicItemStorage academicItemStorage;

  /**
   * Construye la implementación del caso de uso.
   *
   * @param academicItemStorage puerto de salida para la persistencia de artículos académicos
   */
  public DeleteAcademicItemUseCaseImpl(AcademicItemStorage academicItemStorage) {
    this.academicItemStorage = academicItemStorage;
  }

  /**
   * {@inheritDoc}
   *
   * <p>Invoca {@link AcademicItemStorage#deleteAcademicItem(Integer)}.
   *
   * @param itemId identificador del artículo a eliminar
   */
  @Override
  public void deleteAcademicItem(Integer itemId) {
    academicItemStorage.deleteAcademicItem(itemId);
  }
}
