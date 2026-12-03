package org.vedruna.palcole.infrastructure.adapters.outbound.storage.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.vedruna.palcole.domain.model.enums.EstadoDenuncia;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.DenunciaEntity;

@Repository
public interface DenunciaRepository extends JpaRepository<DenunciaEntity, Integer> {

  boolean existsByDenunciante_UserIdAndArticulo_ItemId(Integer denuncianteId, Integer articuloId);

  Page<DenunciaEntity> findAllByEstado(EstadoDenuncia estado, Pageable pageable);
}
