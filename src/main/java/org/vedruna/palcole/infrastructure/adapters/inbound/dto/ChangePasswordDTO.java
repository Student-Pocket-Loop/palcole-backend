package org.vedruna.palcole.infrastructure.adapters.inbound.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/** DTO de entrada con la contraseña actual y la nueva para el cambio de contraseña. */
@Schema(description = "Datos para cambiar la contraseña del usuario autenticado")
@Data
public class ChangePasswordDTO {

  /** Contraseña actual que se comprueba antes de cambiarla. */
  @Schema(
      description = "Contraseña actual",
      example = "Abcd1234",
      format = "password",
      requiredMode = Schema.RequiredMode.REQUIRED)
  @NotBlank(message = "La contraseña actual no puede estar vacia")
  String currentPassword;

  /** Nueva contraseña que sustituirá a la actual. */
  @Schema(
      description = "Nueva contraseña (8-255 caracteres)",
      example = "NuevaPass2026",
      format = "password",
      requiredMode = Schema.RequiredMode.REQUIRED)
  @NotBlank(message = "La nueva contraseña no puede estar vacia")
  @Size(min = 8, max = 255, message = "La nueva contraseña debe tener entre 8 y 255 caracteres")
  String newPassword;
}
