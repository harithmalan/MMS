package com.mycotech.backend.service;

import com.mycotech.backend.domain.DatasetFile;
import com.mycotech.backend.repository.DatasetFileRepository;
import com.mycotech.backend.service.dto.DatasetFileDTO;
import com.mycotech.backend.service.mapper.DatasetFileMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.mycotech.backend.domain.DatasetFile}.
 */
@Service
@Transactional
public class DatasetFileService {

    private static final Logger LOG = LoggerFactory.getLogger(DatasetFileService.class);

    private final DatasetFileRepository datasetFileRepository;

    private final DatasetFileMapper datasetFileMapper;

    public DatasetFileService(DatasetFileRepository datasetFileRepository, DatasetFileMapper datasetFileMapper) {
        this.datasetFileRepository = datasetFileRepository;
        this.datasetFileMapper = datasetFileMapper;
    }

    /**
     * Save a datasetFile.
     *
     * @param datasetFileDTO the entity to save.
     * @return the persisted entity.
     */
    public DatasetFileDTO save(DatasetFileDTO datasetFileDTO) {
        LOG.debug("Request to save DatasetFile : {}", datasetFileDTO);
        DatasetFile datasetFile = datasetFileMapper.toEntity(datasetFileDTO);
        datasetFile = datasetFileRepository.save(datasetFile);
        return datasetFileMapper.toDto(datasetFile);
    }

    /**
     * Update a datasetFile.
     *
     * @param datasetFileDTO the entity to save.
     * @return the persisted entity.
     */
    public DatasetFileDTO update(DatasetFileDTO datasetFileDTO) {
        LOG.debug("Request to update DatasetFile : {}", datasetFileDTO);
        DatasetFile datasetFile = datasetFileMapper.toEntity(datasetFileDTO);
        datasetFile = datasetFileRepository.save(datasetFile);
        return datasetFileMapper.toDto(datasetFile);
    }

    /**
     * Partially update a datasetFile.
     *
     * @param datasetFileDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<DatasetFileDTO> partialUpdate(DatasetFileDTO datasetFileDTO) {
        LOG.debug("Request to partially update DatasetFile : {}", datasetFileDTO);

        return datasetFileRepository
            .findById(datasetFileDTO.getId())
            .map(existingDatasetFile -> {
                datasetFileMapper.partialUpdate(existingDatasetFile, datasetFileDTO);

                return existingDatasetFile;
            })
            .map(datasetFileRepository::save)
            .map(datasetFileMapper::toDto);
    }

    /**
     * Get all the datasetFiles.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<DatasetFileDTO> findAll(Pageable pageable) {
        LOG.debug("Request to get all DatasetFiles");
        return datasetFileRepository.findAll(pageable).map(datasetFileMapper::toDto);
    }

    /**
     * Get all the datasetFiles with eager load of many-to-many relationships.
     *
     * @return the list of entities.
     */
    public Page<DatasetFileDTO> findAllWithEagerRelationships(Pageable pageable) {
        return datasetFileRepository.findAllWithEagerRelationships(pageable).map(datasetFileMapper::toDto);
    }

    /**
     * Get one datasetFile by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<DatasetFileDTO> findOne(Long id) {
        LOG.debug("Request to get DatasetFile : {}", id);
        return datasetFileRepository.findOneWithEagerRelationships(id).map(datasetFileMapper::toDto);
    }

    /**
     * Delete the datasetFile by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete DatasetFile : {}", id);
        datasetFileRepository.deleteById(id);
    }
}
