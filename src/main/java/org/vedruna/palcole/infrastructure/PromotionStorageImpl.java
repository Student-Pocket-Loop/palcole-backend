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

/**
 * Adaptador de salida de las promociones. Implementa el puerto {@link PromotionStorage} sobre el
 * repositorio JPA {@link PromotionRepository}, el repositorio de categorías y el conversor {@link
 * PromotionOutConverter}.
 *
 * <p>Permite filtrar el listado mediante {@link Specification} dinámicas (por porcentaje o importe
 * de descuento y por categoría) y cachea tanto las consultas individuales como las páginas.
 */
@Component
@AllArgsConstructor
public class PromotionStorageImpl implements PromotionStorage {

  /** Repositorio JPA de promociones. */
  private final PromotionRepository promotionRepository;

  /** Conversor entre entidades de promoción y modelos de dominio. */
  private final PromotionOutConverter promotionOutConverter;

  /** Repositorio JPA de categorías, usado para resolver la categoría de una promoción. */
  private final CategoryRepository categoryRepository;

  /**
   * Recupera las promociones de forma paginada, aplicando filtros opcionales.
   *
   * <p>Si no se reciben criterios o están vacíos se devuelve el listado completo; en caso contrario
   * se construye una especificación dinámica. El resultado se cachea incluyendo los criterios de
   * búsqueda en la clave.
   *
   * @param pageableModel página y orden solicitados por la capa de dominio
   * @param searchCriteria criterios de búsqueda, puede ser {@code null}
   * @return página de promociones de dominio con sus metadatos de paginación
   */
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

  /**
   * Construye la especificación JPA a partir de los criterios de búsqueda de promociones.
   *
   * <p>Los filtros son acumulativos y opcionales: rango de porcentaje de descuento, rango del
   * importe de descuento (calculado como {@code originalPrice - discountPrice}) y categoría. Si un
   * filtro es {@code null} se ignora.
   *
   * @param searchCriteria criterios de búsqueda no nulos
   * @return especificación combinada con conjunción de todos los filtros informados
   */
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

  /**
   * Busca una promoción por su identificador. El resultado se cachea por identificador.
   *
   * @param promotionId identificador de la promoción
   * @return la promoción de dominio encontrada
   * @throws PromotionNotFoundException si no existe ninguna promoción con ese identificador
   */
  @Override
  @Cacheable(value = "promotions", key = "#promotionId")
  public Promotion findPromotionById(Integer promotionId) {
    PromotionEntity promotionEntity =
        promotionRepository
            .findById(promotionId)
            .orElseThrow(() -> new PromotionNotFoundException(promotionId));
    return promotionOutConverter.toDomain(promotionEntity);
  }

  /**
   * Actualiza una promoción existente e invalida las cachés de la promoción y del listado.
   *
   * <p>La categoría solo se reemplaza si se recibe un identificador; el resto de campos editables
   * se sobrescriben con los valores recibidos.
   *
   * @param promotionId identificador de la promoción a actualizar
   * @param newPromotion datos de dominio con los nuevos valores
   * @return la promoción actualizada convertida a dominio
   * @throws PromotionNotFoundException si la promoción no existe
   * @throws CategoryNotFoundException si la categoría indicada no existe
   */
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

  /**
   * Crea una promoción nueva resolviendo previamente su categoría e invalida la caché del listado.
   *
   * @param newPromotion datos de dominio de la promoción a crear
   * @return la promoción persistida convertida a dominio
   * @throws CategoryNotFoundException si la categoría indicada no existe
   */
  @Override
  @CacheEvict(value = "promotionsPage", allEntries = true)
  public Promotion insertPromotion(Promotion newPromotion) {
    PromotionEntity promotionEntity = promotionOutConverter.toEntity(newPromotion);
    promotionEntity.setCategory(findCategory(newPromotion.getCategoryId()));
    return promotionOutConverter.toDomain(promotionRepository.save(promotionEntity));
  }

  /**
   * Elimina una promoción existente e invalida las cachés de la promoción y del listado.
   *
   * @param promotionId identificador de la promoción a eliminar
   * @throws PromotionNotFoundException si no existe ninguna promoción con ese identificador
   */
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

  /**
   * Recupera la entidad JPA de una categoría o lanza una excepción si no existe.
   *
   * @param id identificador de la categoría
   * @return la entidad de persistencia de la categoría
   * @throws CategoryNotFoundException si no existe ninguna categoría con ese identificador
   */
  private CategoryEntity findCategory(Integer id) {
    return categoryRepository.findById(id).orElseThrow(() -> new CategoryNotFoundException(id));
  }
}
