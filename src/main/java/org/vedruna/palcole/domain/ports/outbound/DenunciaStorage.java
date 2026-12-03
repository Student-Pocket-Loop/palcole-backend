package org.vedruna.palcole.domain.ports.outbound;

import org.vedruna.palcole.domain.model.Denuncia;
import org.vedruna.palcole.domain.model.enums.EstadoDenuncia;
import org.vedruna.palcole.domain.model.enums.MotivoDenuncia;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;

public interface DenunciaStorage {

  Denuncia crearDenuncia(
      MotivoDenuncia motivo, String descripcion, Integer denuncianteId, Integer articuloId);

  PageModel<Denuncia> listarDenuncias(EstadoDenuncia estado, PageableModel pageableModel);

  Denuncia buscarPorId(Integer denunciaId);

  Denuncia actualizarEstado(Integer denunciaId, EstadoDenuncia estado, String notaAdministrador);
}
