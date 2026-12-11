package org.vedruna.palcole.infrastructure.adapters.outbound.converter;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.vedruna.palcole.domain.model.Role;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;
import org.vedruna.palcole.infrastructure.adapters.util.PageableUtils;
import org.vedruna.palcole.persistance.model.RoleEntity;

/** Conversor MapStruct entre {@link RoleEntity} y el modelo de dominio {@link Role}. */
@Mapper(componentModel = "spring")
public interface RoleOutConverter {

  /**
   * Convierte una entidad de rol en su modelo de dominio.
   *
   * @param roleEntity entidad JPA del rol.
   * @return modelo de dominio {@link Role}.
   */
  @Mapping(source = "userId", target = "roleId")
  Role toDomain(RoleEntity roleEntity);

  /**
   * Convierte un modelo de dominio de rol en su entidad JPA.
   *
   * @param role modelo de dominio del rol.
   * @return entidad JPA {@link RoleEntity}.
   */
  @Mapping(source = "roleId", target = "userId")
  RoleEntity toEntity(Role role);

  /** Convierte el modelo de paginación del dominio al objeto Pageable de Spring Data. */
  public default Pageable toPageable(PageableModel pageableModel) {
    return PageableUtils.toPageable(pageableModel);
  }

  /** Convierte una página de entidades de usuario en una página de modelos de dominio. */
  public default PageModel<Role> toRolePageModel(Page<RoleEntity> page) {
    return new PageModel<>(
        page.getContent().stream().map(this::toDomain).toList(),
        page.getTotalElements(),
        page.getTotalPages(),
        page.getNumberOfElements(),
        page.getSize(),
        page.getNumber());
  }
}
