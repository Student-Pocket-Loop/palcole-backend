package org.vedruna.palcole.infrastructure.adapters.inbound.converter;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.vedruna.palcole.domain.model.User;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.user.AdminUpdateUserDTO;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.user.InsertUserDTO;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.user.UpdateOwnProfileDTO;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.user.UserDTO;
import org.vedruna.palcole.infrastructure.adapters.util.PageableUtils;

/**
 * Converter MapStruct del adaptador de entrada para el agregado de usuario.
 *
 * <p>Traduce entre los DTO de petición/respuesta de la API y el modelo de dominio {@link User}, y
 * adapta los tipos de paginación de Spring Data a los del dominio. Los campos que el servidor
 * calcula o protege (identificador, fechas de auditoría, estado de la cuenta) se ignoran de forma
 * explícita en las conversiones de entrada para que no puedan ser sobrescritos por el cliente.
 */
@Mapper(componentModel = "spring")
public interface UserInConverter {

  /**
   * Convierte un {@link UserDTO} completo en el modelo de dominio {@link User}.
   *
   * @param insertUserDto DTO de usuario de entrada
   * @return el usuario de dominio equivalente
   */
  User toDomain(UserDTO insertUserDto);

  /**
   * Convierte los datos de alta de un usuario en el modelo de dominio, ignorando el identificador,
   * las fechas de creación y expiración y los indicadores de bloqueo y habilitación, que gestiona
   * el servidor.
   *
   * @param insertUserDto datos de la nueva cuenta
   * @return el usuario de dominio preparado para persistirse
   */
  @Mapping(target = "userId", ignore = true)
  @Mapping(target = "createDate", ignore = true)
  @Mapping(target = "accountExpirationDate", ignore = true)
  @Mapping(target = "isLocked", ignore = true)
  @Mapping(target = "credentialsExpirationDate", ignore = true)
  @Mapping(target = "isEnabled", ignore = true)
  User toDomainInsert(InsertUserDTO insertUserDto);

  /**
   * Convierte los datos que un usuario puede editar de su propio perfil, ignorando rol, centro
   * educativo, identificador y campos de auditoría/estado, que no son modificables por esta vía.
   *
   * @param updateOwnProfileDTO datos editables del perfil propio
   * @return el usuario de dominio con los campos permitidos
   */
  @Mapping(target = "userId", ignore = true)
  @Mapping(target = "rolesRoleId", ignore = true)
  @Mapping(target = "educationalCenter", ignore = true)
  @Mapping(target = "createDate", ignore = true)
  @Mapping(target = "accountExpirationDate", ignore = true)
  @Mapping(target = "isLocked", ignore = true)
  @Mapping(target = "credentialsExpirationDate", ignore = true)
  @Mapping(target = "isEnabled", ignore = true)
  User toDomainOwnProfile(UpdateOwnProfileDTO updateOwnProfileDTO);

  /**
   * Convierte los datos de actualización administrativa, ignorando el identificador y las fechas de
   * creación y expiración, que no se modifican desde este flujo.
   *
   * @param adminUpdateUserDTO datos completos de la cuenta editados por un administrador
   * @return el usuario de dominio con los cambios a aplicar
   */
  @Mapping(target = "userId", ignore = true)
  @Mapping(target = "createDate", ignore = true)
  @Mapping(target = "accountExpirationDate", ignore = true)
  @Mapping(target = "credentialsExpirationDate", ignore = true)
  User toDomainAdminUpdate(AdminUpdateUserDTO adminUpdateUserDTO);

  /**
   * Convierte un modelo de dominio {@link User} en su DTO de respuesta.
   *
   * @param user usuario de dominio
   * @return el DTO que se expone a través de la API
   */
  UserDTO toDto(User user);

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
   * Convierte una página de usuarios del dominio en una {@link Page} de {@link UserDTO},
   * conservando la ordenación solicitada y el total de elementos.
   *
   * @param pageModel página de usuarios del dominio
   * @param pageableModel paginación original, puede ser {@code null}
   * @return la página de DTOs lista para serializarse
   */
  public default Page<UserDTO> toUsersPage(PageModel<User> pageModel, PageableModel pageableModel) {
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
