package org.vedruna.palcole.controller.impl;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RestController;
import org.vedruna.palcole.controller.MainController;
import org.vedruna.palcole.controller.dto.MainDto;

/**
 * Implementación REST de {@link MainController}.
 *
 * <p>Agrupa los endpoints de prueba de acceso público, privado y de administración, devolviendo
 * mensajes informativos envueltos en {@link MainDto}. Permite peticiones CORS desde el frontend
 * local {@code http://localhost:4321}.
 */
@CrossOrigin(origins = "http://localhost:4321")
@RestController
public class MainControllerImpl implements MainController {

  /**
   * Responde al endpoint público sin requerir autenticación.
   *
   * @return respuesta 200 OK con el mensaje de la zona pública.
   */
  public ResponseEntity<MainDto> index() {
    return ResponseEntity.ok(new MainDto("Hello world desde endpoint publico"));
  }

  /**
   * Responde al endpoint privado para usuarios autenticados.
   *
   * @return respuesta 200 OK con el mensaje de la zona privada.
   */
  public ResponseEntity<MainDto> privateIndex() {
    return ResponseEntity.ok(new MainDto("Hello world desde endpoint private"));
  }

  /**
   * Responde al endpoint restringido a administradores.
   *
   * @return respuesta 200 OK con el mensaje del panel de administración.
   */
  public ResponseEntity<MainDto> adminIndex() {
    return ResponseEntity.ok(new MainDto("Hello world desde endpoint protegido para admin"));
  }
}
