package org.vedruna.palcole.application.User;

import org.springframework.transaction.annotation.Transactional;
import org.vedruna.palcole.domain.model.PublicUserProfile;
import org.vedruna.palcole.domain.ports.inbound.user.SelectPublicUserProfileUseCase;
import org.vedruna.palcole.domain.ports.outbound.PublicUserProfileStorage;

public class SelectPublicUserProfileUseCaseImpl implements SelectPublicUserProfileUseCase {

  private final PublicUserProfileStorage publicUserProfileStorage;

  public SelectPublicUserProfileUseCaseImpl(PublicUserProfileStorage publicUserProfileStorage) {
    this.publicUserProfileStorage = publicUserProfileStorage;
  }

  @Override
  @Transactional(readOnly = true)
  public PublicUserProfile selectPublicUserProfile(Integer userId) {
    return publicUserProfileStorage.findPublicUserProfile(userId);
  }
}
