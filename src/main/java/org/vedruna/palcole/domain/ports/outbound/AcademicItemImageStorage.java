package org.vedruna.palcole.domain.ports.outbound;

import java.util.List;
import org.vedruna.palcole.domain.model.AcademicItemImage;
import org.vedruna.palcole.domain.model.AcademicItemImageUpload;

public interface AcademicItemImageStorage {

  List<AcademicItemImage> insertImages(Integer itemId, List<AcademicItemImageUpload> imageUploads);

  List<AcademicItemImage> selectAllByItemId(Integer itemId);

  AcademicItemImage findById(Integer itemId, Integer imageId);

  AcademicItemImage updateImage(
      Integer itemId, Integer imageId, AcademicItemImageUpload imageUpload);

  void deleteImage(Integer itemId, Integer imageId);

  void deleteCloudinaryImages(List<AcademicItemImage> images);
}
