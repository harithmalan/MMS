package com.mycotech.backend.web.rest;

import com.mycotech.backend.repository.MushroomStrainRepository;
import com.mycotech.backend.service.MushroomStrainService;
import com.mycotech.backend.service.dto.MushroomStrainDTO;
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
 * REST controller for managing {@link com.mycotech.backend.domain.MushroomStrain}.
 */
@RestController
@RequestMapping("/api/mushroom-strains")
public class MushroomStrainResource {

    private static final Logger LOG = LoggerFactory.getLogger(MushroomStrainResource.class);

    private static final String ENTITY_NAME = "mushroomStrain";

    @Value("${jhipster.clientApp.name:mycotechBackend}")
    private String applicationName;

    private final MushroomStrainService mushroomStrainService;

    private final MushroomStrainRepository mushroomStrainRepository;

    public MushroomStrainResource(MushroomStrainService mushroomStrainService, MushroomStrainRepository mushroomStrainRepository) {
        this.mushroomStrainService = mushroomStrainService;
        this.mushroomStrainRepository = mushroomStrainRepository;
    }

    /**
     * {@code POST  /mushroom-strains} : Create a new mushroomStrain.
     *
     * @param mushroomStrainDTO the mushroomStrainDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new mushroomStrainDTO, or with status {@code 400 (Bad Request)} if the mushroomStrain has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<MushroomStrainDTO> createMushroomStrain(@Valid @RequestBody MushroomStrainDTO mushroomStrainDTO)
        throws URISyntaxException {
        LOG.debug("REST request to save MushroomStrain : {}", mushroomStrainDTO);
        if (mushroomStrainDTO.getId() != null) {
            throw new BadRequestAlertException("A new mushroomStrain cannot already have an ID", ENTITY_NAME, "idexists");
        }
        mushroomStrainDTO = mushroomStrainService.save(mushroomStrainDTO);
        return ResponseEntity.created(new URI("/api/mushroom-strains/" + mushroomStrainDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, mushroomStrainDTO.getId().toString()))
            .body(mushroomStrainDTO);
    }

    /**
     * {@code PUT  /mushroom-strains/:id} : Updates an existing mushroomStrain.
     *
     * @param id the id of the mushroomStrainDTO to save.
     * @param mushroomStrainDTO the mushroomStrainDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated mushroomStrainDTO,
     * or with status {@code 400 (Bad Request)} if the mushroomStrainDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the mushroomStrainDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<MushroomStrainDTO> updateMushroomStrain(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody MushroomStrainDTO mushroomStrainDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update MushroomStrain : {}, {}", id, mushroomStrainDTO);
        if (mushroomStrainDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, mushroomStrainDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!mushroomStrainRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        mushroomStrainDTO = mushroomStrainService.update(mushroomStrainDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, mushroomStrainDTO.getId().toString()))
            .body(mushroomStrainDTO);
    }

    /**
     * {@code PATCH  /mushroom-strains/:id} : Partial updates given fields of an existing mushroomStrain, field will ignore if it is null
     *
     * @param id the id of the mushroomStrainDTO to save.
     * @param mushroomStrainDTO the mushroomStrainDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated mushroomStrainDTO,
     * or with status {@code 400 (Bad Request)} if the mushroomStrainDTO is not valid,
     * or with status {@code 404 (Not Found)} if the mushroomStrainDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the mushroomStrainDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<MushroomStrainDTO> partialUpdateMushroomStrain(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody MushroomStrainDTO mushroomStrainDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update MushroomStrain partially : {}, {}", id, mushroomStrainDTO);
        if (mushroomStrainDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, mushroomStrainDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!mushroomStrainRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<MushroomStrainDTO> result = mushroomStrainService.partialUpdate(mushroomStrainDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, mushroomStrainDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /mushroom-strains} : get all the Mushroom Strains.
     *
     * @param pageable the pagination information.
     * @param eagerload flag to eager load entities from relationships (This is applicable for many-to-many).
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Mushroom Strains in body.
     */
    @GetMapping("")
    public ResponseEntity<List<MushroomStrainDTO>> getAllMushroomStrains(
        @org.springdoc.core.annotations.ParameterObject Pageable pageable,
        @RequestParam(name = "eagerload", required = false, defaultValue = "true") boolean eagerload
    ) {
        LOG.debug("REST request to get a page of MushroomStrains");
        Page<MushroomStrainDTO> page;
        if (eagerload) {
            page = mushroomStrainService.findAllWithEagerRelationships(pageable);
        } else {
            page = mushroomStrainService.findAll(pageable);
        }
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /mushroom-strains/:id} : get the "id" mushroomStrain.
     *
     * @param id the id of the mushroomStrainDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the mushroomStrainDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<MushroomStrainDTO> getMushroomStrain(@PathVariable("id") Long id) {
        LOG.debug("REST request to get MushroomStrain : {}", id);
        Optional<MushroomStrainDTO> mushroomStrainDTO = mushroomStrainService.findOne(id);
        return ResponseUtil.wrapOrNotFound(mushroomStrainDTO);
    }

    /**
     * {@code DELETE  /mushroom-strains/:id} : delete the "id" mushroomStrain.
     *
     * @param id the id of the mushroomStrainDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMushroomStrain(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete MushroomStrain : {}", id);
        mushroomStrainService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
