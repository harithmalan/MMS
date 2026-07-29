package com.mycotech.backend.web.rest;

import com.mycotech.backend.repository.HarvestRecordRepository;
import com.mycotech.backend.service.HarvestRecordService;
import com.mycotech.backend.service.dto.HarvestRecordDTO;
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
 * REST controller for managing {@link com.mycotech.backend.domain.HarvestRecord}.
 */
@RestController
@RequestMapping("/api/harvest-records")
public class HarvestRecordResource {

    private static final Logger LOG = LoggerFactory.getLogger(HarvestRecordResource.class);

    private static final String ENTITY_NAME = "harvestRecord";

    @Value("${jhipster.clientApp.name:mycotechBackend}")
    private String applicationName;

    private final HarvestRecordService harvestRecordService;

    private final HarvestRecordRepository harvestRecordRepository;

    public HarvestRecordResource(HarvestRecordService harvestRecordService, HarvestRecordRepository harvestRecordRepository) {
        this.harvestRecordService = harvestRecordService;
        this.harvestRecordRepository = harvestRecordRepository;
    }

    /**
     * {@code POST  /harvest-records} : Create a new harvestRecord.
     *
     * @param harvestRecordDTO the harvestRecordDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new harvestRecordDTO, or with status {@code 400 (Bad Request)} if the harvestRecord has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<HarvestRecordDTO> createHarvestRecord(@Valid @RequestBody HarvestRecordDTO harvestRecordDTO)
        throws URISyntaxException {
        LOG.debug("REST request to save HarvestRecord : {}", harvestRecordDTO);
        if (harvestRecordDTO.getId() != null) {
            throw new BadRequestAlertException("A new harvestRecord cannot already have an ID", ENTITY_NAME, "idexists");
        }
        harvestRecordDTO = harvestRecordService.save(harvestRecordDTO);
        return ResponseEntity.created(new URI("/api/harvest-records/" + harvestRecordDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, harvestRecordDTO.getId().toString()))
            .body(harvestRecordDTO);
    }

    /**
     * {@code PUT  /harvest-records/:id} : Updates an existing harvestRecord.
     *
     * @param id the id of the harvestRecordDTO to save.
     * @param harvestRecordDTO the harvestRecordDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated harvestRecordDTO,
     * or with status {@code 400 (Bad Request)} if the harvestRecordDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the harvestRecordDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<HarvestRecordDTO> updateHarvestRecord(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody HarvestRecordDTO harvestRecordDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update HarvestRecord : {}, {}", id, harvestRecordDTO);
        if (harvestRecordDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, harvestRecordDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!harvestRecordRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        harvestRecordDTO = harvestRecordService.update(harvestRecordDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, harvestRecordDTO.getId().toString()))
            .body(harvestRecordDTO);
    }

    /**
     * {@code PATCH  /harvest-records/:id} : Partial updates given fields of an existing harvestRecord, field will ignore if it is null
     *
     * @param id the id of the harvestRecordDTO to save.
     * @param harvestRecordDTO the harvestRecordDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated harvestRecordDTO,
     * or with status {@code 400 (Bad Request)} if the harvestRecordDTO is not valid,
     * or with status {@code 404 (Not Found)} if the harvestRecordDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the harvestRecordDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<HarvestRecordDTO> partialUpdateHarvestRecord(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody HarvestRecordDTO harvestRecordDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update HarvestRecord partially : {}, {}", id, harvestRecordDTO);
        if (harvestRecordDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, harvestRecordDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!harvestRecordRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<HarvestRecordDTO> result = harvestRecordService.partialUpdate(harvestRecordDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, harvestRecordDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /harvest-records} : get all the Harvest Records.
     *
     * @param pageable the pagination information.
     * @param eagerload flag to eager load entities from relationships (This is applicable for many-to-many).
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Harvest Records in body.
     */
    @GetMapping("")
    public ResponseEntity<List<HarvestRecordDTO>> getAllHarvestRecords(
        @org.springdoc.core.annotations.ParameterObject Pageable pageable,
        @RequestParam(name = "eagerload", required = false, defaultValue = "true") boolean eagerload
    ) {
        LOG.debug("REST request to get a page of HarvestRecords");
        Page<HarvestRecordDTO> page;
        if (eagerload) {
            page = harvestRecordService.findAllWithEagerRelationships(pageable);
        } else {
            page = harvestRecordService.findAll(pageable);
        }
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /harvest-records/:id} : get the "id" harvestRecord.
     *
     * @param id the id of the harvestRecordDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the harvestRecordDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<HarvestRecordDTO> getHarvestRecord(@PathVariable("id") Long id) {
        LOG.debug("REST request to get HarvestRecord : {}", id);
        Optional<HarvestRecordDTO> harvestRecordDTO = harvestRecordService.findOne(id);
        return ResponseUtil.wrapOrNotFound(harvestRecordDTO);
    }

    /**
     * {@code DELETE  /harvest-records/:id} : delete the "id" harvestRecord.
     *
     * @param id the id of the harvestRecordDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteHarvestRecord(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete HarvestRecord : {}", id);
        harvestRecordService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
