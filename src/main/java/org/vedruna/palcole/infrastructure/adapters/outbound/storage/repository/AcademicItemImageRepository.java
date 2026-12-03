package org.vedruna.palcole.infrastructure.adapters.outbound.storage.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.AcademicItemImageEntity;

@Repository
public interface AcademicItemImageRepository
    extends JpaRepository<AcademicItemImageEntity, Integer> {

  List<AcademicItemImageEntity> findAllByAcademicItemItemIdOrderByPosition(Integer itemId);

  Optional<AcademicItemImageEntity> findByImageIdAndAcademicItemItemId(
      Integer imageId, Integer itemId);

  long countByAcademicItemItemId(Integer itemId);

  Optional<AcademicItemImageEntity> findTopByAcademicItem_ItemIdOrderByPositionDesc(Integer itemId);
}
