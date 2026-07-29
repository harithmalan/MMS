package com.mycotech.backend.service;

import com.mycotech.backend.domain.GrowingRoom;
import com.mycotech.backend.repository.GrowingRoomRepository;
import com.mycotech.backend.service.dto.GrowingRoomDTO;
import com.mycotech.backend.service.mapper.GrowingRoomMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.mycotech.backend.domain.GrowingRoom}.
 */
@Service
@Transactional
public class GrowingRoomService {

    private static final Logger LOG = LoggerFactory.getLogger(GrowingRoomService.class);

    private final GrowingRoomRepository growingRoomRepository;

    private final GrowingRoomMapper growingRoomMapper;

    public GrowingRoomService(GrowingRoomRepository growingRoomRepository, GrowingRoomMapper growingRoomMapper) {
        this.growingRoomRepository = growingRoomRepository;
        this.growingRoomMapper = growingRoomMapper;
    }

    /**
     * Save a growingRoom.
     *
     * @param growingRoomDTO the entity to save.
     * @return the persisted entity.
     */
    public GrowingRoomDTO save(GrowingRoomDTO growingRoomDTO) {
        LOG.debug("Request to save GrowingRoom : {}", growingRoomDTO);
        GrowingRoom growingRoom = growingRoomMapper.toEntity(growingRoomDTO);
        growingRoom = growingRoomRepository.save(growingRoom);
        return growingRoomMapper.toDto(growingRoom);
    }

    /**
     * Update a growingRoom.
     *
     * @param growingRoomDTO the entity to save.
     * @return the persisted entity.
     */
    public GrowingRoomDTO update(GrowingRoomDTO growingRoomDTO) {
        LOG.debug("Request to update GrowingRoom : {}", growingRoomDTO);
        GrowingRoom growingRoom = growingRoomMapper.toEntity(growingRoomDTO);
        growingRoom = growingRoomRepository.save(growingRoom);
        return growingRoomMapper.toDto(growingRoom);
    }

    /**
     * Partially update a growingRoom.
     *
     * @param growingRoomDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<GrowingRoomDTO> partialUpdate(GrowingRoomDTO growingRoomDTO) {
        LOG.debug("Request to partially update GrowingRoom : {}", growingRoomDTO);

        return growingRoomRepository
            .findById(growingRoomDTO.getId())
            .map(existingGrowingRoom -> {
                growingRoomMapper.partialUpdate(existingGrowingRoom, growingRoomDTO);

                return existingGrowingRoom;
            })
            .map(growingRoomRepository::save)
            .map(growingRoomMapper::toDto);
    }

    /**
     * Get all the growingRooms.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<GrowingRoomDTO> findAll(Pageable pageable) {
        LOG.debug("Request to get all GrowingRooms");
        return growingRoomRepository.findAll(pageable).map(growingRoomMapper::toDto);
    }

    /**
     * Get all the growingRooms with eager load of many-to-many relationships.
     *
     * @return the list of entities.
     */
    public Page<GrowingRoomDTO> findAllWithEagerRelationships(Pageable pageable) {
        return growingRoomRepository.findAllWithEagerRelationships(pageable).map(growingRoomMapper::toDto);
    }

    /**
     * Get one growingRoom by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<GrowingRoomDTO> findOne(Long id) {
        LOG.debug("Request to get GrowingRoom : {}", id);
        return growingRoomRepository.findOneWithEagerRelationships(id).map(growingRoomMapper::toDto);
    }

    /**
     * Delete the growingRoom by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete GrowingRoom : {}", id);
        growingRoomRepository.deleteById(id);
    }
}
