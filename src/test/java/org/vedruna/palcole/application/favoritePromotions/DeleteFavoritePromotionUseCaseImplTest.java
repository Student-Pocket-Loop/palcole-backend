package org.vedruna.palcole.application.favoritePromotions;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.vedruna.palcole.domain.exception.favoritePromotions.FavoritePromotionNotFoundException;
import org.vedruna.palcole.domain.ports.outbound.FavoritePromotionStorage;

/**
 * Tests unitarios de {@link DeleteFavoritePromotionUseCaseImpl}.
 *
 * <p>Cubren el borrado de promociones favoritas en la capa de aplicación, usando un mock del puerto
 * de salida {@link FavoritePromotionStorage}.
 */
@ExtendWith(MockitoExtension.class)
class DeleteFavoritePromotionUseCaseImplTest {

  /** Mock del puerto de salida de persistencia de promociones favoritas. */
  @Mock private FavoritePromotionStorage favoritePromotionStorage;

  /** Caso de uso bajo prueba, con el mock anterior inyectado. */
  @InjectMocks private DeleteFavoritePromotionUseCaseImpl deleteFavoritePromotionUseCaseImpl;

  /**
   * Verifica que el borrado se completa sin excepciones cuando el favorito existe.
   *
   * <p>Entrada: usuario 1 y promoción 10. El mock no lanza error y se comprueba que se invoca una
   * única vez con la clave indicada.
   */
  @Test
  @DisplayName("Test caso de uso deleteFavoritePromotion Ok")
  void deleteFavoritePromotionOkTest() {

    // INPUT
    Integer userIdInput = 1;
    Integer promotionIdInput = 10;

    // MOCKS
    doNothing()
        .when(favoritePromotionStorage)
        .deleteFavoritePromotion(userIdInput, promotionIdInput);

    // EJECUCIÓN Y VALIDACIONES
    assertDoesNotThrow(
        () ->
            deleteFavoritePromotionUseCaseImpl.deleteFavoritePromotion(
                userIdInput, promotionIdInput));
    verify(favoritePromotionStorage).deleteFavoritePromotion(userIdInput, promotionIdInput);
  }

  /**
   * Verifica el caso de error cuando el favorito a borrar no existe.
   *
   * <p>Entrada: usuario 99 y promoción 98. El mock lanza {@link FavoritePromotionNotFoundException}
   * y se comprueba el mensaje "No se encuentra el favorito de promoción con userId: 99 e
   * promotionId: 98".
   */
  @Test
  @DisplayName("Test caso de uso deleteFavoritePromotion Ko")
  void deleteFavoritePromotionKoTest() {

    // INPUT
    Integer userIdInput = 99;
    Integer promotionIdInput = 98;

    // MOCKS
    doThrow(new FavoritePromotionNotFoundException(99, 98))
        .when(favoritePromotionStorage)
        .deleteFavoritePromotion(userIdInput, promotionIdInput);

    // EJECUCIÓN Y VALIDACIONES
    FavoritePromotionNotFoundException ex =
        assertThrows(
            FavoritePromotionNotFoundException.class,
            () ->
                deleteFavoritePromotionUseCaseImpl.deleteFavoritePromotion(
                    userIdInput, promotionIdInput));

    assertEquals(
        "No se encuentra el favorito de promoción con userId: 99 e promotionId: 98",
        ex.getMessage());
  }
}
