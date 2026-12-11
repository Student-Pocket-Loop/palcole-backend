package org.vedruna.palcole.controller.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * DTO de salida con la información pública y el estado de la cuenta de un usuario.
 *
 * <p>Se utiliza en las respuestas de registro y de consulta del perfil. Lombok genera los getters,
 * setters y métodos de igualdad a partir de los campos declarados.
 */
@Schema(description = "Información pública y estado de la cuenta de un usuario")
@Data
public class UserDto {

  /** Identificador único del usuario, generado por la base de datos. */
  @Schema(
      description = "Identificador único del usuario",
      example = "1",
      accessMode = Schema.AccessMode.READ_ONLY)
  Integer userId;

  /** Nombre de usuario único utilizado para iniciar sesión. */
  @Schema(description = "Nombre de usuario único", example = "juan.perez")
  String username;

  /** Correo electrónico asociado a la cuenta. */
  @Schema(description = "Correo electrónico del usuario", example = "juan.perez@vedruna.es")
  String email;

  /** Fecha y hora de creación de la cuenta. */
  @Schema(
      description = "Fecha y hora de creación de la cuenta",
      example = "2026-11-23T18:30:00",
      accessMode = Schema.AccessMode.READ_ONLY)
  LocalDateTime createDate;

  /** Fecha y hora en la que expira la cuenta del usuario. */
  @Schema(
      description = "Fecha y hora en la que expira la cuenta del usuario",
      example = "2027-11-23T18:30:00")
  LocalDateTime accountExpirationDate;

  /** Indica si la cuenta está bloqueada. */
  @Schema(description = "Indica si la cuenta está bloqueada", example = "false")
  Boolean isLocked;

  /** Fecha y hora en la que expiran las credenciales (contraseña) del usuario. */
  @Schema(
      description = "Fecha y hora en la que expiran las credenciales (contraseña) del usuario",
      example = "2027-05-23T18:30:00")
  LocalDateTime credentialsExpirationDate;

  /** Indica si la cuenta del usuario está activa y habilitada. */
  @Schema(
      description = "Indica si la cuenta del usuario está activa y habilitada",
      example = "true")
  Boolean isEnabled;

  /** Nombre del rol asignado al usuario, por ejemplo {@code ROLE_USER}. */
  @Schema(description = "Nombre del rol asignado al usuario", example = "ROLE_USER")
  String userRolName;
}
