package com.mycotech.backend.service;

import com.mycotech.backend.domain.DeliveryStop;
import com.mycotech.backend.repository.DeliveryStopRepository;
import com.mycotech.backend.service.dto.DeliveryStopDTO;
import com.mycotech.backend.service.mapper.DeliveryStopMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.mycotech.backend.domain.DeliveryStop}.
 */
@Service
@Transactional
public class DeliveryStopService {

    private static final Logger LOG = LoggerFactory.getLogger(DeliveryStopService.class);

    private final DeliveryStopRepository deliveryStopRepository;

    private final DeliveryStopMapper deliveryStopMapper;

    public DeliveryStopService(DeliveryStopRepository deliveryStopRepository, DeliveryStopMapper deliveryStopMapper) {
        this.deliveryStopRepository = deliveryStopRepository;
        this.deliveryStopMapper = deliveryStopMapper;
    }

    /**
     * Save a deliveryStop.
     *
     * @param deliveryStopDTO the entity to save.
     * @return the persisted entity.
     */
    public DeliveryStopDTO save(DeliveryStopDTO deliveryStopDTO) {
        LOG.debug("Request to save DeliveryStop : {}", deliveryStopDTO);
        DeliveryStop deliveryStop = deliveryStopMapper.toEntity(deliveryStopDTO);
        deliveryStop = deliveryStopRepository.save(deliveryStop);
        return deliveryStopMapper.toDto(deliveryStop);
    }

    /**
     * Update a deliveryStop.
     *
     * @param deliveryStopDTO the entity to save.
     * @return the persisted entity.
     */
    public DeliveryStopDTO update(DeliveryStopDTO deliveryStopDTO) {
        LOG.debug("Request to update DeliveryStop : {}", deliveryStopDTO);
        DeliveryStop deliveryStop = deliveryStopMapper.toEntity(deliveryStopDTO);
        deliveryStop = deliveryStopRepository.save(deliveryStop);
        return deliveryStopMapper.toDto(deliveryStop);
    }

    /**
     * Partially update a deliveryStop.
     *
     * @param deliveryStopDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<DeliveryStopDTO> partialUpdate(DeliveryStopDTO deliveryStopDTO) {
        LOG.debug("Request to partially update DeliveryStop : {}", deliveryStopDTO);

        return deliveryStopRepository
            .findById(deliveryStopDTO.getId())
            .map(existingDeliveryStop -> {
                deliveryStopMapper.partialUpdate(existingDeliveryStop, deliveryStopDTO);

                return existingDeliveryStop;
            })
            .map(deliveryStopRepository::save)
            .map(deliveryStopMapper::toDto);
    }

    /**
     * Get all the deliveryStops.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<DeliveryStopDTO> findAll(Pageable pageable) {
        LOG.debug("Request to get all DeliveryStops");
        return deliveryStopRepository.findAll(pageable).map(deliveryStopMapper::toDto);
    }

    /**
     * Get all the deliveryStops with eager load of many-to-many relationships.
     *
     * @return the list of entities.
     */
    public Page<DeliveryStopDTO> findAllWithEagerRelationships(Pageable pageable) {
        return deliveryStopRepository.findAllWithEagerRelationships(pageable).map(deliveryStopMapper::toDto);
    }

    /**
     * Get one deliveryStop by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<DeliveryStopDTO> findOne(Long id) {
        LOG.debug("Request to get DeliveryStop : {}", id);
        return deliveryStopRepository.findOneWithEagerRelationships(id).map(deliveryStopMapper::toDto);
    }

    /**
     * Delete the deliveryStop by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete DeliveryStop : {}", id);
        deliveryStopRepository.deleteById(id);
    }
}
