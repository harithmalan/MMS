package com.mycotech.backend.service;

import com.mycotech.backend.domain.CultivationBatch;
import com.mycotech.backend.repository.CultivationBatchRepository;
import com.mycotech.backend.service.dto.CultivationBatchDTO;
import com.mycotech.backend.service.mapper.CultivationBatchMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.mycotech.backend.domain.CultivationBatch}.
 */
@Service
@Transactional
public class CultivationBatchService {

    private static final Logger LOG = LoggerFactory.getLogger(CultivationBatchService.class);

    private final CultivationBatchRepository cultivationBatchRepository;

    private final CultivationBatchMapper cultivationBatchMapper;

    public CultivationBatchService(CultivationBatchRepository cultivationBatchRepository, CultivationBatchMapper cultivationBatchMapper) {
        this.cultivationBatchRepository = cultivationBatchRepository;
        this.cultivationBatchMapper = cultivationBatchMapper;
    }

    /**
     * Save a cultivationBatch.
     *
     * @param cultivationBatchDTO the entity to save.
     * @return the persisted entity.
     */
    public CultivationBatchDTO save(CultivationBatchDTO cultivationBatchDTO) {
        LOG.debug("Request to save CultivationBatch : {}", cultivationBatchDTO);
        CultivationBatch cultivationBatch = cultivationBatchMapper.toEntity(cultivationBatchDTO);
        cultivationBatch = cultivationBatchRepository.save(cultivationBatch);
        return cultivationBatchMapper.toDto(cultivationBatch);
    }

    /**
     * Update a cultivationBatch.
     *
     * @param cultivationBatchDTO the entity to save.
     * @return the persisted entity.
     */
    public CultivationBatchDTO update(CultivationBatchDTO cultivationBatchDTO) {
        LOG.debug("Request to update CultivationBatch : {}", cultivationBatchDTO);
        CultivationBatch cultivationBatch = cultivationBatchMapper.toEntity(cultivationBatchDTO);
        cultivationBatch = cultivationBatchRepository.save(cultivationBatch);
        return cultivationBatchMapper.toDto(cultivationBatch);
    }

    /**
     * Partially update a cultivationBatch.
     *
     * @param cultivationBatchDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<CultivationBatchDTO> partialUpdate(CultivationBatchDTO cultivationBatchDTO) {
        LOG.debug("Request to partially update CultivationBatch : {}", cultivationBatchDTO);

        return cultivationBatchRepository
            .findById(cultivationBatchDTO.getId())
            .map(existingCultivationBatch -> {
                cultivationBatchMapper.partialUpdate(existingCultivationBatch, cultivationBatchDTO);

                return existingCultivationBatch;
            })
            .map(cultivationBatchRepository::save)
            .map(cultivationBatchMapper::toDto);
    }

    /**
     * Get all the cultivationBatches.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<CultivationBatchDTO> findAll(Pageable pageable) {
        LOG.debug("Request to get all CultivationBatches");
        return cultivationBatchRepository.findAll(pageable).map(cultivationBatchMapper::toDto);
    }

    /**
     * Get all the cultivationBatches with eager load of many-to-many relationships.
     *
     * @return the list of entities.
     */
    public Page<CultivationBatchDTO> findAllWithEagerRelationships(Pageable pageable) {
        return cultivationBatchRepository.findAllWithEagerRelationships(pageable).map(cultivationBatchMapper::toDto);
    }

    /**
     * Get one cultivationBatch by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<CultivationBatchDTO> findOne(Long id) {
        LOG.debug("Request to get CultivationBatch : {}", id);
        return cultivationBatchRepository.findOneWithEagerRelationships(id).map(cultivationBatchMapper::toDto);
    }

    /**
     * Delete the cultivationBatch by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete CultivationBatch : {}", id);
        cultivationBatchRepository.deleteById(id);
    }
}
