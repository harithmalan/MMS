package com.mycotech.backend.service;

import com.mycotech.backend.domain.InventoryMovement;
import com.mycotech.backend.repository.InventoryMovementRepository;
import com.mycotech.backend.service.dto.InventoryMovementDTO;
import com.mycotech.backend.service.mapper.InventoryMovementMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.mycotech.backend.domain.InventoryMovement}.
 */
@Service
@Transactional
public class InventoryMovementService {

    private static final Logger LOG = LoggerFactory.getLogger(InventoryMovementService.class);

    private final InventoryMovementRepository inventoryMovementRepository;

    private final InventoryMovementMapper inventoryMovementMapper;

    public InventoryMovementService(
        InventoryMovementRepository inventoryMovementRepository,
        InventoryMovementMapper inventoryMovementMapper
    ) {
        this.inventoryMovementRepository = inventoryMovementRepository;
        this.inventoryMovementMapper = inventoryMovementMapper;
    }

    /**
     * Save a inventoryMovement.
     *
     * @param inventoryMovementDTO the entity to save.
     * @return the persisted entity.
     */
    public InventoryMovementDTO save(InventoryMovementDTO inventoryMovementDTO) {
        LOG.debug("Request to save InventoryMovement : {}", inventoryMovementDTO);
        InventoryMovement inventoryMovement = inventoryMovementMapper.toEntity(inventoryMovementDTO);
        inventoryMovement = inventoryMovementRepository.save(inventoryMovement);
        return inventoryMovementMapper.toDto(inventoryMovement);
    }

    /**
     * Update a inventoryMovement.
     *
     * @param inventoryMovementDTO the entity to save.
     * @return the persisted entity.
     */
    public InventoryMovementDTO update(InventoryMovementDTO inventoryMovementDTO) {
        LOG.debug("Request to update InventoryMovement : {}", inventoryMovementDTO);
        InventoryMovement inventoryMovement = inventoryMovementMapper.toEntity(inventoryMovementDTO);
        inventoryMovement = inventoryMovementRepository.save(inventoryMovement);
        return inventoryMovementMapper.toDto(inventoryMovement);
    }

    /**
     * Partially update a inventoryMovement.
     *
     * @param inventoryMovementDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<InventoryMovementDTO> partialUpdate(InventoryMovementDTO inventoryMovementDTO) {
        LOG.debug("Request to partially update InventoryMovement : {}", inventoryMovementDTO);

        return inventoryMovementRepository
            .findById(inventoryMovementDTO.getId())
            .map(existingInventoryMovement -> {
                inventoryMovementMapper.partialUpdate(existingInventoryMovement, inventoryMovementDTO);

                return existingInventoryMovement;
            })
            .map(inventoryMovementRepository::save)
            .map(inventoryMovementMapper::toDto);
    }

    /**
     * Get all the inventoryMovements.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<InventoryMovementDTO> findAll(Pageable pageable) {
        LOG.debug("Request to get all InventoryMovements");
        return inventoryMovementRepository.findAll(pageable).map(inventoryMovementMapper::toDto);
    }

    /**
     * Get all the inventoryMovements with eager load of many-to-many relationships.
     *
     * @return the list of entities.
     */
    public Page<InventoryMovementDTO> findAllWithEagerRelationships(Pageable pageable) {
        return inventoryMovementRepository.findAllWithEagerRelationships(pageable).map(inventoryMovementMapper::toDto);
    }

    /**
     * Get one inventoryMovement by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<InventoryMovementDTO> findOne(Long id) {
        LOG.debug("Request to get InventoryMovement : {}", id);
        return inventoryMovementRepository.findOneWithEagerRelationships(id).map(inventoryMovementMapper::toDto);
    }

    /**
     * Delete the inventoryMovement by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete InventoryMovement : {}", id);
        inventoryMovementRepository.deleteById(id);
    }
}
