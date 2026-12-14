package org.vedruna.palcole.infrastructure.adapters.inbound.rest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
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
import org.vedruna.palcole.domain.model.MarketplaceTransaction;
import org.vedruna.palcole.domain.modelutils.PageableModel;
import org.vedruna.palcole.domain.ports.inbound.marketplace.MarketplaceTransactionUseCase;
import org.vedruna.palcole.infrastructure.adapters.inbound.converter.MarketplaceTransactionInConverter;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.marketplace.InsertMarketplaceTransactionDTO;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.marketplace.MarketplaceTransactionDTO;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.marketplace.UpdateMarketplaceTransactionDTO;
import org.vedruna.palcole.persistance.model.UserEntity;

/**
 * Controlador REST para la gestión de transacciones del marketplace.
 *
 * <p>Adaptador de entrada que expone los endpoints bajo {@code /api/v1/marketplace-transactions}
 * para reservar artículos, consultar el historial de compras y ventas, confirmar entregas y
 * cancelar reservas.
 */
@Tag(
    name = "Marketplace Transactions",
    description = "Reservas, confirmación de recepción y cancelación de artículos")
@SecurityRequirement(name = "bearerAuth")
@AllArgsConstructor
@Validated
@PreAuthorize("hasAnyRole('USER', 'ADMIN')")
@RestController
@RequestMapping("/api/v1/marketplace-transactions")
public class MarketplaceTransactionController {

  /** Puerto de entrada para consultar y modificar reservas del marketplace. */
  private final MarketplaceTransactionUseCase marketplaceTransactionUseCase;

  /** Conversor entre los modelos de dominio y los DTO de reservas. */
  private final MarketplaceTransactionInConverter marketplaceTransactionInConverter;

  /**
   * Lista de forma paginada todas las transacciones registradas en el marketplace (solo
   * administradores).
   *
   * @param pageable configuración de paginación y ordenación
   * @return respuesta 200 con la página de {@link MarketplaceTransactionDTO}
   */
  @Operation(
      summary = "Listar todas las transacciones (paginado)",
      description = "Devuelve todas las transacciones registradas. Requiere rol ADMIN.")
  @PreAuthorize("hasRole('ADMIN')")
  @GetMapping("/")
  public ResponseEntity<Page<MarketplaceTransactionDTO>> getAllMarketplaceTransactions(
      @ParameterObject Pageable pageable) {
    PageableModel pageableModel = marketplaceTransactionInConverter.toPageableModel(pageable);
    return ResponseEntity.ok(
        marketplaceTransactionInConverter.toMarketplaceTransactionsPage(
            marketplaceTransactionUseCase.selectAllMarketplaceTransactions(pageableModel),
            pageableModel));
  }

  /**
   * Crea una reserva en el marketplace desde administración para un artículo y comprador dados.
   *
   * @param insertDTO identificadores validados del artículo y del comprador
   * @return respuesta 201 con la {@link MarketplaceTransactionDTO} creada
   */
  @Operation(
      summary = "Crear una transacción",
      description =
          "Crea una reserva para un artículo disponible. Los datos de estado, vendedor, importe y fechas los determina el servidor. Requiere rol ADMIN.")
  @ApiResponses({
    @ApiResponse(responseCode = "201", description = "Transacción creada"),
    @ApiResponse(responseCode = "400", description = "Datos inválidos", content = @Content),
    @ApiResponse(responseCode = "403", description = "Se requiere rol ADMIN", content = @Content),
    @ApiResponse(
        responseCode = "404",
        description = "Artículo o comprador no encontrado",
        content = @Content),
    @ApiResponse(
        responseCode = "409",
        description = "El artículo no está disponible",
        content = @Content)
  })
  @PreAuthorize("hasRole('ADMIN')")
  @PostMapping("/")
  public ResponseEntity<MarketplaceTransactionDTO> insertMarketplaceTransaction(
      @RequestBody @Valid InsertMarketplaceTransactionDTO insertDTO) {
    MarketplaceTransaction transaction =
        marketplaceTransactionUseCase.insertMarketplaceTransaction(
            insertDTO.getItemId(), insertDTO.getBuyerId());
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(marketplaceTransactionInConverter.toDto(transaction));
  }

