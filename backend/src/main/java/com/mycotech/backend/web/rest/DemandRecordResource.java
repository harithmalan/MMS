package com.mycotech.backend.web.rest;

import com.mycotech.backend.repository.DemandRecordRepository;
import com.mycotech.backend.service.DemandRecordService;
import com.mycotech.backend.service.dto.DemandRecordDTO;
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
 * REST controller for managing {@link com.mycotech.backend.domain.DemandRecord}.
 */
@RestController
@RequestMapping("/api/demand-records")
public class DemandRecordResource {

    private static final Logger LOG = LoggerFactory.getLogger(DemandRecordResource.class);

    private static final String ENTITY_NAME = "demandRecord";

    @Value("${jhipster.clientApp.name:mycotechBackend}")
    private String applicationName;

    private final DemandRecordService demandRecordService;

    private final DemandRecordRepository demandRecordRepository;

    public DemandRecordResource(DemandRecordService demandRecordService, DemandRecordRepository demandRecordRepository) {
        this.demandRecordService = demandRecordService;
        this.demandRecordRepository = demandRecordRepository;
    }

    /**
     * {@code POST  /demand-records} : Create a new demandRecord.
     *
     * @param demandRecordDTO the demandRecordDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new demandRecordDTO, or with status {@code 400 (Bad Request)} if the demandRecord has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<DemandRecordDTO> createDemandRecord(@Valid @RequestBody DemandRecordDTO demandRecordDTO)
        throws URISyntaxException {
        LOG.debug("REST request to save DemandRecord : {}", demandRecordDTO);
        if (demandRecordDTO.getId() != null) {
            throw new BadRequestAlertException("A new demandRecord cannot already have an ID", ENTITY_NAME, "idexists");
        }
        demandRecordDTO = demandRecordService.save(demandRecordDTO);
        return ResponseEntity.created(new URI("/api/demand-records/" + demandRecordDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, demandRecordDTO.getId().toString()))
            .body(demandRecordDTO);
    }

    /**
     * {@code PUT  /demand-records/:id} : Updates an existing demandRecord.
     *
     * @param id the id of the demandRecordDTO to save.
     * @param demandRecordDTO the demandRecordDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated demandRecordDTO,
     * or with status {@code 400 (Bad Request)} if the demandRecordDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the demandRecordDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<DemandRecordDTO> updateDemandRecord(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody DemandRecordDTO demandRecordDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update DemandRecord : {}, {}", id, demandRecordDTO);
        if (demandRecordDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, demandRecordDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!demandRecordRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        demandRecordDTO = demandRecordService.update(demandRecordDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, demandRecordDTO.getId().toString()))
            .body(demandRecordDTO);
    }

    /**
     * {@code PATCH  /demand-records/:id} : Partial updates given fields of an existing demandRecord, field will ignore if it is null
     *
     * @param id the id of the demandRecordDTO to save.
     * @param demandRecordDTO the demandRecordDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated demandRecordDTO,
     * or with status {@code 400 (Bad Request)} if the demandRecordDTO is not valid,
     * or with status {@code 404 (Not Found)} if the demandRecordDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the demandRecordDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<DemandRecordDTO> partialUpdateDemandRecord(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody DemandRecordDTO demandRecordDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update DemandRecord partially : {}, {}", id, demandRecordDTO);
        if (demandRecordDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, demandRecordDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!demandRecordRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<DemandRecordDTO> result = demandRecordService.partialUpdate(demandRecordDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, demandRecordDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /demand-records} : get all the Demand Records.
     *
     * @param pageable the pagination information.
     * @param eagerload flag to eager load entities from relationships (This is applicable for many-to-many).
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Demand Records in body.
     */
    @GetMapping("")
    public ResponseEntity<List<DemandRecordDTO>> getAllDemandRecords(
        @org.springdoc.core.annotations.ParameterObject Pageable pageable,
        @RequestParam(name = "eagerload", required = false, defaultValue = "true") boolean eagerload
    ) {
        LOG.debug("REST request to get a page of DemandRecords");
        Page<DemandRecordDTO> page;
        if (eagerload) {
            page = demandRecordService.findAllWithEagerRelationships(pageable);
        } else {
            page = demandRecordService.findAll(pageable);
        }
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /demand-records/:id} : get the "id" demandRecord.
     *
     * @param id the id of the demandRecordDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the demandRecordDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<DemandRecordDTO> getDemandRecord(@PathVariable("id") Long id) {
        LOG.debug("REST request to get DemandRecord : {}", id);
        Optional<DemandRecordDTO> demandRecordDTO = demandRecordService.findOne(id);
        return ResponseUtil.wrapOrNotFound(demandRecordDTO);
    }

    /**
     * {@code DELETE  /demand-records/:id} : delete the "id" demandRecord.
     *
     * @param id the id of the demandRecordDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDemandRecord(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete DemandRecord : {}", id);
        demandRecordService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
