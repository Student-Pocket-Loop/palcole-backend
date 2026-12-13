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
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.vedruna.palcole.domain.model.ConversationSummary;
import org.vedruna.palcole.domain.model.Message;
import org.vedruna.palcole.domain.modelutils.PageableModel;
import org.vedruna.palcole.domain.ports.inbound.conversations.DeleteConversationUseCase;
import org.vedruna.palcole.domain.ports.inbound.conversations.NewConversationUseCase;
import org.vedruna.palcole.domain.ports.inbound.conversations.SelectAllConversationsUseCase;
import org.vedruna.palcole.domain.ports.inbound.conversations.SelectConversationByIdUseCase;
import org.vedruna.palcole.domain.ports.inbound.conversations.SelectMyConversationsUseCase;
import org.vedruna.palcole.domain.ports.inbound.conversations.UpdateConversationUseCase;
import org.vedruna.palcole.domain.ports.inbound.messages.SelectConversationMessagesUseCase;
import org.vedruna.palcole.infrastructure.adapters.inbound.converter.ConversationInConverter;
import org.vedruna.palcole.infrastructure.adapters.inbound.converter.MessageInConverter;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.conversations.ConversationDTO;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.conversations.ConversationSummaryDTO;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.conversations.InsertConversationDTO;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.conversations.UpdateConversationDTO;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.messages.MessageDTO;
import org.vedruna.palcole.persistance.model.UserEntity;

/**
 * Controlador REST para la gestión de conversaciones entre usuarios sobre artículos académicos.
 *
 * <p>Adaptador de entrada que expone los endpoints bajo {@code /api/v1/conversations} para listar,
 * iniciar, consultar y eliminar conversaciones.
 */
@Tag(
    name = "Conversations",
    description = "Gestión de conversaciones entre estudiantes sobre artículos académicos")
@SecurityRequirement(name = "bearerAuth")
@CrossOrigin(origins = "http://localhost:4321")
@AllArgsConstructor
@Validated
@PreAuthorize("isAuthenticated()")
@RestController
@RequestMapping("/api/v1/conversations")
public class ConversationController {

  /** Caso de uso que crea conversaciones. */
  private final NewConversationUseCase newConversationUseCase;

  /** Caso de uso que elimina conversaciones. */
  private final DeleteConversationUseCase deleteConversationUseCase;

  /** Caso de uso que lista conversaciones. */
  private final SelectAllConversationsUseCase selectAllConversationsUseCase;

  /** Caso de uso que consulta conversaciones por identificador. */
  private final SelectConversationByIdUseCase selectConversationByIdUseCase;

  /** Caso de uso que valida y guarda la edición. */
  private final UpdateConversationUseCase updateConversationUseCase;

  /** Caso de uso que lista los chats en los que participa la cuenta. */
  private final SelectMyConversationsUseCase selectMyConversationsUseCase;

  /** Caso de uso que consulta los mensajes de una conversación. */
  private final SelectConversationMessagesUseCase selectConversationMessagesUseCase;

  /** Conversor entre los modelos de dominio y los DTO de conversaciones. */
  private final ConversationInConverter conversationInConverter;

  /** Conversor entre los modelos de dominio y los DTO de mensajes. */
  private final MessageInConverter messageInConverter;