  /**
   * Reserva un artículo disponible en venta para el usuario autenticado.
   *
   * @param itemId identificador del artículo académico a reservar
   * @param user usuario autenticado que actúa como comprador
   * @return respuesta 201 con la {@link MarketplaceTransactionDTO} creada
   */
  @Operation(
      summary = "Reservar un artículo",
      description =
          "Reserva un artículo disponible para venta. La reserva no caduca automáticamente y el precio queda registrado.")
  @ApiResponses(
      value = {
        @ApiResponse(responseCode = "201", description = "Artículo reservado"),
        @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content),
        @ApiResponse(
            responseCode = "403",
            description = "No se puede reservar el propio artículo",
            content = @Content),
        @ApiResponse(
            responseCode = "404",
            description = "Artículo no encontrado",
            content = @Content),
        @ApiResponse(
            responseCode = "409",
            description = "El artículo no está disponible o no es una venta",
            content = @Content)
      })
  @PostMapping("/items/{itemId}/reserve")
  public ResponseEntity<MarketplaceTransactionDTO> reserveItem(
      @Parameter(description = "ID del artículo", example = "1") @PathVariable Integer itemId,
      @AuthenticationPrincipal UserEntity user) {
    MarketplaceTransaction transaction =
        marketplaceTransactionUseCase.reserveItem(itemId, user.getUserId());
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(marketplaceTransactionInConverter.toDto(transaction));
  }

  /**
   * Lista las transacciones en las que participa el usuario autenticado.
   *
   * @param user usuario autenticado
   * @return respuesta 200 con la lista de {@link MarketplaceTransactionDTO}
   */
  @Operation(
      summary = "Consultar mis transacciones",
      description = "Lista las reservas y compras en las que el usuario participa.")
  @GetMapping("/mine")
  public ResponseEntity<List<MarketplaceTransactionDTO>> getMyTransactions(
      @AuthenticationPrincipal UserEntity user) {
    List<MarketplaceTransaction> transactions =
        marketplaceTransactionUseCase.findTransactionsForUser(user.getUserId());
    return ResponseEntity.ok(marketplaceTransactionInConverter.toDtoList(transactions));
  }

  /**
   * Lista las compras completadas del usuario autenticado.
   *
   * @param user usuario autenticado
   * @return respuesta 200 con la lista de {@link MarketplaceTransactionDTO} de compras completadas
   */
  @Operation(
      summary = "Consultar historial de compras",
      description = "Lista las compras completadas del usuario autenticado.")
  @GetMapping("/me/purchases")
  public ResponseEntity<List<MarketplaceTransactionDTO>> getMyPurchases(
      @AuthenticationPrincipal UserEntity user) {
    return ResponseEntity.ok(
        marketplaceTransactionInConverter.toDtoList(
            marketplaceTransactionUseCase.findCompletedPurchasesForUser(user.getUserId())));
  }

  /**
   * Lista las ventas completadas del usuario autenticado.
   *
   * @param user usuario autenticado
   * @return respuesta 200 con la lista de {@link MarketplaceTransactionDTO} de ventas completadas
   */
  @Operation(
      summary = "Consultar historial de ventas",
      description = "Lista las ventas completadas del usuario autenticado.")
  @GetMapping("/me/sales")
  public ResponseEntity<List<MarketplaceTransactionDTO>> getMySales(
      @AuthenticationPrincipal UserEntity user) {
    return ResponseEntity.ok(
        marketplaceTransactionInConverter.toDtoList(
            marketplaceTransactionUseCase.findCompletedSalesForUser(user.getUserId())));
  }

  /**
   * Recupera el detalle de una transacción concreta por su identificador.
   *
   * @param transactionId identificador de la transacción
   * @return respuesta 200 con la {@link MarketplaceTransactionDTO} encontrada
   */
  @Operation(
      summary = "Consultar una transacción",
      description = "El ADMIN, comprador o vendedor pueden consultar la transacción.")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "Transacción encontrada"),
    @ApiResponse(
        responseCode = "403",
        description = "El usuario no participa en esta transacción",
        content = @Content),
    @ApiResponse(
        responseCode = "404",
        description = "Transacción no encontrada",
        content = @Content)
  })
  @PreAuthorize(
      "hasRole('ADMIN') or @ownershipGuard.isMarketplaceTransactionParticipant(#transactionId, principal.userId)")
  @GetMapping("/{transactionId}")
  public ResponseEntity<MarketplaceTransactionDTO> getTransaction(
      @Parameter(description = "ID de la transacción", example = "1") @PathVariable
          Integer transactionId) {
    return ResponseEntity.ok(
        marketplaceTransactionInConverter.toDto(
            marketplaceTransactionUseCase.findMarketplaceTransactionById(transactionId)));
  }

  /**
   * Edita el artículo y comprador de una reserva activa desde el panel de administración.
   *
   * @param transactionId identificador de la reserva
   * @param updateDTO artículo y comprador que se asignarán a la reserva
   * @return respuesta con la reserva actualizada
   */
  @Operation(
      summary = "Editar una reserva activa",
      description =
          "ADMIN puede cambiar artículo y comprador. El servidor conserva la identidad, fecha y estado de la reserva y calcula el importe y vendedor si cambia el artículo.")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "Reserva actualizada"),
    @ApiResponse(responseCode = "400", description = "Datos inválidos", content = @Content),
    @ApiResponse(responseCode = "403", description = "Operación no permitida", content = @Content),
    @ApiResponse(
        responseCode = "404",
        description = "Reserva, artículo o comprador no encontrado",
        content = @Content),
    @ApiResponse(
        responseCode = "409",
        description = "Reserva inactiva o artículo no disponible",
        content = @Content)
  })
  @PreAuthorize("hasRole('ADMIN')")
  @PutMapping("/{transactionId}")
  public ResponseEntity<MarketplaceTransactionDTO> updateMarketplaceTransaction(
      @PathVariable Integer transactionId,
      @RequestBody @Valid UpdateMarketplaceTransactionDTO updateDTO) {
    MarketplaceTransaction updated =
        marketplaceTransactionUseCase.updateMarketplaceTransaction(
            transactionId, updateDTO.getItemId(), updateDTO.getBuyerId());
    return ResponseEntity.ok(marketplaceTransactionInConverter.toDto(updated));
  }

  /**
   * Cancela una reserva activa desde administración sin eliminar su historial.
   *
   * @param transactionId identificador de la transacción a cancelar
   * @return respuesta 204 sin contenido
   */
  @Operation(
      summary = "Cancelar una reserva como ADMIN",
      description =
          "Cancela una reserva activa sin eliminar su historial. No permite borrar compras completadas. Requiere rol ADMIN.")
  @ApiResponses({
    @ApiResponse(responseCode = "204", description = "Reserva cancelada", content = @Content),
    @ApiResponse(responseCode = "403", description = "Se requiere rol ADMIN", content = @Content),
    @ApiResponse(
        responseCode = "404",
        description = "Transacción no encontrada",
        content = @Content),
    @ApiResponse(
        responseCode = "409",
        description = "La reserva ya no está activa",
        content = @Content)
  })
  @PreAuthorize("hasRole('ADMIN')")
  @DeleteMapping("/{transactionId}")
  public ResponseEntity<Void> deleteMarketplaceTransaction(
      @Parameter(description = "ID de la transacción", example = "1") @PathVariable
          Integer transactionId) {
    marketplaceTransactionUseCase.deleteMarketplaceTransaction(transactionId);
    return ResponseEntity.noContent().build();
  }

  /**
   * Confirma la recepción del artículo por parte del comprador y completa la transacción.
   *
   * @param transactionId identificador de la transacción
   * @param user usuario autenticado (debe ser el comprador)
   * @return respuesta 200 con la {@link MarketplaceTransactionDTO} completada
   */
  @Operation(
      summary = "Confirmar la recepción",
      description =
          "Solo el comprador de la reserva puede confirmar la recepción y completar la compra.")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "Compra completada"),
    @ApiResponse(
        responseCode = "403",
        description = "Solo el comprador puede completar la compra",
        content = @Content),
    @ApiResponse(
        responseCode = "404",
        description = "Transacción no encontrada",
        content = @Content),
    @ApiResponse(
        responseCode = "409",
        description = "La reserva ya no está activa",
        content = @Content)
  })
  @PostMapping("/{transactionId}/complete")
  public ResponseEntity<MarketplaceTransactionDTO> completeTransaction(
      @Parameter(description = "ID de la transacción", example = "1") @PathVariable
          Integer transactionId,
      @AuthenticationPrincipal UserEntity user) {
    return ResponseEntity.ok(
        marketplaceTransactionInConverter.toDto(
            marketplaceTransactionUseCase.completeTransaction(transactionId, user.getUserId())));
  }

  /**
   * Cancela una reserva activa por parte del comprador o del vendedor.
   *
   * @param transactionId identificador de la transacción
   * @param user usuario autenticado participante en la transacción
   * @return respuesta 200 con la {@link MarketplaceTransactionDTO} cancelada
   */
  @Operation(
      summary = "Cancelar una reserva",
      description = "El comprador o el vendedor pueden cancelar una reserva activa.")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "Reserva cancelada"),
    @ApiResponse(
        responseCode = "403",
        description = "El usuario no participa en la transacción",
        content = @Content),
    @ApiResponse(
        responseCode = "404",
        description = "Transacción no encontrada",
        content = @Content),
    @ApiResponse(
        responseCode = "409",
        description = "La reserva ya no está activa",
        content = @Content)
  })
  @PostMapping("/{transactionId}/cancel")
  public ResponseEntity<MarketplaceTransactionDTO> cancelTransaction(
      @Parameter(description = "ID de la transacción", example = "1") @PathVariable
          Integer transactionId,
      @AuthenticationPrincipal UserEntity user) {
    return ResponseEntity.ok(
        marketplaceTransactionInConverter.toDto(
            marketplaceTransactionUseCase.cancelTransaction(transactionId, user.getUserId())));
  }
}
