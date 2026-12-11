package org.vedruna.palcole.controller.handler;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import jakarta.persistence.RollbackException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Path;
import jakarta.validation.UnexpectedTypeException;
import jakarta.validation.ValidationException;
import java.net.URI;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.MethodParameter;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.data.core.PropertyReferenceException;
import org.springframework.data.core.TypeInformation;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpInputMessage;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.vedruna.palcole.domain.exception.ResourceAlreadyExistsException;
import org.vedruna.palcole.domain.exception.ResourceNotFoundException;
import org.vedruna.palcole.domain.exception.roles.DefaultRoleNotFoundException;

/**
 * Tests unitarios de {@link HandlerExceptionController}.
 *
 * <p>Verifica que cada método {@code handle*} traduce una excepción concreta a una respuesta {@link
 * ResponseEntity} con {@link ProblemDetail}, comprobando el estado HTTP, el título, el detalle
 * (incluidos los textos por defecto cuando el mensaje es nulo o en blanco) y las propiedades
 * adicionales. Se cubren excepciones de dominio, de validación, de acceso a datos y errores HTTP de
 * Spring. Usa Mockito para simular {@link WebRequest} y las excepciones cuyo comportamiento depende
 * de métodos concretos.
 */
@ExtendWith(MockitoExtension.class)
class HandlerExceptionControllerTest {

  /** Petición web simulada requerida por la firma de los manejadores. */
  @Mock private WebRequest request;

  /** Controlador de excepciones bajo prueba con el mock inyectado. */
  @InjectMocks private HandlerExceptionController handlerExceptionController;

