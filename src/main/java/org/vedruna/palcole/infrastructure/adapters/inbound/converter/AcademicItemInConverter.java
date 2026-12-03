package org.vedruna.palcole.infrastructure.adapters.inbound.converter;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.vedruna.palcole.domain.model.AcademicItem;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.academicItems.AcademicItemDTO;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.academicItems.InsertAcademicItemDTO;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.academicItems.UpdateAcademicItemDTO;
import org.vedruna.palcole.infrastructure.adapters.util.PageableUtils;

@Mapper(componentModel = "spring")
public interface AcademicItemInConverter {

  AcademicItemDTO toDto(AcademicItem academicItem);

  @Mapping(target = "itemId", ignore = true)
  @Mapping(target = "publishedAt", ignore = true)
  @Mapping(target = "images", ignore = true)
  AcademicItem toDomainInsert(InsertAcademicItemDTO insertAcademicItemDTO);

  @Mapping(target = "itemId", ignore = true)
  @Mapping(target = "studentId", ignore = true)
  @Mapping(target = "publishedAt", ignore = true)
  @Mapping(target = "images", ignore = true)
  AcademicItem toDomainUpdate(UpdateAcademicItemDTO updateAcademicItemDTO);

  public default PageableModel toPageableModel(Pageable pageable) {
    return new PageableModel(
        pageable.getPageNumber(), pageable.getPageSize(), pageable.getSort().toString());
  }

  public default Page<AcademicItemDTO> toAcademicItemsPage(
      PageModel<AcademicItem> pageModel, PageableModel pageableModel) {
    PageRequest pr =
        PageableUtils.toPageRequest(
            pageModel.getNumber(),
            pageModel.getSize(),
            pageableModel != null ? pageableModel.getSort() : null);
    return new PageImpl<>(
        pageModel.getContent().stream().map(this::toDto).toList(),
        pr,
        pageModel.getTotalElements());
  }
}
