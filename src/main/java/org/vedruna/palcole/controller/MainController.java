package org.vedruna.palcole.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.vedruna.palcole.controller.dto.MainDto;

/**
 * Puerto de entrada HTTP con endpoints de prueba para validar los distintos niveles de acceso.
 *
 * <p>Expone un endpoint público, otro accesible para cualquier usuario autenticado y un tercero
 * restringido a administradores. Sirve como referencia del funcionamiento de la seguridad JWT, los
 * roles y la anotación {@code @PreAuthorize}. La implementación REST está en {@code
 * MainControllerImpl}.
 */
@Tag(name = "Main", description = "Endpoints de prueba de acceso público, privado y administrador")
@Validated
@RequestMapping("/api/v1/main")
public interface MainController {

  /**
   * Devuelve un mensaje de bienvenida desde la zona pública.
   *
   * <p>No requiere autenticación ni token JWT.
   *
   * @return respuesta con el mensaje público de bienvenida.
   */
  @Operation(
      summary = "Endpoint público",
      description = "Accesible por cualquier usuario sin necesidad de autenticación.")
  @ApiResponses(
      value = {
        @ApiResponse(
            responseCode = "200",
            description = "Respuesta pública obtenida correctamente",
            content =
                @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = MainDto.class),
                    examples = {
                      @ExampleObject(
                          name = "Acceso Público",
                          summary = "Respuesta sin token",
                          value =
                              """
                              {
                                "message": "Bienvenido a la zona pública de PalCole"
                              }
                              """)
                    }))
      })
  @SecurityRequirements() // Público: no requiere token en Swagger
  @GetMapping("/public")
  public ResponseEntity<MainDto> index();

  /**
   * Devuelve un mensaje desde la zona privada.
   *
   * <p>Requiere un Access Token JWT válido, independientemente de que el rol sea usuario o
   * administrador.
   *
   * @return respuesta con el mensaje de bienvenida a la zona privada.
   */
  @Operation(
      summary = "Endpoint privado (Usuarios autenticados)",
      description =
          "Accesible para cualquier usuario autenticado con token válido (ROLE_USER o ROLE_ADMIN).")
  @ApiResponses(
      value = {
        @ApiResponse(
            responseCode = "200",
            description = "Acceso concedido a usuario autenticado",
            content =
                @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = MainDto.class),
                    examples = {
                      @ExampleObject(
                          name = "Acceso Usuario Normal (manuel)",
                          summary = "Respuesta obtenida con token de ROLE_USER",
                          value =
                              """
                              {
                                "message": "Bienvenido a la zona privada, usuario autenticado"
                              }
                              """),
                      @ExampleObject(
                          name = "Acceso Administrador (joaquin)",
                          summary = "Respuesta obtenida con token de ROLE_ADMIN",
                          value =
                              """
                              {
                                "message": "Bienvenido a la zona privada, administrador"
                              }
                              """)
                    })),
        @ApiResponse(
            responseCode = "401",
            description = "Token JWT ausente, inválido o expirado",
            content = @Content)
      })
  @SecurityRequirement(name = "bearerAuth")
  @GetMapping("/private")
  public ResponseEntity<MainDto> privateIndex();

  /**
   * Devuelve un mensaje desde el panel de administración.
   *
   * <p>Requiere un Access Token válido y el rol {@code ROLE_ADMIN}; en caso contrario la petición
   * se rechaza con 403 Forbidden.
   *
   * @return respuesta con el mensaje de bienvenida al panel de administración.
   */
  @Operation(
      summary = "Endpoint protegido (Solo ADMIN)",
      description = "Restringido exclusivamente a usuarios con rol ROLE_ADMIN.")
  @ApiResponses(
      value = {
        @ApiResponse(
            responseCode = "200",
            description = "Acceso concedido al administrador",
            content =
                @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = MainDto.class),
                    examples = {
                      @ExampleObject(
                          name = "Acceso Administrador (joaquin)",
                          summary = "Respuesta exclusiva para ROLE_ADMIN",
                          value =
                              """
                              {
                                "message": "Bienvenido al panel de administración"
                              }
                              """)
                    })),
        @ApiResponse(
            responseCode = "401",
            description = "Token JWT ausente, inválido o expirado",
            content = @Content),
        @ApiResponse(
            responseCode = "403",
            description = "Acceso denegado: se requiere rol ROLE_ADMIN (ej. usuario manuel)",
            content = @Content)
      })
  @SecurityRequirement(name = "bearerAuth")
  @PreAuthorize("hasRole('ROLE_ADMIN')")
  @GetMapping("/admin")
  public ResponseEntity<MainDto> adminIndex();
}
