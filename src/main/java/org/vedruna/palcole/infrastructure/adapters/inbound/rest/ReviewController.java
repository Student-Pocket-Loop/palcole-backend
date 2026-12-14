package org.vedruna.palcole.infrastructure.adapters.inbound.rest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.vedruna.palcole.domain.model.Review;
import org.vedruna.palcole.domain.modelutils.PageableModel;
import org.vedruna.palcole.domain.ports.inbound.reviews.ReviewUseCase;
import org.vedruna.palcole.infrastructure.adapters.inbound.converter.ReviewInConverter;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.reviews.CreateReviewDTO;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.reviews.ReviewDTO;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.reviews.UpdateReviewDTO;
import org.vedruna.palcole.persistance.model.UserEntity;

/**
 * Controlador REST para la gestión de valoraciones de pedidos entregados.
 *
 * <p>Adaptador de entrada que expone los endpoints bajo {@code /api/v1/reviews} para listar, crear,
 * consultar y eliminar lógicamente valoraciones entre compradores y vendedores.
 */
@Tag(name = "Reviews", description = "Valoraciones de pedidos entregados")
@SecurityRequirement(name = "bearerAuth")
@AllArgsConstructor
@Validated
@RestController
@RequestMapping("/api/v1/reviews")
public class ReviewController {

  /** Puerto de entrada para crear, consultar y moderar valoraciones. */
  private final ReviewUseCase reviewUseCase;

  /** Conversor entre los modelos de dominio y los DTO de valoraciones. */
  private final ReviewInConverter reviewInConverter;

  /**
   * Lista de forma paginada todas las valoraciones, incluidas las eliminadas (solo
   * administradores).
   *
   * @param pageable configuración de paginación y ordenación
   * @return respuesta 200 con la página de {@link ReviewDTO}
   */
  @Operation(
      summary = "Listar todas las valoraciones",
      description =
          "Devuelve las valoraciones, incluidas las eliminadas, de forma paginada. Solo ADMIN.")
  @PreAuthorize("hasRole('ADMIN')")
  @GetMapping("/")
  public ResponseEntity<Page<ReviewDTO>> getAllReviews(@ParameterObject Pageable pageable) {
    PageableModel pageableModel = reviewInConverter.toPageableModel(pageable);
    return ResponseEntity.ok(
        reviewInConverter.toReviewsPage(
            reviewUseCase.selectAllReviews(pageableModel), pageableModel));
  }

  /**
   * Crea una valoración sobre la contraparte de un pedido ya entregado.
   *
   * @param createReviewDTO datos validados de la valoración (pedido, puntuación y comentario)
   * @param user usuario autenticado que emite la valoración
   * @return respuesta 201 con la {@link ReviewDTO} creada
   */
  @Operation(
      summary = "Crear una valoración",
      description =
          "El comprador o vendedor autenticado puede valorar al otro participante una vez, después de la entrega.")
  @ApiResponses({
    @ApiResponse(responseCode = "201", description = "Valoración creada"),
    @ApiResponse(responseCode = "400", description = "Datos inválidos", content = @Content),
    @ApiResponse(
        responseCode = "403",
        description = "El usuario no participa en el pedido",
        content = @Content),
    @ApiResponse(responseCode = "404", description = "Pedido no encontrado", content = @Content),
    @ApiResponse(
        responseCode = "409",
        description = "El pedido no está entregado o ya existe una valoración",
        content = @Content)
  })
  @PostMapping("/")
  public ResponseEntity<ReviewDTO> createReview(
      @RequestBody @Valid CreateReviewDTO createReviewDTO,
      @AuthenticationPrincipal UserEntity user) {
    Review review =
        reviewUseCase.createReview(
            createReviewDTO.getTransactionId(),
            createReviewDTO.getRating(),
            createReviewDTO.getComment(),
            user.getUserId());
    return ResponseEntity.status(HttpStatus.CREATED).body(reviewInConverter.toDto(review));
  }

