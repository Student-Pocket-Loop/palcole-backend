package org.vedruna.palcole.infrastructure;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;
import org.vedruna.palcole.domain.exception.categories.CategoryNotFoundException;
import org.vedruna.palcole.domain.exception.promotions.PromotionNotFoundException;
import org.vedruna.palcole.domain.model.Promotion;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;
import org.vedruna.palcole.domain.modelutils.PromotionSearchCriteria;
import org.vedruna.palcole.domain.ports.outbound.PromotionStorage;
import org.vedruna.palcole.infrastructure.adapters.outbound.converter.PromotionOutConverter;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.CategoryEntity;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.PromotionEntity;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.repository.CategoryRepository;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.repository.PromotionRepository;

@Component
@AllArgsConstructor
public class PromotionStorageImpl implements PromotionStorage {

  private final PromotionRepository promotionRepository;
  private final PromotionOutConverter promotionOutConverter;
  private final CategoryRepository categoryRepository;

  @Override
  @Cacheable(
      value = "promotionsPage",
      key =
          "#pageableModel.page + '-' + #pageableModel.size + '-' + #pageableModel.sort + '-' + "
              + "(#searchCriteria == null ? 'none' : #searchCriteria.minDiscountPercentage + '-' + "
              + "#searchCriteria.maxDiscountPercentage + '-' + "
              + "#searchCriteria.minDiscountAmount + '-' + #searchCriteria.maxDiscountAmount + '-' + "
              + "#searchCriteria.categoryId)")
  public PageModel<Promotion> selectAllPromotions(
      PageableModel pageableModel, PromotionSearchCriteria searchCriteria) {
    Pageable pageable = promotionOutConverter.toPageable(pageableModel);
    Page<PromotionEntity> promotionPage;
    if (searchCriteria == null || searchCriteria.isEmpty()) {
      promotionPage = promotionRepository.findAll(pageable);
    } else {
      promotionPage = promotionRepository.findAll(toSpecification(searchCriteria), pageable);
    }
    return promotionOutConverter.toPromotionPageModel(promotionPage);
  }

  private Specification<PromotionEntity> toSpecification(PromotionSearchCriteria searchCriteria) {
    Specification<PromotionEntity> specification =
        (root, query, criteriaBuilder) -> criteriaBuilder.conjunction();

    if (searchCriteria.getMinDiscountPercentage() != null) {
      specification =
          specification.and(
              (root, query, criteriaBuilder) ->
                  criteriaBuilder.greaterThanOrEqualTo(
                      root.<Integer>get("discountPercentage"),
                      searchCriteria.getMinDiscountPercentage()));
    }
    if (searchCriteria.getMaxDiscountPercentage() != null) {
      specification =
          specification.and(
              (root, query, criteriaBuilder) ->
                  criteriaBuilder.lessThanOrEqualTo(
                      root.<Integer>get("discountPercentage"),
                      searchCriteria.getMaxDiscountPercentage()));
    }
    if (searchCriteria.getMinDiscountAmount() != null) {
      specification =
          specification.and(
              (root, query, criteriaBuilder) ->
                  criteriaBuilder.greaterThanOrEqualTo(
                      criteriaBuilder.diff(
                          root.<BigDecimal>get("originalPrice"),
                          root.<BigDecimal>get("discountPrice")),
                      searchCriteria.getMinDiscountAmount()));
    }
    if (searchCriteria.getMaxDiscountAmount() != null) {
      specification =
          specification.and(
              (root, query, criteriaBuilder) ->
                  criteriaBuilder.lessThanOrEqualTo(
                      criteriaBuilder.diff(
                          root.<BigDecimal>get("originalPrice"),
                          root.<BigDecimal>get("discountPrice")),
                      searchCriteria.getMaxDiscountAmount()));
    }
    if (searchCriteria.getCategoryId() != null) {
      specification =
          specification.and(
              (root, query, criteriaBuilder) ->
                  criteriaBuilder.equal(
                      root.get("category").get("categoryId"), searchCriteria.getCategoryId()));
    }

    return specification;
  }

  @Override
  @Cacheable(value = "promotions", key = "#promotionId")
  public Promotion findPromotionById(Integer promotionId) {
    PromotionEntity promotionEntity =
        promotionRepository
            .findById(promotionId)
            .orElseThrow(() -> new PromotionNotFoundException(promotionId));
    return promotionOutConverter.toDomain(promotionEntity);
  }

  @Override
  @Caching(
      evict = {
        @CacheEvict(value = "promotions", key = "#promotionId"),
        @CacheEvict(value = "promotionsPage", allEntries = true)
      })
  public Promotion updatePromotion(Integer promotionId, Promotion newPromotion) {
    PromotionEntity promotionEntity =
        promotionRepository
            .findById(promotionId)
            .orElseThrow(() -> new PromotionNotFoundException(promotionId));

    if (newPromotion.getCategoryId() != null) {
      promotionEntity.setCategory(findCategory(newPromotion.getCategoryId()));
    }
    promotionEntity.setTitle(newPromotion.getTitle());
    promotionEntity.setDescription(newPromotion.getDescription());
    promotionEntity.setOriginalPrice(newPromotion.getOriginalPrice());
    promotionEntity.setDiscountPrice(newPromotion.getDiscountPrice());
    promotionEntity.setDiscountPercentage(newPromotion.getDiscountPercentage());
    promotionEntity.setPromoCode(newPromotion.getPromoCode());
    promotionEntity.setStartDate(newPromotion.getStartDate());
    promotionEntity.setEndDate(newPromotion.getEndDate());

    return promotionOutConverter.toDomain(promotionRepository.save(promotionEntity));
  }

  @Override
  @CacheEvict(value = "promotionsPage", allEntries = true)
  public Promotion insertPromotion(Promotion newPromotion) {
    PromotionEntity promotionEntity = promotionOutConverter.toEntity(newPromotion);
    promotionEntity.setCategory(findCategory(newPromotion.getCategoryId()));
    return promotionOutConverter.toDomain(promotionRepository.save(promotionEntity));
  }

  @Override
  @Caching(
      evict = {
        @CacheEvict(value = "promotions", key = "#promotionId"),
        @CacheEvict(value = "promotionsPage", allEntries = true)
      })
  public void deletePromotion(Integer promotionId) {
    if (!promotionRepository.existsById(promotionId)) {
      throw new PromotionNotFoundException(promotionId);
    }
    promotionRepository.deleteById(promotionId);
  }

  private CategoryEntity findCategory(Integer id) {
    return categoryRepository.findById(id).orElseThrow(() -> new CategoryNotFoundException(id));
  }
}
