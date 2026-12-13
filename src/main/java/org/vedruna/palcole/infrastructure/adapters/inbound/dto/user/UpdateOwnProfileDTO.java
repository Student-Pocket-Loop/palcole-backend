package org.vedruna.palcole.infrastructure.adapters.inbound.dto.user;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/** DTO de entrada con los datos editables del perfil propio de un usuario. */
@Schema(description = "Datos que un usuario puede modificar de su propio perfil")
@Data
public class UpdateOwnProfileDTO {

  /** Nombre que identifica a la cuenta al iniciar sesión. */
  @Schema(
      description = "Nombre de usuario único en la plataforma (máximo 100 caracteres)",
      example = "juan.perez",
      requiredMode = Schema.RequiredMode.REQUIRED)
  @NotBlank(message = "El nombre de usuario no puede estar vacio")
  @Size(max = 100, message = "El nombre de usuario no puede superar los 100 caracteres")
  String username;

  /** Dirección de correo asociada a la cuenta. */
  @Schema(
      description = "Correo electrónico válido del usuario (máximo 150 caracteres)",
      example = "juan.perez@vedruna.es",
      format = "email",
      requiredMode = Schema.RequiredMode.REQUIRED)
  @Email
  @NotBlank(message = "El email no puede estar vacio")
  @Size(max = 150, message = "El email no puede superar los 150 caracteres")
  String email;

  /** Contraseña que se utiliza para registrar o actualizar las credenciales. */
  @Schema(
      description =
          "Nueva contraseña. Si no se informa se conserva la contraseña actual (máximo 255 caracteres)",
      example = "P@ssw0rdSegura2026",
      format = "password")
  @Size(max = 255, message = "La contraseña no puede superar los 255 caracteres")
  String password;
}
