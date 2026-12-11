package org.vedruna.palcole.controller.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.vedruna.palcole.controller.dto.MainDto;

/**
 * Tests unitarios de {@link MainControllerImpl}.
 *
 * <p>Verifica los tres endpoints de prueba de la API (público, privado y de administrador),
 * comprobando que cada uno responde {@code 200 OK} con un cuerpo {@link MainDto} que contiene el
 * mensaje esperado. No requiere mocks porque el controlador no depende de otros componentes.
 */
class MainControllerImplTest {

  /** Controlador bajo prueba, reiniciado antes de cada test. */
  private MainControllerImpl mainController;

  /** Crea una instancia limpia del controlador antes de cada test. */
  @BeforeEach
  void setUp() {
    mainController = new MainControllerImpl();
  }

  /**
   * Comprueba el endpoint público {@code index()}.
   *
   * <p>Resultado esperado: estado {@code 200 OK} y cuerpo no nulo con el mensaje {@code "Hello
   * world desde endpoint publico"}.
   */
  @Test
  void testIndex() {
    ResponseEntity<MainDto> response = mainController.index();

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertNotNull(response.getBody());
    assertEquals("Hello world desde endpoint publico", response.getBody().getMessage());
  }

  /**
   * Comprueba el endpoint privado {@code privateIndex()}.
   *
   * <p>Resultado esperado: estado {@code 200 OK} y cuerpo no nulo con el mensaje {@code "Hello
   * world desde endpoint private"}.
   */
  @Test
  void testPrivateIndex() {
    ResponseEntity<MainDto> response = mainController.privateIndex();

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertNotNull(response.getBody());
    assertEquals("Hello world desde endpoint private", response.getBody().getMessage());
  }

  /**
   * Comprueba el endpoint protegido para administradores {@code adminIndex()}.
   *
   * <p>Resultado esperado: estado {@code 200 OK} y cuerpo no nulo con el mensaje {@code "Hello
   * world desde endpoint protegido para admin"}.
   */
  @Test
  void testAdminIndex() {
    ResponseEntity<MainDto> response = mainController.adminIndex();

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertNotNull(response.getBody());
    assertEquals(
        "Hello world desde endpoint protegido para admin", response.getBody().getMessage());
  }
}
