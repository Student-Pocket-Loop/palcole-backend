package org.vedruna.palcole.application.promotions;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.vedruna.palcole.domain.model.Promotion;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;
import org.vedruna.palcole.domain.modelutils.PromotionSearchCriteria;
import org.vedruna.palcole.domain.ports.outbound.PromotionStorage;

/**
 * Tests unitarios de {@link SelectAllPromotionsUseCaseImpl}.
 *
 * <p>Cubren el listado paginado de promociones con criterios de búsqueda, usando un mock del puerto
 * de salida {@link PromotionStorage}.
 */
@ExtendWith(MockitoExtension.class)
class SelectAllPromotionsUseCaseImplTest {

  /** Mock del puerto de salida de persistencia de promociones. */
  @Mock private PromotionStorage promotionStorage;

  /** Caso de uso bajo prueba, con el mock anterior inyectado. */
  @InjectMocks private SelectAllPromotionsUseCaseImpl selectAllPromotionsUseCaseImpl;

  /**
   * Crea una promoción de prueba con los valores indicados.
   *
   * @param promotionId identificador de la promoción
   * @param title título de la promoción
   * @return promoción con precio original 20.00, descuento del 25 % y código VUELTA25
   */
  private Promotion crearPromotion(Integer promotionId, String title) {
    Promotion o = new Promotion();
    o.setPromotionId(promotionId);
    o.setCategoryId(1);
    o.setTitle(title);
    o.setDescription("Descuento por la vuelta al cole");
    o.setOriginalPrice(new BigDecimal("20.00"));
    o.setDiscountPrice(new BigDecimal("15.00"));
    o.setDiscountPercentage(25);
    o.setPromoCode("VUELTA25");
    o.setStartDate(LocalDate.of(2026, 9, 1));
    o.setEndDate(LocalDate.of(2026, 9, 30));
    return o;
  }

  /**
   * Verifica que se devuelve la página de promociones según los criterios de búsqueda.
   *
   * <p>Entrada: página 0 de 10 elementos sin orden y criterios vacíos. El mock devuelve dos
   * promociones y se validan tamaño, total de elementos e igualdad con la esperada.
   */
  @Test
  @DisplayName("Test caso de uso selectAllPromotions Ok")
  void selectAllPromotionsOkTest() {

    // INPUT
    PageableModel pageableInput = new PageableModel(0, 10, "UNSORTED");
    PromotionSearchCriteria searchCriteria = new PromotionSearchCriteria();

    // ESPERADO
    PageModel<Promotion> pageEsperado =
        new PageModel<>(
            List.of(crearPromotion(1, "Papelería"), crearPromotion(2, "Mochilas")), 2, 1, 2, 10, 0);

    // MOCKS
    when(promotionStorage.selectAllPromotions(pageableInput, searchCriteria))
        .thenReturn(pageEsperado);

    // EJECUCIÓN
    PageModel<Promotion> res =
        selectAllPromotionsUseCaseImpl.selectAllPromotions(pageableInput, searchCriteria);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertEquals(2, res.getContent().size());
          assertEquals(2, res.getTotalElements());
          assertEquals(pageEsperado, res);
        });
    verify(promotionStorage).selectAllPromotions(pageableInput, searchCriteria);
  }

  /**
   * Verifica el caso de error ante una propiedad de ordenación no válida.
   *
   * <p>Entrada: orden "inexistente: ASC". El mock lanza {@link IllegalArgumentException} con el
   * mensaje "Propiedad de ordenación inválida", que se propaga al llamador.
   */
  @Test
  @DisplayName("Test caso de uso selectAllPromotions Ko")
  void selectAllPromotionsKoTest() {

    // INPUT
    PageableModel pageableInput = new PageableModel(0, 10, "inexistente: ASC");
    PromotionSearchCriteria searchCriteria = new PromotionSearchCriteria();

    // MOCKS
    when(promotionStorage.selectAllPromotions(pageableInput, searchCriteria))
        .thenThrow(new IllegalArgumentException("Propiedad de ordenación inválida"));

    // EJECUCIÓN Y VALIDACIONES
    IllegalArgumentException ex =
        assertThrows(
            IllegalArgumentException.class,
            () ->
                selectAllPromotionsUseCaseImpl.selectAllPromotions(pageableInput, searchCriteria));

    assertEquals("Propiedad de ordenación inválida", ex.getMessage());
  }
}
