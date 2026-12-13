package org.vedruna.palcole.infrastructure;

import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.vedruna.palcole.domain.exception.favoritePromotions.FavoritePromotionAlreadyExistsException;
import org.vedruna.palcole.domain.exception.favoritePromotions.FavoritePromotionNotFoundException;
import org.vedruna.palcole.domain.exception.promotions.PromotionNotFoundException;
import org.vedruna.palcole.domain.model.FavoritePromotion;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;
import org.vedruna.palcole.domain.ports.outbound.FavoritePromotionStorage;
import org.vedruna.palcole.infrastructure.adapters.outbound.converter.FavoritePromotionOutConverter;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.FavoritePromotionId;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.entity.FavoritePromotionEntity;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.repository.FavoritePromotionRepository;
import org.vedruna.palcole.infrastructure.adapters.outbound.storage.repository.PromotionRepository;

/**
 * Adaptador de salida de las promociones favoritas. Implementa el puerto {@link
 * FavoritePromotionStorage} sobre el repositorio JPA {@link FavoritePromotionRepository}.
 *
 * <p>La clave primaria es compuesta ({@link FavoritePromotionId}) y está formada por el usuario y
 * la promoción, por lo que no se permite duplicar la misma relación favorita.
 */
@Component
@AllArgsConstructor
public class FavoritePromotionStorageImpl implements FavoritePromotionStorage {

  /** Repositorio JPA de promociones favoritas. */
  private final FavoritePromotionRepository favoritePromotionRepository;

  /** Conversor entre entidades y modelos de dominio de promoción favorita. */
  private final FavoritePromotionOutConverter favoritePromotionOutConverter;

  /** Repositorio que comprueba la existencia de la promoción de destino. */
  private final PromotionRepository promotionRepository;

  /**
   * Recupera todas las promociones favoritas de forma paginada.
   *
   * @param pageableModel página y orden solicitados por la capa de dominio
   * @return página de promociones favoritas de dominio con sus metadatos de paginación
   */
  @Override
  public PageModel<FavoritePromotion> selectAllFavoritePromotions(PageableModel pageableModel) {
    Pageable pageable = favoritePromotionOutConverter.toPageable(pageableModel);
    Page<FavoritePromotionEntity> favoritePromotionPage =
        favoritePromotionRepository.findAll(pageable);
    return favoritePromotionOutConverter.toFavoritePromotionPageModel(favoritePromotionPage);
  }

  /**
   * Busca una promoción favorita por la clave compuesta usuario-promoción.
   *
   * @param userId identificador del usuario
   * @param promotionId identificador de la promoción
   * @return la promoción favorita de dominio encontrada
   * @throws FavoritePromotionNotFoundException si el usuario no tiene marcada esa promoción como
   *     favorita
   */
  @Override
  public FavoritePromotion findFavoritePromotionById(Integer userId, Integer promotionId) {
    FavoritePromotionEntity favoritePromotionEntity =
        favoritePromotionRepository
            .findById(new FavoritePromotionId(userId, promotionId))
            .orElseThrow(() -> new FavoritePromotionNotFoundException(userId, promotionId));
    return favoritePromotionOutConverter.toDomain(favoritePromotionEntity);
  }

  /**
   * Añade una promoción a los favoritos de un usuario.
   *
   * @param newFavoritePromotion datos de dominio de la relación favorita
   * @return la promoción favorita persistida convertida a dominio
   * @throws FavoritePromotionAlreadyExistsException si la relación ya existe
   */
  @Override
  public FavoritePromotion insertFavoritePromotion(FavoritePromotion newFavoritePromotion) {
    FavoritePromotionId favoritePromotionId =
        new FavoritePromotionId(
            newFavoritePromotion.getUserId(), newFavoritePromotion.getPromotionId());
    if (favoritePromotionRepository.existsById(favoritePromotionId)) {
      throw new FavoritePromotionAlreadyExistsException(
          newFavoritePromotion.getUserId(), newFavoritePromotion.getPromotionId());
    }
    return favoritePromotionOutConverter.toDomain(
        favoritePromotionRepository.save(
            favoritePromotionOutConverter.toEntity(newFavoritePromotion)));
  }

  /**
   * Sustituye la promoción asociada al favorito en una única operación de escritura.
   *
   * @param userId identificador del propietario del favorito
   * @param promotionId identificador de la promoción que se sustituye
   * @param newPromotionId identificador de la promoción que pasa a estar guardada
   * @return el favorito actualizado
   * @throws PromotionNotFoundException si el destino no existe
   * @throws FavoritePromotionNotFoundException si el favorito original no existe
   */
  @Override
  @Transactional
  public FavoritePromotion updateFavoritePromotion(
      Integer userId, Integer promotionId, Integer newPromotionId) {
    if (promotionId.equals(newPromotionId)) {
      return findFavoritePromotionById(userId, promotionId);
    }
    if (!promotionRepository.existsById(newPromotionId)) {
      throw new PromotionNotFoundException(newPromotionId);
    }
    // La clave primaria rechaza el duplicado incluso si hay dos peticiones simultáneas.
    if (favoritePromotionRepository.replaceTarget(userId, promotionId, newPromotionId) == 0) {
      throw new FavoritePromotionNotFoundException(userId, promotionId);
    }
    return findFavoritePromotionById(userId, newPromotionId);
  }

  /**
   * Elimina una promoción de los favoritos de un usuario.
   *
   * @param userId identificador del usuario
   * @param promotionId identificador de la promoción
   * @throws FavoritePromotionNotFoundException si la relación no existe
   */
  @Override
  public void deleteFavoritePromotion(Integer userId, Integer promotionId) {
    if (!favoritePromotionRepository.existsById(new FavoritePromotionId(userId, promotionId))) {
      throw new FavoritePromotionNotFoundException(userId, promotionId);
    }
    favoritePromotionRepository.deleteById(new FavoritePromotionId(userId, promotionId));
  }
}
