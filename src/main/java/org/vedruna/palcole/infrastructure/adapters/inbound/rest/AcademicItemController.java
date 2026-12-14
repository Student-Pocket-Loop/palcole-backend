package org.vedruna.palcole.infrastructure.adapters.inbound.rest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.AllArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.vedruna.palcole.domain.exception.academicItemImages.InvalidAcademicItemImageException;
import org.vedruna.palcole.domain.model.AcademicItemImageUpload;
import org.vedruna.palcole.domain.modelutils.AcademicItemSearchCriteria;
import org.vedruna.palcole.domain.modelutils.PageableModel;
import org.vedruna.palcole.domain.ports.inbound.academicItemImages.DeleteAcademicItemWithImagesUseCase;
import org.vedruna.palcole.domain.ports.inbound.academicItemImages.NewAcademicItemWithImagesUseCase;
import org.vedruna.palcole.domain.ports.inbound.academicItems.NewAcademicItemUseCase;
import org.vedruna.palcole.domain.ports.inbound.academicItems.SelectAcademicItemByIdUseCase;
import org.vedruna.palcole.domain.ports.inbound.academicItems.SelectAllAcademicItemsUseCase;
import org.vedruna.palcole.domain.ports.inbound.academicItems.SelectAvailableAcademicItemsUseCase;
import org.vedruna.palcole.domain.ports.inbound.academicItems.UpdateAcademicItemUseCase;
import org.vedruna.palcole.infrastructure.adapters.inbound.converter.AcademicItemImageUploadConverter;
import org.vedruna.palcole.infrastructure.adapters.inbound.converter.AcademicItemInConverter;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.academicItems.AcademicItemDTO;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.academicItems.InsertAcademicItemDTO;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.academicItems.UpdateAcademicItemDTO;
import org.vedruna.palcole.persistance.model.UserEntity;

/**
 * Controlador REST para la gestión de artículos académicos.
 *
 * <p>Adaptador de entrada de la arquitectura hexagonal que expone los endpoints bajo {@code
 * /api/v1/academic-items} para listar, explorar, publicar (con o sin imágenes), consultar,
 * actualizar y eliminar artículos académicos. Delega la lógica de negocio en los casos de uso del
 * dominio y realiza la conversión mediante {@link AcademicItemInConverter}.
 */
@Tag(
    name = "Academic Items",
    description = "Gestión de artículos académicos (libros, material escolar, apuntes, etc.)")
@CrossOrigin(origins = "http://localhost:4321")
@AllArgsConstructor
@Validated
@RestController
@RequestMapping("/api/v1/academic-items")
public class AcademicItemController {

  /** Caso de uso que crea artículos académicos. */
  private final NewAcademicItemUseCase newAcademicItemUseCase;

  /** Caso de uso que crea un artículo y adjunta sus imágenes. */
  private final NewAcademicItemWithImagesUseCase newAcademicItemWithImagesUseCase;

  /** Caso de uso que borra un artículo y limpia sus imágenes. */
  private final DeleteAcademicItemWithImagesUseCase deleteAcademicItemWithImagesUseCase;

  /** Caso de uso que lista artículos académicos. */
  private final SelectAllAcademicItemsUseCase selectAllAcademicItemsUseCase;

  /** Caso de uso que lista el catálogo disponible para el usuario. */
  private final SelectAvailableAcademicItemsUseCase selectAvailableAcademicItemsUseCase;

  /** Caso de uso que consulta artículos académicos por identificador. */
  private final SelectAcademicItemByIdUseCase selectAcademicItemByIdUseCase;

  /** Caso de uso que actualiza artículos académicos. */
  private final UpdateAcademicItemUseCase updateAcademicItemUseCase;

  /** Conversor entre los modelos de dominio y los DTO de artículos académicos. */
  private final AcademicItemInConverter academicItemInConverter;

  /** Conversor de archivos multipart al modelo de carga de imágenes. */
  private final AcademicItemImageUploadConverter academicItemImageUploadConverter;

