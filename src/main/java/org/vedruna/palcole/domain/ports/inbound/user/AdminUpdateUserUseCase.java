package org.vedruna.palcole.domain.ports.inbound.user;

import org.vedruna.palcole.domain.model.User;

public interface AdminUpdateUserUseCase {
  User updateUserAsAdmin(Integer userId, User newUser);
}
