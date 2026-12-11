package org.vedruna.palcole.controller.dto.authdto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO de entrada con los datos necesarios para registrar una nueva cuenta de usuario.
 *
 * <p>Los campos {@code username} y {@code password} son obligatorios y el correo electrónico debe
 * tener un formato válido. Lombok proporciona constructor sin argumentos, constructor completo,
 * builder, getters y setters.
 */
@Schema(description = "Datos necesarios para registrar una nueva cuenta de usuario")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RegisterRequestDto {

  /** Nombre de usuario único para iniciar sesión. */
  @Schema(
      description = "Nombre de usuario único para iniciar sesión",
      example = "nuevo.usuario",
      requiredMode = Schema.RequiredMode.REQUIRED)
  @NotBlank
  String username;

  /** Contraseña segura para la cuenta; se almacenará codificada con BCrypt. */
  @Schema(
      description = "Contraseña segura para la cuenta",
      example = "Password123!",
      requiredMode = Schema.RequiredMode.REQUIRED)
  @NotBlank
  String password;

  /** Correo electrónico válido del usuario. */
  @Schema(
      description = "Correo electrónico válido del usuario",
      example = "nuevo.usuario@vedruna.es")
  @Email
  String email;
}
