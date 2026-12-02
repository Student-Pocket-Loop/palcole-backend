package org.vedruna.palcole.infrastructure.adapters.outbound.storage.repository;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.stereotype.Repository;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.AcademicItemEntity;

@Repository
public interface AcademicItemRepository
    extends JpaRepository<AcademicItemEntity, Integer>,
        JpaSpecificationExecutor<AcademicItemEntity> {

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  Optional<AcademicItemEntity> findAcademicItemForUpdateByItemId(Integer itemId);
}
