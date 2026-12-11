package org.vedruna.palcole.infrastructure.adapters.util;

import java.util.ArrayList;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.vedruna.palcole.domain.modelutils.PageableModel;

/**
 * Utilidad de la capa de adaptadores de entrada encargada de traducir los modelos de paginación del
 * dominio ({@link PageableModel}) a los tipos de Spring Data ({@link Pageable} y {@link
 * PageRequest}).
 *
 * <p>Centraliza la construcción de la ordenación y aplica valores por defecto seguros para evitar
 * que parámetros de paginación inválidos provoquen excepciones en la capa de persistencia.
 */
public final class PageableUtils {

  /** Constructor privado para impedir la instanciación de esta clase de utilidades estáticas. */
  private PageableUtils() {}

  /**
   * Convierte un {@link PageableModel} en un {@link Pageable} de Spring Data.
   *
   * <p>Si el modelo es {@code null} se devuelve una página inicial de veinte elementos sin
   * ordenación.
   *
   * @param pageableModel modelo de paginación del dominio, puede ser {@code null}
   * @return la paginación equivalente de Spring Data
   */
  public static Pageable toPageable(PageableModel pageableModel) {
    if (pageableModel == null) {
      return PageRequest.of(0, 20);
    }
    return toPageRequest(pageableModel.getPage(), pageableModel.getSize(), pageableModel.getSort());
  }

  /**
   * Construye un {@link PageRequest} saneando el número de página, el tamaño y la ordenación.
   *
   * <p>Los valores negativos o nulos se normalizan (página mínima cero, tamaño mínimo uno). La
   * ordenación se interpreta como una lista separada por comas de propiedades, cada una con un
   * sufijo opcional {@code :ASC} o {@code :DESC}; si está vacía, es {@code UNSORTED} o solo
   * contiene tokens inválidos, se devuelve una petición sin ordenación.
   *
   * @param page número de página solicitado (base cero)
   * @param size tamaño de página solicitado
   * @param sort cadena de ordenación en formato {@code propiedad:direccion}, puede ser {@code null}
   * @return la petición de página lista para usarse en repositorios
   */
  public static PageRequest toPageRequest(int page, int size, String sort) {
    int safePage = Math.max(page, 0);
    int safeSize = Math.max(size, 1);

    if (sort == null || sort.isBlank() || sort.equalsIgnoreCase("UNSORTED")) {
      return PageRequest.of(safePage, safeSize);
    }

    List<Sort.Order> orders = new ArrayList<>();
    for (String token : sort.split(",")) {
      String trimmed = token.trim();
      if (trimmed.isEmpty()) {
        continue;
      }
      String[] parts = trimmed.split(":");
      String property = parts[0].trim();
      if (property.isEmpty()) {
        continue;
      }
      Sort.Direction direction =
          (parts.length > 1 && parts[1].trim().equalsIgnoreCase("DESC"))
              ? Sort.Direction.DESC
              : Sort.Direction.ASC;
      orders.add(new Sort.Order(direction, property));
    }

    return orders.isEmpty()
        ? PageRequest.of(safePage, safeSize)
        : PageRequest.of(safePage, safeSize, Sort.by(orders));
  }
}
