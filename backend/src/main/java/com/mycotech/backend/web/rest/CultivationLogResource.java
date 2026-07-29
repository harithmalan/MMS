package com.mycotech.backend.web.rest;

import com.mycotech.backend.repository.CultivationLogRepository;
import com.mycotech.backend.service.CultivationLogService;
import com.mycotech.backend.service.dto.CultivationLogDTO;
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
 * REST controller for managing {@link com.mycotech.backend.domain.CultivationLog}.
 */
@RestController
@RequestMapping("/api/cultivation-logs")
public class CultivationLogResource {

    private static final Logger LOG = LoggerFactory.getLogger(CultivationLogResource.class);

    private static final String ENTITY_NAME = "cultivationLog";

    @Value("${jhipster.clientApp.name:mycotechBackend}")
    private String applicationName;

    private final CultivationLogService cultivationLogService;

    private final CultivationLogRepository cultivationLogRepository;

    public CultivationLogResource(CultivationLogService cultivationLogService, CultivationLogRepository cultivationLogRepository) {
        this.cultivationLogService = cultivationLogService;
        this.cultivationLogRepository = cultivationLogRepository;
    }

    /**
     * {@code POST  /cultivation-logs} : Create a new cultivationLog.
     *
     * @param cultivationLogDTO the cultivationLogDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new cultivationLogDTO, or with status {@code 400 (Bad Request)} if the cultivationLog has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<CultivationLogDTO> createCultivationLog(@Valid @RequestBody CultivationLogDTO cultivationLogDTO)
        throws URISyntaxException {
        LOG.debug("REST request to save CultivationLog : {}", cultivationLogDTO);
        if (cultivationLogDTO.getId() != null) {
            throw new BadRequestAlertException("A new cultivationLog cannot already have an ID", ENTITY_NAME, "idexists");
        }
        cultivationLogDTO = cultivationLogService.save(cultivationLogDTO);
        return ResponseEntity.created(new URI("/api/cultivation-logs/" + cultivationLogDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, cultivationLogDTO.getId().toString()))
            .body(cultivationLogDTO);
    }

    /**
     * {@code PUT  /cultivation-logs/:id} : Updates an existing cultivationLog.
     *
     * @param id the id of the cultivationLogDTO to save.
     * @param cultivationLogDTO the cultivationLogDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated cultivationLogDTO,
     * or with status {@code 400 (Bad Request)} if the cultivationLogDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the cultivationLogDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<CultivationLogDTO> updateCultivationLog(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody CultivationLogDTO cultivationLogDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update CultivationLog : {}, {}", id, cultivationLogDTO);
        if (cultivationLogDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, cultivationLogDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!cultivationLogRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        cultivationLogDTO = cultivationLogService.update(cultivationLogDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, cultivationLogDTO.getId().toString()))
            .body(cultivationLogDTO);
    }

    /**
     * {@code PATCH  /cultivation-logs/:id} : Partial updates given fields of an existing cultivationLog, field will ignore if it is null
     *
     * @param id the id of the cultivationLogDTO to save.
     * @param cultivationLogDTO the cultivationLogDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated cultivationLogDTO,
     * or with status {@code 400 (Bad Request)} if the cultivationLogDTO is not valid,
     * or with status {@code 404 (Not Found)} if the cultivationLogDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the cultivationLogDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<CultivationLogDTO> partialUpdateCultivationLog(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody CultivationLogDTO cultivationLogDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update CultivationLog partially : {}, {}", id, cultivationLogDTO);
        if (cultivationLogDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, cultivationLogDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!cultivationLogRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<CultivationLogDTO> result = cultivationLogService.partialUpdate(cultivationLogDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, cultivationLogDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /cultivation-logs} : get all the Cultivation Logs.
     *
     * @param pageable the pagination information.
     * @param eagerload flag to eager load entities from relationships (This is applicable for many-to-many).
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Cultivation Logs in body.
     */
    @GetMapping("")
    public ResponseEntity<List<CultivationLogDTO>> getAllCultivationLogs(
        @org.springdoc.core.annotations.ParameterObject Pageable pageable,
        @RequestParam(name = "eagerload", required = false, defaultValue = "true") boolean eagerload
    ) {
        LOG.debug("REST request to get a page of CultivationLogs");
        Page<CultivationLogDTO> page;
        if (eagerload) {
            page = cultivationLogService.findAllWithEagerRelationships(pageable);
        } else {
            page = cultivationLogService.findAll(pageable);
        }
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /cultivation-logs/:id} : get the "id" cultivationLog.
     *
     * @param id the id of the cultivationLogDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the cultivationLogDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<CultivationLogDTO> getCultivationLog(@PathVariable("id") Long id) {
        LOG.debug("REST request to get CultivationLog : {}", id);
        Optional<CultivationLogDTO> cultivationLogDTO = cultivationLogService.findOne(id);
        return ResponseUtil.wrapOrNotFound(cultivationLogDTO);
    }

    /**
     * {@code DELETE  /cultivation-logs/:id} : delete the "id" cultivationLog.
     *
     * @param id the id of the cultivationLogDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCultivationLog(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete CultivationLog : {}", id);
        cultivationLogService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
