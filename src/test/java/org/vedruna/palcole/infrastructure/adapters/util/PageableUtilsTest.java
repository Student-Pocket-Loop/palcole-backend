package org.vedruna.palcole.infrastructure.adapters.util;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.vedruna.palcole.domain.modelutils.PageableModel;

/**
 * Tests unitarios de {@link PageableUtils} para la conversión de parámetros de paginación y
 * ordenación.
 */
class PageableUtilsTest {

  /**
   * Comprueba que {@code toPageable} devuelve la paginación por defecto cuando recibe {@code null}.
   */
  @Test
  @DisplayName("Convierte PageableModel nulo a paginación por defecto")
  void toPageableNullUsesDefaults() {
    assertEquals(PageRequest.of(0, 20), PageableUtils.toPageable(null));
  }

  /**
   * Comprueba que {@code toPageable} normaliza valores negativos o cero de página y tamaño y
   * conserva la ordenación.
   */
  @Test
  @DisplayName("Normaliza página y tamaño inválidos y conserva el orden")
  void toPageableNormalizesValuesAndSort() {
    PageableModel pageableModel = new PageableModel(-2, 0, "title:DESC");

    assertEquals(
        PageRequest.of(0, 1, Sort.by(Sort.Order.desc("title"))),
        PageableUtils.toPageable(pageableModel));
  }

  /**
   * Comprueba que {@code toPageRequest} trata los formatos vacíos, nulos o {@code unsorted} como
   * peticiones sin ordenación.
   */
  @Test
  @DisplayName("Trata los formatos sin ordenación como no ordenados")
  void toPageRequestUnsortedInputs() {
    PageRequest expected = PageRequest.of(1, 5);

    assertEquals(expected, PageableUtils.toPageRequest(1, 5, null));
    assertEquals(expected, PageableUtils.toPageRequest(1, 5, "  "));
    assertEquals(expected, PageableUtils.toPageRequest(1, 5, "unsorted"));
  }

  /** Comprueba que {@code toPageRequest} interpreta y combina múltiples criterios de ordenación. */
  @Test
  @DisplayName("Convierte y ordena varios campos")
  void toPageRequestParsesMultipleSortOrders() {
    PageRequest expected =
        PageRequest.of(2, 10, Sort.by(Sort.Order.desc("createdAt"), Sort.Order.asc("amount")));

    assertEquals(expected, PageableUtils.toPageRequest(2, 10, " createdAt: dEsC, amount:ASC "));
  }

  /** Comprueba que {@code toPageRequest} ignora tokens vacíos y propiedades sin nombre. */
  @Test
  @DisplayName("Ignora tokens vacíos y propiedades sin nombre")
  void toPageRequestIgnoresEmptySortTokens() {
    assertEquals(PageRequest.of(0, 10), PageableUtils.toPageRequest(0, 10, ", :DESC, "));
  }

  /**
   * Comprueba que {@code toPageRequest} utiliza dirección ascendente por defecto cuando falta o no
   * es {@code DESC}.
   */
  @Test
  @DisplayName("Usa ASC cuando la dirección está ausente o no es DESC")
  void toPageRequestDefaultsDirectionToAscending() {
    PageRequest expected =
        PageRequest.of(0, 10, Sort.by(Sort.Order.asc("title"), Sort.Order.asc("amount")));

    assertEquals(expected, PageableUtils.toPageRequest(0, 10, "title,amount:sideways"));
  }
}
