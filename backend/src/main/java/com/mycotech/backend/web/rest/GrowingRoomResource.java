package com.mycotech.backend.web.rest;

import com.mycotech.backend.repository.GrowingRoomRepository;
import com.mycotech.backend.service.GrowingRoomService;
import com.mycotech.backend.service.dto.GrowingRoomDTO;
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
 * REST controller for managing {@link com.mycotech.backend.domain.GrowingRoom}.
 */
@RestController
@RequestMapping("/api/growing-rooms")
public class GrowingRoomResource {

    private static final Logger LOG = LoggerFactory.getLogger(GrowingRoomResource.class);

    private static final String ENTITY_NAME = "growingRoom";

    @Value("${jhipster.clientApp.name:mycotechBackend}")
    private String applicationName;

    private final GrowingRoomService growingRoomService;

    private final GrowingRoomRepository growingRoomRepository;

    public GrowingRoomResource(GrowingRoomService growingRoomService, GrowingRoomRepository growingRoomRepository) {
        this.growingRoomService = growingRoomService;
        this.growingRoomRepository = growingRoomRepository;
    }

    /**
     * {@code POST  /growing-rooms} : Create a new growingRoom.
     *
     * @param growingRoomDTO the growingRoomDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new growingRoomDTO, or with status {@code 400 (Bad Request)} if the growingRoom has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<GrowingRoomDTO> createGrowingRoom(@Valid @RequestBody GrowingRoomDTO growingRoomDTO) throws URISyntaxException {
        LOG.debug("REST request to save GrowingRoom : {}", growingRoomDTO);
        if (growingRoomDTO.getId() != null) {
            throw new BadRequestAlertException("A new growingRoom cannot already have an ID", ENTITY_NAME, "idexists");
        }
        growingRoomDTO = growingRoomService.save(growingRoomDTO);
        return ResponseEntity.created(new URI("/api/growing-rooms/" + growingRoomDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, growingRoomDTO.getId().toString()))
            .body(growingRoomDTO);
    }

    /**
     * {@code PUT  /growing-rooms/:id} : Updates an existing growingRoom.
     *
     * @param id the id of the growingRoomDTO to save.
     * @param growingRoomDTO the growingRoomDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated growingRoomDTO,
     * or with status {@code 400 (Bad Request)} if the growingRoomDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the growingRoomDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<GrowingRoomDTO> updateGrowingRoom(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody GrowingRoomDTO growingRoomDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update GrowingRoom : {}, {}", id, growingRoomDTO);
        if (growingRoomDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, growingRoomDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!growingRoomRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        growingRoomDTO = growingRoomService.update(growingRoomDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, growingRoomDTO.getId().toString()))
            .body(growingRoomDTO);
    }

    /**
     * {@code PATCH  /growing-rooms/:id} : Partial updates given fields of an existing growingRoom, field will ignore if it is null
     *
     * @param id the id of the growingRoomDTO to save.
     * @param growingRoomDTO the growingRoomDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated growingRoomDTO,
     * or with status {@code 400 (Bad Request)} if the growingRoomDTO is not valid,
     * or with status {@code 404 (Not Found)} if the growingRoomDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the growingRoomDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<GrowingRoomDTO> partialUpdateGrowingRoom(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody GrowingRoomDTO growingRoomDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update GrowingRoom partially : {}, {}", id, growingRoomDTO);
        if (growingRoomDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, growingRoomDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!growingRoomRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<GrowingRoomDTO> result = growingRoomService.partialUpdate(growingRoomDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, growingRoomDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /growing-rooms} : get all the Growing Rooms.
     *
     * @param pageable the pagination information.
     * @param eagerload flag to eager load entities from relationships (This is applicable for many-to-many).
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Growing Rooms in body.
     */
    @GetMapping("")
    public ResponseEntity<List<GrowingRoomDTO>> getAllGrowingRooms(
        @org.springdoc.core.annotations.ParameterObject Pageable pageable,
        @RequestParam(name = "eagerload", required = false, defaultValue = "true") boolean eagerload
    ) {
        LOG.debug("REST request to get a page of GrowingRooms");
        Page<GrowingRoomDTO> page;
        if (eagerload) {
            page = growingRoomService.findAllWithEagerRelationships(pageable);
        } else {
            page = growingRoomService.findAll(pageable);
        }
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /growing-rooms/:id} : get the "id" growingRoom.
     *
     * @param id the id of the growingRoomDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the growingRoomDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<GrowingRoomDTO> getGrowingRoom(@PathVariable("id") Long id) {
        LOG.debug("REST request to get GrowingRoom : {}", id);
        Optional<GrowingRoomDTO> growingRoomDTO = growingRoomService.findOne(id);
        return ResponseUtil.wrapOrNotFound(growingRoomDTO);
    }

    /**
     * {@code DELETE  /growing-rooms/:id} : delete the "id" growingRoom.
     *
     * @param id the id of the growingRoomDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteGrowingRoom(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete GrowingRoom : {}", id);
        growingRoomService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
