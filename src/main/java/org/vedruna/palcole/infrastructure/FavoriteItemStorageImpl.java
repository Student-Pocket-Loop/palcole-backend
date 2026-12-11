package org.vedruna.palcole.infrastructure;

import lombok.AllArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import org.vedruna.palcole.domain.exception.favoriteItems.FavoriteItemAlreadyExistsException;
import org.vedruna.palcole.domain.exception.favoriteItems.FavoriteItemNotFoundException;
import org.vedruna.palcole.domain.model.FavoriteItem;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;
import org.vedruna.palcole.domain.ports.outbound.FavoriteItemStorage;
import org.vedruna.palcole.infrastructure.adapters.outbound.converter.FavoriteItemOutConverter;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.FavoriteItemEntity;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.FavoriteItemId;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.repository.FavoriteItemRepository;

/**
 * Adaptador de salida de los artículos favoritos. Implementa el puerto {@link FavoriteItemStorage}
 * sobre el repositorio JPA {@link FavoriteItemRepository}.
 *
 * <p>La clave primaria es compuesta ({@link FavoriteItemId}) usuario-artículo, de modo que un
 * usuario no puede marcar dos veces el mismo artículo como favorito. Las lecturas se cachean y las
 * escrituras invalidan las cachés afectadas.
 */
@Component
@AllArgsConstructor
public class FavoriteItemStorageImpl implements FavoriteItemStorage {

  /** Repositorio JPA de artículos favoritos. */
  private final FavoriteItemRepository favoriteItemRepository;

  /** Conversor entre entidades y modelos de dominio de artículo favorito. */
  private final FavoriteItemOutConverter favoriteItemOutConverter;

  /**
   * Recupera todos los artículos favoritos de forma paginada. El resultado se cachea por página,
   * tamaño y orden.
   *
   * @param pageableModel página y orden solicitados por la capa de dominio
   * @return página de artículos favoritos de dominio con sus metadatos de paginación
   */
  @Override
  @Cacheable(
      value = "favoriteItemsPage",
      key = "#pageableModel.page + '-' + #pageableModel.size + '-' + #pageableModel.sort")
  public PageModel<FavoriteItem> selectAllFavoriteItems(PageableModel pageableModel) {
    Pageable pageable = favoriteItemOutConverter.toPageable(pageableModel);
    Page<FavoriteItemEntity> favoriteItemPage = favoriteItemRepository.findAll(pageable);
    return favoriteItemOutConverter.toFavoriteItemPageModel(favoriteItemPage);
  }

  /**
   * Busca un artículo favorito por la clave compuesta usuario-artículo. El resultado se cachea por
   * usuario y artículo.
   *
   * @param userId identificador del usuario
   * @param itemId identificador del artículo
   * @return el artículo favorito de dominio encontrado
   * @throws FavoriteItemNotFoundException si el usuario no tiene marcado ese artículo como favorito
   */
  @Override
  @Cacheable(value = "favoriteItems", key = "#userId + '-' + #itemId")
  public FavoriteItem findFavoriteItemById(Integer userId, Integer itemId) {
    FavoriteItemEntity favoriteItemEntity =
        favoriteItemRepository
            .findById(new FavoriteItemId(userId, itemId))
            .orElseThrow(() -> new FavoriteItemNotFoundException(userId, itemId));
    return favoriteItemOutConverter.toDomain(favoriteItemEntity);
  }

  /**
   * Añade un artículo a los favoritos de un usuario e invalida la caché del listado paginado.
   *
   * @param newFavoriteItem datos de dominio de la relación favorita
   * @return el artículo favorito persistido convertido a dominio
   * @throws FavoriteItemAlreadyExistsException si la relación ya existe
   */
  @Override
  @CacheEvict(value = "favoriteItemsPage", allEntries = true)
  public FavoriteItem insertFavoriteItem(FavoriteItem newFavoriteItem) {
    FavoriteItemId favoriteItemId =
        new FavoriteItemId(newFavoriteItem.getUserId(), newFavoriteItem.getItemId());
    if (favoriteItemRepository.existsById(favoriteItemId)) {
      throw new FavoriteItemAlreadyExistsException(
          newFavoriteItem.getUserId(), newFavoriteItem.getItemId());
    }
    return favoriteItemOutConverter.toDomain(
        favoriteItemRepository.save(favoriteItemOutConverter.toEntity(newFavoriteItem)));
  }

  /**
   * Elimina un artículo de los favoritos de un usuario e invalida las cachés del favorito y del
   * listado.
   *
   * @param userId identificador del usuario
   * @param itemId identificador del artículo
   * @throws FavoriteItemNotFoundException si la relación no existe
   */
  @Override
  @Caching(
      evict = {
        @CacheEvict(value = "favoriteItems", key = "#userId + '-' + #itemId"),
        @CacheEvict(value = "favoriteItemsPage", allEntries = true)
      })
  public void deleteFavoriteItem(Integer userId, Integer itemId) {
    if (!favoriteItemRepository.existsById(new FavoriteItemId(userId, itemId))) {
      throw new FavoriteItemNotFoundException(userId, itemId);
    }
    favoriteItemRepository.deleteById(new FavoriteItemId(userId, itemId));
  }
}
