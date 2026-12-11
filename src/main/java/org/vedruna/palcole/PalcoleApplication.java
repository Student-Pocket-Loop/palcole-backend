package org.vedruna.palcole;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

/**
 * Clase principal de arranque de la aplicación Spring Boot PalCole.
 *
 * <p>Habilita la configuración automática de Spring Boot y el soporte de caché mediante
 * {@code @EnableCaching}.
 */
@SpringBootApplication
@EnableCaching
public class PalcoleApplication {

  /**
   * Punto de entrada de la aplicación.
   *
   * @param args argumentos de línea de comandos pasados al iniciar la aplicación.
   */
  public static void main(String[] args) {
    SpringApplication.run(PalcoleApplication.class, args);
  }
}
