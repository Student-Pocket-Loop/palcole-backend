package org.vedruna.palcole.infrastructure.adapters.inbound.dto.user;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * DTO de entrada con los datos completos que un administrador puede modificar en una cuenta de
 * usuario.
 */
@Schema(description = "Datos completos que un administrador puede modificar de una cuenta")
@Data
public class AdminUpdateUserDTO {

  @Schema(
      description = "Nombre de usuario único en la plataforma (máximo 100 caracteres)",
      example = "juan.perez",
      requiredMode = Schema.RequiredMode.REQUIRED)
  @NotBlank(message = "El nombre de usuario no puede estar vacio")
  @Size(max = 100, message = "El nombre de usuario no puede superar los 100 caracteres")
  String username;

  @Schema(
      description = "Correo electrónico válido del usuario (máximo 150 caracteres)",
      example = "juan.perez@vedruna.es",
      format = "email",
      requiredMode = Schema.RequiredMode.REQUIRED)
  @Email
  @NotBlank(message = "El email no puede estar vacio")
  @Size(max = 150, message = "El email no puede superar los 150 caracteres")
  String email;

  @Schema(
      description = "Identificador del rol asignado al usuario",
      example = "2",
      requiredMode = Schema.RequiredMode.REQUIRED)
  @NotNull(message = "El rol es obligatorio")
  @Min(value = 1, message = "El identificador del rol debe ser mayor que cero")
  Integer rolesRoleId;

  @Schema(
      description = "Centro educativo al que pertenece el usuario (máximo 150 caracteres)",
      example = "Santa Joaquina de Vedruna",
      requiredMode = Schema.RequiredMode.REQUIRED)
  @NotBlank(message = "El centro educativo no puede estar vacio")
  @Size(max = 150, message = "El centro educativo no puede superar los 150 caracteres")
  String educationalCenter;

  @Schema(
      description = "Indica si la cuenta de usuario está activa y habilitada",
      example = "true",
      requiredMode = Schema.RequiredMode.REQUIRED)
  @NotNull(message = "El estado de habilitación es obligatorio")
  Boolean isEnabled;

  @Schema(
      description = "Indica si la cuenta está bloqueada por seguridad",
      example = "false",
      requiredMode = Schema.RequiredMode.REQUIRED)
  @NotNull(message = "El estado de bloqueo es obligatorio")
  Boolean isLocked;

  @Schema(
      description =
          "Nueva contraseña. Si no se informa se conserva la contraseña actual (máximo 255 caracteres)",
      example = "P@ssw0rdSegura2026",
      format = "password")
  @Size(max = 255, message = "La contraseña no puede superar los 255 caracteres")
  String password;
}
