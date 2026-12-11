package org.vedruna.palcole.controller.dto.authdto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO de entrada con las credenciales necesarias para iniciar sesión.
 *
 * <p>Ambos campos son obligatorios. Las credenciales se validan contra el proveedor de
 * autenticación y, si son correctas, se emiten los tokens JWT. Lombok proporciona constructor sin
 * argumentos, constructor completo, builder, getters y setters.
 */
@Schema(description = "Datos requeridos para iniciar sesión en la aplicación")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LoginRequestDto {

  /** Nombre de usuario registrado en la aplicación. */
  @Schema(
      description = "Nombre de usuario o correo electrónico registrado",
      example = "usuario.ejemplo",
      requiredMode = Schema.RequiredMode.REQUIRED)
  @NotBlank
  String username;

  /** Contraseña de la cuenta del usuario. */
  @Schema(
      description = "Contraseña de la cuenta del usuario",
      example = "Password123!",
      requiredMode = Schema.RequiredMode.REQUIRED)
  @NotBlank
  String password;
}
