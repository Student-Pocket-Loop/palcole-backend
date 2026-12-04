package org.vedruna.palcole.domain.ports.inbound.user;

import org.vedruna.palcole.domain.model.PublicUserProfile;

public interface SelectPublicUserProfileUseCase {
  PublicUserProfile selectPublicUserProfile(Integer userId);
}
