package com.mycotech.backend.service;

import com.mycotech.backend.domain.Farm;
import com.mycotech.backend.repository.FarmRepository;
import com.mycotech.backend.service.dto.FarmDTO;
import com.mycotech.backend.service.mapper.FarmMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.mycotech.backend.domain.Farm}.
 */
@Service
@Transactional
public class FarmService {

    private static final Logger LOG = LoggerFactory.getLogger(FarmService.class);

    private final FarmRepository farmRepository;

    private final FarmMapper farmMapper;

    public FarmService(FarmRepository farmRepository, FarmMapper farmMapper) {
        this.farmRepository = farmRepository;
        this.farmMapper = farmMapper;
    }

    /**
     * Save a farm.
     *
     * @param farmDTO the entity to save.
     * @return the persisted entity.
     */
    public FarmDTO save(FarmDTO farmDTO) {
        LOG.debug("Request to save Farm : {}", farmDTO);
        Farm farm = farmMapper.toEntity(farmDTO);
        farm = farmRepository.save(farm);
        return farmMapper.toDto(farm);
    }

    /**
     * Update a farm.
     *
     * @param farmDTO the entity to save.
     * @return the persisted entity.
     */
    public FarmDTO update(FarmDTO farmDTO) {
        LOG.debug("Request to update Farm : {}", farmDTO);
        Farm farm = farmMapper.toEntity(farmDTO);
        farm = farmRepository.save(farm);
        return farmMapper.toDto(farm);
    }

    /**
     * Partially update a farm.
     *
     * @param farmDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<FarmDTO> partialUpdate(FarmDTO farmDTO) {
        LOG.debug("Request to partially update Farm : {}", farmDTO);

        return farmRepository
            .findById(farmDTO.getId())
            .map(existingFarm -> {
                farmMapper.partialUpdate(existingFarm, farmDTO);

                return existingFarm;
            })
            .map(farmRepository::save)
            .map(farmMapper::toDto);
    }

    /**
     * Get all the farms.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<FarmDTO> findAll(Pageable pageable) {
        LOG.debug("Request to get all Farms");
        return farmRepository.findAll(pageable).map(farmMapper::toDto);
    }

    /**
     * Get one farm by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<FarmDTO> findOne(Long id) {
        LOG.debug("Request to get Farm : {}", id);
        return farmRepository.findById(id).map(farmMapper::toDto);
    }

    /**
     * Delete the farm by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete Farm : {}", id);
        farmRepository.deleteById(id);
    }
}
