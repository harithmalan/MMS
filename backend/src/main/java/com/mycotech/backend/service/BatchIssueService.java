package com.mycotech.backend.service;

import com.mycotech.backend.domain.BatchIssue;
import com.mycotech.backend.repository.BatchIssueRepository;
import com.mycotech.backend.service.dto.BatchIssueDTO;
import com.mycotech.backend.service.mapper.BatchIssueMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.mycotech.backend.domain.BatchIssue}.
 */
@Service
@Transactional
public class BatchIssueService {

    private static final Logger LOG = LoggerFactory.getLogger(BatchIssueService.class);

    private final BatchIssueRepository batchIssueRepository;

    private final BatchIssueMapper batchIssueMapper;

    public BatchIssueService(BatchIssueRepository batchIssueRepository, BatchIssueMapper batchIssueMapper) {
        this.batchIssueRepository = batchIssueRepository;
        this.batchIssueMapper = batchIssueMapper;
    }

    /**
     * Save a batchIssue.
     *
     * @param batchIssueDTO the entity to save.
     * @return the persisted entity.
     */
    public BatchIssueDTO save(BatchIssueDTO batchIssueDTO) {
        LOG.debug("Request to save BatchIssue : {}", batchIssueDTO);
        BatchIssue batchIssue = batchIssueMapper.toEntity(batchIssueDTO);
        batchIssue = batchIssueRepository.save(batchIssue);
        return batchIssueMapper.toDto(batchIssue);
    }

    /**
     * Update a batchIssue.
     *
     * @param batchIssueDTO the entity to save.
     * @return the persisted entity.
     */
    public BatchIssueDTO update(BatchIssueDTO batchIssueDTO) {
        LOG.debug("Request to update BatchIssue : {}", batchIssueDTO);
        BatchIssue batchIssue = batchIssueMapper.toEntity(batchIssueDTO);
        batchIssue = batchIssueRepository.save(batchIssue);
        return batchIssueMapper.toDto(batchIssue);
    }

    /**
     * Partially update a batchIssue.
     *
     * @param batchIssueDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<BatchIssueDTO> partialUpdate(BatchIssueDTO batchIssueDTO) {
        LOG.debug("Request to partially update BatchIssue : {}", batchIssueDTO);

        return batchIssueRepository
            .findById(batchIssueDTO.getId())
            .map(existingBatchIssue -> {
                batchIssueMapper.partialUpdate(existingBatchIssue, batchIssueDTO);

                return existingBatchIssue;
            })
            .map(batchIssueRepository::save)
            .map(batchIssueMapper::toDto);
    }

    /**
     * Get all the batchIssues.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<BatchIssueDTO> findAll(Pageable pageable) {
        LOG.debug("Request to get all BatchIssues");
        return batchIssueRepository.findAll(pageable).map(batchIssueMapper::toDto);
    }

    /**
     * Get all the batchIssues with eager load of many-to-many relationships.
     *
     * @return the list of entities.
     */
    public Page<BatchIssueDTO> findAllWithEagerRelationships(Pageable pageable) {
        return batchIssueRepository.findAllWithEagerRelationships(pageable).map(batchIssueMapper::toDto);
    }

    /**
     * Get one batchIssue by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<BatchIssueDTO> findOne(Long id) {
        LOG.debug("Request to get BatchIssue : {}", id);
        return batchIssueRepository.findOneWithEagerRelationships(id).map(batchIssueMapper::toDto);
    }

    /**
     * Delete the batchIssue by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete BatchIssue : {}", id);
        batchIssueRepository.deleteById(id);
    }
}
