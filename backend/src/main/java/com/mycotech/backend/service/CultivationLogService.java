package com.mycotech.backend.service;

import com.mycotech.backend.domain.CultivationLog;
import com.mycotech.backend.repository.CultivationLogRepository;
import com.mycotech.backend.service.dto.CultivationLogDTO;
import com.mycotech.backend.service.mapper.CultivationLogMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.mycotech.backend.domain.CultivationLog}.
 */
@Service
@Transactional
public class CultivationLogService {

    private static final Logger LOG = LoggerFactory.getLogger(CultivationLogService.class);

    private final CultivationLogRepository cultivationLogRepository;

    private final CultivationLogMapper cultivationLogMapper;

    public CultivationLogService(CultivationLogRepository cultivationLogRepository, CultivationLogMapper cultivationLogMapper) {
        this.cultivationLogRepository = cultivationLogRepository;
        this.cultivationLogMapper = cultivationLogMapper;
    }

    /**
     * Save a cultivationLog.
     *
     * @param cultivationLogDTO the entity to save.
     * @return the persisted entity.
     */
    public CultivationLogDTO save(CultivationLogDTO cultivationLogDTO) {
        LOG.debug("Request to save CultivationLog : {}", cultivationLogDTO);
        CultivationLog cultivationLog = cultivationLogMapper.toEntity(cultivationLogDTO);
        cultivationLog = cultivationLogRepository.save(cultivationLog);
        return cultivationLogMapper.toDto(cultivationLog);
    }

    /**
     * Update a cultivationLog.
     *
     * @param cultivationLogDTO the entity to save.
     * @return the persisted entity.
     */
    public CultivationLogDTO update(CultivationLogDTO cultivationLogDTO) {
        LOG.debug("Request to update CultivationLog : {}", cultivationLogDTO);
        CultivationLog cultivationLog = cultivationLogMapper.toEntity(cultivationLogDTO);
        cultivationLog = cultivationLogRepository.save(cultivationLog);
        return cultivationLogMapper.toDto(cultivationLog);
    }

    /**
     * Partially update a cultivationLog.
     *
     * @param cultivationLogDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<CultivationLogDTO> partialUpdate(CultivationLogDTO cultivationLogDTO) {
        LOG.debug("Request to partially update CultivationLog : {}", cultivationLogDTO);

        return cultivationLogRepository
            .findById(cultivationLogDTO.getId())
            .map(existingCultivationLog -> {
                cultivationLogMapper.partialUpdate(existingCultivationLog, cultivationLogDTO);

                return existingCultivationLog;
            })
            .map(cultivationLogRepository::save)
            .map(cultivationLogMapper::toDto);
    }

    /**
     * Get all the cultivationLogs.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<CultivationLogDTO> findAll(Pageable pageable) {
        LOG.debug("Request to get all CultivationLogs");
        return cultivationLogRepository.findAll(pageable).map(cultivationLogMapper::toDto);
    }

    /**
     * Get all the cultivationLogs with eager load of many-to-many relationships.
     *
     * @return the list of entities.
     */
    public Page<CultivationLogDTO> findAllWithEagerRelationships(Pageable pageable) {
        return cultivationLogRepository.findAllWithEagerRelationships(pageable).map(cultivationLogMapper::toDto);
    }

    /**
     * Get one cultivationLog by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<CultivationLogDTO> findOne(Long id) {
        LOG.debug("Request to get CultivationLog : {}", id);
        return cultivationLogRepository.findOneWithEagerRelationships(id).map(cultivationLogMapper::toDto);
    }

    /**
     * Delete the cultivationLog by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete CultivationLog : {}", id);
        cultivationLogRepository.deleteById(id);
    }
}
