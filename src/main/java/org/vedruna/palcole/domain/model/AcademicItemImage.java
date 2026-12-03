package org.vedruna.palcole.domain.model;

import java.util.Objects;

public class AcademicItemImage {
  private Integer imageId;
  private Integer itemId;
  private String cloudinaryPublicId;
  private String imageUrl;
  private Integer position;

  public AcademicItemImage() {}

  public Integer getImageId() {
    return imageId;
  }

  public void setImageId(Integer imageId) {
    this.imageId = imageId;
  }

  public Integer getItemId() {
    return itemId;
  }

  public void setItemId(Integer itemId) {
    this.itemId = itemId;
  }

  public String getCloudinaryPublicId() {
    return cloudinaryPublicId;
  }

  public void setCloudinaryPublicId(String cloudinaryPublicId) {
    this.cloudinaryPublicId = cloudinaryPublicId;
  }

  public String getImageUrl() {
    return imageUrl;
  }

  public void setImageUrl(String imageUrl) {
    this.imageUrl = imageUrl;
  }

  public Integer getPosition() {
    return position;
  }

  public void setPosition(Integer position) {
    this.position = position;
  }

  @Override
  public boolean equals(Object other) {
    if (this == other) return true;
    if (other == null || getClass() != other.getClass()) return false;
    AcademicItemImage that = (AcademicItemImage) other;
    return Objects.equals(imageId, that.imageId)
        && Objects.equals(itemId, that.itemId)
        && Objects.equals(cloudinaryPublicId, that.cloudinaryPublicId)
        && Objects.equals(imageUrl, that.imageUrl)
        && Objects.equals(position, that.position);
  }

  @Override
  public int hashCode() {
    return Objects.hash(imageId, itemId, cloudinaryPublicId, imageUrl, position);
  }
}
