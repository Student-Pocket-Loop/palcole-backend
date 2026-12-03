package org.vedruna.palcole.infrastructure;

import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import org.vedruna.palcole.domain.exception.academicItems.AcademicItemNotFoundException;
import org.vedruna.palcole.domain.exception.denuncias.DenunciaConflictException;
import org.vedruna.palcole.domain.exception.denuncias.DenunciaNotFoundException;
import org.vedruna.palcole.domain.model.Denuncia;
import org.vedruna.palcole.domain.model.enums.EstadoDenuncia;
import org.vedruna.palcole.domain.model.enums.MotivoDenuncia;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;
import org.vedruna.palcole.domain.ports.outbound.DenunciaStorage;
import org.vedruna.palcole.infrastructure.adapters.outbound.converter.DenunciaOutConverter;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.AcademicItemEntity;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.DenunciaEntity;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.repository.AcademicItemRepository;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.repository.DenunciaRepository;
import org.vedruna.palcole.persistance.exception.UserNotFoundException;
import org.vedruna.palcole.persistance.model.UserEntity;
import org.vedruna.palcole.persistance.repository.UserRepository;

@Component
@AllArgsConstructor
public class DenunciaStorageImpl implements DenunciaStorage {

  private final DenunciaRepository denunciaRepository;
  private final AcademicItemRepository academicItemRepository;
  private final UserRepository userRepository;
  private final DenunciaOutConverter denunciaOutConverter;

  @Override
  public Denuncia crearDenuncia(
      MotivoDenuncia motivo, String descripcion, Integer denuncianteId, Integer articuloId) {
    if (denunciaRepository.existsByDenunciante_UserIdAndArticulo_ItemId(
        denuncianteId, articuloId)) {
      throw new DenunciaConflictException(articuloId);
    }

    UserEntity denunciante =
        userRepository
            .findById(denuncianteId)
            .orElseThrow(() -> new UserNotFoundException(denuncianteId));
    AcademicItemEntity articulo =
        academicItemRepository
            .findById(articuloId)
            .orElseThrow(() -> new AcademicItemNotFoundException(articuloId));

    DenunciaEntity entity = new DenunciaEntity();
    entity.setDenunciante(denunciante);
    entity.setArticulo(articulo);
    entity.setMotivo(motivo);
    entity.setDescripcion(descripcion);
    entity.setEstado(EstadoDenuncia.PENDIENTE);
    return denunciaOutConverter.aDominio(denunciaRepository.save(entity));
  }

  @Override
  public PageModel<Denuncia> listarDenuncias(EstadoDenuncia estado, PageableModel pageableModel) {
    Pageable pageable = denunciaOutConverter.aPaginacion(pageableModel);
    Page<DenunciaEntity> denuncias =
        estado == null
            ? denunciaRepository.findAll(pageable)
            : denunciaRepository.findAllByEstado(estado, pageable);
    return denunciaOutConverter.aPaginaDominio(denuncias);
  }

  @Override
  public Denuncia buscarPorId(Integer denunciaId) {
    return denunciaRepository
        .findById(denunciaId)
        .map(denunciaOutConverter::aDominio)
        .orElseThrow(() -> new DenunciaNotFoundException(denunciaId));
  }

  @Override
  public Denuncia actualizarEstado(
      Integer denunciaId, EstadoDenuncia estado, String notaAdministrador) {
    DenunciaEntity denuncia =
        denunciaRepository
            .findById(denunciaId)
            .orElseThrow(() -> new DenunciaNotFoundException(denunciaId));
    denuncia.setEstado(estado);
    if (notaAdministrador != null) {
      denuncia.setNotaAdministrador(notaAdministrador);
    }
    return denunciaOutConverter.aDominio(denunciaRepository.save(denuncia));
  }
}
