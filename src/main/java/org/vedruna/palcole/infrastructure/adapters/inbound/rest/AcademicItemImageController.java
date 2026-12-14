package org.vedruna.palcole.infrastructure.adapters.inbound.rest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.vedruna.palcole.domain.model.AcademicItemImage;
import org.vedruna.palcole.domain.ports.inbound.academicItemImages.DeleteAcademicItemImageUseCase;
import org.vedruna.palcole.domain.ports.inbound.academicItemImages.NewAcademicItemImageUseCase;
import org.vedruna.palcole.domain.ports.inbound.academicItemImages.SelectAcademicItemImageByIdUseCase;
import org.vedruna.palcole.domain.ports.inbound.academicItemImages.SelectAllAcademicItemImagesUseCase;
import org.vedruna.palcole.domain.ports.inbound.academicItemImages.UpdateAcademicItemImageUseCase;
import org.vedruna.palcole.infrastructure.adapters.inbound.converter.AcademicItemImageInConverter;
import org.vedruna.palcole.infrastructure.adapters.inbound.converter.AcademicItemImageUploadConverter;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.academicItemImages.AcademicItemImageDTO;

/**
 * Controlador REST para la gestión de imágenes asociadas a artículos académicos.
 *
 * <p>Adaptador de entrada que expone los endpoints bajo {@code
 * /api/v1/academic-items/{itemId}/images} para añadir, listar, consultar, reemplazar y eliminar
 * imágenes de un artículo académico.
 */
@Tag(name = "Academic Item Images", description = "Gestión de imágenes de artículos académicos")
@CrossOrigin(origins = "http://localhost:4321")
@AllArgsConstructor
@Validated
@RestController
@RequestMapping("/api/v1/academic-items/{itemId}/images")
public class AcademicItemImageController {

  /** Caso de uso que crea imágenes de artículos. */
  private final NewAcademicItemImageUseCase newAcademicItemImageUseCase;

  /** Caso de uso que lista imágenes de artículos. */
  private final SelectAllAcademicItemImagesUseCase selectAllAcademicItemImagesUseCase;

  /** Caso de uso que consulta imágenes de artículos por identificador. */
  private final SelectAcademicItemImageByIdUseCase selectAcademicItemImageByIdUseCase;

  /** Caso de uso que actualiza imágenes de artículos. */
  private final UpdateAcademicItemImageUseCase updateAcademicItemImageUseCase;

  /** Caso de uso que elimina imágenes de artículos. */
  private final DeleteAcademicItemImageUseCase deleteAcademicItemImageUseCase;

  /** Conversor entre los modelos de dominio y los DTO de imágenes de artículos. */
  private final AcademicItemImageInConverter academicItemImageInConverter;

  /** Conversor de archivos multipart al modelo de carga de imágenes. */
  private final AcademicItemImageUploadConverter academicItemImageUploadConverter;

  /**
   * Añade una o varias imágenes a un artículo académico hasta un máximo total de cinco.
   *
   * @param itemId identificador del artículo académico propietario
   * @param images lista de archivos de imagen enviados en la parte {@code images}
   * @return respuesta 201 con la lista de {@link AcademicItemImageDTO} creadas
   */
  @Operation(summary = "Añadir imágenes al artículo (máximo cinco en total)")
  @SecurityRequirement(name = "bearerAuth")
  @PreAuthorize(
      "hasRole('ADMIN') or @ownershipGuard.isAcademicItemOwner(#itemId, principal.userId)")
  @PostMapping
  public ResponseEntity<List<AcademicItemImageDTO>> addImages(
      @PathVariable Integer itemId, @RequestPart("images") List<MultipartFile> images) {
    List<AcademicItemImage> createdImages =
        newAcademicItemImageUseCase.newImages(
            itemId, images.stream().map(academicItemImageUploadConverter::toUpload).toList());
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(createdImages.stream().map(academicItemImageInConverter::toDto).toList());
  }

  /**
   * Lista todas las imágenes asociadas a un artículo académico.
   *
   * @param itemId identificador del artículo académico
   * @return respuesta 200 con la lista de {@link AcademicItemImageDTO}
   */
  @Operation(summary = "Listar imágenes de un artículo")
  @SecurityRequirements()
  @GetMapping
  public ResponseEntity<List<AcademicItemImageDTO>> getImages(@PathVariable Integer itemId) {
    return ResponseEntity.ok(
        selectAllAcademicItemImagesUseCase.selectAllByItemId(itemId).stream()
            .map(academicItemImageInConverter::toDto)
            .toList());
  }

  /**
   * Obtiene una imagen concreta de un artículo académico.
   *
   * @param itemId identificador del artículo académico
   * @param imageId identificador de la imagen
   * @return respuesta 200 con el {@link AcademicItemImageDTO} encontrado
   */
  @Operation(summary = "Obtener una imagen del artículo")
  @SecurityRequirements()
  @GetMapping("/{imageId}")
  public ResponseEntity<AcademicItemImageDTO> getImage(
      @PathVariable Integer itemId, @PathVariable Integer imageId) {
    return ResponseEntity.ok(
        academicItemImageInConverter.toDto(
            selectAcademicItemImageByIdUseCase.selectById(itemId, imageId)));
  }

  /**
   * Reemplaza una imagen existente de un artículo académico por un nuevo archivo.
   *
   * @param itemId identificador del artículo académico
   * @param imageId identificador de la imagen a reemplazar
   * @param image nuevo archivo de imagen enviado en la parte {@code image}
   * @return respuesta 200 con el {@link AcademicItemImageDTO} actualizado
   */
  @Operation(summary = "Reemplazar una imagen del artículo")
  @SecurityRequirement(name = "bearerAuth")
  @PreAuthorize(
      "hasRole('ADMIN') or @ownershipGuard.isAcademicItemOwner(#itemId, principal.userId)")
  @PutMapping("/{imageId}")
  public ResponseEntity<AcademicItemImageDTO> replaceImage(
      @PathVariable Integer itemId,
      @PathVariable Integer imageId,
      @RequestPart("image") MultipartFile image) {
    return ResponseEntity.ok(
        academicItemImageInConverter.toDto(
            updateAcademicItemImageUseCase.updateImage(
                itemId, imageId, academicItemImageUploadConverter.toUpload(image))));
  }

  /**
   * Elimina una imagen concreta de un artículo académico.
   *
   * @param itemId identificador del artículo académico
   * @param imageId identificador de la imagen a eliminar
   * @return respuesta 204 sin contenido
   */
  @Operation(summary = "Eliminar una imagen del artículo")
  @SecurityRequirement(name = "bearerAuth")
  @PreAuthorize(
      "hasRole('ADMIN') or @ownershipGuard.isAcademicItemOwner(#itemId, principal.userId)")
  @DeleteMapping("/{imageId}")
  public ResponseEntity<Void> deleteImage(
      @PathVariable Integer itemId, @PathVariable Integer imageId) {
    deleteAcademicItemImageUseCase.deleteImage(itemId, imageId);
    return ResponseEntity.noContent().build();
  }
}
