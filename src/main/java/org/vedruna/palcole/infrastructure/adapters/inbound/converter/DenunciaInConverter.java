package org.vedruna.palcole.infrastructure.adapters.inbound.converter;

import java.util.List;
import org.mapstruct.Mapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.vedruna.palcole.domain.model.Denuncia;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.denuncias.DenunciaDTO;
import org.vedruna.palcole.infrastructure.adapters.util.PageableUtils;

@Mapper(componentModel = "spring")
public interface DenunciaInConverter {

  DenunciaDTO aDto(Denuncia denuncia);

  default PageableModel aModeloPaginacion(Pageable pageable) {
    return new PageableModel(
        pageable.getPageNumber(), pageable.getPageSize(), pageable.getSort().toString());
  }

  default Page<DenunciaDTO> aPaginaRespuestas(
      PageModel<Denuncia> pageModel, PageableModel pageableModel) {
    List<DenunciaDTO> denuncias = pageModel.getContent().stream().map(this::aDto).toList();
    PageRequest pageRequest =
        PageableUtils.toPageRequest(
            pageModel.getNumber(),
            pageModel.getSize(),
            pageableModel != null ? pageableModel.getSort() : null);
    return new PageImpl<>(denuncias, pageRequest, pageModel.getTotalElements());
  }
}
