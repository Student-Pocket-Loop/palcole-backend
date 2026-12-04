package org.vedruna.palcole.infrastructure;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.vedruna.palcole.domain.exception.users.UserNotFoundException;
import org.vedruna.palcole.domain.model.AcademicItem;
import org.vedruna.palcole.domain.model.enums.SaleStatus;
import org.vedruna.palcole.infrastructure.adapters.outbound.converter.AcademicItemOutConverter;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.AcademicItemEntity;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.repository.AcademicItemRepository;
import org.vedruna.palcole.persistance.model.UserEntity;
import org.vedruna.palcole.persistance.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class PublicUserProfileStorageImplTest {

  @Mock private UserRepository userRepository;

  @Mock private AcademicItemRepository academicItemRepository;

  @Mock private AcademicItemOutConverter academicItemOutConverter;

  @InjectMocks private PublicUserProfileStorageImpl storage;

  @Test
  void buildsProfileFromPublicUserFieldsAndUncompletedListings() {
    UserEntity user = new UserEntity();
    user.setUserId(7);
    user.setUsername("alumno");
    user.setEducationalCenter("Centro");
    AcademicItemEntity itemEntity = new AcademicItemEntity();
    AcademicItem item = new AcademicItem();
    item.setItemId(11);
    when(userRepository.findById(7)).thenReturn(Optional.of(user));
    when(academicItemRepository.findAllByStudent_UserIdAndSaleStatusNotOrderByPublishedAtDesc(
            7, SaleStatus.ENTREGADO))
        .thenReturn(List.of(itemEntity));
    when(academicItemOutConverter.toDomain(itemEntity)).thenReturn(item);

    var profile = storage.findPublicUserProfile(7);

    assertEquals(7, profile.getUserId());
    assertEquals("alumno", profile.getUsername());
    assertEquals("Centro", profile.getEducationalCenter());
    assertEquals(List.of(item), profile.getActiveItems());
    verify(academicItemRepository)
        .findAllByStudent_UserIdAndSaleStatusNotOrderByPublishedAtDesc(7, SaleStatus.ENTREGADO);
  }

  @Test
  void throwsWhenUserDoesNotExist() {
    when(userRepository.findById(99)).thenReturn(Optional.empty());

    assertThrows(UserNotFoundException.class, () -> storage.findPublicUserProfile(99));
  }
}
