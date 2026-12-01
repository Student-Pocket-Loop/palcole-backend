package org.vedruna.palcole.infrastructure.adapters.util;

import java.util.ArrayList;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.vedruna.palcole.domain.modelutils.PageableModel;

/**
 * Utilidad compartida para convertir {@link PageableModel} a {@link PageRequest} de forma segura.
 */
public final class PageableUtils {

  private PageableUtils() {}

  public static Pageable toPageable(PageableModel pageableModel) {
    if (pageableModel == null) {
      return PageRequest.of(0, 20);
    }
    return toPageRequest(pageableModel.getPage(), pageableModel.getSize(), pageableModel.getSort());
  }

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
