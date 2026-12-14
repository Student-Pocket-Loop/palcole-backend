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
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.vedruna.palcole.domain.modelutils.PageableModel;
import org.vedruna.palcole.domain.ports.inbound.messages.DeleteMessageUseCase;
import org.vedruna.palcole.domain.ports.inbound.messages.NewMessageUseCase;
import org.vedruna.palcole.domain.ports.inbound.messages.SelectAllMessagesUseCase;
import org.vedruna.palcole.domain.ports.inbound.messages.SelectMessageByIdUseCase;
import org.vedruna.palcole.domain.ports.inbound.messages.UpdateMessageUseCase;
import org.vedruna.palcole.infrastructure.adapters.inbound.converter.MessageInConverter;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.messages.InsertMessageDTO;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.messages.MessageDTO;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.messages.UpdateMessageDTO;

/**
 * Controlador REST para la gestión de mensajes dentro de las conversaciones entre usuarios.
 *
 * <p>Adaptador de entrada que expone los endpoints bajo {@code /api/v1/messages} para listar,
 * enviar, consultar, actualizar y eliminar mensajes.
 */
@Tag(
    name = "Messages",
    description = "Gestión de mensajes dentro de las conversaciones entre usuarios")
@SecurityRequirement(name = "bearerAuth")
@CrossOrigin(origins = "http://localhost:4321")
@AllArgsConstructor
@Validated
@PreAuthorize("isAuthenticated()")
@RestController
@RequestMapping("/api/v1/messages")
public class MessageController {

  /** Caso de uso que crea mensajes. */
  private final NewMessageUseCase newMessageUseCase;

  /** Caso de uso que elimina mensajes. */
  private final DeleteMessageUseCase deleteMessageUseCase;

  /** Caso de uso que lista mensajes. */
  private final SelectAllMessagesUseCase selectAllMessagesUseCase;

  /** Caso de uso que consulta mensajes por identificador. */
  private final SelectMessageByIdUseCase selectMessageByIdUseCase;

  /** Caso de uso que actualiza mensajes. */
  private final UpdateMessageUseCase updateMessageUseCase;

  /** Conversor entre los modelos de dominio y los DTO de mensajes. */
  private final MessageInConverter messageInConverter;

