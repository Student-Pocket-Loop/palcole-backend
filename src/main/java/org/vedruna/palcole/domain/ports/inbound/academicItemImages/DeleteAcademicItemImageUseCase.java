package org.vedruna.palcole.domain.ports.inbound.academicItemImages;

public interface DeleteAcademicItemImageUseCase {
  void deleteImage(Integer itemId, Integer imageId);
}
