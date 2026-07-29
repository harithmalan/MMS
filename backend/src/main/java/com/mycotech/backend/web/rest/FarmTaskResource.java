package com.mycotech.backend.web.rest;

import com.mycotech.backend.repository.FarmTaskRepository;
import com.mycotech.backend.service.FarmTaskService;
import com.mycotech.backend.service.dto.FarmTaskDTO;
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
 * REST controller for managing {@link com.mycotech.backend.domain.FarmTask}.
 */
@RestController
@RequestMapping("/api/farm-tasks")
public class FarmTaskResource {

    private static final Logger LOG = LoggerFactory.getLogger(FarmTaskResource.class);

    private static final String ENTITY_NAME = "farmTask";

    @Value("${jhipster.clientApp.name:mycotechBackend}")
    private String applicationName;

    private final FarmTaskService farmTaskService;

    private final FarmTaskRepository farmTaskRepository;

    public FarmTaskResource(FarmTaskService farmTaskService, FarmTaskRepository farmTaskRepository) {
        this.farmTaskService = farmTaskService;
        this.farmTaskRepository = farmTaskRepository;
    }

    /**
     * {@code POST  /farm-tasks} : Create a new farmTask.
     *
     * @param farmTaskDTO the farmTaskDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new farmTaskDTO, or with status {@code 400 (Bad Request)} if the farmTask has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<FarmTaskDTO> createFarmTask(@Valid @RequestBody FarmTaskDTO farmTaskDTO) throws URISyntaxException {
        LOG.debug("REST request to save FarmTask : {}", farmTaskDTO);
        if (farmTaskDTO.getId() != null) {
            throw new BadRequestAlertException("A new farmTask cannot already have an ID", ENTITY_NAME, "idexists");
        }
        farmTaskDTO = farmTaskService.save(farmTaskDTO);
        return ResponseEntity.created(new URI("/api/farm-tasks/" + farmTaskDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, farmTaskDTO.getId().toString()))
            .body(farmTaskDTO);
    }

    /**
     * {@code PUT  /farm-tasks/:id} : Updates an existing farmTask.
     *
     * @param id the id of the farmTaskDTO to save.
     * @param farmTaskDTO the farmTaskDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated farmTaskDTO,
     * or with status {@code 400 (Bad Request)} if the farmTaskDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the farmTaskDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<FarmTaskDTO> updateFarmTask(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody FarmTaskDTO farmTaskDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update FarmTask : {}, {}", id, farmTaskDTO);
        if (farmTaskDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, farmTaskDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!farmTaskRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        farmTaskDTO = farmTaskService.update(farmTaskDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, farmTaskDTO.getId().toString()))
            .body(farmTaskDTO);
    }

    /**
     * {@code PATCH  /farm-tasks/:id} : Partial updates given fields of an existing farmTask, field will ignore if it is null
     *
     * @param id the id of the farmTaskDTO to save.
     * @param farmTaskDTO the farmTaskDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated farmTaskDTO,
     * or with status {@code 400 (Bad Request)} if the farmTaskDTO is not valid,
     * or with status {@code 404 (Not Found)} if the farmTaskDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the farmTaskDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<FarmTaskDTO> partialUpdateFarmTask(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody FarmTaskDTO farmTaskDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update FarmTask partially : {}, {}", id, farmTaskDTO);
        if (farmTaskDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, farmTaskDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!farmTaskRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<FarmTaskDTO> result = farmTaskService.partialUpdate(farmTaskDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, farmTaskDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /farm-tasks} : get all the Farm Tasks.
     *
     * @param pageable the pagination information.
     * @param eagerload flag to eager load entities from relationships (This is applicable for many-to-many).
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Farm Tasks in body.
     */
    @GetMapping("")
    public ResponseEntity<List<FarmTaskDTO>> getAllFarmTasks(
        @org.springdoc.core.annotations.ParameterObject Pageable pageable,
        @RequestParam(name = "eagerload", required = false, defaultValue = "true") boolean eagerload
    ) {
        LOG.debug("REST request to get a page of FarmTasks");
        Page<FarmTaskDTO> page;
        if (eagerload) {
            page = farmTaskService.findAllWithEagerRelationships(pageable);
        } else {
            page = farmTaskService.findAll(pageable);
        }
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /farm-tasks/:id} : get the "id" farmTask.
     *
     * @param id the id of the farmTaskDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the farmTaskDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<FarmTaskDTO> getFarmTask(@PathVariable("id") Long id) {
        LOG.debug("REST request to get FarmTask : {}", id);
        Optional<FarmTaskDTO> farmTaskDTO = farmTaskService.findOne(id);
        return ResponseUtil.wrapOrNotFound(farmTaskDTO);
    }

    /**
     * {@code DELETE  /farm-tasks/:id} : delete the "id" farmTask.
     *
     * @param id the id of the farmTaskDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFarmTask(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete FarmTask : {}", id);
        farmTaskService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
