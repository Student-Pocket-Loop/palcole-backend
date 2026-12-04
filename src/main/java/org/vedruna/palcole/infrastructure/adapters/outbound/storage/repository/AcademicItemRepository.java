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

@Repository
public interface AcademicItemRepository
    extends JpaRepository<AcademicItemEntity, Integer>,
        JpaSpecificationExecutor<AcademicItemEntity> {

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  Optional<AcademicItemEntity> findAcademicItemForUpdateByItemId(Integer itemId);

  @EntityGraph(attributePaths = {"student", "category", "images"})
  List<AcademicItemEntity> findAllByStudent_UserIdAndSaleStatusNotOrderByPublishedAtDesc(
      Integer studentId, SaleStatus excludedStatus);
}
