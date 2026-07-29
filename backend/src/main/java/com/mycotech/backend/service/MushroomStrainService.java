package com.mycotech.backend.service;

import com.mycotech.backend.domain.MushroomStrain;
import com.mycotech.backend.repository.MushroomStrainRepository;
import com.mycotech.backend.service.dto.MushroomStrainDTO;
import com.mycotech.backend.service.mapper.MushroomStrainMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.mycotech.backend.domain.MushroomStrain}.
 */
@Service
@Transactional
public class MushroomStrainService {

    private static final Logger LOG = LoggerFactory.getLogger(MushroomStrainService.class);

    private final MushroomStrainRepository mushroomStrainRepository;

    private final MushroomStrainMapper mushroomStrainMapper;

    public MushroomStrainService(MushroomStrainRepository mushroomStrainRepository, MushroomStrainMapper mushroomStrainMapper) {
        this.mushroomStrainRepository = mushroomStrainRepository;
        this.mushroomStrainMapper = mushroomStrainMapper;
    }

    /**
     * Save a mushroomStrain.
     *
     * @param mushroomStrainDTO the entity to save.
     * @return the persisted entity.
     */
    public MushroomStrainDTO save(MushroomStrainDTO mushroomStrainDTO) {
        LOG.debug("Request to save MushroomStrain : {}", mushroomStrainDTO);
        MushroomStrain mushroomStrain = mushroomStrainMapper.toEntity(mushroomStrainDTO);
        mushroomStrain = mushroomStrainRepository.save(mushroomStrain);
        return mushroomStrainMapper.toDto(mushroomStrain);
    }

    /**
     * Update a mushroomStrain.
     *
     * @param mushroomStrainDTO the entity to save.
     * @return the persisted entity.
     */
    public MushroomStrainDTO update(MushroomStrainDTO mushroomStrainDTO) {
        LOG.debug("Request to update MushroomStrain : {}", mushroomStrainDTO);
        MushroomStrain mushroomStrain = mushroomStrainMapper.toEntity(mushroomStrainDTO);
        mushroomStrain = mushroomStrainRepository.save(mushroomStrain);
        return mushroomStrainMapper.toDto(mushroomStrain);
    }

    /**
     * Partially update a mushroomStrain.
     *
     * @param mushroomStrainDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<MushroomStrainDTO> partialUpdate(MushroomStrainDTO mushroomStrainDTO) {
        LOG.debug("Request to partially update MushroomStrain : {}", mushroomStrainDTO);

        return mushroomStrainRepository
            .findById(mushroomStrainDTO.getId())
            .map(existingMushroomStrain -> {
                mushroomStrainMapper.partialUpdate(existingMushroomStrain, mushroomStrainDTO);

                return existingMushroomStrain;
            })
            .map(mushroomStrainRepository::save)
            .map(mushroomStrainMapper::toDto);
    }

    /**
     * Get all the mushroomStrains.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<MushroomStrainDTO> findAll(Pageable pageable) {
        LOG.debug("Request to get all MushroomStrains");
        return mushroomStrainRepository.findAll(pageable).map(mushroomStrainMapper::toDto);
    }

    /**
     * Get all the mushroomStrains with eager load of many-to-many relationships.
     *
     * @return the list of entities.
     */
    public Page<MushroomStrainDTO> findAllWithEagerRelationships(Pageable pageable) {
        return mushroomStrainRepository.findAllWithEagerRelationships(pageable).map(mushroomStrainMapper::toDto);
    }

    /**
     * Get one mushroomStrain by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<MushroomStrainDTO> findOne(Long id) {
        LOG.debug("Request to get MushroomStrain : {}", id);
        return mushroomStrainRepository.findOneWithEagerRelationships(id).map(mushroomStrainMapper::toDto);
    }

    /**
     * Delete the mushroomStrain by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete MushroomStrain : {}", id);
        mushroomStrainRepository.deleteById(id);
    }
}
