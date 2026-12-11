package org.vedruna.palcole.application.user;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.vedruna.palcole.application.User.SelectPublicUserProfileUseCaseImpl;
import org.vedruna.palcole.domain.model.PublicUserProfile;
import org.vedruna.palcole.domain.ports.outbound.PublicUserProfileStorage;

/**
 * Tests unitarios de {@link SelectPublicUserProfileUseCaseImpl}.
 *
 * <p>Cubren la consulta del perfil público de un usuario en la capa de aplicación, usando un mock
 * del puerto de salida {@link PublicUserProfileStorage}.
 */
@ExtendWith(MockitoExtension.class)
class SelectPublicUserProfileUseCaseImplTest {

  /** Mock del puerto de salida de perfiles públicos de usuario. */
  @Mock private PublicUserProfileStorage publicUserProfileStorage;

  /** Caso de uso bajo prueba, con el mock anterior inyectado. */
  @InjectMocks private SelectPublicUserProfileUseCaseImpl useCase;

  /**
   * Verifica que la consulta del perfil delega en el puerto y devuelve su instancia.
   *
   * <p>Entrada: id 4. El mock devuelve el perfil de "sofia"; se comprueba que el resultado es la
   * misma instancia y que se invoca al puerto con el id indicado.
   */
  @Test
  void delegatesProfileLookupToStorage() {
    PublicUserProfile profile = new PublicUserProfile(4, "sofia", "Colegio", List.of());
    when(publicUserProfileStorage.findPublicUserProfile(4)).thenReturn(profile);

    assertSame(profile, useCase.selectPublicUserProfile(4));
    verify(publicUserProfileStorage).findPublicUserProfile(4);
  }
}
