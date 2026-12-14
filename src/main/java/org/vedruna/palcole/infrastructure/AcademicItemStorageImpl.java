package org.vedruna.palcole.infrastructure;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.vedruna.palcole.domain.exception.academicItems.AcademicItemNotFoundException;
import org.vedruna.palcole.domain.exception.categories.CategoryNotFoundException;
import org.vedruna.palcole.domain.exception.marketplace.MarketplaceTransactionConflictException;
import org.vedruna.palcole.domain.model.AcademicItem;
import org.vedruna.palcole.domain.model.enums.ListingType;
import org.vedruna.palcole.domain.model.enums.MarketplaceTransactionStatus;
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
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.repository.MarketplaceTransactionRepository;
import org.vedruna.palcole.persistance.exception.UserNotFoundException;
import org.vedruna.palcole.persistance.model.UserEntity;
import org.vedruna.palcole.persistance.repository.UserRepository;

/**
 * Adaptador de salida de los artículos académicos. Implementa el puerto {@link AcademicItemStorage}
 * sobre el repositorio JPA {@link AcademicItemRepository}, el repositorio de usuarios y el de
 * categorías.
 *
 * <p>Permite listar artículos con filtros dinámicos mediante {@link Specification} (precio, estado
 * de venta y categoría) y ofrece una vista de artículos disponibles excluyendo los del propio
 * usuario. Aplica los valores por defecto de precio, tipo de publicación, estado de venta y fecha
 * de publicación al crear un artículo, y cachea las lecturas.
 */
@Component
@AllArgsConstructor
public class AcademicItemStorageImpl implements AcademicItemStorage {

  /** Repositorio JPA de artículos académicos. */
  private final AcademicItemRepository academicItemRepository;

  /** Conversor entre entidades de artículo académico y modelos de dominio. */
  private final AcademicItemOutConverter academicItemOutConverter;

  /** Repositorio JPA de usuarios, usado para resolver el estudiante publicador. */
  private final UserRepository userRepository;

  /** Repositorio JPA de categorías. */
  private final CategoryRepository categoryRepository;

  /** Repositorio de las transacciones asociadas al artículo. */
  private final MarketplaceTransactionRepository marketplaceTransactionRepository;

  /**
   * Recupera los artículos académicos de forma paginada, aplicando filtros opcionales.
   *
   * <p>Si no se reciben criterios o están vacíos se devuelve el listado completo; en caso contrario
   * se filtra por rango de precio, estado de venta y categoría. La consulta es de solo lectura y el
   * resultado se cachea incluyendo los criterios en la clave.
   *
   * @param pageableModel página y orden solicitados por la capa de dominio
   * @param searchCriteria criterios de búsqueda, puede ser {@code null}
   * @return página de artículos académicos de dominio con sus metadatos de paginación
   */
  @Override
  @Transactional(readOnly = true)
  @Cacheable(
      value = "academicItemsPage",
      key =
          "#pageableModel.page + '-' + #pageableModel.size + '-' + #pageableModel.sort + '-' + "
              + "(#searchCriteria == null ? 'none' : #searchCriteria.minPrice + '-' + "
              + "#searchCriteria.maxPrice + '-' + #searchCriteria.saleStatus + '-' + "
              + "#searchCriteria.categoryId)")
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