  /**
   * Consulta las valoraciones recibidas por un usuario concreto.
   *
   * @param revieweeId identificador del usuario valorado
   * @return respuesta 200 con la lista de {@link ReviewDTO} recibidas
   */
  @Operation(
      summary = "Consultar valoraciones de un usuario",
      description = "Devuelve las valoraciones recibidas por el usuario indicado.")
  @SecurityRequirements()
  @GetMapping("/users/{revieweeId}")
  public ResponseEntity<List<ReviewDTO>> getReviewsForUser(
      @Parameter(description = "ID del usuario valorado", example = "1") @PathVariable
          Integer revieweeId) {
    List<Review> reviews = reviewUseCase.findReviewsForUser(revieweeId);
    List<ReviewDTO> reviewDTOs = new ArrayList<>(reviews.size());
    for (Review review : reviews) {
      reviewDTOs.add(reviewInConverter.toDto(review));
    }
    return ResponseEntity.ok(reviewDTOs);
  }

  /**
   * Consulta una valoración por su identificador, incluidas las eliminadas (solo administradores).
   *
   * @param reviewId identificador de la valoración
   * @return respuesta 200 con la {@link ReviewDTO} encontrada
   */
  @Operation(
      summary = "Consultar una valoración",
      description = "Permite consultar una valoración, incluidas las eliminadas. Solo ADMIN.")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "Valoración encontrada"),
    @ApiResponse(responseCode = "403", description = "Se requiere rol ADMIN", content = @Content),
    @ApiResponse(responseCode = "404", description = "Valoración no encontrada", content = @Content)
  })
  @PreAuthorize("hasRole('ADMIN')")
  @GetMapping("/{reviewId}")
  public ResponseEntity<ReviewDTO> getReviewById(
      @Parameter(description = "ID de la valoración", example = "1") @PathVariable
          Integer reviewId) {
    return ResponseEntity.ok(reviewInConverter.toDto(reviewUseCase.findReviewById(reviewId)));
  }

  /**
   * Elimina lógicamente una valoración desde administración conservando el historial.
   *
   * @param reviewId identificador de la valoración a eliminar
   * @return respuesta 204 sin contenido
   */
  @Operation(
      summary = "Eliminar una valoración",
      description =
          "Elimina lógicamente una valoración, conservando el historial y bloqueando una nueva valoración para el pedido. Solo ADMIN.")
  @ApiResponses({
    @ApiResponse(responseCode = "204", description = "Valoración eliminada", content = @Content),
    @ApiResponse(responseCode = "403", description = "Se requiere rol ADMIN", content = @Content),
    @ApiResponse(responseCode = "404", description = "Valoración no encontrada", content = @Content)
  })
  @PreAuthorize("hasRole('ADMIN')")
  @DeleteMapping("/{reviewId}")
  public ResponseEntity<Void> deleteReview(
      @Parameter(description = "ID de la valoración", example = "1") @PathVariable
          Integer reviewId) {
    reviewUseCase.deleteReview(reviewId);
    return ResponseEntity.noContent().build();
  }

  /**
   * Actualiza la puntuación y el comentario de una valoración activa.
   *
   * @param reviewId identificador de la valoración que se quiere editar
   * @param updateDTO nueva puntuación y comentario
   * @param user usuario autenticado que solicita la edición
   * @return respuesta HTTP 200 con la valoración actualizada
   */
  @Operation(
      summary = "Actualizar una valoración",
      description =
          "El autor o un ADMIN pueden editar la puntuación y el comentario de una valoración activa.")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "Valoración actualizada"),
    @ApiResponse(
        responseCode = "400",
        description = "Puntuación o comentario no válidos",
        content = @Content),
    @ApiResponse(responseCode = "403", description = "Permisos insuficientes", content = @Content),
    @ApiResponse(responseCode = "404", description = "La valoración no existe", content = @Content),
    @ApiResponse(
        responseCode = "409",
        description = "La valoración está eliminada",
        content = @Content)
  })
  @PreAuthorize("isAuthenticated()")
  @PutMapping("/{reviewId}")
  public ResponseEntity<ReviewDTO> updateReview(
      @PathVariable Integer reviewId,
      @RequestBody @Valid UpdateReviewDTO updateDTO,
      @AuthenticationPrincipal UserEntity user) {
    boolean administrator =
        user.getAuthorities().stream()
            .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));
    Review review =
        reviewUseCase.updateReview(
            reviewId,
            updateDTO.getRating(),
            updateDTO.getComment(),
            user.getUserId(),
            administrator);
    return ResponseEntity.ok(reviewInConverter.toDto(review));
  }
}
