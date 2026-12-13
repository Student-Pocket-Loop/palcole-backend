package org.vedruna.palcole.infrastructure.adapters.inbound.rest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.vedruna.palcole.domain.model.PublicUserProfile;
import org.vedruna.palcole.domain.ports.inbound.user.SelectPublicUserProfileUseCase;
import org.vedruna.palcole.infrastructure.adapters.inbound.converter.AcademicItemInConverter;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.user.PublicUserProfileDTO;

/**
 * Controlador REST público para la consulta de perfiles de usuario.
 *
 * <p>Adaptador de entrada que expone el endpoint bajo {@code /api/v1/users/public} sin requerir
 * autenticación.
 */
@Tag(name = "Public Users", description = "Perfiles públicos de usuario")
@AllArgsConstructor
@Validated
@RestController
@RequestMapping("/api/v1/users/public")
public class PublicUserController {

  /** Caso de uso que obtiene la información pública del perfil. */
  private final SelectPublicUserProfileUseCase selectPublicUserProfileUseCase;

  /** Conversor entre los modelos de dominio y los DTO de artículos académicos. */
  private final AcademicItemInConverter academicItemInConverter;

  /**
   * Consulta el perfil público de un usuario junto con sus artículos académicos activos.
   *
   * @param userId identificador único del usuario
   * @return respuesta 200 con el {@link PublicUserProfileDTO} del usuario
   */
  @Operation(
      summary = "Consultar un perfil público",
      description =
          "Devuelve el nombre, centro educativo y artículos no entregados del usuario. No requiere autenticación.")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "Perfil público encontrado"),
    @ApiResponse(responseCode = "404", description = "Usuario no encontrado")
  })
  @GetMapping("/{userId}")
  public ResponseEntity<PublicUserProfileDTO> getPublicUserProfile(
      @Parameter(description = "ID del usuario", example = "1") @PathVariable Integer userId) {
    PublicUserProfile profile = selectPublicUserProfileUseCase.selectPublicUserProfile(userId);
    PublicUserProfileDTO response = new PublicUserProfileDTO();
    response.setUserId(profile.getUserId());
    response.setUsername(profile.getUsername());
    response.setEducationalCenter(profile.getEducationalCenter());
    response.setActiveItems(
        profile.getActiveItems().stream().map(academicItemInConverter::toDto).toList());
    return ResponseEntity.ok(response);
  }
}
