package com.mycotech.backend.service;

import com.mycotech.backend.domain.FarmTask;
import com.mycotech.backend.repository.FarmTaskRepository;
import com.mycotech.backend.service.dto.FarmTaskDTO;
import com.mycotech.backend.service.mapper.FarmTaskMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.mycotech.backend.domain.FarmTask}.
 */
@Service
@Transactional
public class FarmTaskService {

    private static final Logger LOG = LoggerFactory.getLogger(FarmTaskService.class);

    private final FarmTaskRepository farmTaskRepository;

    private final FarmTaskMapper farmTaskMapper;

    public FarmTaskService(FarmTaskRepository farmTaskRepository, FarmTaskMapper farmTaskMapper) {
        this.farmTaskRepository = farmTaskRepository;
        this.farmTaskMapper = farmTaskMapper;
    }

    /**
     * Save a farmTask.
     *
     * @param farmTaskDTO the entity to save.
     * @return the persisted entity.
     */
    public FarmTaskDTO save(FarmTaskDTO farmTaskDTO) {
        LOG.debug("Request to save FarmTask : {}", farmTaskDTO);
        FarmTask farmTask = farmTaskMapper.toEntity(farmTaskDTO);
        farmTask = farmTaskRepository.save(farmTask);
        return farmTaskMapper.toDto(farmTask);
    }

    /**
     * Update a farmTask.
     *
     * @param farmTaskDTO the entity to save.
     * @return the persisted entity.
     */
    public FarmTaskDTO update(FarmTaskDTO farmTaskDTO) {
        LOG.debug("Request to update FarmTask : {}", farmTaskDTO);
        FarmTask farmTask = farmTaskMapper.toEntity(farmTaskDTO);
        farmTask = farmTaskRepository.save(farmTask);
        return farmTaskMapper.toDto(farmTask);
    }

    /**
     * Partially update a farmTask.
     *
     * @param farmTaskDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<FarmTaskDTO> partialUpdate(FarmTaskDTO farmTaskDTO) {
        LOG.debug("Request to partially update FarmTask : {}", farmTaskDTO);

        return farmTaskRepository
            .findById(farmTaskDTO.getId())
            .map(existingFarmTask -> {
                farmTaskMapper.partialUpdate(existingFarmTask, farmTaskDTO);

                return existingFarmTask;
            })
            .map(farmTaskRepository::save)
            .map(farmTaskMapper::toDto);
    }

    /**
     * Get all the farmTasks.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<FarmTaskDTO> findAll(Pageable pageable) {
        LOG.debug("Request to get all FarmTasks");
        return farmTaskRepository.findAll(pageable).map(farmTaskMapper::toDto);
    }

    /**
     * Get all the farmTasks with eager load of many-to-many relationships.
     *
     * @return the list of entities.
     */
    public Page<FarmTaskDTO> findAllWithEagerRelationships(Pageable pageable) {
        return farmTaskRepository.findAllWithEagerRelationships(pageable).map(farmTaskMapper::toDto);
    }

    /**
     * Get one farmTask by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<FarmTaskDTO> findOne(Long id) {
        LOG.debug("Request to get FarmTask : {}", id);
        return farmTaskRepository.findOneWithEagerRelationships(id).map(farmTaskMapper::toDto);
    }

    /**
     * Delete the farmTask by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete FarmTask : {}", id);
        farmTaskRepository.deleteById(id);
    }
}