  /**
   * Lista de forma paginada todos los mensajes registrados (solo administradores).
   *
   * @param pageable configuración de paginación y ordenación
   * @return respuesta 200 con la página de {@link MessageDTO}
   */
  @Operation(
      summary = "Listar todos los mensajes (paginado)",
      description = "Devuelve una página con los mensajes registrados. Requiere rol USER o ADMIN.")
  @ApiResponses(
      value = {
        @ApiResponse(
            responseCode = "200",
            description = "Lista paginada de mensajes recuperada correctamente"),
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
  public ResponseEntity<Page<MessageDTO>> getAllMessages(@ParameterObject Pageable pageable) {
    PageableModel pageableModel = messageInConverter.toPageableModel(pageable);
    return ResponseEntity.ok(
        messageInConverter.toMessagesPage(
            selectAllMessagesUseCase.selectAllMessages(pageableModel), pageableModel));
  }

  /**
   * Envía un nuevo mensaje dentro de una conversación existente.
   *
   * @param insertMessageDTO datos validados del mensaje a enviar
   * @return respuesta 201 con el {@link MessageDTO} creado
   */
  @Operation(
      summary = "Enviar un nuevo mensaje",
      description =
          "Crea y envía un nuevo mensaje dentro de una conversación existente. Requiere rol USER o ADMIN.")
  @ApiResponses(
      value = {
        @ApiResponse(
            responseCode = "201",
            description = "Mensaje enviado exitosamente",
            content =
                @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = MessageDTO.class),
                    examples = {
                      @ExampleObject(
                          name = "Mensaje enviado",
                          summary = "Respuesta tras enviar un mensaje en la conversación 12",
                          value =
                              """
                              {
                                "messageId": 1,
                                "conversationId": 12,
                                "senderId": 8,
                                "content": "Hola, ¿sigue disponible el libro?",
                                "sentAt": "2026-11-23T19:20:00"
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
            content = @Content),
        @ApiResponse(
            responseCode = "404",
            description = "La conversación o el usuario remitente no existen",
            content = @Content)
      })
  @PreAuthorize(
      "hasRole('ADMIN') or (#insertMessageDTO.senderId == principal.userId and @ownershipGuard.isConversationParticipant(#insertMessageDTO.conversationId, principal.userId))")
  @PostMapping("/")
  public ResponseEntity<MessageDTO> insertIntoMessage(
      @io.swagger.v3.oas.annotations.parameters.RequestBody(
              description = "Datos del mensaje a enviar",
              required = true,
              content =
                  @Content(
                      mediaType = "application/json",
                      schema = @Schema(implementation = InsertMessageDTO.class),
                      examples = {
                        @ExampleObject(
                            name = "Enviar Mensaje",
                            summary = "Ejemplo de envío de mensaje en la conversación 12",
                            value =
                                """
                                {
                                    "conversationId": 12,
                                    "senderId": 8,
                                    "content": "Hola, ¿sigue disponible el libro?"
                                }
                                """)
                      }))
          @RequestBody
          @Valid
          InsertMessageDTO insertMessageDTO) {
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(
            messageInConverter.toDto(
                newMessageUseCase.newMessage(messageInConverter.toDomainInsert(insertMessageDTO))));
  }

  /**
   * Recupera un mensaje por su identificador único.
   *
   * @param messageId identificador del mensaje
   * @return respuesta 200 con el {@link MessageDTO} encontrado
   */
  @Operation(
      summary = "Obtener un mensaje por su ID",
      description =
          "Busca y devuelve los detalles de un mensaje específico a partir de su identificador.")
  @ApiResponses(
      value = {
        @ApiResponse(
            responseCode = "200",
            description = "Mensaje encontrado",
            content =
                @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = MessageDTO.class),
                    examples = {
                      @ExampleObject(
                          name = "Detalle de Mensaje",
                          summary = "Respuesta con los datos del mensaje 1",
                          value =
                              """
                              {
                                "messageId": 1,
                                "conversationId": 12,
                                "senderId": 8,
                                "content": "Hola, ¿sigue disponible el libro?",
                                "sentAt": "2026-11-23T19:20:00"
                              }
                              """)
                    })),
        @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content),
        @ApiResponse(
            responseCode = "404",
            description = "No existe ningún mensaje con el ID proporcionado",
            content = @Content)
      })
  @PreAuthorize(
      "hasRole('ADMIN') or @ownershipGuard.isMessageParticipant(#messageId, principal.userId)")
  @GetMapping("/{messageId}")
  public ResponseEntity<MessageDTO> getMessageById(
      @Parameter(description = "ID único del mensaje", example = "1") @PathVariable
          Integer messageId) {
    return ResponseEntity.ok(
        messageInConverter.toDto(selectMessageByIdUseCase.selectMessageById(messageId)));
  }

  /**
   * Actualiza el contenido de un mensaje existente.
   *
   * @param messageId identificador del mensaje a modificar
   * @param updateMessageDTO nuevo contenido validado del mensaje
   * @return respuesta 200 con el {@link MessageDTO} actualizado
   */
  @Operation(
      summary = "Actualizar un mensaje",
      description = "Modifica el contenido de un mensaje existente. Requiere rol USER o ADMIN.")
  @ApiResponses(
      value = {
        @ApiResponse(
            responseCode = "200",
            description = "Mensaje actualizado correctamente",
            content =
                @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = MessageDTO.class),
                    examples = {
                      @ExampleObject(
                          name = "Mensaje actualizado",
                          summary = "Respuesta tras editar el contenido del mensaje 1",
                          value =
                              """
                              {
                                "messageId": 1,
                                "conversationId": 12,
                                "senderId": 8,
                                "content": "Hola, ¿podemos quedar mañana en la entrada?",
                                "sentAt": "2026-11-23T19:20:00"
                              }
                              """)
                    })),
        @ApiResponse(
            responseCode = "400",
            description = "Datos de actualización inválidos",
            content = @Content),
        @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content),
        @ApiResponse(
            responseCode = "403",
            description = "No autorizado (se requiere rol USER o ADMIN)",
            content = @Content),
        @ApiResponse(
            responseCode = "404",
            description = "No existe ningún mensaje con el ID proporcionado",
            content = @Content)
      })
  @PreAuthorize("hasRole('ADMIN') or @ownershipGuard.isMessageSender(#messageId, principal.userId)")
  @PutMapping("/{messageId}")
  public ResponseEntity<MessageDTO> updateMessage(
      @Parameter(description = "ID único del mensaje a actualizar", example = "1") @PathVariable
          Integer messageId,
      @io.swagger.v3.oas.annotations.parameters.RequestBody(
              description = "Nuevo contenido del mensaje",
              required = true,
              content =
                  @Content(
                      mediaType = "application/json",
                      schema = @Schema(implementation = UpdateMessageDTO.class),
                      examples = {
                        @ExampleObject(
                            name = "Actualizar Mensaje",
                            summary = "Ejemplo de modificación de texto de un mensaje",
                            value =
                                """
                                {
                                    "content": "Hola, ¿podemos quedar mañana en la entrada?"
                                }
                                """)
                      }))
          @RequestBody
          @Valid
          UpdateMessageDTO updateMessageDTO) {
    return ResponseEntity.ok(
        messageInConverter.toDto(
            updateMessageUseCase.updateMessage(
                messageId, messageInConverter.toDomainUpdate(updateMessageDTO))));
  }

  /**
   * Elimina permanentemente un mensaje por su identificador.
   *
   * @param messageId identificador del mensaje a eliminar
   * @return respuesta 204 sin contenido
   */
  @Operation(
      summary = "Eliminar un mensaje",
      description = "Elimina permanentemente un mensaje por su ID. Requiere rol USER o ADMIN.")
  @ApiResponses(
      value = {
        @ApiResponse(
            responseCode = "204",
            description = "Mensaje eliminado correctamente (sin contenido)",
            content = @Content),
        @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content),
        @ApiResponse(
            responseCode = "403",
            description = "No autorizado (se requiere rol USER o ADMIN)",
            content = @Content),
        @ApiResponse(
            responseCode = "404",
            description = "No existe ningún mensaje con el ID proporcionado",
            content = @Content)
      })
  @PreAuthorize("hasRole('ADMIN') or @ownershipGuard.isMessageSender(#messageId, principal.userId)")
  @DeleteMapping("/{messageId}")
  public ResponseEntity<Void> deleteMessage(
      @Parameter(description = "ID único del mensaje a eliminar", example = "1") @PathVariable
          Integer messageId) {
    deleteMessageUseCase.deleteMessage(messageId);
    return ResponseEntity.noContent().build();
  }
}