  /**
   * Lista de forma paginada todos los artículos académicos aplicando filtros opcionales.
   *
   * @param pageable configuración de paginación y ordenación
   * @param searchCriteria criterios opcionales de filtrado por precio, estado o categoría
   * @return respuesta 200 con la página de {@link AcademicItemDTO}
   */
  @Operation(
      summary = "Listar todos los artículos académicos (paginado)",
      description =
          "Devuelve una página con los artículos académicos registrados. Permite paginación, ordenación y filtros opcionales por precio, estado de venta y categoría.")
  @ApiResponses(
      value = {
        @ApiResponse(
            responseCode = "200",
            description = "Lista paginada de artículos recuperada correctamente"),
        @ApiResponse(
            responseCode = "400",
            description = "Parámetros de paginación u ordenación inválidos",
            content = @Content)
      })
  @SecurityRequirements()
  @GetMapping("/")
  public ResponseEntity<Page<AcademicItemDTO>> getAllAcademicItems(
      @ParameterObject Pageable pageable,
      @ParameterObject AcademicItemSearchCriteria searchCriteria) {
    PageableModel pageableModel = academicItemInConverter.toPageableModel(pageable);
    return ResponseEntity.ok(
        academicItemInConverter.toAcademicItemsPage(
            selectAllAcademicItemsUseCase.selectAllAcademicItems(pageableModel, searchCriteria),
            pageableModel));
  }

  /**
   * Explora de forma paginada los artículos académicos disponibles en el catálogo.
   *
   * <p>Fuerza el estado {@code DISPONIBLE} y, si existe un usuario autenticado, excluye sus propios
   * artículos publicados.
   *
   * @param pageable configuración de paginación y ordenación
   * @param searchCriteria criterios opcionales de filtrado por precio o categoría
   * @param currentUser usuario autenticado opcional obtenido del contexto de seguridad
   * @return respuesta 200 con la página de {@link AcademicItemDTO} disponibles
   */
  @Operation(
      summary = "Explorar artículos académicos disponibles (paginado)",
      description =
          "Devuelve una página con los artículos académicos disponibles en el catálogo. Solo se incluyen artículos con saleStatus = DISPONIBLE; los estados RESERVADO y ENTREGADO se excluyen siempre. Si la petición incluye un JWT válido, también se excluyen los artículos publicados por el usuario autenticado. Los visitantes no autenticados obtienen todo el catálogo disponible. Permite paginación, ordenación y filtros opcionales por precio y categoría; el parámetro saleStatus se ignora porque este endpoint fuerza DISPONIBLE.")
  @ApiResponses(
      value = {
        @ApiResponse(
            responseCode = "200",
            description =
                "Lista paginada de artículos disponibles recuperada correctamente. El contenido depende del usuario autenticado, por lo que cada usuario puede recibir una página distinta."),
        @ApiResponse(
            responseCode = "400",
            description = "Parámetros de paginación u ordenación inválidos",
            content = @Content)
      })
  @SecurityRequirements()
  @GetMapping("/explore")
  public ResponseEntity<Page<AcademicItemDTO>> getExpecificAcademicItems(
      @ParameterObject Pageable pageable,
      @ParameterObject AcademicItemSearchCriteria searchCriteria,
      @Parameter(hidden = true) @AuthenticationPrincipal UserEntity currentUser) {
    PageableModel pageableModel = academicItemInConverter.toPageableModel(pageable);
    Integer currentUserId = currentUser != null ? currentUser.getUserId() : null;
    return ResponseEntity.ok(
        academicItemInConverter.toAcademicItemsPage(
            selectAvailableAcademicItemsUseCase.selectAvailableAcademicItems(
                pageableModel, searchCriteria, currentUserId),
            pageableModel));
  }

