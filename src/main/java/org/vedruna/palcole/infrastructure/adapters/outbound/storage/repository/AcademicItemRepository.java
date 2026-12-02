package org.vedruna.palcole.infrastructure.adapters.outbound.storage.repository;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.AcademicItemEntity;

@Repository
public interface AcademicItemRepository extends JpaRepository<AcademicItemEntity, Integer> {

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("select item from AcademicItemEntity item where item.itemId = :itemId")
  Optional<AcademicItemEntity> findByIdForUpdate(@Param("itemId") Integer itemId);
}