  /**
   * Lista de forma paginada todas las conversaciones registradas (solo administradores).
   *
   * @param pageable configuración de paginación y ordenación
   * @return respuesta 200 con la página de {@link ConversationDTO}
   */
  @Operation(
      summary = "Listar todas las conversaciones (paginado)",
      description =
          "Devuelve una página con las conversaciones registradas. Requiere rol USER o ADMIN.")
  @ApiResponses(
      value = {
        @ApiResponse(
            responseCode = "200",
            description = "Lista paginada de conversaciones recuperada correctamente"),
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
            description = "No autorizado (se requiere rol USER o ADMIN)",
            content = @Content)
      })
  @PreAuthorize("hasRole('ADMIN')")
  @GetMapping("/")
  public ResponseEntity<Page<ConversationDTO>> getAllConversations(
      @ParameterObject Pageable pageable) {
    PageableModel pageableModel = conversationInConverter.toPageableModel(pageable);
    return ResponseEntity.ok(
        conversationInConverter.toConversationsPage(
            selectAllConversationsUseCase.selectAllConversations(pageableModel), pageableModel));
  }

  /**
   * Inicia una nueva conversación entre comprador y vendedor sobre un artículo académico.
   *
   * @param insertConversationDTO identificadores validados del artículo y del comprador
   * @return respuesta 201 con la {@link ConversationDTO} creada
   */
  @Operation(
      summary = "Iniciar una nueva conversación",
      description =
          "Crea una nueva conversación entre dos usuarios sobre un artículo académico. Requiere rol USER o ADMIN.")
  @ApiResponses(
      value = {
        @ApiResponse(
            responseCode = "201",
            description = "Conversación creada exitosamente",
            content =
                @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = ConversationDTO.class),
                    examples = {
                      @ExampleObject(
                          name = "Conversación iniciada (Usuario Normal)",
                          summary = "Respuesta tras abrir chat como comprador (ROLE_USER)",
                          value =
                              """
                              {
                                "conversationId": 1,
                                "itemId": 1,
                                "buyerId": 1,
                                "createdAt": "2026-09-01T11:30:00"
                              }
                              """),
                      @ExampleObject(
                          name = "Conversación iniciada (Administrador)",
                          summary = "Respuesta tras abrir chat como administrador (ROLE_ADMIN)",
                          value =
                              """
                              {
                                "conversationId": 2,
                                "itemId": 1,
                                "buyerId": 2,
                                "createdAt": "2026-09-01T12:00:00"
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
            description = "No autorizado (se requiere rol USER o ADMIN)",
            content = @Content)
      })
  @PreAuthorize("hasRole('ADMIN') or #insertConversationDTO.buyerId == principal.userId")
  @PostMapping("/")
  public ResponseEntity<ConversationDTO> insertIntoConversation(
      @io.swagger.v3.oas.annotations.parameters.RequestBody(
              description = "Identificadores del artículo y del comprador interesado",
              required = true,
              content =
                  @Content(
                      mediaType = "application/json",
                      schema = @Schema(implementation = InsertConversationDTO.class),
                      examples = {
                        @ExampleObject(
                            name = "Iniciar Conversación",
                            summary = "Ejemplo de creación de chat por el artículo 1",
                            value =
                                """
                                {
                                    "itemId": 1,
                                    "buyerId": 1
                                }
                                """)
                      }))
          @RequestBody
          @Valid
          InsertConversationDTO insertConversationDTO) {
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(
            conversationInConverter.toDto(
                newConversationUseCase.newConversation(
                    conversationInConverter.toDomainInsert(insertConversationDTO))));
  }

  /**
   * Lista las conversaciones del usuario autenticado para la bandeja de entrada.
   *
   * @param currentUser usuario autenticado, resuelto desde el JWT
   * @return respuesta 200 con los resúmenes de sus conversaciones
   */
  @Operation(
      summary = "Listar mis conversaciones",
      description =
          "Devuelve las conversaciones en las que participa el usuario autenticado, con el interlocutor, el artículo y el último mensaje.")
  @ApiResponses(
      value = {
        @ApiResponse(
            responseCode = "200",
            description = "Conversaciones recuperadas correctamente"),
        @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content)
      })
  @GetMapping("/mine")
  public ResponseEntity<List<ConversationSummaryDTO>> getMyConversations(
      @Parameter(hidden = true) @AuthenticationPrincipal UserEntity currentUser) {
    List<ConversationSummaryDTO> summaries = new ArrayList<>();

    for (ConversationSummary summary :
        selectMyConversationsUseCase.selectMyConversations(currentUser.getUserId())) {
      summaries.add(conversationInConverter.toSummaryDto(summary));
    }

    return ResponseEntity.ok(summaries);
  }

  /**
   * Recupera los mensajes de una conversación.
   *
   * @param conversationId identificador de la conversación
   * @param afterMessageId último mensaje que ya tiene el cliente; si se omite se devuelve todo
   * @return respuesta 200 con los mensajes en orden ascendente
   */
  @Operation(
      summary = "Listar los mensajes de una conversación",
      description =
          "Devuelve los mensajes de la conversación en orden ascendente. Con afterMessageId solo devuelve los mensajes posteriores, lo que permite actualizar el chat sin descargar todo el historial.")
  @ApiResponses(
      value = {
        @ApiResponse(responseCode = "200", description = "Mensajes recuperados correctamente"),
        @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content),
        @ApiResponse(
            responseCode = "403",
            description = "El usuario no participa en la conversación",
            content = @Content)
      })
  @PreAuthorize(
      "hasRole('ADMIN') or @ownershipGuard.isConversationParticipant(#conversationId, principal.userId)")
  @GetMapping("/{conversationId}/messages")
  public ResponseEntity<List<MessageDTO>> getConversationMessages(
      @Parameter(description = "ID único de la conversación", example = "1") @PathVariable
          Integer conversationId,
      @Parameter(description = "Último mensaje que ya tiene el cliente", example = "10")
          @RequestParam(required = false)
          Integer afterMessageId) {
    List<MessageDTO> messages = new ArrayList<>();

    for (Message message :
        selectConversationMessagesUseCase.selectMessages(conversationId, afterMessageId)) {
      messages.add(messageInConverter.toDto(message));
    }

    return ResponseEntity.ok(messages);
  }

  /**
   * Recupera una conversación por su identificador único.
   *
   * @param conversationId identificador de la conversación
   * @return respuesta 200 con la {@link ConversationDTO} encontrada
   */
  @Operation(
      summary = "Obtener una conversación por su ID",
      description =
          "Busca y devuelve los detalles de una conversación específica a partir de su identificador. Requiere rol USER o ADMIN.")
  @ApiResponses(
      value = {
        @ApiResponse(
            responseCode = "200",
            description = "Conversación encontrada",
            content =
                @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = ConversationDTO.class),
                    examples = {
                      @ExampleObject(
                          name = "Detalle de Conversación",
                          summary = "Respuesta con los datos de la conversación 1",
                          value =
                              """
                              {
                                "conversationId": 1,
                                "itemId": 1,
                                "buyerId": 1,
                                "createdAt": "2026-09-01T11:30:00"
                              }
                              """)
                    })),
        @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content),
        @ApiResponse(responseCode = "403", description = "No autorizado", content = @Content),
        @ApiResponse(
            responseCode = "404",
            description = "No existe ninguna conversación con el ID proporcionado",
            content = @Content)
      })
  @PreAuthorize(
      "hasRole('ADMIN') or @ownershipGuard.isConversationParticipant(#conversationId, principal.userId)")
  @GetMapping("/{conversationId}")
  public ResponseEntity<ConversationDTO> getConversationById(
      @Parameter(description = "ID único de la conversación", example = "1") @PathVariable
          Integer conversationId) {
    return ResponseEntity.ok(
        conversationInConverter.toDto(
            selectConversationByIdUseCase.selectConversationById(conversationId)));
  }

  /**
   * Elimina permanentemente una conversación por su identificador.
   *
   * @param conversationId identificador de la conversación a eliminar
   * @return respuesta 204 sin contenido
   */
  @Operation(
      summary = "Eliminar una conversación",
      description =
          "Elimina permanentemente una conversación por su ID. Requiere ser participante o tener rol ADMIN.")
  @ApiResponses(
      value = {
        @ApiResponse(
            responseCode = "204",
            description = "Conversación eliminada correctamente (sin contenido)",
            content = @Content),
        @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content),
        @ApiResponse(
            responseCode = "403",
            description = "No autorizado (se requiere ser participante o tener rol ADMIN)",
            content = @Content),
        @ApiResponse(
            responseCode = "404",
            description = "No existe ninguna conversación con el ID proporcionado",
            content = @Content)
      })
  @PreAuthorize(
      "hasRole('ADMIN') or @ownershipGuard.isConversationParticipant(#conversationId, principal.userId)")
  @DeleteMapping("/{conversationId}")
  public ResponseEntity<Void> deleteConversation(
      @Parameter(description = "ID único de la conversación a eliminar", example = "1")
          @PathVariable
          Integer conversationId) {
    deleteConversationUseCase.deleteConversation(conversationId);
    return ResponseEntity.noContent().build();
  }

  /**
   * Actualiza una conversación sin mensajes. Requiere el rol ADMIN.
   *
   * @param conversationId identificador de la conversación que se quiere editar
   * @param updateDTO datos que se quieren guardar
   * @return respuesta HTTP 200 con la conversación actualizada
   */
  @Operation(
      summary = "Actualizar una conversación",
      description =
          "Cambia el artículo y comprador de una conversación sin mensajes. Requiere ADMIN.")
  @ApiResponses({
    @ApiResponse(responseCode = "200", description = "Registro actualizado"),
    @ApiResponse(responseCode = "400", description = "Datos inválidos", content = @Content),
    @ApiResponse(responseCode = "403", description = "Permisos insuficientes", content = @Content),
    @ApiResponse(
        responseCode = "404",
        description = "Registro o relación inexistente",
        content = @Content),
    @ApiResponse(
        responseCode = "409",
        description = "La actualización entra en conflicto con los datos actuales",
        content = @Content)
  })
  @PreAuthorize("hasRole('ADMIN')")
  @PutMapping("/{conversationId}")
  public ResponseEntity<ConversationDTO> updateConversation(
      @PathVariable Integer conversationId, @Valid @RequestBody UpdateConversationDTO updateDTO) {
    return ResponseEntity.ok(
        conversationInConverter.toDto(
            updateConversationUseCase.updateConversation(
                conversationId, updateDTO.getItemId(), updateDTO.getBuyerId())));
  }
}
