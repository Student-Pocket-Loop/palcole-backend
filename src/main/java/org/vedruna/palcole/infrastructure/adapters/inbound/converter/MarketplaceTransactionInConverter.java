package org.vedruna.palcole.infrastructure.adapters.inbound.converter;

import java.util.List;
import org.mapstruct.Mapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.vedruna.palcole.domain.model.MarketplaceTransaction;
import org.vedruna.palcole.domain.modelutils.PageModel;
import org.vedruna.palcole.domain.modelutils.PageableModel;
import org.vedruna.palcole.infrastructure.adapters.inbound.dto.marketplace.MarketplaceTransactionDTO;
import org.vedruna.palcole.infrastructure.adapters.util.PageableUtils;

/**
 * Converter MapStruct del adaptador de entrada para las transacciones del marketplace.
 *
 * <p>Traduce transacciones de dominio a DTO de respuesta y compone las páginas de resultado de los
 * endpoints de consulta administrativa.
 */
@Mapper(componentModel = "spring")
public interface MarketplaceTransactionInConverter {

  /**
   * Convierte una transacción de dominio en su DTO de respuesta.
   *
   * @param transaction transacción de dominio
   * @return el DTO que se expone a través de la API
   */
  MarketplaceTransactionDTO toDto(MarketplaceTransaction transaction);

  /**
   * Traduce una lista de transacciones a los DTO que devuelve la API.
   *
   * @param transactions transacciones del dominio
   * @return lista de transacciones para la respuesta HTTP
   */
  List<MarketplaceTransactionDTO> toDtoList(List<MarketplaceTransaction> transactions);

  /**
   * Adapta la paginación de Spring Data al modelo de paginación del dominio.
   *
   * @param pageable paginación recibida en la petición HTTP
   * @return el modelo de paginación del dominio
   */
  default PageableModel toPageableModel(Pageable pageable) {
    return new PageableModel(
        pageable.getPageNumber(), pageable.getPageSize(), pageable.getSort().toString());
  }

  /**
   * Convierte una página de transacciones del dominio en una {@link Page} de {@link
   * MarketplaceTransactionDTO}, conservando la ordenación y el total de elementos.
   *
   * @param pageModel página de transacciones del dominio
   * @param pageableModel paginación original, puede ser {@code null}
   * @return la página de DTOs lista para serializarse
   */
  default Page<MarketplaceTransactionDTO> toMarketplaceTransactionsPage(
      PageModel<MarketplaceTransaction> pageModel, PageableModel pageableModel) {
    List<MarketplaceTransactionDTO> transactions = toDtoList(pageModel.getContent());
    PageRequest pageRequest =
        PageableUtils.toPageRequest(
            pageModel.getNumber(),
            pageModel.getSize(),
            pageableModel != null ? pageableModel.getSort() : null);
    return new PageImpl<>(transactions, pageRequest, pageModel.getTotalElements());
  }
}
