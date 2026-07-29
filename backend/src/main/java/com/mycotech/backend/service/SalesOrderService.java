package com.mycotech.backend.service;

import com.mycotech.backend.domain.SalesOrder;
import com.mycotech.backend.repository.SalesOrderRepository;
import com.mycotech.backend.service.dto.SalesOrderDTO;
import com.mycotech.backend.service.mapper.SalesOrderMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.mycotech.backend.domain.SalesOrder}.
 */
@Service
@Transactional
public class SalesOrderService {

    private static final Logger LOG = LoggerFactory.getLogger(SalesOrderService.class);

    private final SalesOrderRepository salesOrderRepository;

    private final SalesOrderMapper salesOrderMapper;

    public SalesOrderService(SalesOrderRepository salesOrderRepository, SalesOrderMapper salesOrderMapper) {
        this.salesOrderRepository = salesOrderRepository;
        this.salesOrderMapper = salesOrderMapper;
    }

    /**
     * Save a salesOrder.
     *
     * @param salesOrderDTO the entity to save.
     * @return the persisted entity.
     */
    public SalesOrderDTO save(SalesOrderDTO salesOrderDTO) {
        LOG.debug("Request to save SalesOrder : {}", salesOrderDTO);
        SalesOrder salesOrder = salesOrderMapper.toEntity(salesOrderDTO);
        salesOrder = salesOrderRepository.save(salesOrder);
        return salesOrderMapper.toDto(salesOrder);
    }

    /**
     * Update a salesOrder.
     *
     * @param salesOrderDTO the entity to save.
     * @return the persisted entity.
     */
    public SalesOrderDTO update(SalesOrderDTO salesOrderDTO) {
        LOG.debug("Request to update SalesOrder : {}", salesOrderDTO);
        SalesOrder salesOrder = salesOrderMapper.toEntity(salesOrderDTO);
        salesOrder = salesOrderRepository.save(salesOrder);
        return salesOrderMapper.toDto(salesOrder);
    }

    /**
     * Partially update a salesOrder.
     *
     * @param salesOrderDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<SalesOrderDTO> partialUpdate(SalesOrderDTO salesOrderDTO) {
        LOG.debug("Request to partially update SalesOrder : {}", salesOrderDTO);

        return salesOrderRepository
            .findById(salesOrderDTO.getId())
            .map(existingSalesOrder -> {
                salesOrderMapper.partialUpdate(existingSalesOrder, salesOrderDTO);

                return existingSalesOrder;
            })
            .map(salesOrderRepository::save)
            .map(salesOrderMapper::toDto);
    }

    /**
     * Get all the salesOrders.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<SalesOrderDTO> findAll(Pageable pageable) {
        LOG.debug("Request to get all SalesOrders");
        return salesOrderRepository.findAll(pageable).map(salesOrderMapper::toDto);
    }

    /**
     * Get all the salesOrders with eager load of many-to-many relationships.
     *
     * @return the list of entities.
     */
    public Page<SalesOrderDTO> findAllWithEagerRelationships(Pageable pageable) {
        return salesOrderRepository.findAllWithEagerRelationships(pageable).map(salesOrderMapper::toDto);
    }

    /**
     * Get one salesOrder by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<SalesOrderDTO> findOne(Long id) {
        LOG.debug("Request to get SalesOrder : {}", id);
        return salesOrderRepository.findOneWithEagerRelationships(id).map(salesOrderMapper::toDto);
    }

    /**
     * Delete the salesOrder by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete SalesOrder : {}", id);
        salesOrderRepository.deleteById(id);
    }
}
