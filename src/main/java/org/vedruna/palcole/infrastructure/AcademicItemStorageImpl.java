package org.vedruna.palcole.infrastructure;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Locale;
import lombok.AllArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;
import org.vedruna.palcole.domain.exception.academicItems.AcademicItemNotFoundException;
import org.vedruna.palcole.domain.exception.categories.CategoryNotFoundException;
import org.vedruna.palcole.domain.model.AcademicItem;
import org.vedruna.palcole.domain.model.enums.ListingType;
import org.vedruna.palcole.domain.model.enums.SaleStatus;
import org.vedruna.palcole.domain.modelutils.AcademicItemSearchCriteria;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;
import org.vedruna.palcole.domain.ports.outbound.AcademicItemStorage;
import org.vedruna.palcole.infrastructure.adapters.outbound.converter.AcademicItemOutConverter;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.AcademicItemEntity;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.CategoryEntity;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.repository.AcademicItemRepository;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.repository.CategoryRepository;
import org.vedruna.palcole.persistance.exception.UserNotFoundException;
import org.vedruna.palcole.persistance.model.UserEntity;
import org.vedruna.palcole.persistance.repository.UserRepository;

@Component
@AllArgsConstructor
public class AcademicItemStorageImpl implements AcademicItemStorage {

  private final AcademicItemRepository academicItemRepository;
  private final AcademicItemOutConverter academicItemOutConverter;
  private final UserRepository userRepository;
  private final CategoryRepository categoryRepository;

  @Override
  @Cacheable(
      value = "academicItemsPage",
      key =
          "#pageableModel.page + '-' + #pageableModel.size + '-' + #pageableModel.sort + '-' + "
              + "(#searchCriteria == null ? 'none' : #searchCriteria.minPrice + '-' + "
              + "#searchCriteria.maxPrice + '-' + #searchCriteria.saleStatus + '-' + "
              + "#searchCriteria.categoryId + '-' + #searchCriteria.query + '-' + "
              + "#searchCriteria.itemCondition + '-' + #searchCriteria.listingType)")
  public PageModel<AcademicItem> selectAllAcademicItems(
      PageableModel pageableModel, AcademicItemSearchCriteria searchCriteria) {
    Pageable pageable = academicItemOutConverter.toPageable(pageableModel);
    Page<AcademicItemEntity> academicItemPage;
    if (searchCriteria == null || searchCriteria.isEmpty()) {
      academicItemPage = academicItemRepository.findAll(pageable);
    } else {
      academicItemPage = academicItemRepository.findAll(toSpecification(searchCriteria), pageable);
    }
    return academicItemOutConverter.toAcademicItemPageModel(academicItemPage);
  }

  @Override
  public PageModel<AcademicItem> searchAvailableAcademicItems(
      PageableModel pageableModel, AcademicItemSearchCriteria searchCriteria) {
    Pageable pageable = academicItemOutConverter.toPageable(pageableModel);
    Page<AcademicItemEntity> academicItemPage =
        academicItemRepository.findAll(toSpecification(searchCriteria, true), pageable);
    return academicItemOutConverter.toAcademicItemPageModel(academicItemPage);
  }

  private Specification<AcademicItemEntity> toSpecification(
      AcademicItemSearchCriteria searchCriteria) {
    return toSpecification(searchCriteria, false);
  }

  private Specification<AcademicItemEntity> toSpecification(
      AcademicItemSearchCriteria searchCriteria, boolean onlyAvailable) {
    Specification<AcademicItemEntity> specification =
        (root, query, criteriaBuilder) -> criteriaBuilder.conjunction();

    if (onlyAvailable) {
      specification =
          specification.and(
              (root, query, criteriaBuilder) ->
                  criteriaBuilder.equal(root.get("saleStatus"), SaleStatus.DISPONIBLE));
    }
    if (searchCriteria.getQuery() != null && !searchCriteria.getQuery().isBlank()) {
      String searchTerm = "%" + searchCriteria.getQuery().trim().toLowerCase(Locale.ROOT) + "%";
      specification =
          specification.and(
              (root, query, criteriaBuilder) ->
                  criteriaBuilder.or(
                      criteriaBuilder.like(criteriaBuilder.lower(root.get("title")), searchTerm),
                      criteriaBuilder.like(
                          criteriaBuilder.lower(root.get("description")), searchTerm)));
    }
    if (searchCriteria.getMinPrice() != null) {
      specification =
          specification.and(
              (root, query, criteriaBuilder) ->
                  criteriaBuilder.greaterThanOrEqualTo(
                      root.<BigDecimal>get("price"), searchCriteria.getMinPrice()));
    }
    if (searchCriteria.getMaxPrice() != null) {
      specification =
          specification.and(
              (root, query, criteriaBuilder) ->
                  criteriaBuilder.lessThanOrEqualTo(
                      root.<BigDecimal>get("price"), searchCriteria.getMaxPrice()));
    }
    if (searchCriteria.getSaleStatus() != null) {
      specification =
          specification.and(
              (root, query, criteriaBuilder) ->
                  criteriaBuilder.equal(root.get("saleStatus"), searchCriteria.getSaleStatus()));
    }
    if (searchCriteria.getCategoryId() != null) {
      specification =
          specification.and(
              (root, query, criteriaBuilder) ->
                  criteriaBuilder.equal(
                      root.get("category").get("categoryId"), searchCriteria.getCategoryId()));
    }
    if (searchCriteria.getItemCondition() != null) {
      specification =
          specification.and(
              (root, query, criteriaBuilder) ->
                  criteriaBuilder.equal(
                      root.get("itemCondition"), searchCriteria.getItemCondition()));
    }
    if (searchCriteria.getListingType() != null) {
      specification =
          specification.and(
              (root, query, criteriaBuilder) ->
                  criteriaBuilder.equal(root.get("listingType"), searchCriteria.getListingType()));
    }

    return specification;
  }

