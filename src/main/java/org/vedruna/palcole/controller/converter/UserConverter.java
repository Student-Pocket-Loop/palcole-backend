package org.vedruna.palcole.controller.converter;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;
import org.vedruna.palcole.controller.dto.UserDto;
import org.vedruna.palcole.controller.dto.authdto.LoginRequestDto;
import org.vedruna.palcole.controller.dto.authdto.RegisterRequestDto;
import org.vedruna.palcole.persistance.model.UserEntity;

/**
 * Mapper de MapStruct entre los DTOs del controlador y la entidad JPA de usuario.
 *
 * <p>Se registra como componente de Spring ({@code componentModel = "spring"}) y forma parte de la
 * capa de adaptación de entrada, aislando al dominio de los objetos de transporte HTTP. La
 * implementación se genera en tiempo de compilación.
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface UserConverter {

  /**
   * Mapea un {@link UserEntity} a {@link UserDto} extrayendo el nombre del rol desde la relación.
   *
   * @param user entidad JPA del usuario a convertir.
   * @return DTO con la información pública del usuario.
   */
  @Mapping(source = "userRol.name", target = "userRolName")
  UserDto toDto(UserEntity user);

  /**
   * Convierte las credenciales de {@link LoginRequestDto} en un objeto {@link UserEntity}.
   *
   * @param request DTO con username y password.
   * @return entidad con las credenciales, usada como entrada al servicio de autenticación.
   */
  UserEntity loginToEntity(LoginRequestDto request);

  /**
   * Convierte los datos de registro de {@link RegisterRequestDto} en un objeto {@link UserEntity}.
   *
   * @param request DTO con username, password y email.
   * @return entidad con los datos del nuevo usuario.
   */
  UserEntity registerToEntity(RegisterRequestDto request);
}
