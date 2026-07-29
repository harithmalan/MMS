package com.mycotech.backend.service;

import com.mycotech.backend.domain.ScanEvent;
import com.mycotech.backend.repository.ScanEventRepository;
import com.mycotech.backend.service.dto.ScanEventDTO;
import com.mycotech.backend.service.mapper.ScanEventMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.mycotech.backend.domain.ScanEvent}.
 */
@Service
@Transactional
public class ScanEventService {

    private static final Logger LOG = LoggerFactory.getLogger(ScanEventService.class);

    private final ScanEventRepository scanEventRepository;

    private final ScanEventMapper scanEventMapper;

    public ScanEventService(ScanEventRepository scanEventRepository, ScanEventMapper scanEventMapper) {
        this.scanEventRepository = scanEventRepository;
        this.scanEventMapper = scanEventMapper;
    }

    /**
     * Save a scanEvent.
     *
     * @param scanEventDTO the entity to save.
     * @return the persisted entity.
     */
    public ScanEventDTO save(ScanEventDTO scanEventDTO) {
        LOG.debug("Request to save ScanEvent : {}", scanEventDTO);
        ScanEvent scanEvent = scanEventMapper.toEntity(scanEventDTO);
        scanEvent = scanEventRepository.save(scanEvent);
        return scanEventMapper.toDto(scanEvent);
    }

    /**
     * Update a scanEvent.
     *
     * @param scanEventDTO the entity to save.
     * @return the persisted entity.
     */
    public ScanEventDTO update(ScanEventDTO scanEventDTO) {
        LOG.debug("Request to update ScanEvent : {}", scanEventDTO);
        ScanEvent scanEvent = scanEventMapper.toEntity(scanEventDTO);
        scanEvent = scanEventRepository.save(scanEvent);
        return scanEventMapper.toDto(scanEvent);
    }

    /**
     * Partially update a scanEvent.
     *
     * @param scanEventDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<ScanEventDTO> partialUpdate(ScanEventDTO scanEventDTO) {
        LOG.debug("Request to partially update ScanEvent : {}", scanEventDTO);

        return scanEventRepository
            .findById(scanEventDTO.getId())
            .map(existingScanEvent -> {
                scanEventMapper.partialUpdate(existingScanEvent, scanEventDTO);

                return existingScanEvent;
            })
            .map(scanEventRepository::save)
            .map(scanEventMapper::toDto);
    }

    /**
     * Get all the scanEvents.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<ScanEventDTO> findAll(Pageable pageable) {
        LOG.debug("Request to get all ScanEvents");
        return scanEventRepository.findAll(pageable).map(scanEventMapper::toDto);
    }

    /**
     * Get all the scanEvents with eager load of many-to-many relationships.
     *
     * @return the list of entities.
     */
    public Page<ScanEventDTO> findAllWithEagerRelationships(Pageable pageable) {
        return scanEventRepository.findAllWithEagerRelationships(pageable).map(scanEventMapper::toDto);
    }

    /**
     * Get one scanEvent by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<ScanEventDTO> findOne(Long id) {
        LOG.debug("Request to get ScanEvent : {}", id);
        return scanEventRepository.findOneWithEagerRelationships(id).map(scanEventMapper::toDto);
    }

    /**
     * Delete the scanEvent by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete ScanEvent : {}", id);
        scanEventRepository.deleteById(id);
    }
}
