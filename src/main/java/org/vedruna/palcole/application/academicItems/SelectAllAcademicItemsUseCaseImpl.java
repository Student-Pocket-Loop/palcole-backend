package org.vedruna.palcole.application.academicItems;

import org.vedruna.palcole.domain.model.AcademicItem;
import org.vedruna.palcole.domain.modelutils.AcademicItemSearchCriteria;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;
import org.vedruna.palcole.domain.ports.inbound.academicItems.SelectAllAcademicItemsUseCase;
import org.vedruna.palcole.domain.ports.outbound.AcademicItemStorage;

/**
 * Implementación del caso de uso {@link SelectAllAcademicItemsUseCase}.
 *
 * <p>Servicio de aplicación que devuelve el listado paginado de artículos académicos, sin filtrar
 * por disponibilidad y aplicando los criterios de búsqueda recibidos. La consulta se delega en el
 * puerto de salida {@link AcademicItemStorage}.
 */
public class SelectAllAcademicItemsUseCaseImpl implements SelectAllAcademicItemsUseCase {

  /** Puerto de salida para la persistencia de artículos académicos. */
  private final AcademicItemStorage academicItemStorage;

  /**
   * Construye la implementación del caso de uso.
   *
   * @param academicItemStorage puerto de salida para la persistencia de artículos académicos
   */
  public SelectAllAcademicItemsUseCaseImpl(AcademicItemStorage academicItemStorage) {
    this.academicItemStorage = academicItemStorage;
  }

  /**
   * {@inheritDoc}
   *
   * <p>Delega en {@link AcademicItemStorage#selectAllAcademicItems}.
   *
   * @param pageableModel parámetros de paginación solicitados
   * @param searchCriteria criterios de búsqueda y filtrado
   * @return página de artículos académicos
   */
  @Override
  public PageModel<AcademicItem> selectAllAcademicItems(
      PageableModel pageableModel, AcademicItemSearchCriteria searchCriteria) {
    return academicItemStorage.selectAllAcademicItems(pageableModel, searchCriteria);
  }
}
