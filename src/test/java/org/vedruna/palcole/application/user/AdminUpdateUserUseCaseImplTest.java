package org.vedruna.palcole.application.user;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.vedruna.palcole.application.User.AdminUpdateUserUseCaseImpl;
import org.vedruna.palcole.domain.model.User;
import org.vedruna.palcole.domain.ports.outbound.UserStorage;

/** Prueba unitaria de {@link AdminUpdateUserUseCaseImpl}. */
@ExtendWith(MockitoExtension.class)
class AdminUpdateUserUseCaseImplTest {

  /** Puerto de persistencia simulado. */
  @Mock private UserStorage storage;

  /** Caso de uso que se comprueba. */
  @InjectMocks private AdminUpdateUserUseCaseImpl useCase;

  /** Comprueba que se delega la edición administrativa de la cuenta indicada. */
  @Test
  void delegatesToStorage() {
    User changes = new User();
    changes.setIsLocked(true);
    User expected = new User();
    expected.setUserId(5);
    expected.setIsLocked(true);
    when(storage.updateUserAsAdmin(5, changes)).thenReturn(expected);

    assertSame(expected, useCase.updateUserAsAdmin(5, changes));
  }
}
