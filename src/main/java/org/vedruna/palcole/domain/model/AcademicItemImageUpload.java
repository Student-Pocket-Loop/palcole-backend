package org.vedruna.palcole.domain.model;

public class AcademicItemImageUpload {
  private final byte[] content;
  private final String contentType;

  public AcademicItemImageUpload(byte[] content, String contentType) {
    this.content = content.clone();
    this.contentType = contentType;
  }

  public byte[] getContent() {
    return content.clone();
  }

  public String getContentType() {
    return contentType;
  }
}