  @Override
  @Cacheable(value = "academicItems", key = "#itemId")
  public AcademicItem findAcademicItemById(Integer itemId) {
    AcademicItemEntity academicItemEntity =
        academicItemRepository
            .findById(itemId)
            .orElseThrow(() -> new AcademicItemNotFoundException(itemId));
    return academicItemOutConverter.toDomain(academicItemEntity);
  }

  @Override
  @Caching(
      evict = {
        @CacheEvict(value = "academicItems", key = "#itemId"),
        @CacheEvict(value = "academicItemsPage", allEntries = true)
      })
  public AcademicItem updateAcademicItem(Integer itemId, AcademicItem newAcademicItem) {
    AcademicItemEntity academicItemEntity =
        academicItemRepository
            .findById(itemId)
            .orElseThrow(() -> new AcademicItemNotFoundException(itemId));

    if (newAcademicItem.getCategoryId() != null) {
      academicItemEntity.setCategory(findCategory(newAcademicItem.getCategoryId()));
    }
    academicItemEntity.setTitle(newAcademicItem.getTitle());
    academicItemEntity.setDescription(newAcademicItem.getDescription());
    if (newAcademicItem.getPrice() != null) {
      academicItemEntity.setPrice(newAcademicItem.getPrice());
    }
    academicItemEntity.setItemCondition(newAcademicItem.getItemCondition());
    if (newAcademicItem.getListingType() != null) {
      academicItemEntity.setListingType(newAcademicItem.getListingType());
    }
    academicItemEntity.setImageUrl(newAcademicItem.getImageUrl());

    return academicItemOutConverter.toDomain(academicItemRepository.save(academicItemEntity));
  }

  @Override
  @CacheEvict(value = "academicItemsPage", allEntries = true)
  public AcademicItem insertAcademicItem(AcademicItem newAcademicItem) {
    AcademicItemEntity academicItemEntity = academicItemOutConverter.toEntity(newAcademicItem);
    academicItemEntity.setStudent(findUser(newAcademicItem.getStudentId()));
    academicItemEntity.setCategory(findCategory(newAcademicItem.getCategoryId()));
    if (academicItemEntity.getPrice() == null) {
      academicItemEntity.setPrice(BigDecimal.ZERO);
    }
    if (academicItemEntity.getListingType() == null) {
      academicItemEntity.setListingType(ListingType.VENTA);
    }
    if (academicItemEntity.getSaleStatus() == null) {
      academicItemEntity.setSaleStatus(SaleStatus.DISPONIBLE);
    }
    if (academicItemEntity.getPublishedAt() == null) {
      academicItemEntity.setPublishedAt(LocalDateTime.now());
    }
    return academicItemOutConverter.toDomain(academicItemRepository.save(academicItemEntity));
  }

  @Override
  @Caching(
      evict = {
        @CacheEvict(value = "academicItems", key = "#itemId"),
        @CacheEvict(value = "academicItemsPage", allEntries = true)
      })
  public void deleteAcademicItem(Integer itemId) {
    if (!academicItemRepository.existsById(itemId)) {
      throw new AcademicItemNotFoundException(itemId);
    }
    academicItemRepository.deleteById(itemId);
  }

  private UserEntity findUser(Integer id) {
    return userRepository.findById(id).orElseThrow(() -> new UserNotFoundException(id));
  }

  private CategoryEntity findCategory(Integer id) {
    return categoryRepository.findById(id).orElseThrow(() -> new CategoryNotFoundException(id));
  }
}
