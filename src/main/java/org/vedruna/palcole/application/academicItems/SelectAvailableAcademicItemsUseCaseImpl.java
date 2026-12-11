package org.vedruna.palcole.application.academicItems;

import org.vedruna.palcole.domain.model.AcademicItem;
import org.vedruna.palcole.domain.modelutils.AcademicItemSearchCriteria;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;
import org.vedruna.palcole.domain.ports.inbound.academicItems.SelectAvailableAcademicItemsUseCase;
import org.vedruna.palcole.domain.ports.outbound.AcademicItemStorage;

/**
 * Implementación del caso de uso {@link SelectAvailableAcademicItemsUseCase}.
 *
 * <p>Servicio de aplicación que devuelve el catálogo paginado de artículos disponibles, aplicando
 * los filtros de búsqueda recibidos. El parámetro {@code excludedStudentId} permite excluir los
 * artículos publicados por un estudiante concreto, de modo que no vea sus propias publicaciones. La
 * consulta se delega en el puerto de salida {@link AcademicItemStorage}.
 */
public class SelectAvailableAcademicItemsUseCaseImpl
    implements SelectAvailableAcademicItemsUseCase {

  /** Puerto de salida para la persistencia de artículos académicos. */
  private final AcademicItemStorage academicItemStorage;

  /**
   * Construye la implementación del caso de uso.
   *
   * @param academicItemStorage puerto de salida para la persistencia de artículos académicos
   */
  public SelectAvailableAcademicItemsUseCaseImpl(AcademicItemStorage academicItemStorage) {
    this.academicItemStorage = academicItemStorage;
  }

  /**
   * {@inheritDoc}
   *
   * <p>Delega en {@link AcademicItemStorage#selectAvailableAcademicItems}.
   *
   * @param pageableModel parámetros de paginación solicitados
   * @param searchCriteria criterios de búsqueda y filtrado
   * @param excludedStudentId estudiante cuyos artículos deben excluirse; puede ser {@code null}
   * @return página de artículos disponibles
   */
  @Override
  public PageModel<AcademicItem> selectAvailableAcademicItems(
      PageableModel pageableModel,
      AcademicItemSearchCriteria searchCriteria,
      Integer excludedStudentId) {
    return academicItemStorage.selectAvailableAcademicItems(
        pageableModel, searchCriteria, excludedStudentId);
  }
}
