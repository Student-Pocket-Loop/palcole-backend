package org.vedruna.palcole.infrastructure;

import lombok.AllArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import org.vedruna.palcole.domain.exception.categories.CategoryNotFoundException;
import org.vedruna.palcole.domain.model.Category;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;
import org.vedruna.palcole.domain.ports.outbound.CategoryStorage;
import org.vedruna.palcole.infrastructure.adapters.outbound.converter.CategoryOutConverter;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.CategoryEntity;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.repository.CategoryRepository;

/**
 * Adaptador de salida de las categorías. Implementa el puerto {@link CategoryStorage} sobre el
 * repositorio JPA {@link CategoryRepository} y el conversor {@link CategoryOutConverter}.
 *
 * <p>Cachea las consultas de lectura e invalida las cachés afectadas en cada operación de
 * escritura.
 */
@Component
@AllArgsConstructor
public class CategoryStorageImpl implements CategoryStorage {

  /** Repositorio JPA de categorías. */
  private final CategoryRepository categoryRepository;

  /** Conversor entre entidades de categoría y modelos de dominio. */
  private final CategoryOutConverter categoryOutConverter;

  /**
   * Recupera todas las categorías de forma paginada. El resultado se cachea por página, tamaño y
   * orden.
   *
   * @param pageableModel página y orden solicitados por la capa de dominio
   * @return página de categorías de dominio con sus metadatos de paginación
   */
  @Override
  @Cacheable(
      value = "categoriesPage",
      key = "#pageableModel.page + '-' + #pageableModel.size + '-' + #pageableModel.sort")
  public PageModel<Category> selectAllCategories(PageableModel pageableModel) {
    Pageable pageable = categoryOutConverter.toPageable(pageableModel);
    Page<CategoryEntity> categoryPage = categoryRepository.findAll(pageable);
    return categoryOutConverter.toCategoryPageModel(categoryPage);
  }

  /**
   * Busca una categoría por su identificador. El resultado se cachea por identificador.
   *
   * @param categoryId identificador de la categoría
   * @return la categoría de dominio encontrada
   * @throws CategoryNotFoundException si no existe ninguna categoría con ese identificador
   */
  @Override
  @Cacheable(value = "categories", key = "#categoryId")
  public Category findCategoryById(Integer categoryId) {
    CategoryEntity categoryEntity =
        categoryRepository
            .findById(categoryId)
            .orElseThrow(() -> new CategoryNotFoundException(categoryId));
    return categoryOutConverter.toDomain(categoryEntity);
  }

  /**
   * Actualiza el nombre de una categoría existente e invalida las cachés de la categoría y del
   * listado.
   *
   * @param categoryId identificador de la categoría a actualizar
   * @param newCategory datos de dominio con el nuevo nombre
   * @return la categoría actualizada convertida a dominio
   * @throws CategoryNotFoundException si no existe ninguna categoría con ese identificador
   */
  @Override
  @Caching(
      evict = {
        @CacheEvict(value = "categories", key = "#categoryId"),
        @CacheEvict(value = "categoriesPage", allEntries = true)
      })
  public Category updateCategory(Integer categoryId, Category newCategory) {
    CategoryEntity categoryEntity =
        categoryRepository
            .findById(categoryId)
            .orElseThrow(() -> new CategoryNotFoundException(categoryId));

    categoryEntity.setName(newCategory.getName());

    return categoryOutConverter.toDomain(categoryRepository.save(categoryEntity));
  }

  /**
   * Crea una categoría nueva e invalida la caché del listado paginado.
   *
   * @param newCategory datos de dominio de la categoría a crear
   * @return la categoría persistida convertida a dominio
   */
  @Override
  @CacheEvict(value = "categoriesPage", allEntries = true)
  public Category insertCategory(Category newCategory) {
    return categoryOutConverter.toDomain(
        categoryRepository.save(categoryOutConverter.toEntity(newCategory)));
  }

  /**
   * Elimina una categoría existente e invalida las cachés de la categoría y del listado.
   *
   * @param categoryId identificador de la categoría a eliminar
   * @throws CategoryNotFoundException si no existe ninguna categoría con ese identificador
   */
  @Override
  @Caching(
      evict = {
        @CacheEvict(value = "categories", key = "#categoryId"),
        @CacheEvict(value = "categoriesPage", allEntries = true)
      })
  public void deleteCategory(Integer categoryId) {
    if (!categoryRepository.existsById(categoryId)) {
      throw new CategoryNotFoundException(categoryId);
    }
    categoryRepository.deleteById(categoryId);
  }
}