  /**
   * Publica un nuevo artículo académico a partir de un cuerpo JSON.
   *
   * @param insertAcademicItemDTO datos validados del nuevo artículo académico
   * @return respuesta 201 con el {@link AcademicItemDTO} creado
   */
  @Operation(
      summary = "Publicar un nuevo artículo académico",
      description =
          "Crea y registra un nuevo artículo académico asociado a un estudiante y categoría. Requiere rol USER o ADMIN.")
  @ApiResponses(
      value = {
        @ApiResponse(
            responseCode = "201",
            description = "Artículo académico creado exitosamente",
            content =
                @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = AcademicItemDTO.class),
                    examples = {
                      @ExampleObject(
                          name = "Libro creado (Usuario Normal)",
                          summary = "Respuesta tras publicar un libro con ROLE_USER",
                          value =
                              """
                              {
                                "itemId": 1,
                                "studentId": 1,
                                "categoryId": 1,
                                "title": "Libro de Programación",
                                "description": "Apenas usado",
                                "price": 12.50,
                                "itemCondition": "COMO_NUEVO",
                                "listingType": "VENTA",
                                "saleStatus": "DISPONIBLE",
                                "images": [
                                  {
                                    "imageId": 1,
                                    "itemId": 1,
                                    "imageUrl": "https://res.cloudinary.com/demo/image/upload/libro.jpg",
                                    "position": 0
                                  }
                                ]
                              }
                              """),
                      @ExampleObject(
                          name = "Material creado (Administrador)",
                          summary = "Respuesta tras publicar material con ROLE_ADMIN",
                          value =
                              """
                              {
                                "itemId": 2,
                                "studentId": 1,
                                "categoryId": 2,
                                "title": "Calculadora Científica Casio",
                                "description": "Donación del centro educativo",
                                "price": 0.00,
                                "itemCondition": "USADO",
                                "listingType": "REGALO",
                                "saleStatus": "DISPONIBLE",
                                "images": [
                                  {
                                    "imageId": 2,
                                    "itemId": 2,
                                    "imageUrl": "https://res.cloudinary.com/demo/image/upload/calculadora.jpg",
                                    "position": 0
                                  }
                                ]
                              }
                              """)
                    })),
        @ApiResponse(
            responseCode = "400",
            description = "Datos de entrada inválidos o campos obligatorios ausentes",
            content = @Content),
        @ApiResponse(
            responseCode = "401",
            description = "No autenticado (token JWT ausente o inválido)",
            content = @Content),
        @ApiResponse(
            responseCode = "403",
            description = "No autorizado (se requiere rol USER o ADMIN)",
            content = @Content)
      })
  @SecurityRequirement(name = "bearerAuth")
  @PreAuthorize("hasRole('ADMIN') or #insertAcademicItemDTO.studentId == principal.userId")
  @PostMapping(value = "/", consumes = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<AcademicItemDTO> insertIntoAcademicItem(
      @io.swagger.v3.oas.annotations.parameters.RequestBody(
              description = "Datos del nuevo artículo académico",
              required = true,
              content =
                  @Content(
                      mediaType = "application/json",
                      schema = @Schema(implementation = InsertAcademicItemDTO.class),
                      examples = {
                        @ExampleObject(
                            name = "Libro de Programación (Venta)",
                            summary = "Ejemplo de venta de libro por estudiante",
                            value =
                                """
                                {
                                    "studentId": 1,
                                    "categoryId": 1,
                                    "title": "Libro de Programación",
                                    "description": "Apenas usado",
                                    "price": 12.50,
                                    "itemCondition": "COMO_NUEVO",
                                    "listingType": "VENTA"
                                }
                                """),
                        @ExampleObject(
                            name = "Material Escolar (Donación)",
                            summary = "Ejemplo de donación de material",
                            value =
                                """
                                {
                                    "studentId": 1,
                                    "categoryId": 2,
                                    "title": "Calculadora Científica Casio",
                                    "description": "Donación del centro educativo",
                                    "price": 0.00,
                                    "itemCondition": "USADO",
                                    "listingType": "REGALO"
                                }
                                """)
                      }))
          @RequestBody
          @Valid
          InsertAcademicItemDTO insertAcademicItemDTO) {
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(
            academicItemInConverter.toDto(
                newAcademicItemUseCase.newAcademicItem(
                    academicItemInConverter.toDomainInsert(insertAcademicItemDTO))));
  }

  /**
   * Publica un nuevo artículo académico junto con hasta cinco imágenes en formato multipart.
   *
   * @param insertAcademicItemDTO datos validados del artículo en la parte {@code item}
   * @param images lista opcional de hasta cinco archivos de imagen en la parte {@code images}
   * @return respuesta 201 con el {@link AcademicItemDTO} creado y sus imágenes asociadas
   * @throws InvalidAcademicItemImageException si se adjuntan más de 5 imágenes
   */
  @Operation(
      summary = "Publicar un artículo con imágenes",
      description =
          "Recibe los datos del anuncio en la parte item y hasta cinco archivos en la parte images.")
  @SecurityRequirement(name = "bearerAuth")
  @PreAuthorize("hasRole('ADMIN') or #insertAcademicItemDTO.studentId == principal.userId")
  @PostMapping(value = "/", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  public ResponseEntity<AcademicItemDTO> insertIntoAcademicItemWithImages(
      @RequestPart("item") @Valid InsertAcademicItemDTO insertAcademicItemDTO,
      @RequestPart(value = "images", required = false) List<MultipartFile> images) {
    if (images != null && images.size() > 5) {
      throw new InvalidAcademicItemImageException("Un artículo puede tener como máximo 5 imágenes");
    }
    List<AcademicItemImageUpload> imageUploads =
        images == null
            ? List.of()
            : images.stream().map(academicItemImageUploadConverter::toUpload).toList();
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(
            academicItemInConverter.toDto(
                newAcademicItemWithImagesUseCase.newAcademicItem(
                    academicItemInConverter.toDomainInsert(insertAcademicItemDTO), imageUploads)));
  }

  /**
   * Recupera un artículo académico por su identificador único.
   *
   * @param itemId identificador del artículo académico
   * @return respuesta 200 con el {@link AcademicItemDTO} encontrado
   */
  @Operation(
      summary = "Obtener un artículo académico por su ID",
      description =
          "Busca y devuelve los detalles de un artículo académico específico a partir de su identificador.")
  @ApiResponses(
      value = {
        @ApiResponse(
            responseCode = "200",
            description = "Artículo encontrado",
            content =
                @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = AcademicItemDTO.class),
                    examples = {
                      @ExampleObject(
                          name = "Detalle de Artículo",
                          summary = "Ejemplo de respuesta de libro registrado",
                          value =
                              """
                              {
                                "itemId": 1,
                                "studentId": 1,
                                "categoryId": 1,
                                "title": "Libro de Programación",
                                "description": "Apenas usado",
                                "price": 12.50,
                                "itemCondition": "COMO_NUEVO",
                                "listingType": "VENTA",
                                "saleStatus": "DISPONIBLE",
                                "images": [
                                  {
                                    "imageId": 1,
                                    "itemId": 1,
                                    "imageUrl": "https://res.cloudinary.com/demo/image/upload/libro.jpg",
                                    "position": 0
                                  }
                                ]
                              }
                              """)
                    })),
        @ApiResponse(
            responseCode = "404",
            description = "No existe ningún artículo con el ID proporcionado",
            content = @Content)
      })
  @SecurityRequirements()
  @GetMapping("/{itemId}")
  public ResponseEntity<AcademicItemDTO> getAcademicItemById(
      @Parameter(description = "ID único del artículo académico", example = "1") @PathVariable
          Integer itemId) {
    return ResponseEntity.ok(
        academicItemInConverter.toDto(
            selectAcademicItemByIdUseCase.selectAcademicItemById(itemId)));
  }

  /**
   * Actualiza los datos de un artículo académico existente.
   *
   * @param itemId identificador del artículo académico a modificar
   * @param updateAcademicItemDTO datos validados con los campos actualizados
   * @return respuesta 200 con el {@link AcademicItemDTO} actualizado
   */
  @Operation(
      summary = "Actualizar un artículo académico",
      description = "Modifica los datos de un artículo académico disponible.")
  @ApiResponses(
      value = {
        @ApiResponse(
            responseCode = "200",
            description = "Artículo actualizado correctamente",
            content =
                @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = AcademicItemDTO.class),
                    examples = {
                      @ExampleObject(
                          name = "Libro actualizado",
                          summary = "Respuesta tras actualizar el precio de un artículo disponible",
                          value =
                              """
                              {
                                "itemId": 1,
                                "studentId": 1,
                                "categoryId": 1,
                                "title": "Libro de Programación",
                                "description": "Apenas usado",
                                "price": 10.00,
                                "itemCondition": "COMO_NUEVO",
                                "listingType": "VENTA",
                                "saleStatus": "DISPONIBLE",
                                "images": [
                                  {
                                    "imageId": 1,
                                    "itemId": 1,
                                    "imageUrl": "https://res.cloudinary.com/demo/image/upload/libro.jpg",
                                    "position": 0
                                  }
                                ]
                              }
                              """)
                    })),
        @ApiResponse(
            responseCode = "400",
            description = "Datos de actualización inválidos",
            content = @Content),
        @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content),
        @ApiResponse(responseCode = "403", description = "No autorizado", content = @Content),
        @ApiResponse(
            responseCode = "404",
            description = "No existe ningún artículo con el ID proporcionado",
            content = @Content),
        @ApiResponse(
            responseCode = "409",
            description = "El artículo está reservado o entregado",
            content = @Content)
      })
  @SecurityRequirement(name = "bearerAuth")
  @PreAuthorize(
      "hasRole('ADMIN') or @ownershipGuard.isAcademicItemOwner(#itemId, principal.userId)")
  @PutMapping("/{itemId}")
  public ResponseEntity<AcademicItemDTO> updateAcademicItem(
      @Parameter(description = "ID único del artículo académico a actualizar", example = "1")
          @PathVariable
          Integer itemId,
      @io.swagger.v3.oas.annotations.parameters.RequestBody(
              description = "Campos actualizados del artículo académico",
              required = true,
              content =
                  @Content(
                      mediaType = "application/json",
                      schema = @Schema(implementation = UpdateAcademicItemDTO.class),
                      examples = {
                        @ExampleObject(
                            name = "Rebajar el precio de un libro",
                            summary = "Actualización del precio de un artículo disponible",
                            value =
                                """
                                {
                                    "categoryId": 1,
                                    "title": "Libro de Programación",
                                    "description": "Apenas usado",
                                    "price": 10.00,
                                    "itemCondition": "COMO_NUEVO"
                                }
                                """)
                      }))
          @RequestBody
          @Valid
          UpdateAcademicItemDTO updateAcademicItemDTO) {
    return ResponseEntity.ok(
        academicItemInConverter.toDto(
            updateAcademicItemUseCase.updateAcademicItem(
                itemId, academicItemInConverter.toDomainUpdate(updateAcademicItemDTO))));
  }

  /**
   * Elimina un artículo disponible, sus imágenes y las reservas canceladas asociadas.
   *
   * @param itemId identificador del artículo académico a eliminar
   * @return respuesta 204 sin contenido
   */
  @Operation(
      summary = "Eliminar un artículo académico",
      description = "Elimina por ID un artículo disponible y las reservas canceladas asociadas.")
  @ApiResponses(
      value = {
        @ApiResponse(
            responseCode = "204",
            description = "Artículo eliminado correctamente (sin contenido)",
            content = @Content),
        @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content),
        @ApiResponse(responseCode = "403", description = "No autorizado", content = @Content),
        @ApiResponse(
            responseCode = "404",
            description = "No existe ningún artículo con el ID proporcionado",
            content = @Content),
        @ApiResponse(
            responseCode = "409",
            description = "El artículo está reservado o entregado",
            content = @Content)
      })
  @SecurityRequirement(name = "bearerAuth")
  @PreAuthorize(
      "hasRole('ADMIN') or @ownershipGuard.isAcademicItemOwner(#itemId, principal.userId)")
  @DeleteMapping("/{itemId}")
  public ResponseEntity<Void> deleteAcademicItem(
      @Parameter(description = "ID único del artículo académico a eliminar", example = "1")
          @PathVariable
          Integer itemId) {
    deleteAcademicItemWithImagesUseCase.deleteAcademicItem(itemId);
    return ResponseEntity.noContent().build();
  }
}
