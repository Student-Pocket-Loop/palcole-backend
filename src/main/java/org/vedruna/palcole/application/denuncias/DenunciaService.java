package org.vedruna.palcole.application.denuncias;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.vedruna.palcole.domain.model.Denuncia;
import org.vedruna.palcole.domain.model.enums.EstadoDenuncia;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;
import org.vedruna.palcole.domain.ports.outbound.DenunciaStorage;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.denuncias.ActualizarEstadoDenunciaDTO;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.denuncias.CrearDenunciaDTO;
import org.vedruna.palcole.persistance.model.UserEntity;

@Service
public class DenunciaService {

  private final DenunciaStorage denunciaStorage;

  public DenunciaService(DenunciaStorage denunciaStorage) {
    this.denunciaStorage = denunciaStorage;
  }

  @Transactional
  public Denuncia crearDenuncia(CrearDenunciaDTO request) {
    Integer denuncianteId = obtenerUsuarioAutenticadoId();
    return denunciaStorage.crearDenuncia(
        request.motivo(), request.descripcion(), denuncianteId, request.articuloId());
  }

  @Transactional(readOnly = true)
  public PageModel<Denuncia> listarDenuncias(EstadoDenuncia estado, PageableModel pageableModel) {
    return denunciaStorage.listarDenuncias(estado, pageableModel);
  }

  @Transactional(readOnly = true)
  public Denuncia buscarPorId(Integer denunciaId) {
    return denunciaStorage.buscarPorId(denunciaId);
  }

  @Transactional
  public Denuncia actualizarEstado(Integer denunciaId, ActualizarEstadoDenunciaDTO request) {
    return denunciaStorage.actualizarEstado(
        denunciaId, request.estado(), request.notaAdministrador());
  }

  private Integer obtenerUsuarioAutenticadoId() {
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    if (authentication == null
        || !authentication.isAuthenticated()
        || !(authentication.getPrincipal() instanceof UserEntity usuario)) {
      throw new AccessDeniedException("Se requiere iniciar sesión para crear una denuncia.");
    }
    return usuario.getUserId();
  }
}
