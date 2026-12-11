package org.vedruna.palcole.infrastructure.adapters.inbound.rest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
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
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.vedruna.palcole.domain.modelutils.PageableModel;
import org.vedruna.palcole.domain.ports.inbound.favouriteitems.DeleteFavoriteItemUseCase;
import org.vedruna.palcole.domain.ports.inbound.favouriteitems.NewFavoriteItemUseCase;
import org.vedruna.palcole.domain.ports.inbound.favouriteitems.SelectAllFavoriteItemsUseCase;
import org.vedruna.palcole.domain.ports.inbound.favouriteitems.SelectFavoriteItemByIdUseCase;
import org.vedruna.palcole.infrastructure.adapters.inbound.converter.FavoriteItemInConverter;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.favouriteitem.FavoriteItemDTO;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.favouriteitem.InsertFavoriteItemDTO;

/**
 * Controlador REST para la gestión de artículos académicos marcados como favoritos.
 *
 * <p>Adaptador de entrada que expone los endpoints bajo {@code /api/v1/favorite-items} para listar,
 * añadir, consultar y eliminar artículos favoritos de un usuario.
 */
@Tag(
    name = "Favorite Items",
    description = "Gestión de artículos académicos marcados como favoritos por los usuarios")
@SecurityRequirement(name = "bearerAuth")
@CrossOrigin(origins = "http://localhost:4321")
@AllArgsConstructor
@Validated
@PreAuthorize("isAuthenticated()")
@RestController
@RequestMapping("/api/v1/favorite-items")
public class FavoriteItemController {

  private final NewFavoriteItemUseCase newFavoriteItemUseCase;
  private final DeleteFavoriteItemUseCase deleteFavoriteItemUseCase;
  private final SelectAllFavoriteItemsUseCase selectAllFavoriteItemsUseCase;
  private final SelectFavoriteItemByIdUseCase selectFavoriteItemByIdUseCase;
  private final FavoriteItemInConverter favoriteItemInConverter;

  /**
   * Lista de forma paginada todas las relaciones de artículos favoritos (solo administradores).
   *
   * @param pageable configuración de paginación y ordenación
   * @return respuesta 200 con la página de {@link FavoriteItemDTO}
   */
  @Operation(
      summary = "Listar todos los artículos favoritos (paginado)",
      description =
          "Devuelve una página con las relaciones de artículos académicos favoritos registradas. Requiere rol ADMIN.")
  @ApiResponses(
      value = {
        @ApiResponse(
            responseCode = "200",
            description = "Lista paginada de artículos favoritos recuperada correctamente"),
        @ApiResponse(
            responseCode = "400",
            description = "Parámetros de paginación u ordenación inválidos",
            content = @Content),
        @ApiResponse(
            responseCode = "401",
            description = "No autenticado (token JWT ausente o inválido)",
            content = @Content),
        @ApiResponse(
            responseCode = "403",
            description = "No autorizado (se requiere rol ADMIN)",
            content = @Content)
      })
  @PreAuthorize("hasRole('ADMIN')")
  @GetMapping("/")
  public ResponseEntity<Page<FavoriteItemDTO>> getAllFavoriteItems(
      @ParameterObject Pageable pageable) {
    PageableModel pageableModel = favoriteItemInConverter.toPageableModel(pageable);
    return ResponseEntity.ok(
        favoriteItemInConverter.toFavoriteItemsPage(
            selectAllFavoriteItemsUseCase.selectAllFavoriteItems(pageableModel), pageableModel));
  }

