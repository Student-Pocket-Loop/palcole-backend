package org.vedruna.palcole.application.promotions;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.vedruna.palcole.domain.model.Promotion;
import org.vedruna.palcole.domain.ports.outbound.PromotionStorage;

/**
 * Tests unitarios de {@link NewPromotionUseCaseImpl}.
 *
 * <p>Cubren la creación de promociones en la capa de aplicación, incluidas las validaciones de
 * fechas y precios previas a la persistencia, con un mock de {@link PromotionStorage}.
 */
@ExtendWith(MockitoExtension.class)
class NewPromotionUseCaseImplTest {

  /** Mock del puerto de salida de persistencia de promociones. */
  @Mock private PromotionStorage promotionStorage;

  /** Caso de uso bajo prueba, con el mock anterior inyectado. */
  @InjectMocks private NewPromotionUseCaseImpl newPromotionUseCaseImpl;

  /**
   * Crea una promoción de prueba con los valores indicados.
   *
   * @param promotionId identificador de la promoción (nulo si aún no está persistida)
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
   * Verifica que la promoción se crea correctamente.
   *
   * <p>Entrada: promoción sin id "Papelería". El mock devuelve la promoción persistida con id 3; se
   * comprueba que el resultado no es nulo y coincide con la esperada.
   */
  @Test
  @DisplayName("Test caso de uso newPromotion Ok")
  void newPromotionOkTest() {

    // INPUT
    Promotion newPromotionInput = crearPromotion(null, "Papelería");

    // ESPERADO
    Promotion promotionEsperado = crearPromotion(3, "Papelería");

    // MOCKS
    Promotion promotionCreadoMock = crearPromotion(3, "Papelería");

    when(promotionStorage.insertPromotion(newPromotionInput)).thenReturn(promotionCreadoMock);

    // EJECUCIÓN
    Promotion res = newPromotionUseCaseImpl.newPromotion(newPromotionInput);

    // VALIDACIONES
    assertAll(
        () -> {
          assertNotNull(res);
          assertEquals(promotionEsperado, res);
        });
    verify(promotionStorage).insertPromotion(newPromotionInput);
  }

  /**
   * Verifica el caso de error por conflicto de integridad al insertar.
   *
   * <p>Entrada: promoción sin id "Papelería". El mock lanza {@link DataIntegrityViolationException}
   * con el mensaje "Conflicto con los datos existentes", que se propaga y se verifica como no nulo.
   */
  @Test
  @DisplayName("Test caso de uso newPromotion Ko")
  void newPromotionKoTest() {

    // INPUT
    Promotion newPromotionInput = crearPromotion(null, "Papelería");

    // MOCKS
    when(promotionStorage.insertPromotion(newPromotionInput))
        .thenThrow(new DataIntegrityViolationException("Conflicto con los datos existentes"));

    // EJECUCIÓN Y VALIDACIONES
    DataIntegrityViolationException ex =
        assertThrows(
            DataIntegrityViolationException.class,
            () -> newPromotionUseCaseImpl.newPromotion(newPromotionInput));

    assertNotNull(ex.getMessage());
    verify(promotionStorage).insertPromotion(newPromotionInput);
  }

  /**
   * Verifica el rechazo cuando la fecha de fin es anterior a la de inicio.
   *
   * <p>Entrada: promoción con fecha de fin 01/08/2026, anterior a la de inicio 01/09/2026. Se
   * espera {@link IllegalArgumentException} con el mensaje "La fecha de fin no puede ser anterior a
   * la fecha de inicio" y que no se invoque al puerto de persistencia.
   */
  @Test
  @DisplayName("Test caso de uso newPromotion Ko (fecha de fin anterior a la de inicio)")
  void newPromotionKoFechasTest() {

    // INPUT
    Promotion newPromotionInput = crearPromotion(null, "Papelería");
    newPromotionInput.setEndDate(LocalDate.of(2026, 8, 1));

    // EJECUCIÓN Y VALIDACIONES
    IllegalArgumentException ex =
        assertThrows(
            IllegalArgumentException.class,
            () -> newPromotionUseCaseImpl.newPromotion(newPromotionInput));

    assertEquals("La fecha de fin no puede ser anterior a la fecha de inicio", ex.getMessage());
    verify(promotionStorage, never()).insertPromotion(any(Promotion.class));
  }

  /**
   * Verifica el rechazo cuando el precio con descuento supera al original.
   *
   * <p>Entrada: promoción con precio con descuento 25.00 y precio original 20.00. Se espera {@link
   * IllegalArgumentException} con el mensaje "El precio con descuento no puede superar al precio
   * original" y que no se invoque al puerto de persistencia.
   */
  @Test
  @DisplayName("Test caso de uso newPromotion Ko (precio con descuento mayor al original)")
  void newPromotionKoPrecioTest() {

    // INPUT
    Promotion newPromotionInput = crearPromotion(null, "Papelería");
    newPromotionInput.setDiscountPrice(new BigDecimal("25.00"));

    // EJECUCIÓN Y VALIDACIONES
    IllegalArgumentException ex =
        assertThrows(
            IllegalArgumentException.class,
            () -> newPromotionUseCaseImpl.newPromotion(newPromotionInput));

    assertEquals("El precio con descuento no puede superar al precio original", ex.getMessage());
    verify(promotionStorage, never()).insertPromotion(any(Promotion.class));
  }
}
