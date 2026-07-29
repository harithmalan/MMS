package com.mycotech.backend.service;

import com.mycotech.backend.domain.SalesOrderLine;
import com.mycotech.backend.repository.SalesOrderLineRepository;
import com.mycotech.backend.service.dto.SalesOrderLineDTO;
import com.mycotech.backend.service.mapper.SalesOrderLineMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.mycotech.backend.domain.SalesOrderLine}.
 */
@Service
@Transactional
public class SalesOrderLineService {

    private static final Logger LOG = LoggerFactory.getLogger(SalesOrderLineService.class);

    private final SalesOrderLineRepository salesOrderLineRepository;

    private final SalesOrderLineMapper salesOrderLineMapper;

    public SalesOrderLineService(SalesOrderLineRepository salesOrderLineRepository, SalesOrderLineMapper salesOrderLineMapper) {
        this.salesOrderLineRepository = salesOrderLineRepository;
        this.salesOrderLineMapper = salesOrderLineMapper;
    }

    /**
     * Save a salesOrderLine.
     *
     * @param salesOrderLineDTO the entity to save.
     * @return the persisted entity.
     */
    public SalesOrderLineDTO save(SalesOrderLineDTO salesOrderLineDTO) {
        LOG.debug("Request to save SalesOrderLine : {}", salesOrderLineDTO);
        SalesOrderLine salesOrderLine = salesOrderLineMapper.toEntity(salesOrderLineDTO);
        salesOrderLine = salesOrderLineRepository.save(salesOrderLine);
        return salesOrderLineMapper.toDto(salesOrderLine);
    }

    /**
     * Update a salesOrderLine.
     *
     * @param salesOrderLineDTO the entity to save.
     * @return the persisted entity.
     */
    public SalesOrderLineDTO update(SalesOrderLineDTO salesOrderLineDTO) {
        LOG.debug("Request to update SalesOrderLine : {}", salesOrderLineDTO);
        SalesOrderLine salesOrderLine = salesOrderLineMapper.toEntity(salesOrderLineDTO);
        salesOrderLine = salesOrderLineRepository.save(salesOrderLine);
        return salesOrderLineMapper.toDto(salesOrderLine);
    }

    /**
     * Partially update a salesOrderLine.
     *
     * @param salesOrderLineDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<SalesOrderLineDTO> partialUpdate(SalesOrderLineDTO salesOrderLineDTO) {
        LOG.debug("Request to partially update SalesOrderLine : {}", salesOrderLineDTO);

        return salesOrderLineRepository
            .findById(salesOrderLineDTO.getId())
            .map(existingSalesOrderLine -> {
                salesOrderLineMapper.partialUpdate(existingSalesOrderLine, salesOrderLineDTO);

                return existingSalesOrderLine;
            })
            .map(salesOrderLineRepository::save)
            .map(salesOrderLineMapper::toDto);
    }

    /**
     * Get all the salesOrderLines.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<SalesOrderLineDTO> findAll(Pageable pageable) {
        LOG.debug("Request to get all SalesOrderLines");
        return salesOrderLineRepository.findAll(pageable).map(salesOrderLineMapper::toDto);
    }

    /**
     * Get all the salesOrderLines with eager load of many-to-many relationships.
     *
     * @return the list of entities.
     */
    public Page<SalesOrderLineDTO> findAllWithEagerRelationships(Pageable pageable) {
        return salesOrderLineRepository.findAllWithEagerRelationships(pageable).map(salesOrderLineMapper::toDto);
    }

    /**
     * Get one salesOrderLine by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<SalesOrderLineDTO> findOne(Long id) {
        LOG.debug("Request to get SalesOrderLine : {}", id);
        return salesOrderLineRepository.findOneWithEagerRelationships(id).map(salesOrderLineMapper::toDto);
    }

    /**
     * Delete the salesOrderLine by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete SalesOrderLine : {}", id);
        salesOrderLineRepository.deleteById(id);
    }
}