  /**
   * Recupera los artículos disponibles de forma paginada.
   *
   * <p>Siempre filtra por {@link SaleStatus#DISPONIBLE}; si se indica un estudiante excluido, omite
   * sus publicaciones (por ejemplo, para que un usuario no vea sus propios artículos en el
   * catálogo). Admite además los filtros opcionales de precio y categoría. La consulta es de solo
   * lectura y el resultado se cachea.
   *
   * @param pageableModel página y orden solicitados por la capa de dominio
   * @param searchCriteria criterios de búsqueda adicionales, puede ser {@code null}
   * @param excludedStudentId identificador del estudiante a excluir, puede ser {@code null}
   * @return página de artículos disponibles de dominio con sus metadatos de paginación
   */
  @Override
  @Transactional(readOnly = true)
  @Cacheable(
      value = "academicItemsAvailablePage",
      key =
          "#pageableModel.page + '-' + #pageableModel.size + '-' + #pageableModel.sort + '-' + "
              + "(#excludedStudentId == null ? 'anonymous' : #excludedStudentId) + '-' + "
              + "(#searchCriteria == null ? 'none' : #searchCriteria.minPrice + '-' + "
              + "#searchCriteria.maxPrice + '-' + #searchCriteria.saleStatus + '-' + "
              + "#searchCriteria.categoryId)")
  public PageModel<AcademicItem> selectAvailableAcademicItems(
      PageableModel pageableModel,
      AcademicItemSearchCriteria searchCriteria,
      Integer excludedStudentId) {
    Pageable pageable = academicItemOutConverter.toPageable(pageableModel);
    Page<AcademicItemEntity> academicItemPage =
        academicItemRepository.findAll(
            toAvailableSpecification(searchCriteria, excludedStudentId), pageable);
    return academicItemOutConverter.toAcademicItemPageModel(academicItemPage);
  }

  /**
   * Construye la especificación JPA para el listado general de artículos.
   *
   * <p>Aplica los filtros de precio y categoría y, si se informa, el estado de venta.
   *
   * @param searchCriteria criterios de búsqueda no nulos
   * @return especificación combinada con los filtros informados
   */
  private Specification<AcademicItemEntity> toSpecification(
      AcademicItemSearchCriteria searchCriteria) {
    Specification<AcademicItemEntity> specification =
        (root, query, criteriaBuilder) -> criteriaBuilder.conjunction();

    specification = applyPriceAndCategoryFilters(specification, searchCriteria);

    if (searchCriteria.getSaleStatus() != null) {
      specification =
          specification.and(
              (root, query, criteriaBuilder) ->
                  criteriaBuilder.equal(root.get("saleStatus"), searchCriteria.getSaleStatus()));
    }

    return specification;
  }

  /**
   * Construye la especificación JPA para el listado de artículos disponibles.
   *
   * <p>Fuerza el estado {@link SaleStatus#DISPONIBLE}, excluye opcionalmente al estudiante indicado
   * y aplica los filtros de precio y categoría cuando se reciben criterios.
   *
   * @param searchCriteria criterios de búsqueda adicionales, puede ser {@code null}
   * @param excludedStudentId identificador del estudiante a excluir, puede ser {@code null}
   * @return especificación combinada de disponibilidad y filtros
   */
  private Specification<AcademicItemEntity> toAvailableSpecification(
      AcademicItemSearchCriteria searchCriteria, Integer excludedStudentId) {
    Specification<AcademicItemEntity> specification =
        (root, query, criteriaBuilder) ->
            criteriaBuilder.equal(root.get("saleStatus"), SaleStatus.DISPONIBLE);

    if (excludedStudentId != null) {
      specification =
          specification.and(
              (root, query, criteriaBuilder) ->
                  criteriaBuilder.notEqual(root.get("student").get("userId"), excludedStudentId));
    }

    if (searchCriteria != null) {
      specification = applyPriceAndCategoryFilters(specification, searchCriteria);
    }

    return specification;
  }

