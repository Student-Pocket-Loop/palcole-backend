package org.vedruna.palcole.domain.ports.outbound;

import org.vedruna.palcole.domain.model.PublicUserProfile;

public interface PublicUserProfileStorage {
  PublicUserProfile findPublicUserProfile(Integer userId);
}
