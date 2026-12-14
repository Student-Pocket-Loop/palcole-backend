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
import org.vedruna.palcole.domain.modelutils.PageableModel;
import org.vedruna.palcole.domain.ports.inbound.user.AdminUpdateUserUseCase;
import org.vedruna.palcole.domain.ports.inbound.user.ChangePasswordUseCase;
import org.vedruna.palcole.domain.ports.inbound.user.DeleteUserUseCase;
import org.vedruna.palcole.domain.ports.inbound.user.NewUserUseCase;
import org.vedruna.palcole.domain.ports.inbound.user.SelectAllUsersUseCase;
import org.vedruna.palcole.domain.ports.inbound.user.SelectUserByIdUseCase;
import org.vedruna.palcole.domain.ports.inbound.user.UpdateUserUseCase;
import org.vedruna.palcole.infrastructure.adapters.inbound.converter.UserInConverter;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.ChangePasswordDTO;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.user.AdminUpdateUserDTO;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.user.InsertUserDTO;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.user.UpdateOwnProfileDTO;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.user.UserDTO;
import org.vedruna.palcole.persistance.model.UserEntity;

/**
 * Controlador REST de administración de cuentas de usuario.
 *
 * <p>Adaptador de entrada de la arquitectura hexagonal que expone los endpoints de alta, consulta,
 * modificación y baja de usuarios bajo {@code /api/v1/users}. Delega la lógica en los puertos de
 * caso de uso del dominio y traduce entidades/DTO mediante {@link UserInConverter}.
 *
 * <p>La seguridad se aplica a nivel de clase exigiendo {@code ROLE_ADMIN}, salvo en los métodos que
 * sobrescriben {@code @PreAuthorize} para permitir al propio usuario operar sobre su cuenta.
 */
@Tag(
    name = "Users",
    description = "Gestión y administración de cuentas de usuario en la plataforma")
@SecurityRequirement(name = "bearerAuth")
@AllArgsConstructor
@Validated
@PreAuthorize("hasRole('ADMIN')")
@RestController
@RequestMapping("/api/v1/users")
public class UserController {

  /** Caso de uso que crea usuarios. */
  private final NewUserUseCase newUserUseCase;

  /** Caso de uso que elimina usuarios. */
  private final DeleteUserUseCase deleteUserUseCase;

  /** Caso de uso que lista usuarios. */
  private final SelectAllUsersUseCase selectAllUsersUseCase;

  /** Caso de uso que consulta usuarios por identificador. */
  private final SelectUserByIdUseCase selectUserByIdUseCase;

  /** Caso de uso que actualiza usuarios. */
  private final UpdateUserUseCase updateUserUseCase;

  /** Caso de uso de edición administrativa de la cuenta. */
  private final AdminUpdateUserUseCase adminUpdateUserUseCase;

  /** Conversor entre los modelos de dominio y los DTO de usuarios. */
  private final UserInConverter userInConverter;

  /** Caso de uso que verifica la contraseña actual y la sustituye. */
  private final ChangePasswordUseCase changePasswordUseCase;

