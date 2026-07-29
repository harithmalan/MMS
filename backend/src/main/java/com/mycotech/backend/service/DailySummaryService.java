package com.mycotech.backend.service;

import com.mycotech.backend.domain.DailySummary;
import com.mycotech.backend.repository.DailySummaryRepository;
import com.mycotech.backend.service.dto.DailySummaryDTO;
import com.mycotech.backend.service.mapper.DailySummaryMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.mycotech.backend.domain.DailySummary}.
 */
@Service
@Transactional
public class DailySummaryService {

    private static final Logger LOG = LoggerFactory.getLogger(DailySummaryService.class);

    private final DailySummaryRepository dailySummaryRepository;

    private final DailySummaryMapper dailySummaryMapper;

    public DailySummaryService(DailySummaryRepository dailySummaryRepository, DailySummaryMapper dailySummaryMapper) {
        this.dailySummaryRepository = dailySummaryRepository;
        this.dailySummaryMapper = dailySummaryMapper;
    }

    /**
     * Save a dailySummary.
     *
     * @param dailySummaryDTO the entity to save.
     * @return the persisted entity.
     */
    public DailySummaryDTO save(DailySummaryDTO dailySummaryDTO) {
        LOG.debug("Request to save DailySummary : {}", dailySummaryDTO);
        DailySummary dailySummary = dailySummaryMapper.toEntity(dailySummaryDTO);
        dailySummary = dailySummaryRepository.save(dailySummary);
        return dailySummaryMapper.toDto(dailySummary);
    }

    /**
     * Update a dailySummary.
     *
     * @param dailySummaryDTO the entity to save.
     * @return the persisted entity.
     */
    public DailySummaryDTO update(DailySummaryDTO dailySummaryDTO) {
        LOG.debug("Request to update DailySummary : {}", dailySummaryDTO);
        DailySummary dailySummary = dailySummaryMapper.toEntity(dailySummaryDTO);
        dailySummary = dailySummaryRepository.save(dailySummary);
        return dailySummaryMapper.toDto(dailySummary);
    }

    /**
     * Partially update a dailySummary.
     *
     * @param dailySummaryDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<DailySummaryDTO> partialUpdate(DailySummaryDTO dailySummaryDTO) {
        LOG.debug("Request to partially update DailySummary : {}", dailySummaryDTO);

        return dailySummaryRepository
            .findById(dailySummaryDTO.getId())
            .map(existingDailySummary -> {
                dailySummaryMapper.partialUpdate(existingDailySummary, dailySummaryDTO);

                return existingDailySummary;
            })
            .map(dailySummaryRepository::save)
            .map(dailySummaryMapper::toDto);
    }

    /**
     * Get all the dailySummaries.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<DailySummaryDTO> findAll(Pageable pageable) {
        LOG.debug("Request to get all DailySummaries");
        return dailySummaryRepository.findAll(pageable).map(dailySummaryMapper::toDto);
    }

    /**
     * Get all the dailySummaries with eager load of many-to-many relationships.
     *
     * @return the list of entities.
     */
    public Page<DailySummaryDTO> findAllWithEagerRelationships(Pageable pageable) {
        return dailySummaryRepository.findAllWithEagerRelationships(pageable).map(dailySummaryMapper::toDto);
    }

    /**
     * Get one dailySummary by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<DailySummaryDTO> findOne(Long id) {
        LOG.debug("Request to get DailySummary : {}", id);
        return dailySummaryRepository.findOneWithEagerRelationships(id).map(dailySummaryMapper::toDto);
    }

    /**
     * Delete the dailySummary by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete DailySummary : {}", id);
        dailySummaryRepository.deleteById(id);
    }
}
