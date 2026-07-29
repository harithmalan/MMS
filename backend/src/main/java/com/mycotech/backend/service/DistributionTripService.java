package com.mycotech.backend.service;

import com.mycotech.backend.domain.DistributionTrip;
import com.mycotech.backend.repository.DistributionTripRepository;
import com.mycotech.backend.service.dto.DistributionTripDTO;
import com.mycotech.backend.service.mapper.DistributionTripMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.mycotech.backend.domain.DistributionTrip}.
 */
@Service
@Transactional
public class DistributionTripService {

    private static final Logger LOG = LoggerFactory.getLogger(DistributionTripService.class);

    private final DistributionTripRepository distributionTripRepository;

    private final DistributionTripMapper distributionTripMapper;

    public DistributionTripService(DistributionTripRepository distributionTripRepository, DistributionTripMapper distributionTripMapper) {
        this.distributionTripRepository = distributionTripRepository;
        this.distributionTripMapper = distributionTripMapper;
    }

    /**
     * Save a distributionTrip.
     *
     * @param distributionTripDTO the entity to save.
     * @return the persisted entity.
     */
    public DistributionTripDTO save(DistributionTripDTO distributionTripDTO) {
        LOG.debug("Request to save DistributionTrip : {}", distributionTripDTO);
        DistributionTrip distributionTrip = distributionTripMapper.toEntity(distributionTripDTO);
        distributionTrip = distributionTripRepository.save(distributionTrip);
        return distributionTripMapper.toDto(distributionTrip);
    }

    /**
     * Update a distributionTrip.
     *
     * @param distributionTripDTO the entity to save.
     * @return the persisted entity.
     */
    public DistributionTripDTO update(DistributionTripDTO distributionTripDTO) {
        LOG.debug("Request to update DistributionTrip : {}", distributionTripDTO);
        DistributionTrip distributionTrip = distributionTripMapper.toEntity(distributionTripDTO);
        distributionTrip = distributionTripRepository.save(distributionTrip);
        return distributionTripMapper.toDto(distributionTrip);
    }

    /**
     * Partially update a distributionTrip.
     *
     * @param distributionTripDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<DistributionTripDTO> partialUpdate(DistributionTripDTO distributionTripDTO) {
        LOG.debug("Request to partially update DistributionTrip : {}", distributionTripDTO);

        return distributionTripRepository
            .findById(distributionTripDTO.getId())
            .map(existingDistributionTrip -> {
                distributionTripMapper.partialUpdate(existingDistributionTrip, distributionTripDTO);

                return existingDistributionTrip;
            })
            .map(distributionTripRepository::save)
            .map(distributionTripMapper::toDto);
    }

    /**
     * Get all the distributionTrips.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<DistributionTripDTO> findAll(Pageable pageable) {
        LOG.debug("Request to get all DistributionTrips");
        return distributionTripRepository.findAll(pageable).map(distributionTripMapper::toDto);
    }

    /**
     * Get all the distributionTrips with eager load of many-to-many relationships.
     *
     * @return the list of entities.
     */
    public Page<DistributionTripDTO> findAllWithEagerRelationships(Pageable pageable) {
        return distributionTripRepository.findAllWithEagerRelationships(pageable).map(distributionTripMapper::toDto);
    }

    /**
     * Get one distributionTrip by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<DistributionTripDTO> findOne(Long id) {
        LOG.debug("Request to get DistributionTrip : {}", id);
        return distributionTripRepository.findOneWithEagerRelationships(id).map(distributionTripMapper::toDto);
    }

    /**
     * Delete the distributionTrip by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete DistributionTrip : {}", id);
        distributionTripRepository.deleteById(id);
    }
}
