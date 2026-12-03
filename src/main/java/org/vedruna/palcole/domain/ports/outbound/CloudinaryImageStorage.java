package org.vedruna.palcole.domain.ports.outbound;

import org.vedruna.palcole.domain.model.AcademicItemImage;
import org.vedruna.palcole.domain.model.AcademicItemImageUpload;

public interface CloudinaryImageStorage {

  AcademicItemImage upload(Integer itemId, AcademicItemImageUpload imageUpload);

  void delete(String cloudinaryPublicId);
}
