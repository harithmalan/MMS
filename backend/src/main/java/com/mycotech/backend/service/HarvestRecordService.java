package com.mycotech.backend.service;

import com.mycotech.backend.domain.HarvestRecord;
import com.mycotech.backend.repository.HarvestRecordRepository;
import com.mycotech.backend.service.dto.HarvestRecordDTO;
import com.mycotech.backend.service.mapper.HarvestRecordMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.mycotech.backend.domain.HarvestRecord}.
 */
@Service
@Transactional
public class HarvestRecordService {

    private static final Logger LOG = LoggerFactory.getLogger(HarvestRecordService.class);

    private final HarvestRecordRepository harvestRecordRepository;

    private final HarvestRecordMapper harvestRecordMapper;

    public HarvestRecordService(HarvestRecordRepository harvestRecordRepository, HarvestRecordMapper harvestRecordMapper) {
        this.harvestRecordRepository = harvestRecordRepository;
        this.harvestRecordMapper = harvestRecordMapper;
    }

    /**
     * Save a harvestRecord.
     *
     * @param harvestRecordDTO the entity to save.
     * @return the persisted entity.
     */
    public HarvestRecordDTO save(HarvestRecordDTO harvestRecordDTO) {
        LOG.debug("Request to save HarvestRecord : {}", harvestRecordDTO);
        HarvestRecord harvestRecord = harvestRecordMapper.toEntity(harvestRecordDTO);
        harvestRecord = harvestRecordRepository.save(harvestRecord);
        return harvestRecordMapper.toDto(harvestRecord);
    }

    /**
     * Update a harvestRecord.
     *
     * @param harvestRecordDTO the entity to save.
     * @return the persisted entity.
     */
    public HarvestRecordDTO update(HarvestRecordDTO harvestRecordDTO) {
        LOG.debug("Request to update HarvestRecord : {}", harvestRecordDTO);
        HarvestRecord harvestRecord = harvestRecordMapper.toEntity(harvestRecordDTO);
        harvestRecord = harvestRecordRepository.save(harvestRecord);
        return harvestRecordMapper.toDto(harvestRecord);
    }

    /**
     * Partially update a harvestRecord.
     *
     * @param harvestRecordDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<HarvestRecordDTO> partialUpdate(HarvestRecordDTO harvestRecordDTO) {
        LOG.debug("Request to partially update HarvestRecord : {}", harvestRecordDTO);

        return harvestRecordRepository
            .findById(harvestRecordDTO.getId())
            .map(existingHarvestRecord -> {
                harvestRecordMapper.partialUpdate(existingHarvestRecord, harvestRecordDTO);

                return existingHarvestRecord;
            })
            .map(harvestRecordRepository::save)
            .map(harvestRecordMapper::toDto);
    }

    /**
     * Get all the harvestRecords.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<HarvestRecordDTO> findAll(Pageable pageable) {
        LOG.debug("Request to get all HarvestRecords");
        return harvestRecordRepository.findAll(pageable).map(harvestRecordMapper::toDto);
    }

    /**
     * Get all the harvestRecords with eager load of many-to-many relationships.
     *
     * @return the list of entities.
     */
    public Page<HarvestRecordDTO> findAllWithEagerRelationships(Pageable pageable) {
        return harvestRecordRepository.findAllWithEagerRelationships(pageable).map(harvestRecordMapper::toDto);
    }

    /**
     * Get one harvestRecord by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<HarvestRecordDTO> findOne(Long id) {
        LOG.debug("Request to get HarvestRecord : {}", id);
        return harvestRecordRepository.findOneWithEagerRelationships(id).map(harvestRecordMapper::toDto);
    }

    /**
     * Delete the harvestRecord by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete HarvestRecord : {}", id);
        harvestRecordRepository.deleteById(id);
    }
}
