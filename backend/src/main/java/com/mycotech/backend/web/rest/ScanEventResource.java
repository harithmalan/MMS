package com.mycotech.backend.web.rest;

import com.mycotech.backend.repository.ScanEventRepository;
import com.mycotech.backend.service.ScanEventService;
import com.mycotech.backend.service.dto.ScanEventDTO;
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
 * REST controller for managing {@link com.mycotech.backend.domain.ScanEvent}.
 */
@RestController
@RequestMapping("/api/scan-events")
public class ScanEventResource {

    private static final Logger LOG = LoggerFactory.getLogger(ScanEventResource.class);

    private static final String ENTITY_NAME = "scanEvent";

    @Value("${jhipster.clientApp.name:mycotechBackend}")
    private String applicationName;

    private final ScanEventService scanEventService;

    private final ScanEventRepository scanEventRepository;

    public ScanEventResource(ScanEventService scanEventService, ScanEventRepository scanEventRepository) {
        this.scanEventService = scanEventService;
        this.scanEventRepository = scanEventRepository;
    }

    /**
     * {@code POST  /scan-events} : Create a new scanEvent.
     *
     * @param scanEventDTO the scanEventDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new scanEventDTO, or with status {@code 400 (Bad Request)} if the scanEvent has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<ScanEventDTO> createScanEvent(@Valid @RequestBody ScanEventDTO scanEventDTO) throws URISyntaxException {
        LOG.debug("REST request to save ScanEvent : {}", scanEventDTO);
        if (scanEventDTO.getId() != null) {
            throw new BadRequestAlertException("A new scanEvent cannot already have an ID", ENTITY_NAME, "idexists");
        }
        scanEventDTO = scanEventService.save(scanEventDTO);
        return ResponseEntity.created(new URI("/api/scan-events/" + scanEventDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, scanEventDTO.getId().toString()))
            .body(scanEventDTO);
    }

    /**
     * {@code PUT  /scan-events/:id} : Updates an existing scanEvent.
     *
     * @param id the id of the scanEventDTO to save.
     * @param scanEventDTO the scanEventDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated scanEventDTO,
     * or with status {@code 400 (Bad Request)} if the scanEventDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the scanEventDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<ScanEventDTO> updateScanEvent(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody ScanEventDTO scanEventDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update ScanEvent : {}, {}", id, scanEventDTO);
        if (scanEventDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, scanEventDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!scanEventRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        scanEventDTO = scanEventService.update(scanEventDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, scanEventDTO.getId().toString()))
            .body(scanEventDTO);
    }

    /**
     * {@code PATCH  /scan-events/:id} : Partial updates given fields of an existing scanEvent, field will ignore if it is null
     *
     * @param id the id of the scanEventDTO to save.
     * @param scanEventDTO the scanEventDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated scanEventDTO,
     * or with status {@code 400 (Bad Request)} if the scanEventDTO is not valid,
     * or with status {@code 404 (Not Found)} if the scanEventDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the scanEventDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<ScanEventDTO> partialUpdateScanEvent(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody ScanEventDTO scanEventDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update ScanEvent partially : {}, {}", id, scanEventDTO);
        if (scanEventDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, scanEventDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!scanEventRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<ScanEventDTO> result = scanEventService.partialUpdate(scanEventDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, scanEventDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /scan-events} : get all the Scan Events.
     *
     * @param pageable the pagination information.
     * @param eagerload flag to eager load entities from relationships (This is applicable for many-to-many).
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Scan Events in body.
     */
    @GetMapping("")
    public ResponseEntity<List<ScanEventDTO>> getAllScanEvents(
        @org.springdoc.core.annotations.ParameterObject Pageable pageable,
        @RequestParam(name = "eagerload", required = false, defaultValue = "true") boolean eagerload
    ) {
        LOG.debug("REST request to get a page of ScanEvents");
        Page<ScanEventDTO> page;
        if (eagerload) {
            page = scanEventService.findAllWithEagerRelationships(pageable);
        } else {
            page = scanEventService.findAll(pageable);
        }
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /scan-events/:id} : get the "id" scanEvent.
     *
     * @param id the id of the scanEventDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the scanEventDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<ScanEventDTO> getScanEvent(@PathVariable("id") Long id) {
        LOG.debug("REST request to get ScanEvent : {}", id);
        Optional<ScanEventDTO> scanEventDTO = scanEventService.findOne(id);
        return ResponseUtil.wrapOrNotFound(scanEventDTO);
    }

    /**
     * {@code DELETE  /scan-events/:id} : delete the "id" scanEvent.
     *
     * @param id the id of the scanEventDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteScanEvent(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete ScanEvent : {}", id);
        scanEventService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
