package org.vedruna.palcole.infrastructure.adapters.outbound.converter;

import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.vedruna.palcole.domain.model.Denuncia;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.DenunciaEntity;
import org.vedruna.palcole.infrastructure.adapters.util.PageableUtils;

@Mapper(componentModel = "spring")
public interface DenunciaOutConverter {

  @Mapping(source = "denunciante.userId", target = "denuncianteId")
  @Mapping(source = "denunciante.username", target = "nombreDenunciante")
  @Mapping(source = "denunciante.email", target = "emailDenunciante")
  @Mapping(source = "articulo.itemId", target = "articuloId")
  @Mapping(source = "articulo.title", target = "tituloArticulo")
  @Mapping(source = "articulo.description", target = "descripcionArticulo")
  @Mapping(source = "articulo.student.userId", target = "propietarioArticuloId")
  Denuncia aDominio(DenunciaEntity entity);

  default Pageable aPaginacion(PageableModel pageableModel) {
    return PageableUtils.toPageable(pageableModel);
  }

  default PageModel<Denuncia> aPaginaDominio(Page<DenunciaEntity> page) {
    List<Denuncia> denuncias = page.getContent().stream().map(this::aDominio).toList();
    return new PageModel<>(
        denuncias,
        page.getTotalElements(),
        page.getTotalPages(),
        page.getNumberOfElements(),
        page.getSize(),
        page.getNumber());
  }
}
