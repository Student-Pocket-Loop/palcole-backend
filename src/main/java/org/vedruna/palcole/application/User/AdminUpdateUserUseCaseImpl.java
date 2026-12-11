package org.vedruna.palcole.application.User;

import org.vedruna.palcole.domain.model.User;
import org.vedruna.palcole.domain.ports.inbound.user.AdminUpdateUserUseCase;
import org.vedruna.palcole.domain.ports.outbound.UserStorage;

public class AdminUpdateUserUseCaseImpl implements AdminUpdateUserUseCase {

  private final UserStorage userStorage;

  public AdminUpdateUserUseCaseImpl(UserStorage userStorage) {
    this.userStorage = userStorage;
  }

  @Override
  public User updateUserAsAdmin(Integer userId, User newUser) {
    return userStorage.updateUserAsAdmin(userId, newUser);
  }
}
