package org.vedruna.palcole.infrastructure;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.vedruna.palcole.domain.exception.denuncias.DenunciaConflictException;
import org.vedruna.palcole.domain.model.enums.MotivoDenuncia;
import org.vedruna.palcole.infrastructure.adapters.outbound.converter.DenunciaOutConverter;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.repository.AcademicItemRepository;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.repository.DenunciaRepository;
import org.vedruna.palcole.persistance.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class DenunciaStorageImplTest {

  @Mock private DenunciaRepository denunciaRepository;

  @Mock private AcademicItemRepository academicItemRepository;

  @Mock private UserRepository userRepository;

  @Mock private DenunciaOutConverter denunciaOutConverter;

  @InjectMocks private DenunciaStorageImpl denunciaStorage;

  @Test
  void crearDenunciaRechazaElMismoDenuncianteYArticulo() {
    when(denunciaRepository.existsByDenunciante_UserIdAndArticulo_ItemId(12, 34)).thenReturn(true);

    assertThrows(
        DenunciaConflictException.class,
        () -> denunciaStorage.crearDenuncia(MotivoDenuncia.SPAM, null, 12, 34));

    verify(denunciaRepository).existsByDenunciante_UserIdAndArticulo_ItemId(12, 34);
    verifyNoInteractions(academicItemRepository, userRepository, denunciaOutConverter);
  }
}
