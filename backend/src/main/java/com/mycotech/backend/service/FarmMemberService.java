package com.mycotech.backend.service;

import com.mycotech.backend.domain.FarmMember;
import com.mycotech.backend.repository.FarmMemberRepository;
import com.mycotech.backend.service.dto.FarmMemberDTO;
import com.mycotech.backend.service.mapper.FarmMemberMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.mycotech.backend.domain.FarmMember}.
 */
@Service
@Transactional
public class FarmMemberService {

    private static final Logger LOG = LoggerFactory.getLogger(FarmMemberService.class);

    private final FarmMemberRepository farmMemberRepository;

    private final FarmMemberMapper farmMemberMapper;

    public FarmMemberService(FarmMemberRepository farmMemberRepository, FarmMemberMapper farmMemberMapper) {
        this.farmMemberRepository = farmMemberRepository;
        this.farmMemberMapper = farmMemberMapper;
    }

    /**
     * Save a farmMember.
     *
     * @param farmMemberDTO the entity to save.
     * @return the persisted entity.
     */
    public FarmMemberDTO save(FarmMemberDTO farmMemberDTO) {
        LOG.debug("Request to save FarmMember : {}", farmMemberDTO);
        FarmMember farmMember = farmMemberMapper.toEntity(farmMemberDTO);
        farmMember = farmMemberRepository.save(farmMember);
        return farmMemberMapper.toDto(farmMember);
    }

    /**
     * Update a farmMember.
     *
     * @param farmMemberDTO the entity to save.
     * @return the persisted entity.
     */
    public FarmMemberDTO update(FarmMemberDTO farmMemberDTO) {
        LOG.debug("Request to update FarmMember : {}", farmMemberDTO);
        FarmMember farmMember = farmMemberMapper.toEntity(farmMemberDTO);
        farmMember = farmMemberRepository.save(farmMember);
        return farmMemberMapper.toDto(farmMember);
    }

    /**
     * Partially update a farmMember.
     *
     * @param farmMemberDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<FarmMemberDTO> partialUpdate(FarmMemberDTO farmMemberDTO) {
        LOG.debug("Request to partially update FarmMember : {}", farmMemberDTO);

        return farmMemberRepository
            .findById(farmMemberDTO.getId())
            .map(existingFarmMember -> {
                farmMemberMapper.partialUpdate(existingFarmMember, farmMemberDTO);

                return existingFarmMember;
            })
            .map(farmMemberRepository::save)
            .map(farmMemberMapper::toDto);
    }

    /**
     * Get all the farmMembers.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<FarmMemberDTO> findAll(Pageable pageable) {
        LOG.debug("Request to get all FarmMembers");
        return farmMemberRepository.findAll(pageable).map(farmMemberMapper::toDto);
    }

    /**
     * Get all the farmMembers with eager load of many-to-many relationships.
     *
     * @return the list of entities.
     */
    public Page<FarmMemberDTO> findAllWithEagerRelationships(Pageable pageable) {
        return farmMemberRepository.findAllWithEagerRelationships(pageable).map(farmMemberMapper::toDto);
    }

    /**
     * Get one farmMember by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<FarmMemberDTO> findOne(Long id) {
        LOG.debug("Request to get FarmMember : {}", id);
        return farmMemberRepository.findOneWithEagerRelationships(id).map(farmMemberMapper::toDto);
    }

    /**
     * Delete the farmMember by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete FarmMember : {}", id);
        farmMemberRepository.deleteById(id);
    }
}
