package com.mycotech.backend.web.rest;

import com.mycotech.backend.repository.DistributionTripRepository;
import com.mycotech.backend.service.DistributionTripService;
import com.mycotech.backend.service.dto.DistributionTripDTO;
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
 * REST controller for managing {@link com.mycotech.backend.domain.DistributionTrip}.
 */
@RestController
@RequestMapping("/api/distribution-trips")
public class DistributionTripResource {

    private static final Logger LOG = LoggerFactory.getLogger(DistributionTripResource.class);

    private static final String ENTITY_NAME = "distributionTrip";

    @Value("${jhipster.clientApp.name:mycotechBackend}")
    private String applicationName;

    private final DistributionTripService distributionTripService;

    private final DistributionTripRepository distributionTripRepository;

    public DistributionTripResource(
        DistributionTripService distributionTripService,
        DistributionTripRepository distributionTripRepository
    ) {
        this.distributionTripService = distributionTripService;
        this.distributionTripRepository = distributionTripRepository;
    }

    /**
     * {@code POST  /distribution-trips} : Create a new distributionTrip.
     *
     * @param distributionTripDTO the distributionTripDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new distributionTripDTO, or with status {@code 400 (Bad Request)} if the distributionTrip has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<DistributionTripDTO> createDistributionTrip(@Valid @RequestBody DistributionTripDTO distributionTripDTO)
        throws URISyntaxException {
        LOG.debug("REST request to save DistributionTrip : {}", distributionTripDTO);
        if (distributionTripDTO.getId() != null) {
            throw new BadRequestAlertException("A new distributionTrip cannot already have an ID", ENTITY_NAME, "idexists");
        }
        distributionTripDTO = distributionTripService.save(distributionTripDTO);
        return ResponseEntity.created(new URI("/api/distribution-trips/" + distributionTripDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, distributionTripDTO.getId().toString()))
            .body(distributionTripDTO);
    }

    /**
     * {@code PUT  /distribution-trips/:id} : Updates an existing distributionTrip.
     *
     * @param id the id of the distributionTripDTO to save.
     * @param distributionTripDTO the distributionTripDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated distributionTripDTO,
     * or with status {@code 400 (Bad Request)} if the distributionTripDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the distributionTripDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<DistributionTripDTO> updateDistributionTrip(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody DistributionTripDTO distributionTripDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update DistributionTrip : {}, {}", id, distributionTripDTO);
        if (distributionTripDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, distributionTripDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!distributionTripRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        distributionTripDTO = distributionTripService.update(distributionTripDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, distributionTripDTO.getId().toString()))
            .body(distributionTripDTO);
    }

    /**
     * {@code PATCH  /distribution-trips/:id} : Partial updates given fields of an existing distributionTrip, field will ignore if it is null
     *
     * @param id the id of the distributionTripDTO to save.
     * @param distributionTripDTO the distributionTripDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated distributionTripDTO,
     * or with status {@code 400 (Bad Request)} if the distributionTripDTO is not valid,
     * or with status {@code 404 (Not Found)} if the distributionTripDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the distributionTripDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<DistributionTripDTO> partialUpdateDistributionTrip(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody DistributionTripDTO distributionTripDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update DistributionTrip partially : {}, {}", id, distributionTripDTO);
        if (distributionTripDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, distributionTripDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!distributionTripRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<DistributionTripDTO> result = distributionTripService.partialUpdate(distributionTripDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, distributionTripDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /distribution-trips} : get all the Distribution Trips.
     *
     * @param pageable the pagination information.
     * @param eagerload flag to eager load entities from relationships (This is applicable for many-to-many).
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Distribution Trips in body.
     */
    @GetMapping("")
    public ResponseEntity<List<DistributionTripDTO>> getAllDistributionTrips(
        @org.springdoc.core.annotations.ParameterObject Pageable pageable,
        @RequestParam(name = "eagerload", required = false, defaultValue = "true") boolean eagerload
    ) {
        LOG.debug("REST request to get a page of DistributionTrips");
        Page<DistributionTripDTO> page;
        if (eagerload) {
            page = distributionTripService.findAllWithEagerRelationships(pageable);
        } else {
            page = distributionTripService.findAll(pageable);
        }
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /distribution-trips/:id} : get the "id" distributionTrip.
     *
     * @param id the id of the distributionTripDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the distributionTripDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<DistributionTripDTO> getDistributionTrip(@PathVariable("id") Long id) {
        LOG.debug("REST request to get DistributionTrip : {}", id);
        Optional<DistributionTripDTO> distributionTripDTO = distributionTripService.findOne(id);
        return ResponseUtil.wrapOrNotFound(distributionTripDTO);
    }

    /**
     * {@code DELETE  /distribution-trips/:id} : delete the "id" distributionTrip.
     *
     * @param id the id of the distributionTripDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDistributionTrip(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete DistributionTrip : {}", id);
        distributionTripService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
