package org.vedruna.palcole.infrastructure;

import java.util.List;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.vedruna.palcole.domain.exception.users.UserNotFoundException;
import org.vedruna.palcole.domain.model.AcademicItem;
import org.vedruna.palcole.domain.model.PublicUserProfile;
import org.vedruna.palcole.domain.model.enums.SaleStatus;
import org.vedruna.palcole.domain.ports.outbound.PublicUserProfileStorage;
import org.vedruna.palcole.infrastructure.adapters.outbound.converter.AcademicItemOutConverter;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.repository.AcademicItemRepository;
import org.vedruna.palcole.persistance.model.UserEntity;
import org.vedruna.palcole.persistance.repository.UserRepository;

@Component
@AllArgsConstructor
public class PublicUserProfileStorageImpl implements PublicUserProfileStorage {

  private final UserRepository userRepository;
  private final AcademicItemRepository academicItemRepository;
  private final AcademicItemOutConverter academicItemOutConverter;

  @Override
  @Transactional(readOnly = true)
  public PublicUserProfile findPublicUserProfile(Integer userId) {
    UserEntity user =
        userRepository.findById(userId).orElseThrow(() -> new UserNotFoundException(userId));

    List<AcademicItem> activeItems =
        academicItemRepository
            .findAllByStudent_UserIdAndSaleStatusNotOrderByPublishedAtDesc(
                userId, SaleStatus.ENTREGADO)
            .stream()
            .map(academicItemOutConverter::toDomain)
            .toList();

    return new PublicUserProfile(
        user.getUserId(), user.getUsername(), user.getEducationalCenter(), activeItems);
  }
}
