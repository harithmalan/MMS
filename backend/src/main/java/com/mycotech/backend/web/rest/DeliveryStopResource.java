package com.mycotech.backend.web.rest;

import com.mycotech.backend.repository.DeliveryStopRepository;
import com.mycotech.backend.service.DeliveryStopService;
import com.mycotech.backend.service.dto.DeliveryStopDTO;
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
 * REST controller for managing {@link com.mycotech.backend.domain.DeliveryStop}.
 */
@RestController
@RequestMapping("/api/delivery-stops")
public class DeliveryStopResource {

    private static final Logger LOG = LoggerFactory.getLogger(DeliveryStopResource.class);

    private static final String ENTITY_NAME = "deliveryStop";

    @Value("${jhipster.clientApp.name:mycotechBackend}")
    private String applicationName;

    private final DeliveryStopService deliveryStopService;

    private final DeliveryStopRepository deliveryStopRepository;

    public DeliveryStopResource(DeliveryStopService deliveryStopService, DeliveryStopRepository deliveryStopRepository) {
        this.deliveryStopService = deliveryStopService;
        this.deliveryStopRepository = deliveryStopRepository;
    }

    /**
     * {@code POST  /delivery-stops} : Create a new deliveryStop.
     *
     * @param deliveryStopDTO the deliveryStopDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new deliveryStopDTO, or with status {@code 400 (Bad Request)} if the deliveryStop has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<DeliveryStopDTO> createDeliveryStop(@Valid @RequestBody DeliveryStopDTO deliveryStopDTO)
        throws URISyntaxException {
        LOG.debug("REST request to save DeliveryStop : {}", deliveryStopDTO);
        if (deliveryStopDTO.getId() != null) {
            throw new BadRequestAlertException("A new deliveryStop cannot already have an ID", ENTITY_NAME, "idexists");
        }
        deliveryStopDTO = deliveryStopService.save(deliveryStopDTO);
        return ResponseEntity.created(new URI("/api/delivery-stops/" + deliveryStopDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, deliveryStopDTO.getId().toString()))
            .body(deliveryStopDTO);
    }

    /**
     * {@code PUT  /delivery-stops/:id} : Updates an existing deliveryStop.
     *
     * @param id the id of the deliveryStopDTO to save.
     * @param deliveryStopDTO the deliveryStopDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated deliveryStopDTO,
     * or with status {@code 400 (Bad Request)} if the deliveryStopDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the deliveryStopDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<DeliveryStopDTO> updateDeliveryStop(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody DeliveryStopDTO deliveryStopDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update DeliveryStop : {}, {}", id, deliveryStopDTO);
        if (deliveryStopDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, deliveryStopDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!deliveryStopRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        deliveryStopDTO = deliveryStopService.update(deliveryStopDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, deliveryStopDTO.getId().toString()))
            .body(deliveryStopDTO);
    }

    /**
     * {@code PATCH  /delivery-stops/:id} : Partial updates given fields of an existing deliveryStop, field will ignore if it is null
     *
     * @param id the id of the deliveryStopDTO to save.
     * @param deliveryStopDTO the deliveryStopDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated deliveryStopDTO,
     * or with status {@code 400 (Bad Request)} if the deliveryStopDTO is not valid,
     * or with status {@code 404 (Not Found)} if the deliveryStopDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the deliveryStopDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<DeliveryStopDTO> partialUpdateDeliveryStop(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody DeliveryStopDTO deliveryStopDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update DeliveryStop partially : {}, {}", id, deliveryStopDTO);
        if (deliveryStopDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, deliveryStopDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!deliveryStopRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<DeliveryStopDTO> result = deliveryStopService.partialUpdate(deliveryStopDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, deliveryStopDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /delivery-stops} : get all the Delivery Stops.
     *
     * @param pageable the pagination information.
     * @param eagerload flag to eager load entities from relationships (This is applicable for many-to-many).
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Delivery Stops in body.
     */
    @GetMapping("")
    public ResponseEntity<List<DeliveryStopDTO>> getAllDeliveryStops(
        @org.springdoc.core.annotations.ParameterObject Pageable pageable,
        @RequestParam(name = "eagerload", required = false, defaultValue = "true") boolean eagerload
    ) {
        LOG.debug("REST request to get a page of DeliveryStops");
        Page<DeliveryStopDTO> page;
        if (eagerload) {
            page = deliveryStopService.findAllWithEagerRelationships(pageable);
        } else {
            page = deliveryStopService.findAll(pageable);
        }
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /delivery-stops/:id} : get the "id" deliveryStop.
     *
     * @param id the id of the deliveryStopDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the deliveryStopDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<DeliveryStopDTO> getDeliveryStop(@PathVariable("id") Long id) {
        LOG.debug("REST request to get DeliveryStop : {}", id);
        Optional<DeliveryStopDTO> deliveryStopDTO = deliveryStopService.findOne(id);
        return ResponseUtil.wrapOrNotFound(deliveryStopDTO);
    }

    /**
     * {@code DELETE  /delivery-stops/:id} : delete the "id" deliveryStop.
     *
     * @param id the id of the deliveryStopDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDeliveryStop(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete DeliveryStop : {}", id);
        deliveryStopService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
