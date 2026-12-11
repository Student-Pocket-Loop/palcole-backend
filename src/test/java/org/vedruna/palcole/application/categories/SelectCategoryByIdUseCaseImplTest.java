package org.vedruna.palcole.application.categories;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.vedruna.palcole.domain.exception.categories.CategoryNotFoundException;
import org.vedruna.palcole.domain.model.Category;
import org.vedruna.palcole.domain.ports.outbound.CategoryStorage;

/**
 * Tests unitarios de {@link SelectCategoryByIdUseCaseImpl}.
 *
 * <p>Cubren la consulta de una categoría por identificador en la capa de aplicación, usando un mock
 * del puerto de salida {@link CategoryStorage}.
 */
@ExtendWith(MockitoExtension.class)
class SelectCategoryByIdUseCaseImplTest {

  /** Mock del puerto de salida de persistencia de categorías. */
  @Mock private CategoryStorage categoryStorage;

  /** Caso de uso bajo prueba, con el mock anterior inyectado. */
  @InjectMocks private SelectCategoryByIdUseCaseImpl selectCategoryByIdUseCaseImpl;

  /**
   * Crea una categoría de prueba con los valores indicados.
   *
   * @param categoryId identificador de la categoría
   * @param name nombre de la categoría
   * @return categoría con los datos proporcionados
   */
  private Category crearCategory(Integer categoryId, String name) {
    Category o = new Category();
    o.setCategoryId(categoryId);
    o.setName(name);
    return o;
  }

  /**
   * Verifica que se devuelve la categoría existente cuando el id es válido.
   *
   * <p>Entrada: id 1. El mock devuelve la categoría "Libros"; se comprueba que el resultado no es
   * nulo y coincide con la almacenada.
   */
  @Test
  @DisplayName("Test caso de uso selectCategoryById Ok")
  void selectCategoryByIdOkTest() {

    // INPUT
    Integer categoryIdInput = 1;

    // ESPERADO
    Category categoryEsperado = crearCategory(1, "Libros");

    // MOCKS
    when(categoryStorage.findCategoryById(categoryIdInput)).thenReturn(categoryEsperado);

    // EJECUCIÓN
    Category res = selectCategoryByIdUseCaseImpl.selectCategoryById(categoryIdInput);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertEquals(categoryEsperado, res);
        });
    verify(categoryStorage).findCategoryById(categoryIdInput);
  }

  /**
   * Verifica el caso de error cuando la categoría no existe.
   *
   * <p>Entrada: id 99. El mock lanza {@link CategoryNotFoundException} y se comprueba que el
   * mensaje es "No se encuentra la categoría con id: 99".
   */
  @Test
  @DisplayName("Test caso de uso selectCategoryById Ko")
  void selectCategoryByIdKoTest() {

    // INPUT
    Integer categoryIdInput = 99;

    // MOCKS
    when(categoryStorage.findCategoryById(categoryIdInput))
        .thenThrow(new CategoryNotFoundException(99));

    // EJECUCIÓN Y VALIDACIONES
    CategoryNotFoundException ex =
        assertThrows(
            CategoryNotFoundException.class,
            () -> selectCategoryByIdUseCaseImpl.selectCategoryById(categoryIdInput));

    assertEquals("No se encuentra la categoría con id: 99", ex.getMessage());
  }
}
