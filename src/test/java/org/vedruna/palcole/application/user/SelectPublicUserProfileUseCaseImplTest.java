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

@ExtendWith(MockitoExtension.class)
class SelectPublicUserProfileUseCaseImplTest {

  @Mock private PublicUserProfileStorage publicUserProfileStorage;

  @InjectMocks private SelectPublicUserProfileUseCaseImpl useCase;

  @Test
  void delegatesProfileLookupToStorage() {
    PublicUserProfile profile = new PublicUserProfile(4, "sofia", "Colegio", List.of());
    when(publicUserProfileStorage.findPublicUserProfile(4)).thenReturn(profile);

    assertSame(profile, useCase.selectPublicUserProfile(4));
    verify(publicUserProfileStorage).findPublicUserProfile(4);
  }
}
