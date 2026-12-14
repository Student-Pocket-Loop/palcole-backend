package org.vedruna.palcole.application.favouriteitems;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.vedruna.palcole.domain.model.FavoriteItem;
import org.vedruna.palcole.domain.ports.outbound.FavoriteItemStorage;

/** Prueba unitaria del caso de uso de edición de artículos favoritos. */
@ExtendWith(MockitoExtension.class)
class UpdateFavoriteItemUseCaseImplTest {

  /** Puerto de persistencia simulado. */
  @Mock private FavoriteItemStorage storage;

  /** Caso de uso bajo prueba. */
  @InjectMocks private UpdateFavoriteItemUseCaseImpl useCase;

  /** Comprueba que el caso de uso devuelve el resultado del puerto de persistencia. */
  @Test
  void returnsTheUpdatedRecordFromStorage() {
    FavoriteItem expected = new FavoriteItem();
    when(storage.updateFavoriteItem(2, 3, 4)).thenReturn(expected);

    assertSame(expected, useCase.updateFavoriteItem(2, 3, 4));
  }
}
