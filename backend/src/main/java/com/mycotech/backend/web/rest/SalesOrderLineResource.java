package com.mycotech.backend.web.rest;

import com.mycotech.backend.repository.SalesOrderLineRepository;
import com.mycotech.backend.service.SalesOrderLineService;
import com.mycotech.backend.service.dto.SalesOrderLineDTO;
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
 * REST controller for managing {@link com.mycotech.backend.domain.SalesOrderLine}.
 */
@RestController
@RequestMapping("/api/sales-order-lines")
public class SalesOrderLineResource {

    private static final Logger LOG = LoggerFactory.getLogger(SalesOrderLineResource.class);

    private static final String ENTITY_NAME = "salesOrderLine";

    @Value("${jhipster.clientApp.name:mycotechBackend}")
    private String applicationName;

    private final SalesOrderLineService salesOrderLineService;

    private final SalesOrderLineRepository salesOrderLineRepository;

    public SalesOrderLineResource(SalesOrderLineService salesOrderLineService, SalesOrderLineRepository salesOrderLineRepository) {
        this.salesOrderLineService = salesOrderLineService;
        this.salesOrderLineRepository = salesOrderLineRepository;
    }

    /**
     * {@code POST  /sales-order-lines} : Create a new salesOrderLine.
     *
     * @param salesOrderLineDTO the salesOrderLineDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new salesOrderLineDTO, or with status {@code 400 (Bad Request)} if the salesOrderLine has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<SalesOrderLineDTO> createSalesOrderLine(@Valid @RequestBody SalesOrderLineDTO salesOrderLineDTO)
        throws URISyntaxException {
        LOG.debug("REST request to save SalesOrderLine : {}", salesOrderLineDTO);
        if (salesOrderLineDTO.getId() != null) {
            throw new BadRequestAlertException("A new salesOrderLine cannot already have an ID", ENTITY_NAME, "idexists");
        }
        salesOrderLineDTO = salesOrderLineService.save(salesOrderLineDTO);
        return ResponseEntity.created(new URI("/api/sales-order-lines/" + salesOrderLineDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, salesOrderLineDTO.getId().toString()))
            .body(salesOrderLineDTO);
    }

    /**
     * {@code PUT  /sales-order-lines/:id} : Updates an existing salesOrderLine.
     *
     * @param id the id of the salesOrderLineDTO to save.
     * @param salesOrderLineDTO the salesOrderLineDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated salesOrderLineDTO,
     * or with status {@code 400 (Bad Request)} if the salesOrderLineDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the salesOrderLineDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<SalesOrderLineDTO> updateSalesOrderLine(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody SalesOrderLineDTO salesOrderLineDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update SalesOrderLine : {}, {}", id, salesOrderLineDTO);
        if (salesOrderLineDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, salesOrderLineDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!salesOrderLineRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        salesOrderLineDTO = salesOrderLineService.update(salesOrderLineDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, salesOrderLineDTO.getId().toString()))
            .body(salesOrderLineDTO);
    }

    /**
     * {@code PATCH  /sales-order-lines/:id} : Partial updates given fields of an existing salesOrderLine, field will ignore if it is null
     *
     * @param id the id of the salesOrderLineDTO to save.
     * @param salesOrderLineDTO the salesOrderLineDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated salesOrderLineDTO,
     * or with status {@code 400 (Bad Request)} if the salesOrderLineDTO is not valid,
     * or with status {@code 404 (Not Found)} if the salesOrderLineDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the salesOrderLineDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<SalesOrderLineDTO> partialUpdateSalesOrderLine(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody SalesOrderLineDTO salesOrderLineDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update SalesOrderLine partially : {}, {}", id, salesOrderLineDTO);
        if (salesOrderLineDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, salesOrderLineDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!salesOrderLineRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<SalesOrderLineDTO> result = salesOrderLineService.partialUpdate(salesOrderLineDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, salesOrderLineDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /sales-order-lines} : get all the Sales Order Lines.
     *
     * @param pageable the pagination information.
     * @param eagerload flag to eager load entities from relationships (This is applicable for many-to-many).
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Sales Order Lines in body.
     */
    @GetMapping("")
    public ResponseEntity<List<SalesOrderLineDTO>> getAllSalesOrderLines(
        @org.springdoc.core.annotations.ParameterObject Pageable pageable,
        @RequestParam(name = "eagerload", required = false, defaultValue = "true") boolean eagerload
    ) {
        LOG.debug("REST request to get a page of SalesOrderLines");
        Page<SalesOrderLineDTO> page;
        if (eagerload) {
            page = salesOrderLineService.findAllWithEagerRelationships(pageable);
        } else {
            page = salesOrderLineService.findAll(pageable);
        }
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /sales-order-lines/:id} : get the "id" salesOrderLine.
     *
     * @param id the id of the salesOrderLineDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the salesOrderLineDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<SalesOrderLineDTO> getSalesOrderLine(@PathVariable("id") Long id) {
        LOG.debug("REST request to get SalesOrderLine : {}", id);
        Optional<SalesOrderLineDTO> salesOrderLineDTO = salesOrderLineService.findOne(id);
        return ResponseUtil.wrapOrNotFound(salesOrderLineDTO);
    }

    /**
     * {@code DELETE  /sales-order-lines/:id} : delete the "id" salesOrderLine.
     *
     * @param id the id of the salesOrderLineDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSalesOrderLine(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete SalesOrderLine : {}", id);
        salesOrderLineService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
