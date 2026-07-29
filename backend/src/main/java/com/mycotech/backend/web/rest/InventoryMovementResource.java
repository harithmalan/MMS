package com.mycotech.backend.web.rest;

import com.mycotech.backend.repository.InventoryMovementRepository;
import com.mycotech.backend.service.InventoryMovementService;
import com.mycotech.backend.service.dto.InventoryMovementDTO;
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
 * REST controller for managing {@link com.mycotech.backend.domain.InventoryMovement}.
 */
@RestController
@RequestMapping("/api/inventory-movements")
public class InventoryMovementResource {

    private static final Logger LOG = LoggerFactory.getLogger(InventoryMovementResource.class);

    private static final String ENTITY_NAME = "inventoryMovement";

    @Value("${jhipster.clientApp.name:mycotechBackend}")
    private String applicationName;

    private final InventoryMovementService inventoryMovementService;

    private final InventoryMovementRepository inventoryMovementRepository;

    public InventoryMovementResource(
        InventoryMovementService inventoryMovementService,
        InventoryMovementRepository inventoryMovementRepository
    ) {
        this.inventoryMovementService = inventoryMovementService;
        this.inventoryMovementRepository = inventoryMovementRepository;
    }

    /**
     * {@code POST  /inventory-movements} : Create a new inventoryMovement.
     *
     * @param inventoryMovementDTO the inventoryMovementDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new inventoryMovementDTO, or with status {@code 400 (Bad Request)} if the inventoryMovement has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<InventoryMovementDTO> createInventoryMovement(@Valid @RequestBody InventoryMovementDTO inventoryMovementDTO)
        throws URISyntaxException {
        LOG.debug("REST request to save InventoryMovement : {}", inventoryMovementDTO);
        if (inventoryMovementDTO.getId() != null) {
            throw new BadRequestAlertException("A new inventoryMovement cannot already have an ID", ENTITY_NAME, "idexists");
        }
        inventoryMovementDTO = inventoryMovementService.save(inventoryMovementDTO);
        return ResponseEntity.created(new URI("/api/inventory-movements/" + inventoryMovementDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, inventoryMovementDTO.getId().toString()))
            .body(inventoryMovementDTO);
    }

    /**
     * {@code PUT  /inventory-movements/:id} : Updates an existing inventoryMovement.
     *
     * @param id the id of the inventoryMovementDTO to save.
     * @param inventoryMovementDTO the inventoryMovementDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated inventoryMovementDTO,
     * or with status {@code 400 (Bad Request)} if the inventoryMovementDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the inventoryMovementDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<InventoryMovementDTO> updateInventoryMovement(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody InventoryMovementDTO inventoryMovementDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update InventoryMovement : {}, {}", id, inventoryMovementDTO);
        if (inventoryMovementDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, inventoryMovementDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!inventoryMovementRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        inventoryMovementDTO = inventoryMovementService.update(inventoryMovementDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, inventoryMovementDTO.getId().toString()))
            .body(inventoryMovementDTO);
    }

    /**
     * {@code PATCH  /inventory-movements/:id} : Partial updates given fields of an existing inventoryMovement, field will ignore if it is null
     *
     * @param id the id of the inventoryMovementDTO to save.
     * @param inventoryMovementDTO the inventoryMovementDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated inventoryMovementDTO,
     * or with status {@code 400 (Bad Request)} if the inventoryMovementDTO is not valid,
     * or with status {@code 404 (Not Found)} if the inventoryMovementDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the inventoryMovementDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<InventoryMovementDTO> partialUpdateInventoryMovement(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody InventoryMovementDTO inventoryMovementDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update InventoryMovement partially : {}, {}", id, inventoryMovementDTO);
        if (inventoryMovementDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, inventoryMovementDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!inventoryMovementRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<InventoryMovementDTO> result = inventoryMovementService.partialUpdate(inventoryMovementDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, inventoryMovementDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /inventory-movements} : get all the Inventory Movements.
     *
     * @param pageable the pagination information.
     * @param eagerload flag to eager load entities from relationships (This is applicable for many-to-many).
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Inventory Movements in body.
     */
    @GetMapping("")
    public ResponseEntity<List<InventoryMovementDTO>> getAllInventoryMovements(
        @org.springdoc.core.annotations.ParameterObject Pageable pageable,
        @RequestParam(name = "eagerload", required = false, defaultValue = "true") boolean eagerload
    ) {
        LOG.debug("REST request to get a page of InventoryMovements");
        Page<InventoryMovementDTO> page;
        if (eagerload) {
            page = inventoryMovementService.findAllWithEagerRelationships(pageable);
        } else {
            page = inventoryMovementService.findAll(pageable);
        }
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /inventory-movements/:id} : get the "id" inventoryMovement.
     *
     * @param id the id of the inventoryMovementDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the inventoryMovementDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<InventoryMovementDTO> getInventoryMovement(@PathVariable("id") Long id) {
        LOG.debug("REST request to get InventoryMovement : {}", id);
        Optional<InventoryMovementDTO> inventoryMovementDTO = inventoryMovementService.findOne(id);
        return ResponseUtil.wrapOrNotFound(inventoryMovementDTO);
    }

    /**
     * {@code DELETE  /inventory-movements/:id} : delete the "id" inventoryMovement.
     *
     * @param id the id of the inventoryMovementDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteInventoryMovement(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete InventoryMovement : {}", id);
        inventoryMovementService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