  /**
   * Aplica a la especificación los filtros opcionales de precio mínimo, precio máximo y categoría.
   *
   * @param specification especificación base sobre la que se acumulan los filtros
   * @param searchCriteria criterios de búsqueda no nulos
   * @return la especificación resultante con los filtros informados
   */
  private Specification<AcademicItemEntity> applyPriceAndCategoryFilters(
      Specification<AcademicItemEntity> specification, AcademicItemSearchCriteria searchCriteria) {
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
   * Busca un artículo académico por su identificador. La consulta es de solo lectura y el resultado
   * se cachea por identificador.
   *
   * @param itemId identificador del artículo
   * @return el artículo de dominio encontrado
   * @throws AcademicItemNotFoundException si no existe ningún artículo con ese identificador
   */
  @Override
  @Transactional(readOnly = true)
  @Cacheable(value = "academicItems", key = "#itemId")
  public AcademicItem findAcademicItemById(Integer itemId) {
    AcademicItemEntity academicItemEntity =
        academicItemRepository
            .findById(itemId)
            .orElseThrow(() -> new AcademicItemNotFoundException(itemId));
    return academicItemOutConverter.toDomain(academicItemEntity);
  }

  /**
   * Actualiza un artículo académico disponible e invalida las cachés del artículo y de los
   * listados.
   *
   * <p>Solo se reemplazan la categoría, el precio y el tipo de publicación cuando llegan
   * informados; el resto de campos editables se sobrescriben con los valores recibidos.
   *
   * @param itemId identificador del artículo a actualizar
   * @param newAcademicItem datos de dominio con los nuevos valores
   * @return el artículo actualizado convertido a dominio
   * @throws AcademicItemNotFoundException si el artículo no existe
   * @throws CategoryNotFoundException si la categoría indicada no existe
   * @throws MarketplaceTransactionConflictException si el artículo no está disponible
   */
  @Override
  @Caching(
      evict = {
        @CacheEvict(value = "academicItems", key = "#itemId"),
        @CacheEvict(value = "academicItemsPage", allEntries = true),
        @CacheEvict(value = "academicItemsAvailablePage", allEntries = true)
      })
  @Transactional
  public AcademicItem updateAcademicItem(Integer itemId, AcademicItem newAcademicItem) {
    AcademicItemEntity academicItemEntity =
        academicItemRepository
            .findAcademicItemForUpdateByItemId(itemId)
            .orElseThrow(() -> new AcademicItemNotFoundException(itemId));
    if (academicItemEntity.getSaleStatus() != SaleStatus.DISPONIBLE) {
      throw new MarketplaceTransactionConflictException(
          "Solo se pueden editar artículos disponibles.");
    }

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
    return academicItemOutConverter.toDomain(academicItemRepository.save(academicItemEntity));
  }

  /**
   * Crea un artículo académico nuevo e invalida las cachés de los listados.
   *
   * <p>Resuelve el estudiante y la categoría, y aplica los valores por defecto: precio {@code 0},
   * tipo de publicación {@link ListingType#VENTA}, estado {@link SaleStatus#DISPONIBLE} y fecha de
   * publicación actual.
   *
   * @param newAcademicItem datos de dominio del artículo a crear
   * @return el artículo persistido convertido a dominio
   * @throws UserNotFoundException si el estudiante no existe
   * @throws CategoryNotFoundException si la categoría no existe
   */
  @Override
  @Caching(
      evict = {
        @CacheEvict(value = "academicItemsPage", allEntries = true),
        @CacheEvict(value = "academicItemsAvailablePage", allEntries = true)
      })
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

  /**
   * Elimina un artículo disponible y sus reservas canceladas en una sola transacción.
   *
   * @param itemId identificador del artículo a eliminar
   * @throws AcademicItemNotFoundException si no existe ningún artículo con ese identificador
   * @throws MarketplaceTransactionConflictException si el artículo no está disponible
   */
  @Override
  @Caching(
      evict = {
        @CacheEvict(value = "academicItems", key = "#itemId"),
        @CacheEvict(value = "academicItemsPage", allEntries = true),
        @CacheEvict(value = "academicItemsAvailablePage", allEntries = true)
      })
  @Transactional
  public void deleteAcademicItem(Integer itemId) {
    AcademicItemEntity item =
        academicItemRepository
            .findAcademicItemForUpdateByItemId(itemId)
            .orElseThrow(() -> new AcademicItemNotFoundException(itemId));
    if (item.getSaleStatus() != SaleStatus.DISPONIBLE) {
      throw new MarketplaceTransactionConflictException(
          "Solo se pueden eliminar artículos disponibles.");
    }

    marketplaceTransactionRepository.deleteAllByItem_ItemIdAndStatus(
        itemId, MarketplaceTransactionStatus.CANCELADO);
    academicItemRepository.deleteById(itemId);
  }

  /**
   * Recupera la entidad JPA de un usuario o lanza una excepción si no existe.
   *
   * @param id identificador del usuario
   * @return la entidad de persistencia del usuario
   * @throws UserNotFoundException si no existe ningún usuario con ese identificador
   */
  private UserEntity findUser(Integer id) {
    return userRepository.findById(id).orElseThrow(() -> new UserNotFoundException(id));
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
