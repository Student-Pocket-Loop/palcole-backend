package org.vedruna.palcole.domain.modelutils;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Tests unitarios de {@link PageableModel}.
 *
 * <p>Cubre el constructor vacío (valores por defecto), el constructor parametrizado, los
 * setters/getters y la implementación de {@code equals}/{@code hashCode}. Incluye un método
 * auxiliar {@link #crearPageableModel(int, int, String)} para construir instancias de forma concisa
 * en los tests de igualdad.
 */
class PageableModelTest {

  /**
   * Método auxiliar que crea un {@link PageableModel} con los valores indicados.
   *
   * @param page número de página
   * @param size tamaño de página
   * @param sort criterio de ordenación
   * @return nueva instancia configurada
   */
  private PageableModel crearPageableModel(int page, int size, String sort) {
    return new PageableModel(page, size, sort);
  }

  /**
   * Comprueba setters y getters tras construir con el constructor vacío.
   *
   * <p>Entrada: página {@code 1}, tamaño {@code 20} y ordenación {@code "name: ASC"}. Resultado
   * esperado: los getters devuelven esos valores.
   */
  @Test
  @DisplayName("Test constructor vacío y setters/getters Ok")
  void constructorVacioYSettersGettersOkTest() {

    // INPUT
    int pageInput = 1;
    int sizeInput = 20;
    String sortInput = "name: ASC";

    // EJECUCIÓN
    PageableModel res = new PageableModel();
    res.setPage(pageInput);
    res.setSize(sizeInput);
    res.setSort(sortInput);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertEquals(pageInput, res.getPage());
          assertEquals(sizeInput, res.getSize());
          assertEquals(sortInput, res.getSort());
        });
  }

  /**
   * Comprueba los valores por defecto del constructor vacío.
   *
   * <p>Resultado esperado: {@code page} y {@code size} valen {@code 0}, y {@code sort} es {@code
   * null}.
   */
  @Test
  @DisplayName("Test constructor vacío valores por defecto Ok")
  void constructorVacioValoresPorDefectoOkTest() {

    // EJECUCIÓN
    PageableModel res = new PageableModel();

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertEquals(0, res.getPage());
          assertEquals(0, res.getSize());
          assertNull(res.getSort());
        });
  }

  /**
   * Comprueba el constructor parametrizado.
   *
   * <p>Entrada: página {@code 0}, tamaño {@code 10} y ordenación {@code "UNSORTED"}. Resultado
   * esperado: los getters devuelven esos valores.
   */
  @Test
  @DisplayName("Test constructor con parámetros Ok")
  void constructorConParametrosOkTest() {

    // INPUT
    int pageInput = 0;
    int sizeInput = 10;
    String sortInput = "UNSORTED";

    // EJECUCIÓN
    PageableModel res = crearPageableModel(pageInput, sizeInput, sortInput);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertEquals(pageInput, res.getPage());
          assertEquals(sizeInput, res.getSize());
          assertEquals(sortInput, res.getSort());
        });
  }

  /**
   * Comprueba la igualdad y el hash de dos modelos con los mismos valores.
   *
   * <p>Resultado esperado: un objeto es igual a sí mismo, dos instancias equivalentes son iguales y
   * comparten el mismo {@code hashCode}.
   */
  @Test
  @DisplayName("Test equals y hashCode Ok")
  void equalsYHashCodeOkTest() {

    // INPUT
    PageableModel model1 = crearPageableModel(0, 10, "UNSORTED");
    PageableModel model2 = crearPageableModel(0, 10, "UNSORTED");

    // EJECUCIÓN Y VALIDACIONES
    assertAll(
        () -> {
          assertTrue(model1.equals(model1));
          assertEquals(model1, model2);
          assertEquals(model1.hashCode(), model2.hashCode());
        });
  }

  /**
   * Comprueba la desigualdad frente a {@code null}, otro tipo y valores distintos.
   *
   * <p>Resultado esperado: {@code equals} devuelve {@code false} al comparar con {@code null}, con
   * un {@link String} y con modelos que difieren en página, tamaño u ordenación.
   */
  @Test
  @DisplayName("Test equals y hashCode Ko")
  void equalsYHashCodeKoTest() {

    // INPUT
    PageableModel modelBase = crearPageableModel(0, 10, "UNSORTED");
    PageableModel modelDistintaPage = crearPageableModel(1, 10, "UNSORTED");
    PageableModel modelDistintoSize = crearPageableModel(0, 20, "UNSORTED");
    PageableModel modelDistintoSort = crearPageableModel(0, 10, "name: DESC");

    // EJECUCIÓN Y VALIDACIONES
    assertAll(
        () -> {
          assertFalse(modelBase.equals(null));
          assertFalse(modelBase.equals("otroTipo"));
          assertNotEquals(modelBase, modelDistintaPage);
          assertNotEquals(modelBase, modelDistintoSize);
          assertNotEquals(modelBase, modelDistintoSort);
        });
  }
}
