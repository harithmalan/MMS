package com.mycotech.backend.web.rest;

import static com.mycotech.backend.domain.CultivationBatchAsserts.*;
import static com.mycotech.backend.web.rest.TestUtil.createUpdateProxyForBean;
import static com.mycotech.backend.web.rest.TestUtil.sameNumber;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mycotech.backend.IntegrationTest;
import com.mycotech.backend.domain.CultivationBatch;
import com.mycotech.backend.domain.Farm;
import com.mycotech.backend.domain.enumeration.BatchStage;
import com.mycotech.backend.domain.enumeration.BatchStatus;
import com.mycotech.backend.repository.CultivationBatchRepository;
import com.mycotech.backend.service.CultivationBatchService;
import com.mycotech.backend.service.dto.CultivationBatchDTO;
import com.mycotech.backend.service.mapper.CultivationBatchMapper;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * Integration tests for the {@link CultivationBatchResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class CultivationBatchResourceIT {

    private static final String DEFAULT_CODE = "AAAAAAAAAA";
    private static final String UPDATED_CODE = "BBBBBBBBBB";

    private static final String DEFAULT_BATCH_NUMBER = "AAAAAAAAAA";
    private static final String UPDATED_BATCH_NUMBER = "BBBBBBBBBB";

    private static final BatchStage DEFAULT_STAGE = BatchStage.PREPARATION;
    private static final BatchStage UPDATED_STAGE = BatchStage.INOCULATION;

    private static final BatchStatus DEFAULT_STATUS = BatchStatus.PLANNED;
    private static final BatchStatus UPDATED_STATUS = BatchStatus.ACTIVE;

    private static final LocalDate DEFAULT_START_DATE = LocalDate.ofEpochDay(0L);
    private static final LocalDate UPDATED_START_DATE = LocalDate.now(ZoneId.systemDefault());

    private static final LocalDate DEFAULT_EXPECTED_HARVEST_DATE = LocalDate.ofEpochDay(0L);
    private static final LocalDate UPDATED_EXPECTED_HARVEST_DATE = LocalDate.now(ZoneId.systemDefault());

    private static final LocalDate DEFAULT_COMPLETED_DATE = LocalDate.ofEpochDay(0L);
    private static final LocalDate UPDATED_COMPLETED_DATE = LocalDate.now(ZoneId.systemDefault());

    private static final BigDecimal DEFAULT_SPAWN_WEIGHT_KG = new BigDecimal(0);
    private static final BigDecimal UPDATED_SPAWN_WEIGHT_KG = new BigDecimal(1);

    private static final BigDecimal DEFAULT_SUBSTRATE_WEIGHT_KG = new BigDecimal(0);
    private static final BigDecimal UPDATED_SUBSTRATE_WEIGHT_KG = new BigDecimal(1);

    private static final BigDecimal DEFAULT_EXPECTED_YIELD_KG = new BigDecimal(0);
    private static final BigDecimal UPDATED_EXPECTED_YIELD_KG = new BigDecimal(1);

    private static final BigDecimal DEFAULT_ACTUAL_YIELD_KG = new BigDecimal(0);
    private static final BigDecimal UPDATED_ACTUAL_YIELD_KG = new BigDecimal(1);

    private static final String DEFAULT_NOTES = "AAAAAAAAAA";
    private static final String UPDATED_NOTES = "BBBBBBBBBB";

    private static final Instant DEFAULT_CREATED_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_CREATED_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Instant DEFAULT_UPDATED_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_UPDATED_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String ENTITY_API_URL = "/api/cultivation-batches";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private CultivationBatchRepository cultivationBatchRepository;

    @Mock
    private CultivationBatchRepository cultivationBatchRepositoryMock;

    @Autowired
    private CultivationBatchMapper cultivationBatchMapper;

    @Mock
    private CultivationBatchService cultivationBatchServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restCultivationBatchMockMvc;

    private CultivationBatch cultivationBatch;

    private CultivationBatch insertedCultivationBatch;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static CultivationBatch createEntity(EntityManager em) {
        CultivationBatch cultivationBatch = new CultivationBatch()
            .code(DEFAULT_CODE)
            .batchNumber(DEFAULT_BATCH_NUMBER)
            .stage(DEFAULT_STAGE)
            .status(DEFAULT_STATUS)
            .startDate(DEFAULT_START_DATE)
            .expectedHarvestDate(DEFAULT_EXPECTED_HARVEST_DATE)
            .completedDate(DEFAULT_COMPLETED_DATE)
            .spawnWeightKg(DEFAULT_SPAWN_WEIGHT_KG)
            .substrateWeightKg(DEFAULT_SUBSTRATE_WEIGHT_KG)
            .expectedYieldKg(DEFAULT_EXPECTED_YIELD_KG)
            .actualYieldKg(DEFAULT_ACTUAL_YIELD_KG)
            .notes(DEFAULT_NOTES)
            .createdAt(DEFAULT_CREATED_AT)
            .updatedAt(DEFAULT_UPDATED_AT);
        // Add required entity
        Farm farm;
        if (TestUtil.findAll(em, Farm.class).isEmpty()) {
            farm = FarmResourceIT.createEntity();
            em.persist(farm);
            em.flush();
        } else {
            farm = TestUtil.findAll(em, Farm.class).get(0);
        }
        cultivationBatch.setFarm(farm);
        return cultivationBatch;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static CultivationBatch createUpdatedEntity(EntityManager em) {
        CultivationBatch updatedCultivationBatch = new CultivationBatch()
            .code(UPDATED_CODE)
            .batchNumber(UPDATED_BATCH_NUMBER)
            .stage(UPDATED_STAGE)
            .status(UPDATED_STATUS)
            .startDate(UPDATED_START_DATE)
            .expectedHarvestDate(UPDATED_EXPECTED_HARVEST_DATE)
            .completedDate(UPDATED_COMPLETED_DATE)
            .spawnWeightKg(UPDATED_SPAWN_WEIGHT_KG)
            .substrateWeightKg(UPDATED_SUBSTRATE_WEIGHT_KG)
            .expectedYieldKg(UPDATED_EXPECTED_YIELD_KG)
            .actualYieldKg(UPDATED_ACTUAL_YIELD_KG)
            .notes(UPDATED_NOTES)
            .createdAt(UPDATED_CREATED_AT)
            .updatedAt(UPDATED_UPDATED_AT);
        // Add required entity
        Farm farm;
        if (TestUtil.findAll(em, Farm.class).isEmpty()) {
            farm = FarmResourceIT.createUpdatedEntity();
            em.persist(farm);
            em.flush();
        } else {
            farm = TestUtil.findAll(em, Farm.class).get(0);
        }
        updatedCultivationBatch.setFarm(farm);
        return updatedCultivationBatch;
    }

    @BeforeEach
    void initTest() {
        cultivationBatch = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedCultivationBatch != null) {
            cultivationBatchRepository.delete(insertedCultivationBatch);
            insertedCultivationBatch = null;
        }
    }

    @Test
    @Transactional
    void createCultivationBatch() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the CultivationBatch
        CultivationBatchDTO cultivationBatchDTO = cultivationBatchMapper.toDto(cultivationBatch);
        var returnedCultivationBatchDTO = om.readValue(
            restCultivationBatchMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(cultivationBatchDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            CultivationBatchDTO.class
        );

        // Validate the CultivationBatch in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedCultivationBatch = cultivationBatchMapper.toEntity(returnedCultivationBatchDTO);
        assertCultivationBatchUpdatableFieldsEquals(returnedCultivationBatch, getPersistedCultivationBatch(returnedCultivationBatch));

        insertedCultivationBatch = returnedCultivationBatch;
    }

    @Test
    @Transactional
    void createCultivationBatchWithExistingId() throws Exception {
        // Create the CultivationBatch with an existing ID
        cultivationBatch.setId(1L);
        CultivationBatchDTO cultivationBatchDTO = cultivationBatchMapper.toDto(cultivationBatch);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restCultivationBatchMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(cultivationBatchDTO)))
            .andExpect(status().isBadRequest());

        // Validate the CultivationBatch in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkCodeIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        cultivationBatch.setCode(null);

        // Create the CultivationBatch, which fails.
        CultivationBatchDTO cultivationBatchDTO = cultivationBatchMapper.toDto(cultivationBatch);

        restCultivationBatchMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(cultivationBatchDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkStageIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        cultivationBatch.setStage(null);

        // Create the CultivationBatch, which fails.
        CultivationBatchDTO cultivationBatchDTO = cultivationBatchMapper.toDto(cultivationBatch);

        restCultivationBatchMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(cultivationBatchDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkStatusIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        cultivationBatch.setStatus(null);

        // Create the CultivationBatch, which fails.
        CultivationBatchDTO cultivationBatchDTO = cultivationBatchMapper.toDto(cultivationBatch);

        restCultivationBatchMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(cultivationBatchDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkStartDateIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        cultivationBatch.setStartDate(null);

        // Create the CultivationBatch, which fails.
        CultivationBatchDTO cultivationBatchDTO = cultivationBatchMapper.toDto(cultivationBatch);

        restCultivationBatchMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(cultivationBatchDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkCreatedAtIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        cultivationBatch.setCreatedAt(null);

        // Create the CultivationBatch, which fails.
        CultivationBatchDTO cultivationBatchDTO = cultivationBatchMapper.toDto(cultivationBatch);

        restCultivationBatchMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(cultivationBatchDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllCultivationBatches() throws Exception {
        // Initialize the database
        insertedCultivationBatch = cultivationBatchRepository.saveAndFlush(cultivationBatch);

        // Get all the cultivationBatchList
        restCultivationBatchMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(cultivationBatch.getId().intValue())))
            .andExpect(jsonPath("$.[*].code").value(hasItem(DEFAULT_CODE)))
            .andExpect(jsonPath("$.[*].batchNumber").value(hasItem(DEFAULT_BATCH_NUMBER)))
            .andExpect(jsonPath("$.[*].stage").value(hasItem(DEFAULT_STAGE.toString())))
            .andExpect(jsonPath("$.[*].status").value(hasItem(DEFAULT_STATUS.toString())))
            .andExpect(jsonPath("$.[*].startDate").value(hasItem(DEFAULT_START_DATE.toString())))
            .andExpect(jsonPath("$.[*].expectedHarvestDate").value(hasItem(DEFAULT_EXPECTED_HARVEST_DATE.toString())))
            .andExpect(jsonPath("$.[*].completedDate").value(hasItem(DEFAULT_COMPLETED_DATE.toString())))
            .andExpect(jsonPath("$.[*].spawnWeightKg").value(hasItem(sameNumber(DEFAULT_SPAWN_WEIGHT_KG))))
            .andExpect(jsonPath("$.[*].substrateWeightKg").value(hasItem(sameNumber(DEFAULT_SUBSTRATE_WEIGHT_KG))))
            .andExpect(jsonPath("$.[*].expectedYieldKg").value(hasItem(sameNumber(DEFAULT_EXPECTED_YIELD_KG))))
            .andExpect(jsonPath("$.[*].actualYieldKg").value(hasItem(sameNumber(DEFAULT_ACTUAL_YIELD_KG))))
            .andExpect(jsonPath("$.[*].notes").value(hasItem(DEFAULT_NOTES)))
            .andExpect(jsonPath("$.[*].createdAt").value(hasItem(DEFAULT_CREATED_AT.toString())))
            .andExpect(jsonPath("$.[*].updatedAt").value(hasItem(DEFAULT_UPDATED_AT.toString())));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllCultivationBatchesWithEagerRelationshipsIsEnabled() throws Exception {
        when(cultivationBatchServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restCultivationBatchMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(cultivationBatchServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllCultivationBatchesWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(cultivationBatchServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restCultivationBatchMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(cultivationBatchRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getCultivationBatch() throws Exception {
        // Initialize the database
        insertedCultivationBatch = cultivationBatchRepository.saveAndFlush(cultivationBatch);

        // Get the cultivationBatch
        restCultivationBatchMockMvc
            .perform(get(ENTITY_API_URL_ID, cultivationBatch.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(cultivationBatch.getId().intValue()))
            .andExpect(jsonPath("$.code").value(DEFAULT_CODE))
            .andExpect(jsonPath("$.batchNumber").value(DEFAULT_BATCH_NUMBER))
            .andExpect(jsonPath("$.stage").value(DEFAULT_STAGE.toString()))
            .andExpect(jsonPath("$.status").value(DEFAULT_STATUS.toString()))
            .andExpect(jsonPath("$.startDate").value(DEFAULT_START_DATE.toString()))
            .andExpect(jsonPath("$.expectedHarvestDate").value(DEFAULT_EXPECTED_HARVEST_DATE.toString()))
            .andExpect(jsonPath("$.completedDate").value(DEFAULT_COMPLETED_DATE.toString()))
            .andExpect(jsonPath("$.spawnWeightKg").value(sameNumber(DEFAULT_SPAWN_WEIGHT_KG)))
            .andExpect(jsonPath("$.substrateWeightKg").value(sameNumber(DEFAULT_SUBSTRATE_WEIGHT_KG)))
            .andExpect(jsonPath("$.expectedYieldKg").value(sameNumber(DEFAULT_EXPECTED_YIELD_KG)))
            .andExpect(jsonPath("$.actualYieldKg").value(sameNumber(DEFAULT_ACTUAL_YIELD_KG)))
            .andExpect(jsonPath("$.notes").value(DEFAULT_NOTES))
            .andExpect(jsonPath("$.createdAt").value(DEFAULT_CREATED_AT.toString()))
            .andExpect(jsonPath("$.updatedAt").value(DEFAULT_UPDATED_AT.toString()));
    }

    @Test
    @Transactional
    void getNonExistingCultivationBatch() throws Exception {
        // Get the cultivationBatch
        restCultivationBatchMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingCultivationBatch() throws Exception {
        // Initialize the database
        insertedCultivationBatch = cultivationBatchRepository.saveAndFlush(cultivationBatch);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the cultivationBatch
        CultivationBatch updatedCultivationBatch = cultivationBatchRepository.findById(cultivationBatch.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedCultivationBatch are not directly saved in db
        em.detach(updatedCultivationBatch);
        updatedCultivationBatch
            .code(UPDATED_CODE)
            .batchNumber(UPDATED_BATCH_NUMBER)
            .stage(UPDATED_STAGE)
            .status(UPDATED_STATUS)
            .startDate(UPDATED_START_DATE)
            .expectedHarvestDate(UPDATED_EXPECTED_HARVEST_DATE)
            .completedDate(UPDATED_COMPLETED_DATE)
            .spawnWeightKg(UPDATED_SPAWN_WEIGHT_KG)
            .substrateWeightKg(UPDATED_SUBSTRATE_WEIGHT_KG)
            .expectedYieldKg(UPDATED_EXPECTED_YIELD_KG)
            .actualYieldKg(UPDATED_ACTUAL_YIELD_KG)
            .notes(UPDATED_NOTES)
            .createdAt(UPDATED_CREATED_AT)
            .updatedAt(UPDATED_UPDATED_AT);
        CultivationBatchDTO cultivationBatchDTO = cultivationBatchMapper.toDto(updatedCultivationBatch);

        restCultivationBatchMockMvc
            .perform(
                put(ENTITY_API_URL_ID, cultivationBatchDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(cultivationBatchDTO))
            )
            .andExpect(status().isOk());

        // Validate the CultivationBatch in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedCultivationBatchToMatchAllProperties(updatedCultivationBatch);
    }

    @Test
    @Transactional
    void putNonExistingCultivationBatch() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        cultivationBatch.setId(longCount.incrementAndGet());

        // Create the CultivationBatch
        CultivationBatchDTO cultivationBatchDTO = cultivationBatchMapper.toDto(cultivationBatch);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restCultivationBatchMockMvc
            .perform(
                put(ENTITY_API_URL_ID, cultivationBatchDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(cultivationBatchDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the CultivationBatch in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchCultivationBatch() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        cultivationBatch.setId(longCount.incrementAndGet());

        // Create the CultivationBatch
        CultivationBatchDTO cultivationBatchDTO = cultivationBatchMapper.toDto(cultivationBatch);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restCultivationBatchMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(cultivationBatchDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the CultivationBatch in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamCultivationBatch() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        cultivationBatch.setId(longCount.incrementAndGet());

        // Create the CultivationBatch
        CultivationBatchDTO cultivationBatchDTO = cultivationBatchMapper.toDto(cultivationBatch);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restCultivationBatchMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(cultivationBatchDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the CultivationBatch in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateCultivationBatchWithPatch() throws Exception {
        // Initialize the database
        insertedCultivationBatch = cultivationBatchRepository.saveAndFlush(cultivationBatch);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the cultivationBatch using partial update
        CultivationBatch partialUpdatedCultivationBatch = new CultivationBatch();
        partialUpdatedCultivationBatch.setId(cultivationBatch.getId());

        partialUpdatedCultivationBatch
            .status(UPDATED_STATUS)
            .startDate(UPDATED_START_DATE)
            .expectedHarvestDate(UPDATED_EXPECTED_HARVEST_DATE)
            .completedDate(UPDATED_COMPLETED_DATE)
            .substrateWeightKg(UPDATED_SUBSTRATE_WEIGHT_KG)
            .expectedYieldKg(UPDATED_EXPECTED_YIELD_KG)
            .updatedAt(UPDATED_UPDATED_AT);

        restCultivationBatchMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedCultivationBatch.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedCultivationBatch))
            )
            .andExpect(status().isOk());

        // Validate the CultivationBatch in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertCultivationBatchUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedCultivationBatch, cultivationBatch),
            getPersistedCultivationBatch(cultivationBatch)
        );
    }

    @Test
    @Transactional
    void fullUpdateCultivationBatchWithPatch() throws Exception {
        // Initialize the database
        insertedCultivationBatch = cultivationBatchRepository.saveAndFlush(cultivationBatch);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the cultivationBatch using partial update
        CultivationBatch partialUpdatedCultivationBatch = new CultivationBatch();
        partialUpdatedCultivationBatch.setId(cultivationBatch.getId());

        partialUpdatedCultivationBatch
            .code(UPDATED_CODE)
            .batchNumber(UPDATED_BATCH_NUMBER)
            .stage(UPDATED_STAGE)
            .status(UPDATED_STATUS)
            .startDate(UPDATED_START_DATE)
            .expectedHarvestDate(UPDATED_EXPECTED_HARVEST_DATE)
            .completedDate(UPDATED_COMPLETED_DATE)
            .spawnWeightKg(UPDATED_SPAWN_WEIGHT_KG)
            .substrateWeightKg(UPDATED_SUBSTRATE_WEIGHT_KG)
            .expectedYieldKg(UPDATED_EXPECTED_YIELD_KG)
            .actualYieldKg(UPDATED_ACTUAL_YIELD_KG)
            .notes(UPDATED_NOTES)
            .createdAt(UPDATED_CREATED_AT)
            .updatedAt(UPDATED_UPDATED_AT);

        restCultivationBatchMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedCultivationBatch.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedCultivationBatch))
            )
            .andExpect(status().isOk());

        // Validate the CultivationBatch in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertCultivationBatchUpdatableFieldsEquals(
            partialUpdatedCultivationBatch,
            getPersistedCultivationBatch(partialUpdatedCultivationBatch)
        );
    }

    @Test
    @Transactional
    void patchNonExistingCultivationBatch() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        cultivationBatch.setId(longCount.incrementAndGet());

        // Create the CultivationBatch
        CultivationBatchDTO cultivationBatchDTO = cultivationBatchMapper.toDto(cultivationBatch);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restCultivationBatchMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, cultivationBatchDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(cultivationBatchDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the CultivationBatch in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchCultivationBatch() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        cultivationBatch.setId(longCount.incrementAndGet());

        // Create the CultivationBatch
        CultivationBatchDTO cultivationBatchDTO = cultivationBatchMapper.toDto(cultivationBatch);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restCultivationBatchMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(cultivationBatchDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the CultivationBatch in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamCultivationBatch() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        cultivationBatch.setId(longCount.incrementAndGet());

        // Create the CultivationBatch
        CultivationBatchDTO cultivationBatchDTO = cultivationBatchMapper.toDto(cultivationBatch);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restCultivationBatchMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(cultivationBatchDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the CultivationBatch in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteCultivationBatch() throws Exception {
        // Initialize the database
        insertedCultivationBatch = cultivationBatchRepository.saveAndFlush(cultivationBatch);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the cultivationBatch
        restCultivationBatchMockMvc
            .perform(delete(ENTITY_API_URL_ID, cultivationBatch.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return cultivationBatchRepository.count();
    }

    protected void assertIncrementedRepositoryCount(long countBefore) {
        assertThat(countBefore + 1).isEqualTo(getRepositoryCount());
    }

    protected void assertDecrementedRepositoryCount(long countBefore) {
        assertThat(countBefore - 1).isEqualTo(getRepositoryCount());
    }

    protected void assertSameRepositoryCount(long countBefore) {
        assertThat(countBefore).isEqualTo(getRepositoryCount());
    }

    protected CultivationBatch getPersistedCultivationBatch(CultivationBatch cultivationBatch) {
        return cultivationBatchRepository.findById(cultivationBatch.getId()).orElseThrow();
    }

    protected void assertPersistedCultivationBatchToMatchAllProperties(CultivationBatch expectedCultivationBatch) {
        assertCultivationBatchAllPropertiesEquals(expectedCultivationBatch, getPersistedCultivationBatch(expectedCultivationBatch));
    }

    protected void assertPersistedCultivationBatchToMatchUpdatableProperties(CultivationBatch expectedCultivationBatch) {
        assertCultivationBatchAllUpdatablePropertiesEquals(
            expectedCultivationBatch,
            getPersistedCultivationBatch(expectedCultivationBatch)
        );
    }
}
