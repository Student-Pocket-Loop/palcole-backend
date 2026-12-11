package org.vedruna.palcole.infrastructure.adapters.outbound.storage.repository;

import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.stereotype.Repository;
import org.vedruna.palcole.domain.model.enums.SaleStatus;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.AcademicItemEntity;

/** Repositorio JPA para la gestión de entidades {@link AcademicItemEntity}. */
@Repository
public interface AcademicItemRepository
    extends JpaRepository<AcademicItemEntity, Integer>,
        JpaSpecificationExecutor<AcademicItemEntity> {

  /**
   * Obtiene un artículo académico bloqueando su fila para escritura pesimista.
   *
   * @param itemId identificador del artículo académico.
   * @return artículo encontrado, si existe.
   */
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  Optional<AcademicItemEntity> findAcademicItemForUpdateByItemId(Integer itemId);

  /**
   * Lista los artículos publicados por un estudiante excluyendo un estado de venta, ordenados por
   * fecha descendente.
   *
   * @param studentId identificador del estudiante propietario.
   * @param excludedStatus estado de venta que debe excluirse del resultado.
   * @return lista de artículos del estudiante ordenados del más reciente al más antiguo.
   */
  @EntityGraph(attributePaths = {"student", "category", "images"})
  List<AcademicItemEntity> findAllByStudent_UserIdAndSaleStatusNotOrderByPublishedAtDesc(
      Integer studentId, SaleStatus excludedStatus);
}
