package org.vedruna.palcole.controller.dto.authdto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO de salida con los tokens generados tras una autenticación o una renovación correcta.
 *
 * <p>Los nombres de las propiedades se serializan en formato snake_case mediante {@link
 * JsonProperty}. Lombok genera constructor sin argumentos, constructor con los campos no
 * inicializados, builder, getters y setters; el campo {@code tokenType} se inicializa a {@code
 * Bearer} y no forma parte del constructor.
 */
@Schema(description = "Respuesta de autenticación con los tokens JWT generados")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AuthResponseDto {

  /** Tipo de esquema de autenticación; siempre {@code Bearer}. */
  @Schema(
      description = "Tipo de esquema de autenticación",
      example = "Bearer",
      accessMode = Schema.AccessMode.READ_ONLY)
  @JsonProperty("token_type")
  final String tokenType = "Bearer";

  /** Access Token JWT utilizado para autorizar peticiones a endpoints protegidos. */
  @Schema(
      description = "Token JWT de acceso para autorizar peticiones a endpoints protegidos",
      example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
  @JsonProperty("access_token")
  String accessToken;

  /** Tiempo de expiración del Access Token en segundos. */
  @Schema(description = "Tiempo de expiración del token de acceso en segundos", example = "3600")
  @JsonProperty("expires_in")
  Long expiresIn;

  /** Refresh Token utilizado para obtener un nuevo Access Token sin volver a iniciar sesión. */
  @Schema(
      description =
          "Token de refresco utilizado para obtener un nuevo access_token sin volver a iniciar sesión",
      example = "dGhpcyBpcyBhIHJlZnJlc2ggdG9rZW4gZXhhbXBsZQ==")
  @JsonProperty("refresh_token")
  String refreshToken;

  /** Permisos o alcance concedido al token. */
  @Schema(description = "Permisos o alcance concedido al token", example = "read write")
  @JsonProperty("scope")
  String scope;
}
