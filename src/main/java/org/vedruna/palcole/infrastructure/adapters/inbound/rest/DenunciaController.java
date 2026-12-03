package org.vedruna.palcole.infrastructure.adapters.inbound.rest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.vedruna.palcole.application.denuncias.DenunciaService;
import org.vedruna.palcole.domain.model.enums.EstadoDenuncia;
import org.vedruna.palcole.domain.modelutils.PageableModel;
import org.vedruna.palcole.infrastructure.adapters.inbound.converter.DenunciaInConverter;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.denuncias.ActualizarEstadoDenunciaDTO;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.denuncias.CrearDenunciaDTO;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.denuncias.DenunciaDTO;

@Tag(name = "Denuncias", description = "Moderación de artículos académicos")
@SecurityRequirement(name = "bearerAuth")
@Validated
@RestController
@AllArgsConstructor
@RequestMapping("/api/v1/denuncias")
public class DenunciaController {

  private final DenunciaService denunciaService;
  private final DenunciaInConverter denunciaInConverter;

  @Operation(
      summary = "Crear una denuncia",
      description = "Un usuario autenticado puede denunciar un artículo una sola vez.")
  @ApiResponses({
    @ApiResponse(responseCode = "201", description = "Denuncia creada"),
    @ApiResponse(responseCode = "400", description = "Datos no válidos", content = @Content),
    @ApiResponse(responseCode = "403", description = "Se requiere el rol USER", content = @Content),
    @ApiResponse(responseCode = "404", description = "Artículo no encontrado", content = @Content),
    @ApiResponse(
        responseCode = "409",
        description = "El artículo ya fue denunciado",
        content = @Content)
  })
  @PostMapping
  @PreAuthorize("hasRole('USER')")
  public ResponseEntity<DenunciaDTO> crearDenuncia(@RequestBody @Valid CrearDenunciaDTO request) {
    DenunciaDTO respuesta = denunciaInConverter.aDto(denunciaService.crearDenuncia(request));
    return ResponseEntity.status(HttpStatus.CREATED).body(respuesta);
  }

  @Operation(
      summary = "Listar denuncias",
      description = "Devuelve denuncias paginadas, con filtro opcional por estado. Solo ADMIN.")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "Denuncias encontradas"),
    @ApiResponse(responseCode = "400", description = "Parámetros no válidos", content = @Content),
    @ApiResponse(responseCode = "403", description = "Se requiere el rol ADMIN", content = @Content)
  })
  @GetMapping
  @PreAuthorize("hasRole('ADMIN')")
  public ResponseEntity<Page<DenunciaDTO>> listarDenuncias(
      @RequestParam(required = false) EstadoDenuncia estado, @ParameterObject Pageable pageable) {
    PageableModel pageableModel = denunciaInConverter.aModeloPaginacion(pageable);
    return ResponseEntity.ok(
        denunciaInConverter.aPaginaRespuestas(
            denunciaService.listarDenuncias(estado, pageableModel), pageableModel));
  }

  @Operation(summary = "Consultar una denuncia", description = "Devuelve el detalle. Solo ADMIN.")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "Denuncia encontrada"),
    @ApiResponse(
        responseCode = "403",
        description = "Se requiere el rol ADMIN",
        content = @Content),
    @ApiResponse(responseCode = "404", description = "Denuncia no encontrada", content = @Content)
  })
  @GetMapping("/{denunciaId}")
  @PreAuthorize("hasRole('ADMIN')")
  public ResponseEntity<DenunciaDTO> obtenerDenuncia(@PathVariable Integer denunciaId) {
    return ResponseEntity.ok(denunciaInConverter.aDto(denunciaService.buscarPorId(denunciaId)));
  }

  @Operation(
      summary = "Actualizar el estado de una denuncia",
      description = "Permite cambiar el estado y añadir una nota administrativa. Solo ADMIN.")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "Estado actualizado"),
    @ApiResponse(responseCode = "400", description = "Datos no válidos", content = @Content),
    @ApiResponse(
        responseCode = "403",
        description = "Se requiere el rol ADMIN",
        content = @Content),
    @ApiResponse(responseCode = "404", description = "Denuncia no encontrada", content = @Content)
  })
  @PatchMapping("/{denunciaId}/estado")
  @PreAuthorize("hasRole('ADMIN')")
  public ResponseEntity<DenunciaDTO> actualizarEstado(
      @PathVariable Integer denunciaId, @RequestBody @Valid ActualizarEstadoDenunciaDTO request) {
    return ResponseEntity.ok(
        denunciaInConverter.aDto(denunciaService.actualizarEstado(denunciaId, request)));
  }
}
