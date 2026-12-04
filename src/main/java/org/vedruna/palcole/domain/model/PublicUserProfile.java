package org.vedruna.palcole.domain.model;

import java.util.List;

public class PublicUserProfile {
  private final Integer userId;
  private final String username;
  private final String educationalCenter;
  private final List<AcademicItem> activeItems;

  public PublicUserProfile(
      Integer userId, String username, String educationalCenter, List<AcademicItem> activeItems) {
    this.userId = userId;
    this.username = username;
    this.educationalCenter = educationalCenter;
    this.activeItems = List.copyOf(activeItems);
  }

  public Integer getUserId() {
    return userId;
  }

  public String getUsername() {
    return username;
  }

  public String getEducationalCenter() {
    return educationalCenter;
  }

  public List<AcademicItem> getActiveItems() {
    return activeItems;
  }
}
