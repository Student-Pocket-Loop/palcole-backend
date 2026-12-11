package org.vedruna.palcole.controller.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * DTO de respuesta estándar con un mensaje informativo.
 *
 * <p>Se emplea en los endpoints de prueba para devolver una carga simple al cliente. Lombok genera
 * el constructor de todos los argumentos, los getters, los setters y los métodos de igualdad.
 */
@Schema(description = "Respuesta estándar con un mensaje informativo")
@Data
@AllArgsConstructor
public class MainDto {

  /** Mensaje informativo devuelto por el servidor. */
  @Schema(
      description = "Mensaje informativo devuelto por el servidor",
      example = "Servicio funcionando correctamente")
  String message;
}