  /**
   * Comprueba el manejo de {@link ResourceNotFoundException} con mensaje.
   *
   * <p>Entrada: excepción con detalle {@code "Recurso no encontrado"}. Resultado esperado: estado
   * {@code 404 Not Found}, título de recurso no encontrado y detalle propagado.
   */
  @Test
  @DisplayName("Test handler handleResourceNotFound Ok")
  void handleResourceNotFoundOkTest() {

    // INPUT
    ResourceNotFoundException exInput = new ResourceNotFoundException("Recurso no encontrado");

    // EJECUCIÓN
    ResponseEntity<Object> res =
        handlerExceptionController.handleResourceNotFound(exInput, request);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertEquals(HttpStatus.NOT_FOUND, res.getStatusCode());
          ProblemDetail body = assertInstanceOf(ProblemDetail.class, res.getBody());
          assertEquals(HttpStatus.NOT_FOUND.value(), body.getStatus());
          assertEquals("ResourceNotFoundException: Resource Not Found", body.getTitle());
          assertEquals("Recurso no encontrado", body.getDetail());
        });
  }

  /**
   * Comprueba el detalle por defecto cuando el mensaje es nulo o en blanco.
   *
   * <p>Entrada: {@link ResourceNotFoundException} con mensaje {@code null} y con espacios.
   * Resultado esperado: en ambos casos el detalle es {@code "El recurso solicitado no fue
   * encontrado."}.
   */
  @Test
  @DisplayName("Test handler handleResourceNotFound mensaje null y blanco")
  void handleResourceNotFoundNullAndBlankTest() {

    // INPUT
    ResourceNotFoundException exNull = new ResourceNotFoundException(null);
    ResourceNotFoundException exBlank = new ResourceNotFoundException("   ");

    // EJECUCIÓN
    ResponseEntity<Object> resNull =
        handlerExceptionController.handleResourceNotFound(exNull, request);
    ResponseEntity<Object> resBlank =
        handlerExceptionController.handleResourceNotFound(exBlank, request);

    // VALIDACIONES
    assertAll(
        () -> {
          ProblemDetail bodyNull = assertInstanceOf(ProblemDetail.class, resNull.getBody());
          assertEquals("El recurso solicitado no fue encontrado.", bodyNull.getDetail());
          ProblemDetail bodyBlank = assertInstanceOf(ProblemDetail.class, resBlank.getBody());
          assertEquals("El recurso solicitado no fue encontrado.", bodyBlank.getDetail());
        });
  }

  /**
   * Comprueba el manejo de {@link ResourceAlreadyExistsException} con mensaje.
   *
   * <p>Entrada: excepción con detalle {@code "El recurso ya existe en BD"}. Resultado esperado:
   * estado {@code 409 Conflict}, título de recurso existente y detalle propagado.
   */
  @Test
  @DisplayName("Test handler handleResourceAlreadyExists Ok")
  void handleResourceAlreadyExistsOkTest() {

    // INPUT
    ResourceAlreadyExistsException exInput =
        new ResourceAlreadyExistsException("El recurso ya existe en BD");

    // EJECUCIÓN
    ResponseEntity<Object> res =
        handlerExceptionController.handleResourceAlreadyExists(exInput, request);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertEquals(HttpStatus.CONFLICT, res.getStatusCode());
          ProblemDetail body = assertInstanceOf(ProblemDetail.class, res.getBody());
          assertEquals(HttpStatus.CONFLICT.value(), body.getStatus());
          assertEquals("ResourceAlreadyExistsException: Resource Already Exists", body.getTitle());
          assertEquals("El recurso ya existe en BD", body.getDetail());
        });
  }

  /**
   * Comprueba el detalle por defecto de recurso ya existente sin mensaje útil.
   *
   * <p>Entrada: excepción con mensaje {@code null} y con espacios. Resultado esperado: detalle
   * {@code "El recurso ya existe."} en ambos casos.
   */
  @Test
  @DisplayName("Test handler handleResourceAlreadyExists mensaje null y blanco")
  void handleResourceAlreadyExistsNullAndBlankTest() {

    // INPUT
    ResourceAlreadyExistsException exNull = new ResourceAlreadyExistsException(null);
    ResourceAlreadyExistsException exBlank = new ResourceAlreadyExistsException("   ");

    // EJECUCIÓN
    ResponseEntity<Object> resNull =
        handlerExceptionController.handleResourceAlreadyExists(exNull, request);
    ResponseEntity<Object> resBlank =
        handlerExceptionController.handleResourceAlreadyExists(exBlank, request);

    // VALIDACIONES
    assertAll(
        () -> {
          ProblemDetail bodyNull = assertInstanceOf(ProblemDetail.class, resNull.getBody());
          assertEquals("El recurso ya existe.", bodyNull.getDetail());
          ProblemDetail bodyBlank = assertInstanceOf(ProblemDetail.class, resBlank.getBody());
          assertEquals("El recurso ya existe.", bodyBlank.getDetail());
        });
  }

  /**
   * Comprueba el manejo de {@link DefaultRoleNotFoundException} con rol indicado.
   *
   * <p>Entrada: excepción para {@code "ROLE_USER"}. Resultado esperado: estado {@code 500 Internal
   * Server Error}, título de datos por defecto ausentes y detalle con el rol solicitado.
   */
  @Test
  @DisplayName("Test handler handleDefaultDataNotFound Ok")
  void handleDefaultDataNotFoundOkTest() {

    // INPUT
    DefaultRoleNotFoundException exInput = new DefaultRoleNotFoundException("ROLE_USER");

    // EJECUCIÓN
    ResponseEntity<Object> res =
        handlerExceptionController.handleDefaultDataNotFound(exInput, request);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, res.getStatusCode());
          ProblemDetail body = assertInstanceOf(ProblemDetail.class, res.getBody());
          assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.value(), body.getStatus());
          assertEquals("DefaultRoleNotFoundException: Missing Default Data", body.getTitle());
          assertEquals(
              "No existe el role por defecto 'ROLE_USER' en la base de datos", body.getDetail());
        });
  }

  /**
   * Comprueba el detalle por defecto de datos iniciales ausentes.
   *
   * <p>Entrada: mocks de {@link DefaultRoleNotFoundException} cuyo mensaje es {@code null} o
   * espacios. Resultado esperado: detalle genérico de error interno por falta de datos iniciales.
   */
  @Test
  @DisplayName("Test handler handleDefaultDataNotFound mensaje null y blanco")
  void handleDefaultDataNotFoundNullAndBlankTest() {

    // INPUT
    DefaultRoleNotFoundException exNull = mock(DefaultRoleNotFoundException.class);
    DefaultRoleNotFoundException exBlank = mock(DefaultRoleNotFoundException.class);

    // MOCKS
    when(exNull.getMessage()).thenReturn(null);
    when(exBlank.getMessage()).thenReturn("   ");

    // EJECUCIÓN
    ResponseEntity<Object> resNull =
        handlerExceptionController.handleDefaultDataNotFound(exNull, request);
    ResponseEntity<Object> resBlank =
        handlerExceptionController.handleDefaultDataNotFound(exBlank, request);

    // VALIDACIONES
    assertAll(
        () -> {
          ProblemDetail bodyNull = assertInstanceOf(ProblemDetail.class, resNull.getBody());
          assertEquals(
              "Error interno: faltan datos iniciales obligatorios en la base de datos.",
              bodyNull.getDetail());
          ProblemDetail bodyBlank = assertInstanceOf(ProblemDetail.class, resBlank.getBody());
          assertEquals(
              "Error interno: faltan datos iniciales obligatorios en la base de datos.",
              bodyBlank.getDetail());
        });
  }

  /**
   * Comprueba el manejo de {@link MethodArgumentTypeMismatchException}.
   *
   * <p>Entrada: excepciones con tipo requerido {@code Integer} y con tipo {@code null}. Resultado
   * esperado: estado {@code 400 Bad Request}, detalle o bien indicando el tipo {@code Integer} o
   * bien un tipo genérico, y referencia a la documentación de la excepción como tipo del problema.
   */
  @Test
  @DisplayName("Test handler handleMethodArgumentTypeMismatch Ok y requiredType null")
  void handleMethodArgumentTypeMismatchOkTest() {

    // INPUT
    MethodParameter param = mock(MethodParameter.class);
    MethodArgumentTypeMismatchException exWithType =
        new MethodArgumentTypeMismatchException(
            "abc", Integer.class, "id", param, new RuntimeException());
    MethodArgumentTypeMismatchException exNullType =
        new MethodArgumentTypeMismatchException("abc", null, "id", param, new RuntimeException());

    // EJECUCIÓN
    ResponseEntity<Object> resWithType =
        handlerExceptionController.handleMethodArgumentTypeMismatch(exWithType, request);
    ResponseEntity<Object> resNullType =
        handlerExceptionController.handleMethodArgumentTypeMismatch(exNullType, request);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(resWithType);
          assertEquals(HttpStatus.BAD_REQUEST, resWithType.getStatusCode());
          ProblemDetail bodyWithType = assertInstanceOf(ProblemDetail.class, resWithType.getBody());
          assertEquals(
              "The parameter 'id' with value 'abc' must be of type 'Integer'.",
              bodyWithType.getDetail());
          assertEquals(
              URI.create(
                  "https://docs.spring.io/spring-framework/docs/current/javadoc-api/org/springframework/web/method/annotation/MethodArgumentTypeMismatchException.html"),
              bodyWithType.getType());

          ProblemDetail bodyNullType = assertInstanceOf(ProblemDetail.class, resNullType.getBody());
          assertEquals(
              "The parameter 'id' with value 'abc' must be of type 'a different type'.",
              bodyNullType.getDetail());
        });
  }

  /**
   * Comprueba el manejo de {@link UnexpectedTypeException}.
   *
   * <p>Entrada: excepción de validación. Resultado esperado: estado {@code 400 Bad Request}, título
   * específico y referencia a la documentación de Bean Validation como tipo del problema.
   */
  @Test
  @DisplayName("Test handler handleUnexpectedType Ok")
  void handleUnexpectedTypeOkTest() {

    // INPUT
    UnexpectedTypeException exInput = new UnexpectedTypeException("Unexpected validation type");

    // EJECUCIÓN
    ResponseEntity<Object> res = handlerExceptionController.handleUnexpectedType(exInput, request);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertEquals(HttpStatus.BAD_REQUEST, res.getStatusCode());
          ProblemDetail body = assertInstanceOf(ProblemDetail.class, res.getBody());
          assertEquals("UnexpectedTypeException: Unexpected Validation Type", body.getTitle());
          assertEquals(
              URI.create(
                  "https://jakarta.ee/specifications/bean-validation/3.0/apidocs/jakarta/validation/UnexpectedTypeException.html"),
              body.getType());
        });
  }

  /**
   * Comprueba el manejo de {@link IllegalArgumentException} con mensaje.
   *
   * <p>Entrada: excepción con detalle {@code "Argumento inválido"}. Resultado esperado: estado
   * {@code 400 Bad Request}, título de argumento de negocio inválido y detalle propagado.
   */
  @Test
  @DisplayName("Test handler handleIllegalArgument Ok")
  void handleIllegalArgumentOkTest() {

    // INPUT
    IllegalArgumentException exInput = new IllegalArgumentException("Argumento inválido");

    // EJECUCIÓN
    ResponseEntity<Object> res = handlerExceptionController.handleIllegalArgument(exInput, request);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertEquals(HttpStatus.BAD_REQUEST, res.getStatusCode());
          ProblemDetail body = assertInstanceOf(ProblemDetail.class, res.getBody());
          assertEquals("IllegalArgumentException: Invalid Business Argument", body.getTitle());
          assertEquals("Argumento inválido", body.getDetail());
        });
  }

  /**
   * Comprueba el detalle por defecto de argumento inválido sin mensaje útil.
   *
   * <p>Entrada: excepción con mensaje {@code null} y con espacios. Resultado esperado: detalle
   * genérico de violación de reglas de negocio en ambos casos.
   */
  @Test
  @DisplayName("Test handler handleIllegalArgument mensaje null y blanco")
  void handleIllegalArgumentNullAndBlankTest() {

    // INPUT
    IllegalArgumentException exNull = new IllegalArgumentException((String) null);
    IllegalArgumentException exBlank = new IllegalArgumentException("   ");

    // EJECUCIÓN
    ResponseEntity<Object> resNull =
        handlerExceptionController.handleIllegalArgument(exNull, request);
    ResponseEntity<Object> resBlank =
        handlerExceptionController.handleIllegalArgument(exBlank, request);

    // VALIDACIONES
    assertAll(
        () -> {
          ProblemDetail bodyNull = assertInstanceOf(ProblemDetail.class, resNull.getBody());
          assertEquals(
              "The request argument is invalid due to a violation of business rules.",
              bodyNull.getDetail());
          ProblemDetail bodyBlank = assertInstanceOf(ProblemDetail.class, resBlank.getBody());
          assertEquals(
              "The request argument is invalid due to a violation of business rules.",
              bodyBlank.getDetail());
        });
  }

  /**
   * Comprueba el manejo de {@link EmptyResultDataAccessException}.
   *
   * <p>Entrada: excepción indicando un resultado esperado. Resultado esperado: estado {@code 404
   * Not Found} con título de recurso no encontrado.
   */
  @Test
  @DisplayName("Test handler handleEmptyResultDataAccess Ok")
  void handleEmptyResultDataAccessOkTest() {

    // INPUT
    EmptyResultDataAccessException exInput = new EmptyResultDataAccessException(1);

    // EJECUCIÓN
    ResponseEntity<Object> res =
        handlerExceptionController.handleEmptyResultDataAccess(exInput, request);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertEquals(HttpStatus.NOT_FOUND, res.getStatusCode());
          ProblemDetail body = assertInstanceOf(ProblemDetail.class, res.getBody());
          assertEquals("EmptyResultDataAccessException: Resource Not Found", body.getTitle());
        });
  }

  /**
   * Comprueba el manejo de {@link DataIntegrityViolationException}.
   *
   * <p>Entrada: excepción por violación de restricciones. Resultado esperado: estado {@code 409
   * Conflict} con título de conflicto de datos.
   */
  @Test
  @DisplayName("Test handler handleDataIntegrityViolation Ok")
  void handleDataIntegrityViolationOkTest() {

    // INPUT
    DataIntegrityViolationException exInput =
        new DataIntegrityViolationException("Constraint violation");

    // EJECUCIÓN
    ResponseEntity<Object> res =
        handlerExceptionController.handleDataIntegrityViolation(exInput, request);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertEquals(HttpStatus.CONFLICT, res.getStatusCode());
          ProblemDetail body = assertInstanceOf(ProblemDetail.class, res.getBody());
          assertEquals("DataIntegrityViolationException: Data Conflict", body.getTitle());
        });
  }

  /**
   * Comprueba el manejo de {@link HttpMessageNotReadableException}.
   *
   * <p>Entrada: una excepción con causa raíz ({@code "JSON malformado"}) y otra sin causa.
   * Resultado esperado: estado {@code 400 Bad Request}; con causa se propaga su mensaje y sin ella
   * se devuelve un detalle genérico sobre JSON malformado.
   */
  @Test
  @DisplayName("Test handler handleHttpMessageNotReadable con y sin rootCause")
  void handleHttpMessageNotReadableOkTest() {

    // INPUT
    HttpInputMessage inputMessage = mock(HttpInputMessage.class);
    HttpMessageNotReadableException exWithCause =
        new HttpMessageNotReadableException(
            "Msg", new RuntimeException("JSON malformado"), inputMessage);
    HttpMessageNotReadableException exNoCause =
        new HttpMessageNotReadableException("Msg", inputMessage);

    // EJECUCIÓN
    ResponseEntity<Object> resWithCause =
        handlerExceptionController.handleHttpMessageNotReadable(
            exWithCause, new HttpHeaders(), HttpStatus.BAD_REQUEST, request);
    ResponseEntity<Object> resNoCause =
        handlerExceptionController.handleHttpMessageNotReadable(
            exNoCause, new HttpHeaders(), HttpStatus.BAD_REQUEST, request);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(resWithCause);
          assertEquals(HttpStatus.BAD_REQUEST, resWithCause.getStatusCode());
          ProblemDetail bodyWithCause =
              assertInstanceOf(ProblemDetail.class, resWithCause.getBody());
          assertEquals("JSON malformado", bodyWithCause.getDetail());

          ProblemDetail bodyNoCause = assertInstanceOf(ProblemDetail.class, resNoCause.getBody());
          assertEquals(
              "The request body could not be read or is malformed. Please check the JSON syntax and data types.",
              bodyNoCause.getDetail());
        });
  }

  /**
   * Comprueba el manejo de {@link ConstraintViolationException}.
   *
   * <p>Entrada: excepción con dos violaciones de restricción sobre el campo {@code email}.
   * Resultado esperado: estado {@code 400 Bad Request}, título de violación de restricción y una
   * propiedad {@code errors} no nula en el {@link ProblemDetail}.
   */
  @Test
  @DisplayName("Test handler handleConstraintViolation Ok")
  @SuppressWarnings("unchecked")
  void handleConstraintViolationOkTest() {

    // INPUT
    ConstraintViolation<Object> violation1 = mock(ConstraintViolation.class);
    ConstraintViolation<Object> violation2 = mock(ConstraintViolation.class);
    Path path = mock(Path.class);
    ConstraintViolationException exInput =
        new ConstraintViolationException(Set.of(violation1, violation2));

    // MOCKS
    when(path.toString()).thenReturn("email");
    when(violation1.getPropertyPath()).thenReturn(path);
    when(violation1.getMessage()).thenReturn("Email inválido");
    when(violation2.getPropertyPath()).thenReturn(path);
    when(violation2.getMessage()).thenReturn("Email obligatorio");

    // EJECUCIÓN
    ResponseEntity<Object> res =
        handlerExceptionController.handleConstraintViolation(exInput, request);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertEquals(HttpStatus.BAD_REQUEST, res.getStatusCode());
          ProblemDetail body = assertInstanceOf(ProblemDetail.class, res.getBody());
          assertEquals("ConstraintViolationException: Constraint Violation", body.getTitle());
          assertNotNull(body.getProperties().get("errors"));
        });
  }

  /**
   * Verifica el manejo de {@link MethodArgumentNotValidException} agrupando los errores por campo y
   * aplicando un mensaje por defecto cuando el mensaje del error es nulo.
   */
  @Test
  @DisplayName("Test handler handleMethodArgumentNotValid Ok")
  @SuppressWarnings("unchecked")
  void handleMethodArgumentNotValidOkTest() {

    // INPUT
    BindingResult bindingResult = mock(BindingResult.class);
    MethodArgumentNotValidException exInput = mock(MethodArgumentNotValidException.class);
    FieldError error1 = new FieldError("dto", "nombre", "El nombre es obligatorio");
    FieldError error2 = new FieldError("dto", "nombre", "Otro error en nombre");
    FieldError errorNullMsg = new FieldError("dto", "edad", null);

    // MOCKS
    when(exInput.getBindingResult()).thenReturn(bindingResult);
    when(exInput.getMessage()).thenReturn("Validation failed");
    when(bindingResult.getFieldErrors()).thenReturn(List.of(error1, error2, errorNullMsg));

    // EJECUCIÓN
    ResponseEntity<Object> res =
        handlerExceptionController.handleMethodArgumentNotValid(
            exInput, new HttpHeaders(), HttpStatus.BAD_REQUEST, request);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertEquals(HttpStatus.BAD_REQUEST, res.getStatusCode());
          ProblemDetail body = assertInstanceOf(ProblemDetail.class, res.getBody());
          assertEquals("MethodArgumentNotValidException: Validation Error", body.getTitle());
          Map<String, String> errors = (Map<String, String>) body.getProperties().get("errors");
          assertEquals("El nombre es obligatorio", errors.get("nombre"));
          assertEquals("Invalid value", errors.get("edad"));
        });
  }

  /**
   * Verifica el manejo de {@link ValidationException} devolviendo código 400 y el detalle del
   * error.
   */
  @Test
  @DisplayName("Test handler handleValidation Ok")
  void handleValidationOkTest() {

    // INPUT
    ValidationException exInput = new ValidationException("Error de validación");

    // EJECUCIÓN
    ResponseEntity<Object> res = handlerExceptionController.handleValidation(exInput, request);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertEquals(HttpStatus.BAD_REQUEST, res.getStatusCode());
          ProblemDetail body = assertInstanceOf(ProblemDetail.class, res.getBody());
          assertEquals("ValidationException: Validation Failed", body.getTitle());
          assertEquals("Error de validación", body.getDetail());
        });
  }

  /**
   * Verifica que ante una {@link ValidationException} con mensaje nulo o en blanco se devuelve el
   * detalle por defecto.
   */
  @Test
  @DisplayName("Test handler handleValidation mensaje null y blanco")
  void handleValidationNullAndBlankTest() {

    // INPUT
    ValidationException exNull = new ValidationException((String) null);
    ValidationException exBlank = new ValidationException("   ");

    // EJECUCIÓN
    ResponseEntity<Object> resNull = handlerExceptionController.handleValidation(exNull, request);
    ResponseEntity<Object> resBlank = handlerExceptionController.handleValidation(exBlank, request);

    // VALIDACIONES
    assertAll(
        () -> {
          ProblemDetail bodyNull = assertInstanceOf(ProblemDetail.class, resNull.getBody());
          assertEquals(
              "The request data is invalid. One or more validation rules were violated.",
              bodyNull.getDetail());
          ProblemDetail bodyBlank = assertInstanceOf(ProblemDetail.class, resBlank.getBody());
          assertEquals(
              "The request data is invalid. One or more validation rules were violated.",
              bodyBlank.getDetail());
        });
  }

  /**
   * Verifica el manejo de {@link RollbackException} devolviendo código 500 y el título esperado.
   */
  @Test
  @DisplayName("Test handler handleRollBack Ok")
  void handleRollBackOkTest() {

    // INPUT
    RollbackException exInput = new RollbackException("Error en transacción");

    // EJECUCIÓN
    ResponseEntity<Object> res = handlerExceptionController.handleRollBack(exInput, request);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, res.getStatusCode());
          ProblemDetail body = assertInstanceOf(ProblemDetail.class, res.getBody());
          assertEquals("RollbackException: Internal Server Error", body.getTitle());
        });
  }

  /**
   * Verifica todas las ramas del manejo de {@link HttpRequestMethodNotSupportedException},
   * incluyendo métodos permitidos y mensajes nulos o en blanco.
   */
  @Test
  @DisplayName("Test handler handleHttpRequestMethodNotSupported todas las ramas")
  void handleHttpRequestMethodNotSupportedAllBranchesTest() {

    // INPUT
    HttpRequestMethodNotSupportedException exWithMethods =
        new HttpRequestMethodNotSupportedException("POST", List.of("GET", "PUT"));
    HttpRequestMethodNotSupportedException exEmptyAndBlank =
        mock(HttpRequestMethodNotSupportedException.class);
    HttpRequestMethodNotSupportedException exNulls =
        mock(HttpRequestMethodNotSupportedException.class);

    // MOCKS
    when(exEmptyAndBlank.getMessage()).thenReturn("   ");
    when(exEmptyAndBlank.getSupportedHttpMethods()).thenReturn(Collections.emptySet());
    when(exNulls.getMessage()).thenReturn(null);
    when(exNulls.getSupportedHttpMethods()).thenReturn(null);

    // EJECUCIÓN
    ResponseEntity<Object> resWithMethods =
        handlerExceptionController.handleHttpRequestMethodNotSupported(
            exWithMethods, new HttpHeaders(), HttpStatus.METHOD_NOT_ALLOWED, request);
    ResponseEntity<Object> resEmptyAndBlank =
        handlerExceptionController.handleHttpRequestMethodNotSupported(
            exEmptyAndBlank, new HttpHeaders(), HttpStatus.METHOD_NOT_ALLOWED, request);
    ResponseEntity<Object> resNulls =
        handlerExceptionController.handleHttpRequestMethodNotSupported(
            exNulls, new HttpHeaders(), HttpStatus.METHOD_NOT_ALLOWED, request);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(resWithMethods);
          assertEquals(HttpStatus.METHOD_NOT_ALLOWED, resWithMethods.getStatusCode());
          ProblemDetail bodyWithMethods =
              assertInstanceOf(ProblemDetail.class, resWithMethods.getBody());
          assertNotNull(bodyWithMethods.getProperties().get("allowedMethods"));

          ProblemDetail bodyEmpty =
              assertInstanceOf(ProblemDetail.class, resEmptyAndBlank.getBody());
          assertEquals(
              "The HTTP method used for this resource is not supported. Please check the allowed methods.",
              bodyEmpty.getDetail());

          ProblemDetail bodyNulls = assertInstanceOf(ProblemDetail.class, resNulls.getBody());
          assertEquals(
              "The HTTP method used for this resource is not supported. Please check the allowed methods.",
              bodyNulls.getDetail());
        });
  }

  /**
   * Verifica todas las ramas del manejo de {@link PropertyReferenceException}, comprobando la
   * propiedad inválida y el detalle por defecto cuando el mensaje es nulo o en blanco.
   */
  @Test
  @DisplayName("Test handler handlePropertyReference todas las ramas")
  void handlePropertyReferenceAllBranchesTest() {

    // INPUT
    PropertyReferenceException exMsg =
        new PropertyReferenceException("campo", TypeInformation.OBJECT, Collections.emptyList());
    PropertyReferenceException exNull = mock(PropertyReferenceException.class);
    PropertyReferenceException exBlank = mock(PropertyReferenceException.class);

    // MOCKS
    when(exNull.getMessage()).thenReturn(null);
    when(exNull.getPropertyName()).thenReturn("campo");
    when(exBlank.getMessage()).thenReturn("   ");
    when(exBlank.getPropertyName()).thenReturn("campo");

    // EJECUCIÓN
    ResponseEntity<Object> resMsg =
        handlerExceptionController.handlePropertyReference(exMsg, request);
    ResponseEntity<Object> resNull =
        handlerExceptionController.handlePropertyReference(exNull, request);
    ResponseEntity<Object> resBlank =
        handlerExceptionController.handlePropertyReference(exBlank, request);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(resMsg);
          assertEquals(HttpStatus.BAD_REQUEST, resMsg.getStatusCode());
          ProblemDetail bodyMsg = assertInstanceOf(ProblemDetail.class, resMsg.getBody());
          assertEquals("campo", bodyMsg.getProperties().get("invalidProperty"));

          ProblemDetail bodyNull = assertInstanceOf(ProblemDetail.class, resNull.getBody());
          assertEquals(
              "The requested property for sorting or searching does not exist on the resource.",
              bodyNull.getDetail());

          ProblemDetail bodyBlank = assertInstanceOf(ProblemDetail.class, resBlank.getBody());
          assertEquals(
              "The requested property for sorting or searching does not exist on the resource.",
              bodyBlank.getDetail());
        });
  }

  /**
   * Verifica el manejo genérico de {@link Exception} devolviendo código 500 y un detalle seguro.
   */
  @Test
  @DisplayName("Test handler handleGenericException Ok")
  void handleGenericExceptionOkTest() {

    // INPUT
    Exception exInput = new Exception("Error interno inesperado");

    // EJECUCIÓN
    ResponseEntity<Object> res =
        handlerExceptionController.handleGenericException(exInput, request);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, res.getStatusCode());
          ProblemDetail body = assertInstanceOf(ProblemDetail.class, res.getBody());
          assertEquals("Internal Server Error", body.getTitle());
          assertEquals(
              "An unexpected internal server error occurred. Please try again later.",
              body.getDetail());
        });
  }
}