  /**
   * Marca un artículo académico como favorito para un usuario.
   *
   * @param insertFavoriteItemDTO identificadores validados del usuario y del artículo
   * @return respuesta 201 con el {@link FavoriteItemDTO} creado
   */
  @Operation(
      summary = "Añadir un artículo académico a favoritos",
      description =
          "Guarda un artículo académico como favorito para un usuario específico. Requiere rol ADMIN o ser el propio usuario.")
  @ApiResponses(
      value = {
        @ApiResponse(
            responseCode = "201",
            description = "Artículo añadido a favoritos exitosamente",
            content =
                @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = FavoriteItemDTO.class),
                    examples = {
                      @ExampleObject(
                          name = "Favorito guardado (Usuario Normal)",
                          summary = "Respuesta tras guardar artículo favorito con ROLE_USER",
                          value =
                              """
                              {
                                "userId": 2,
                                "itemId": 10
                              }
                              """),
                      @ExampleObject(
                          name = "Favorito guardado (Administrador)",
                          summary = "Respuesta tras guardar artículo favorito con ROLE_ADMIN",
                          value =
                              """
                              {
                                "userId": 1,
                                "itemId": 10
                              }
                              """)
                    })),
        @ApiResponse(
            responseCode = "400",
            description = "Datos de entrada inválidos o campos obligatorios ausentes",
            content = @Content),
        @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content),
        @ApiResponse(
            responseCode = "403",
            description = "No autorizado (requiere rol ADMIN o ser el usuario propietario)",
            content = @Content),
        @ApiResponse(
            responseCode = "409",
            description = "El artículo ya está marcado como favorito por este usuario",
            content = @Content)
      })
  @PreAuthorize("hasRole('ADMIN') or #insertFavoriteItemDTO.userId == principal.userId")
  @PostMapping("/")
  public ResponseEntity<FavoriteItemDTO> insertIntoFavoriteItem(
      @io.swagger.v3.oas.annotations.parameters.RequestBody(
              description = "Identificadores del usuario y del artículo académico a guardar",
              required = true,
              content =
                  @Content(
                      mediaType = "application/json",
                      schema = @Schema(implementation = InsertFavoriteItemDTO.class),
                      examples = {
                        @ExampleObject(
                            name = "Guardar Artículo Favorito (Usuario Normal)",
                            summary = "Asociar artículo 10 al usuario con ID 2",
                            value =
                                """
                                {
                                    "userId": 2,
                                    "itemId": 10
                                }
                                """),
                        @ExampleObject(
                            name = "Guardar Artículo Favorito (Admin)",
                            summary = "Asociar artículo 10 al administrador con ID 1",
                            value =
                                """
                                {
                                    "userId": 1,
                                    "itemId": 10
                                }
                                """)
                      }))
          @RequestBody
          @Valid
          InsertFavoriteItemDTO insertFavoriteItemDTO) {
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(
            favoriteItemInConverter.toDto(
                newFavoriteItemUseCase.newFavoriteItem(
                    favoriteItemInConverter.toDomainInsert(insertFavoriteItemDTO))));
  }

  /**
   * Recupera un artículo favorito concreto a partir del identificador de usuario y de artículo.
   *
   * @param userId identificador del usuario
   * @param itemId identificador del artículo académico
   * @return respuesta 200 con el {@link FavoriteItemDTO} encontrado
   */
  @Operation(
      summary = "Obtener un artículo favorito por usuario y artículo",
      description =
          "Busca y devuelve los detalles de un artículo favorito utilizando el ID del usuario y el ID del artículo. Requiere rol ADMIN o ser el propio usuario.")
  @ApiResponses(
      value = {
        @ApiResponse(
            responseCode = "200",
            description = "Artículo favorito encontrado",
            content =
                @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = FavoriteItemDTO.class),
                    examples = {
                      @ExampleObject(
                          name = "Detalle de Artículo Favorito",
                          summary = "Detalle de artículo favorito del usuario 2",
                          value =
                              """
                              {
                                "userId": 2,
                                "itemId": 10
                              }
                              """)
                    })),
        @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content),
        @ApiResponse(
            responseCode = "403",
            description = "No autorizado (requiere rol ADMIN o ser el usuario propietario)",
            content = @Content),
        @ApiResponse(
            responseCode = "404",
            description = "No existe ese artículo favorito para el usuario indicado",
            content = @Content)
      })
  @PreAuthorize("hasRole('ADMIN') or #userId == principal.userId")
  @GetMapping("/{userId}/{itemId}")
  public ResponseEntity<FavoriteItemDTO> getFavoriteItemById(
      @Parameter(description = "ID único del usuario", example = "2") @PathVariable Integer userId,
      @Parameter(description = "ID único del artículo académico", example = "10") @PathVariable
          Integer itemId) {
    return ResponseEntity.ok(
        favoriteItemInConverter.toDto(
            selectFavoriteItemByIdUseCase.selectFavoriteItemById(userId, itemId)));
  }

  /**
   * Elimina un artículo académico de la lista de favoritos de un usuario.
   *
   * @param userId identificador del usuario
   * @param itemId identificador del artículo académico
   * @return respuesta 204 sin contenido
   */
  @Operation(
      summary = "Eliminar un artículo académico de favoritos",
      description =
          "Elimina un artículo de la lista de favoritos de un usuario mediante sus respectivos IDs. Requiere rol ADMIN o ser el propio usuario.")
  @ApiResponses(
      value = {
        @ApiResponse(
            responseCode = "204",
            description = "Artículo eliminado de favoritos correctamente (sin contenido)",
            content = @Content),
        @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content),
        @ApiResponse(
            responseCode = "403",
            description = "No autorizado (requiere rol ADMIN o ser el usuario propietario)",
            content = @Content),
        @ApiResponse(
            responseCode = "404",
            description = "No existe ese artículo favorito para el usuario indicado",
            content = @Content)
      })
  @PreAuthorize("hasRole('ADMIN') or #userId == principal.userId")
  @DeleteMapping("/{userId}/{itemId}")
  public ResponseEntity<Void> deleteFavoriteItem(
      @Parameter(description = "ID único del usuario", example = "2") @PathVariable Integer userId,
      @Parameter(description = "ID único del artículo académico", example = "10") @PathVariable
          Integer itemId) {
    deleteFavoriteItemUseCase.deleteFavoriteItem(userId, itemId);
    return ResponseEntity.noContent().build();
  }
}
