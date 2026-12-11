package org.vedruna.palcole.infrastructure.adapters.outbound.converter;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.vedruna.palcole.domain.model.User;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;
import org.vedruna.palcole.infrastructure.adapters.util.PageableUtils;
import org.vedruna.palcole.persistance.model.UserEntity;

/** Conversor MapStruct entre {@link UserEntity} y el modelo de dominio {@link User}. */
@Mapper(componentModel = "spring")
public interface UserOutConverter {

  /**
   * Convierte una entidad de usuario en su modelo de dominio.
   *
   * @param userEntity entidad JPA del usuario.
   * @return modelo de dominio {@link User}.
   */
  @Mapping(source = "userRol.userId", target = "rolesRoleId")
  User toDomain(UserEntity userEntity);

  /**
   * Convierte un modelo de dominio de usuario en su entidad JPA.
   *
   * @param user modelo de dominio del usuario.
   * @return entidad JPA {@link UserEntity}.
   */
  @Mapping(target = "userRol", ignore = true)
  @Mapping(target = "authorities", ignore = true)
  UserEntity toEntity(User user);

  /** Convierte el modelo de paginación del dominio al objeto Pageable de Spring Data. */
  public default Pageable toPageable(PageableModel pageableModel) {
    return PageableUtils.toPageable(pageableModel);
  }

  /** Convierte una página de entidades de usuario en una página de modelos de dominio. */
  public default PageModel<User> toUserPageModel(Page<UserEntity> page) {
    return new PageModel<>(
        page.getContent().stream().map(this::toDomain).toList(),
        page.getTotalElements(),
        page.getTotalPages(),
        page.getNumberOfElements(),
        page.getSize(),
        page.getNumber());
  }
}
