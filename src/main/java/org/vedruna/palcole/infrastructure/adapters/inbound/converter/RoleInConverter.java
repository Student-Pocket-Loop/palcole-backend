package org.vedruna.palcole.infrastructure.adapters.inbound.converter;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.vedruna.palcole.domain.model.Role;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.role.InsertRoleDTO;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.role.RoleDTO;
import org.vedruna.palcole.infrastructure.adapters.util.PageableUtils;

/**
 * Converter MapStruct del adaptador de entrada para el agregado de rol.
 *
 * <p>Traduce entre los DTO de rol de la API y el modelo de dominio {@link Role}, además de adaptar
 * la paginación de Spring Data a la del dominio.
 */
@Mapper(componentModel = "spring")
public interface RoleInConverter {

  /**
   * Convierte un {@link RoleDTO} en el modelo de dominio {@link Role}.
   *
   * @param insertRoleDto DTO de rol de entrada
   * @return el rol de dominio equivalente
   */
  Role toDomain(RoleDTO insertRoleDto);

  /**
   * Convierte los datos de alta de un rol, ignorando el identificador que genera el servidor.
   *
   * @param insertRoleDTO datos del nuevo rol
   * @return el rol de dominio preparado para persistirse
   */
  @Mapping(target = "roleId", ignore = true)
  Role toDomainInsert(InsertRoleDTO insertRoleDTO);

  /**
   * Convierte un rol de dominio en su DTO de respuesta.
   *
   * @param role rol de dominio
   * @return el DTO que se expone a través de la API
   */
  RoleDTO toDto(Role role);

  /**
   * Adapta la paginación de Spring Data al modelo de paginación del dominio.
   *
   * @param pageable paginación recibida en la petición HTTP
   * @return el modelo de paginación del dominio
   */
  public default PageableModel toPageableModel(Pageable pageable) {
    return new PageableModel(
        pageable.getPageNumber(), pageable.getPageSize(), pageable.getSort().toString());
  }

  /**
   * Convierte una página de roles del dominio en una {@link Page} de {@link RoleDTO}, conservando
   * la ordenación y el total de elementos.
   *
   * @param pageModel página de roles del dominio
   * @param pageableModel paginación original, puede ser {@code null}
   * @return la página de DTOs lista para serializarse
   */
  public default Page<RoleDTO> toRolesPage(PageModel<Role> pageModel, PageableModel pageableModel) {
    PageRequest pr =
        PageableUtils.toPageRequest(
            pageModel.getNumber(),
            pageModel.getSize(),
            pageableModel != null ? pageableModel.getSort() : null);
    return new PageImpl<>(
        pageModel.getContent().stream().map(this::toDto).toList(),
        pr,
        pageModel.getTotalElements());
  }
}
