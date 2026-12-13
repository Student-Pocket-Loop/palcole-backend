package org.vedruna.palcole.application.favoritePromotions;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.vedruna.palcole.domain.model.FavoritePromotion;
import org.vedruna.palcole.domain.ports.outbound.FavoritePromotionStorage;

/** Prueba unitaria del caso de uso de edición de promociones favoritas. */
@ExtendWith(MockitoExtension.class)
class UpdateFavoritePromotionUseCaseImplTest {

  /** Puerto de persistencia simulado. */
  @Mock private FavoritePromotionStorage storage;

  /** Caso de uso bajo prueba. */
  @InjectMocks private UpdateFavoritePromotionUseCaseImpl useCase;

  /** Comprueba que el caso de uso devuelve el resultado del puerto de persistencia. */
  @Test
  void returnsTheUpdatedRecordFromStorage() {
    FavoritePromotion expected = new FavoritePromotion();
    when(storage.updateFavoritePromotion(2, 3, 4)).thenReturn(expected);

    assertSame(expected, useCase.updateFavoritePromotion(2, 3, 4));
  }
}