  /**
   * Devuelve la página de usuarios registrados.
   *
   * <p>Convierte la paginación de Spring Data al modelo de dominio, delega en {@link
   * SelectAllUsersUseCase} y recompone la página de DTOs. Requiere {@code ROLE_ADMIN}.
   *
   * @param pageable paginación y ordenación solicitadas por query params
   * @return respuesta 200 con la página de {@link UserDTO}
   */
  @Operation(
      summary = "Listar todos los usuarios (paginado)",
      description =
          "Devuelve una página con los usuarios registrados en el sistema. Requiere rol ADMIN.")
  @ApiResponses(
      value = {
        @ApiResponse(
            responseCode = "200",
            description = "Lista paginada de usuarios recuperada correctamente"),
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
            description = "No autorizado (se requiere rol ADMIN, denegado para ROLE_USER)",
            content = @Content)
      })
  @GetMapping("/")
  public ResponseEntity<Page<UserDTO>> getAllUsers(@ParameterObject Pageable pageable) {
    PageableModel pageableModel = userInConverter.toPageableModel(pageable);
    return ResponseEntity.ok(
        userInConverter.toUsersPage(
            selectAllUsersUseCase.selectAllUsers(pageableModel), pageableModel));
  }

  /**
   * Registra un nuevo usuario con el rol indicado.
   *
   * <p>Valida el cuerpo contra {@link InsertUserDTO}, lo convierte al dominio y delega en {@link
   * NewUserUseCase}. Devuelve 201 con el usuario creado. Requiere {@code ROLE_ADMIN}.
   *
   * @param insertUserDTO datos validados de la nueva cuenta
   * @return respuesta 201 con el {@link UserDTO} recién creado
   * @throws org.springframework.web.server.ResponseStatusException si los datos duplican usuario o
   *     correo (409) o son inválidos (400), según la capa de dominio
   */
  @Operation(
      summary = "Crear un nuevo usuario",
      description =
          "Registra manualmente una nueva cuenta de usuario con su rol asignado. Requiere rol ADMIN.")
  @ApiResponses(
      value = {
        @ApiResponse(
            responseCode = "201",
            description = "Usuario creado exitosamente",
            content =
                @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = UserDTO.class),
                    examples = {
                      @ExampleObject(
                          name = "Usuario creado (alumno1)",
                          summary = "Respuesta tras registrar al alumno1 desde administración",
                          value =
                              """
                              {
                                "userId": 3,
                                "rolesRoleId": 2,
                                "username": "alumno1",
                                "email": "alumno1@localhost.es",
                                "educationalCenter": "Santa Joaquina de Vedruna",
                                "createDate": "2026-09-01T15:00:00",
                                "accountExpirationDate": null,
                                "isLocked": false,
                                "credentialsExpirationDate": null,
                                "isEnabled": true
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
            description = "No autorizado (se requiere rol ADMIN, denegado para ROLE_USER)",
            content = @Content),
        @ApiResponse(
            responseCode = "409",
            description = "El nombre de usuario o correo electrónico ya está en uso",
            content = @Content)
      })
  @PostMapping("/")
  public ResponseEntity<UserDTO> insertIntoUser(
      @io.swagger.v3.oas.annotations.parameters.RequestBody(
              description = "Datos del nuevo usuario a registrar",
              required = true,
              content =
                  @Content(
                      mediaType = "application/json",
                      schema = @Schema(implementation = InsertUserDTO.class),
                      examples = {
                        @ExampleObject(
                            name = "Crear Alumno (alumno1)",
                            summary = "Ejemplo de creación de usuario desde request.http",
                            value =
                                """
                                {
                                    "username": "alumno1",
                                    "email": "alumno1@localhost.es",
                                    "password": "Abcd1234",
                                    "rolesRoleId": 2,
                                    "educationalCenter": "Santa Joaquina de Vedruna"
                                }
                                """)
                      }))
          @RequestBody
          @Valid
          InsertUserDTO insertUserDTO) {
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(
            userInConverter.toDto(
                newUserUseCase.newUser(userInConverter.toDomainInsert(insertUserDTO))));
  }

  /**
   * Recupera un usuario por su identificador.
   *
   * <p>La autorización permite al propio usuario consultar su cuenta o a un {@code ROLE_ADMIN}
   * consultar cualquiera. Devuelve 404 si el identificador no existe.
   *
   * @param userId identificador único del usuario a consultar
   * @return respuesta 200 con el {@link UserDTO} encontrado
   */
  @Operation(
      summary = "Obtener un usuario por su ID",
      description =
          "Busca y devuelve los detalles de un usuario específico. Los usuarios pueden consultar su propio perfil; el resto requiere rol ADMIN.")
  @ApiResponses(
      value = {
        @ApiResponse(
            responseCode = "200",
            description = "Usuario encontrado",
            content =
                @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = UserDTO.class),
                    examples = {
                      @ExampleObject(
                          name = "Perfil Administrador (joaquin - ID 1)",
                          summary = "Respuesta cuando se consulta un usuario con ROLE_ADMIN",
                          value =
                              """
                              {
                                "userId": 1,
                                "rolesRoleId": 1,
                                "username": "joaquin",
                                "email": "joaquin@localhost.com",
                                "educationalCenter": "Santa Joaquina de Vedruna",
                                "createDate": "2026-09-01T10:00:00",
                                "accountExpirationDate": null,
                                "isLocked": false,
                                "credentialsExpirationDate": null,
                                "isEnabled": true
                              }
                              """),
                      @ExampleObject(
                          name = "Perfil Usuario Normal (manuel - ID 2)",
                          summary = "Respuesta cuando se consulta un usuario con ROLE_USER",
                          value =
                              """
                              {
                                "userId": 2,
                                "rolesRoleId": 2,
                                "username": "manuel",
                                "email": "manuel@localhost.com",
                                "educationalCenter": "Santa Joaquina de Vedruna",
                                "createDate": "2026-09-01T10:15:00",
                                "accountExpirationDate": null,
                                "isLocked": false,
                                "credentialsExpirationDate": null,
                                "isEnabled": true
                              }
                              """)
                    })),
        @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content),
        @ApiResponse(
            responseCode = "403",
            description = "No autorizado (solo se permite el propio perfil o rol ADMIN)",
            content = @Content),
        @ApiResponse(
            responseCode = "404",
            description = "No existe ningún usuario con el ID proporcionado",
            content = @Content)
      })
  @PreAuthorize("hasRole('ADMIN') or #userId == principal.userId")
  @GetMapping("/{userId}")
  public ResponseEntity<UserDTO> getUserById(
      @Parameter(description = "ID único del usuario", example = "1") @PathVariable
          Integer userId) {
    return ResponseEntity.ok(userInConverter.toDto(selectUserByIdUseCase.selectUserById(userId)));
  }

  /**
   * Actualiza los datos editables del perfil propio.
   *
   * <p>Permite cambiar nombre, email y, opcionalmente, contraseña. El identificador del path debe
   * coincidir con el usuario autenticado salvo que sea {@code ROLE_ADMIN}.
   *
   * @param userId identificador del usuario cuyo perfil se actualiza
   * @param updateOwnProfileDTO datos validados del perfil
   * @return respuesta 200 con el {@link UserDTO} actualizado
   */
  @Operation(
      summary = "Actualizar el perfil propio",
      description =
          "Modifica únicamente el nombre, el email y, opcionalmente, la contraseña del propio usuario. No permite cambiar el rol ni el estado de la cuenta.")
  @ApiResponses(
      value = {
        @ApiResponse(
            responseCode = "200",
            description = "Perfil actualizado correctamente",
            content =
                @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = UserDTO.class),
                    examples = {
                      @ExampleObject(
                          name = "Perfil actualizado (alumno1_editado)",
                          summary = "Respuesta tras actualizar el perfil propio",
                          value =
                              """
                              {
                                "userId": 2,
                                "rolesRoleId": 2,
                                "username": "alumno1_editado",
                                "email": "alumno1@localhost.es",
                                "educationalCenter": "Santa Joaquina de Vedruna",
                                "createDate": "2026-09-01T15:00:00",
                                "accountExpirationDate": null,
                                "isLocked": false,
                                "credentialsExpirationDate": null,
                                "isEnabled": true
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
            description = "No autorizado (solo el propio usuario o ADMIN)",
            content = @Content),
        @ApiResponse(
            responseCode = "404",
            description = "No existe ningún usuario con el ID proporcionado",
            content = @Content)
      })
  @PreAuthorize("hasRole('ADMIN') or #userId == principal.userId")
  @PutMapping("/{userId}")
  public ResponseEntity<UserDTO> updateUser(
      @Parameter(description = "ID único del usuario a actualizar", example = "2") @PathVariable
          Integer userId,
      @io.swagger.v3.oas.annotations.parameters.RequestBody(
              description = "Datos del perfil propio que se desean actualizar",
              required = true,
              content =
                  @Content(
                      mediaType = "application/json",
                      schema = @Schema(implementation = UpdateOwnProfileDTO.class),
                      examples = {
                        @ExampleObject(
                            name = "Editar perfil (alumno1_editado)",
                            summary = "La contraseña es opcional",
                            value =
                                """
                                {
                                    "username": "alumno1_editado",
                                    "email": "alumno1@localhost.es",
                                    "password": "Abcd1234"
                                }
                                """)
                      }))
          @RequestBody
          @Valid
          UpdateOwnProfileDTO updateOwnProfileDTO) {
    return ResponseEntity.ok(
        userInConverter.toDto(
            updateUserUseCase.updateUser(
                userId, userInConverter.toDomainOwnProfile(updateOwnProfileDTO))));
  }

  /**
   * Actualiza una cuenta desde administración, incluyendo rol y estado.
   *
   * <p>Requiere {@code ROLE_ADMIN}. La contraseña es opcional: si no se envía se conserva la
   * actual. Devuelve 409 si la operación dejaría el sistema sin administradores.
   *
   * @param userId identificador del usuario a modificar
   * @param adminUpdateUserDTO datos completos validados de la cuenta
   * @return respuesta 200 con el {@link UserDTO} actualizado
   */
  @Operation(
      summary = "Actualizar un usuario desde administración",
      description =
          "Permite a un ADMIN modificar el nombre, email, rol, centro educativo y estado de una cuenta. La contraseña es opcional: si no se envía se conserva la actual. La fecha de creación y las fechas de expiración no se modifican.")
  @ApiResponses(
      value = {
        @ApiResponse(
            responseCode = "200",
            description = "Usuario actualizado correctamente",
            content =
                @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = UserDTO.class),
                    examples = {
                      @ExampleObject(
                          name = "Usuario actualizado desde administración",
                          summary = "Respuesta con el rol y estado reales",
                          value =
                              """
                              {
                                "userId": 2,
                                "rolesRoleId": 2,
                                "username": "alumno1_editado",
                                "email": "alumno1@localhost.es",
                                "educationalCenter": "Santa Joaquina de Vedruna",
                                "createDate": "2026-09-01T15:00:00",
                                "accountExpirationDate": null,
                                "isLocked": false,
                                "credentialsExpirationDate": null,
                                "isEnabled": true
                              }
                              """)
                    })),
        @ApiResponse(
            responseCode = "400",
            description = "Datos de actualización inválidos o rol inexistente",
            content = @Content),
        @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content),
        @ApiResponse(
            responseCode = "403",
            description = "No autorizado (se requiere rol ADMIN)",
            content = @Content),
        @ApiResponse(
            responseCode = "404",
            description = "No existe el usuario o el rol indicado",
            content = @Content),
        @ApiResponse(
            responseCode = "409",
            description = "La operación dejaría el sistema sin administradores disponibles",
            content = @Content)
      })
  @PreAuthorize("hasRole('ADMIN')")
  @PutMapping("/{userId}/admin")
  public ResponseEntity<UserDTO> updateUserAsAdmin(
      @Parameter(description = "ID único del usuario a actualizar", example = "2") @PathVariable
          Integer userId,
      @io.swagger.v3.oas.annotations.parameters.RequestBody(
              description = "Datos completos de la cuenta editados desde administración",
              required = true,
              content =
                  @Content(
                      mediaType = "application/json",
                      schema = @Schema(implementation = AdminUpdateUserDTO.class),
                      examples = {
                        @ExampleObject(
                            name = "Editar usuario desde administración",
                            summary = "La contraseña es opcional",
                            value =
                                """
                                {
                                    "username": "alumno1_editado",
                                    "email": "alumno1@localhost.es",
                                    "rolesRoleId": 2,
                                    "educationalCenter": "Santa Joaquina de Vedruna",
                                    "isEnabled": true,
                                    "isLocked": false,
                                    "password": "Abcd1234"
                                }
                                """)
                      }))
          @RequestBody
          @Valid
          AdminUpdateUserDTO adminUpdateUserDTO) {
    return ResponseEntity.ok(
        userInConverter.toDto(
            adminUpdateUserUseCase.updateUserAsAdmin(
                userId, userInConverter.toDomainAdminUpdate(adminUpdateUserDTO))));
  }

  /**
   * Elimina una cuenta de usuario.
   *
   * <p>Permitido al propio usuario o a un {@code ROLE_ADMIN}. No se permite eliminar al último
   * administrador disponible (409). Responde 204 sin cuerpo si la operación tiene éxito.
   *
   * @param userId identificador del usuario a eliminar
   * @return respuesta 204 sin contenido
   */
  @Operation(
      summary = "Eliminar un usuario",
      description =
          "Elimina permanentemente un usuario por su ID (ADMIN o el propio usuario). No se puede eliminar al último administrador disponible.")
  @ApiResponses(
      value = {
        @ApiResponse(
            responseCode = "204",
            description = "Usuario eliminado correctamente (sin contenido)",
            content = @Content),
        @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content),
        @ApiResponse(
            responseCode = "403",
            description = "No autorizado (se requiere rol USER o ADMIN)",
            content = @Content),
        @ApiResponse(
            responseCode = "404",
            description = "No existe ningún usuario con el ID proporcionado",
            content = @Content),
        @ApiResponse(
            responseCode = "409",
            description = "La operación dejaría el sistema sin administradores disponibles",
            content = @Content)
      })
  @PreAuthorize("hasRole('ADMIN') or #userId == principal.userId")
  @DeleteMapping("/{userId}")
  public ResponseEntity<Void> deleteUser(
      @Parameter(description = "ID único del usuario a eliminar", example = "3") @PathVariable
          Integer userId) {
    deleteUserUseCase.deleteUser(userId);
    return ResponseEntity.noContent().build();
  }

  /**
   * Cambia la contraseña del usuario autenticado.
   *
   * <p>Verifica la contraseña actual y aplica la nueva mediante {@link ChangePasswordUseCase}. El
   * identificador del usuario se obtiene del principal autenticado, no del cuerpo.
   *
   * @param loggedUser usuario autenticado extraído del contexto de seguridad
   * @param changePasswordDTO contraseña actual y nueva
   * @return respuesta 204 sin contenido si el cambio es correcto
   * @throws org.springframework.web.server.ResponseStatusException si la contraseña actual es
   *     incorrecta o la nueva no cumple las reglas (400)
   */
  @Operation(
      summary = "Cambiar la contraseña del usuario autenticado",
      description = "Recibe la contraseña actual y la nueva. Requiere rol USER o ADMIN.")
  @ApiResponses(
      value = {
        @ApiResponse(responseCode = "204", description = "Contraseña cambiada", content = @Content),
        @ApiResponse(
            responseCode = "400",
            description = "Contraseña actual incorrecta, nueva inválida o igual a la actual",
            content = @Content),
        @ApiResponse(responseCode = "401", description = "No autenticado", content = @Content)
      })
  @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
  @PutMapping("/me/password")
  public ResponseEntity<Void> changePassword(
      @Parameter(hidden = true) @AuthenticationPrincipal UserEntity loggedUser,
      @RequestBody @Valid ChangePasswordDTO changePasswordDTO) {
    changePasswordUseCase.changePassword(
        loggedUser.getUserId(),
        changePasswordDTO.getCurrentPassword(),
        changePasswordDTO.getNewPassword());
    return ResponseEntity.noContent().build();
  }
}
