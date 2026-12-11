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
 * Tests unitarios de {@link UpdateCategoryUseCaseImpl}.
 *
 * <p>Cubren la actualización de categorías en la capa de aplicación, usando un mock del puerto de
 * salida {@link CategoryStorage}.
 */
@ExtendWith(MockitoExtension.class)
class UpdateCategoryUseCaseImplTest {

  /** Mock del puerto de salida de persistencia de categorías. */
  @Mock private CategoryStorage categoryStorage;

  /** Caso de uso bajo prueba, con el mock anterior inyectado. */
  @InjectMocks private UpdateCategoryUseCaseImpl updateCategoryUseCaseImpl;

  /**
   * Crea una categoría de prueba con los valores indicados.
   *
   * @param categoryId identificador de la categoría (nulo si aún no está persistida)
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
   * Verifica que la categoría existente se actualiza correctamente.
   *
   * <p>Entrada: id 1 y datos con nombre "Material escolar". El mock devuelve la categoría
   * actualizada y se comprueba que el resultado coincide con la esperada.
   */
  @Test
  @DisplayName("Test caso de uso updateCategory Ok")
  void updateCategoryOkTest() {

    // INPUT
    Integer categoryIdInput = 1;
    Category newCategoryInput = crearCategory(null, "Material escolar");

    // ESPERADO
    Category categoryEsperado = crearCategory(1, "Material escolar");

    // MOCKS
    Category categoryActualizadoMock = crearCategory(1, "Material escolar");

    when(categoryStorage.updateCategory(categoryIdInput, newCategoryInput))
        .thenReturn(categoryActualizadoMock);

    // EJECUCIÓN
    Category res = updateCategoryUseCaseImpl.updateCategory(categoryIdInput, newCategoryInput);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertEquals(categoryEsperado, res);
        });
    verify(categoryStorage).updateCategory(categoryIdInput, newCategoryInput);
  }

  /**
   * Verifica el caso de error cuando la categoría a actualizar no existe.
   *
   * <p>Entrada: id 99. El mock lanza {@link CategoryNotFoundException} y se comprueba que el
   * mensaje es "No se encuentra la categoría con id: 99".
   */
  @Test
  @DisplayName("Test caso de uso updateCategory Ko")
  void updateCategoryKoTest() {

    // INPUT
    Integer categoryIdInput = 99;
    Category newCategoryInput = crearCategory(null, "Material escolar");

    // MOCKS
    when(categoryStorage.updateCategory(categoryIdInput, newCategoryInput))
        .thenThrow(new CategoryNotFoundException(99));

    // EJECUCIÓN Y VALIDACIONES
    CategoryNotFoundException ex =
        assertThrows(
            CategoryNotFoundException.class,
            () -> updateCategoryUseCaseImpl.updateCategory(categoryIdInput, newCategoryInput));

    assertEquals("No se encuentra la categoría con id: 99", ex.getMessage());
    verify(categoryStorage).updateCategory(categoryIdInput, newCategoryInput);
  }
}
