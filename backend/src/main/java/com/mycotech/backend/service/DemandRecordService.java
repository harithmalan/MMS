package com.mycotech.backend.service;

import com.mycotech.backend.domain.DemandRecord;
import com.mycotech.backend.repository.DemandRecordRepository;
import com.mycotech.backend.service.dto.DemandRecordDTO;
import com.mycotech.backend.service.mapper.DemandRecordMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.mycotech.backend.domain.DemandRecord}.
 */
@Service
@Transactional
public class DemandRecordService {

    private static final Logger LOG = LoggerFactory.getLogger(DemandRecordService.class);

    private final DemandRecordRepository demandRecordRepository;

    private final DemandRecordMapper demandRecordMapper;

    public DemandRecordService(DemandRecordRepository demandRecordRepository, DemandRecordMapper demandRecordMapper) {
        this.demandRecordRepository = demandRecordRepository;
        this.demandRecordMapper = demandRecordMapper;
    }

    /**
     * Save a demandRecord.
     *
     * @param demandRecordDTO the entity to save.
     * @return the persisted entity.
     */
    public DemandRecordDTO save(DemandRecordDTO demandRecordDTO) {
        LOG.debug("Request to save DemandRecord : {}", demandRecordDTO);
        DemandRecord demandRecord = demandRecordMapper.toEntity(demandRecordDTO);
        demandRecord = demandRecordRepository.save(demandRecord);
        return demandRecordMapper.toDto(demandRecord);
    }

    /**
     * Update a demandRecord.
     *
     * @param demandRecordDTO the entity to save.
     * @return the persisted entity.
     */
    public DemandRecordDTO update(DemandRecordDTO demandRecordDTO) {
        LOG.debug("Request to update DemandRecord : {}", demandRecordDTO);
        DemandRecord demandRecord = demandRecordMapper.toEntity(demandRecordDTO);
        demandRecord = demandRecordRepository.save(demandRecord);
        return demandRecordMapper.toDto(demandRecord);
    }

    /**
     * Partially update a demandRecord.
     *
     * @param demandRecordDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<DemandRecordDTO> partialUpdate(DemandRecordDTO demandRecordDTO) {
        LOG.debug("Request to partially update DemandRecord : {}", demandRecordDTO);

        return demandRecordRepository
            .findById(demandRecordDTO.getId())
            .map(existingDemandRecord -> {
                demandRecordMapper.partialUpdate(existingDemandRecord, demandRecordDTO);

                return existingDemandRecord;
            })
            .map(demandRecordRepository::save)
            .map(demandRecordMapper::toDto);
    }

    /**
     * Get all the demandRecords.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<DemandRecordDTO> findAll(Pageable pageable) {
        LOG.debug("Request to get all DemandRecords");
        return demandRecordRepository.findAll(pageable).map(demandRecordMapper::toDto);
    }

    /**
     * Get all the demandRecords with eager load of many-to-many relationships.
     *
     * @return the list of entities.
     */
    public Page<DemandRecordDTO> findAllWithEagerRelationships(Pageable pageable) {
        return demandRecordRepository.findAllWithEagerRelationships(pageable).map(demandRecordMapper::toDto);
    }

    /**
     * Get one demandRecord by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<DemandRecordDTO> findOne(Long id) {
        LOG.debug("Request to get DemandRecord : {}", id);
        return demandRecordRepository.findOneWithEagerRelationships(id).map(demandRecordMapper::toDto);
    }

    /**
     * Delete the demandRecord by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete DemandRecord : {}", id);
        demandRecordRepository.deleteById(id);
    }
}
