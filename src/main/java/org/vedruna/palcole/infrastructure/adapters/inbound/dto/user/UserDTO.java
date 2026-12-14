package org.vedruna.palcole.infrastructure.adapters.inbound.dto.user;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import lombok.Data;

/** DTO de salida con la representación completa de una cuenta de usuario en el sistema. */
@Schema(description = "Representación completa de una cuenta de usuario en el sistema")
@Data
public class UserDTO {

  /** Identificador de la cuenta vinculada al recurso. */
  @Schema(
      description = "Identificador único del usuario",
      example = "1",
      accessMode = Schema.AccessMode.READ_ONLY)
  Integer userId;

  /** Identificador del rol asignado a la cuenta. */
  @Schema(description = "Identificador del rol asignado al usuario", example = "2")
  Integer rolesRoleId;

  /** Nombre que identifica a la cuenta al iniciar sesión. */
  @Schema(description = "Nombre de usuario único", example = "juan.perez")
  String username;

  /** Dirección de correo asociada a la cuenta. */
  @Schema(
      description = "Correo electrónico registrado del usuario",
      example = "juan.perez@vedruna.es",
      format = "email")
  String email;

  /** Hash de las credenciales almacenadas para la cuenta. */
  @JsonIgnore
  @Schema(
      description = "Contraseña cifrada (hash) del usuario. Nunca se serializa en las respuestas.",
      example = "$2a$10$7EqJtq98hPqEX7fNZaFWoO...",
      format = "password",
      accessMode = Schema.AccessMode.WRITE_ONLY)
  String password;

  /** Centro educativo al que pertenece la cuenta. */
  @Schema(
      description = "Centro educativo al que pertenece el usuario",
      example = "Colegio Santa Joaquina de Vedruna")
  String educationalCenter;

  /** Fecha y hora de creación de la cuenta. */
  @Schema(
      description = "Fecha y hora de creación de la cuenta",
      example = "2026-09-01T10:30:00",
      accessMode = Schema.AccessMode.READ_ONLY)
  LocalDateTime createDate;

  /** Fecha y hora a partir de la cual la cuenta deja de estar vigente. */
  @Schema(
      description = "Fecha y hora de expiración de la cuenta (nulo si no expira)",
      example = "2027-09-01T23:59:59")
  LocalDateTime accountExpirationDate;

  /** Indica si la cuenta está bloqueada para iniciar sesión. */
  @Schema(description = "Indica si la cuenta está bloqueada por seguridad", example = "false")
  Boolean isLocked;

  /** Fecha y hora a partir de la cual caducan las credenciales. */
  @Schema(
      description = "Fecha y hora de expiración de las credenciales",
      example = "2027-03-01T23:59:59")
  LocalDateTime credentialsExpirationDate;

  /** Indica si la cuenta está habilitada para acceder al sistema. */
  @Schema(description = "Indica si la cuenta de usuario está activa y habilitada", example = "true")
  Boolean isEnabled;
}
