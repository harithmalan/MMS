package com.mycotech.backend.web.rest;

import com.mycotech.backend.repository.FarmMemberRepository;
import com.mycotech.backend.service.FarmMemberService;
import com.mycotech.backend.service.dto.FarmMemberDTO;
import com.mycotech.backend.web.rest.errors.BadRequestAlertException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.PaginationUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * REST controller for managing {@link com.mycotech.backend.domain.FarmMember}.
 */
@RestController
@RequestMapping("/api/farm-members")
public class FarmMemberResource {

    private static final Logger LOG = LoggerFactory.getLogger(FarmMemberResource.class);

    private static final String ENTITY_NAME = "farmMember";

    @Value("${jhipster.clientApp.name:mycotechBackend}")
    private String applicationName;

    private final FarmMemberService farmMemberService;

    private final FarmMemberRepository farmMemberRepository;

    public FarmMemberResource(FarmMemberService farmMemberService, FarmMemberRepository farmMemberRepository) {
        this.farmMemberService = farmMemberService;
        this.farmMemberRepository = farmMemberRepository;
    }

    /**
     * {@code POST  /farm-members} : Create a new farmMember.
     *
     * @param farmMemberDTO the farmMemberDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new farmMemberDTO, or with status {@code 400 (Bad Request)} if the farmMember has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<FarmMemberDTO> createFarmMember(@Valid @RequestBody FarmMemberDTO farmMemberDTO) throws URISyntaxException {
        LOG.debug("REST request to save FarmMember : {}", farmMemberDTO);
        if (farmMemberDTO.getId() != null) {
            throw new BadRequestAlertException("A new farmMember cannot already have an ID", ENTITY_NAME, "idexists");
        }
        farmMemberDTO = farmMemberService.save(farmMemberDTO);
        return ResponseEntity.created(new URI("/api/farm-members/" + farmMemberDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, farmMemberDTO.getId().toString()))
            .body(farmMemberDTO);
    }

    /**
     * {@code PUT  /farm-members/:id} : Updates an existing farmMember.
     *
     * @param id the id of the farmMemberDTO to save.
     * @param farmMemberDTO the farmMemberDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated farmMemberDTO,
     * or with status {@code 400 (Bad Request)} if the farmMemberDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the farmMemberDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<FarmMemberDTO> updateFarmMember(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody FarmMemberDTO farmMemberDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update FarmMember : {}, {}", id, farmMemberDTO);
        if (farmMemberDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, farmMemberDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!farmMemberRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        farmMemberDTO = farmMemberService.update(farmMemberDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, farmMemberDTO.getId().toString()))
            .body(farmMemberDTO);
    }

    /**
     * {@code PATCH  /farm-members/:id} : Partial updates given fields of an existing farmMember, field will ignore if it is null
     *
     * @param id the id of the farmMemberDTO to save.
     * @param farmMemberDTO the farmMemberDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated farmMemberDTO,
     * or with status {@code 400 (Bad Request)} if the farmMemberDTO is not valid,
     * or with status {@code 404 (Not Found)} if the farmMemberDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the farmMemberDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<FarmMemberDTO> partialUpdateFarmMember(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody FarmMemberDTO farmMemberDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update FarmMember partially : {}, {}", id, farmMemberDTO);
        if (farmMemberDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, farmMemberDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!farmMemberRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<FarmMemberDTO> result = farmMemberService.partialUpdate(farmMemberDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, farmMemberDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /farm-members} : get all the Farm Members.
     *
     * @param pageable the pagination information.
     * @param eagerload flag to eager load entities from relationships (This is applicable for many-to-many).
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Farm Members in body.
     */
    @GetMapping("")
    public ResponseEntity<List<FarmMemberDTO>> getAllFarmMembers(
        @org.springdoc.core.annotations.ParameterObject Pageable pageable,
        @RequestParam(name = "eagerload", required = false, defaultValue = "true") boolean eagerload
    ) {
        LOG.debug("REST request to get a page of FarmMembers");
        Page<FarmMemberDTO> page;
        if (eagerload) {
            page = farmMemberService.findAllWithEagerRelationships(pageable);
        } else {
            page = farmMemberService.findAll(pageable);
        }
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /farm-members/:id} : get the "id" farmMember.
     *
     * @param id the id of the farmMemberDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the farmMemberDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<FarmMemberDTO> getFarmMember(@PathVariable("id") Long id) {
        LOG.debug("REST request to get FarmMember : {}", id);
        Optional<FarmMemberDTO> farmMemberDTO = farmMemberService.findOne(id);
        return ResponseUtil.wrapOrNotFound(farmMemberDTO);
    }

    /**
     * {@code DELETE  /farm-members/:id} : delete the "id" farmMember.
     *
     * @param id the id of the farmMemberDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFarmMember(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete FarmMember : {}", id);
        farmMemberService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
