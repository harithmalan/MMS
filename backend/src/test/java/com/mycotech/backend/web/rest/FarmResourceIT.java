package com.mycotech.backend.web.rest;

import static com.mycotech.backend.domain.FarmAsserts.*;
import static com.mycotech.backend.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mycotech.backend.IntegrationTest;
import com.mycotech.backend.domain.Farm;
import com.mycotech.backend.domain.enumeration.FarmStatus;
import com.mycotech.backend.repository.FarmRepository;
import com.mycotech.backend.service.dto.FarmDTO;
import com.mycotech.backend.service.mapper.FarmMapper;
import jakarta.persistence.EntityManager;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * Integration tests for the {@link FarmResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class FarmResourceIT {

    private static final String DEFAULT_NAME = "AAAAAAAAAA";
    private static final String UPDATED_NAME = "BBBBBBBBBB";

    private static final String DEFAULT_CODE = "AAAAAAAAAA";
    private static final String UPDATED_CODE = "BBBBBBBBBB";

    private static final String DEFAULT_LOCATION = "AAAAAAAAAA";
    private static final String UPDATED_LOCATION = "BBBBBBBBBB";

    private static final String DEFAULT_TIMEZONE = "AAAAAAAAAA";
    private static final String UPDATED_TIMEZONE = "BBBBBBBBBB";

    private static final FarmStatus DEFAULT_STATUS = FarmStatus.ACTIVE;
    private static final FarmStatus UPDATED_STATUS = FarmStatus.PAUSED;

    private static final Instant DEFAULT_CREATED_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_CREATED_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Instant DEFAULT_UPDATED_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_UPDATED_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String ENTITY_API_URL = "/api/farms";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private FarmRepository farmRepository;

    @Autowired
    private FarmMapper farmMapper;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restFarmMockMvc;

    private Farm farm;

    private Farm insertedFarm;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Farm createEntity() {
        return new Farm()
            .name(DEFAULT_NAME)
            .code(DEFAULT_CODE)
            .location(DEFAULT_LOCATION)
            .timezone(DEFAULT_TIMEZONE)
            .status(DEFAULT_STATUS)
            .createdAt(DEFAULT_CREATED_AT)
            .updatedAt(DEFAULT_UPDATED_AT);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Farm createUpdatedEntity() {
        return new Farm()
            .name(UPDATED_NAME)
            .code(UPDATED_CODE)
            .location(UPDATED_LOCATION)
            .timezone(UPDATED_TIMEZONE)
            .status(UPDATED_STATUS)
            .createdAt(UPDATED_CREATED_AT)
            .updatedAt(UPDATED_UPDATED_AT);
    }

    @BeforeEach
    void initTest() {
        farm = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedFarm != null) {
            farmRepository.delete(insertedFarm);
            insertedFarm = null;
        }
    }

    @Test
    @Transactional
    void createFarm() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the Farm
        FarmDTO farmDTO = farmMapper.toDto(farm);
        var returnedFarmDTO = om.readValue(
            restFarmMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(farmDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            FarmDTO.class
        );

        // Validate the Farm in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedFarm = farmMapper.toEntity(returnedFarmDTO);
        assertFarmUpdatableFieldsEquals(returnedFarm, getPersistedFarm(returnedFarm));

        insertedFarm = returnedFarm;
    }

    @Test
    @Transactional
    void createFarmWithExistingId() throws Exception {
        // Create the Farm with an existing ID
        farm.setId(1L);
        FarmDTO farmDTO = farmMapper.toDto(farm);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restFarmMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(farmDTO)))
            .andExpect(status().isBadRequest());

        // Validate the Farm in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkNameIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        farm.setName(null);

        // Create the Farm, which fails.
        FarmDTO farmDTO = farmMapper.toDto(farm);

        restFarmMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(farmDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkCodeIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        farm.setCode(null);

        // Create the Farm, which fails.
        FarmDTO farmDTO = farmMapper.toDto(farm);

        restFarmMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(farmDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkStatusIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        farm.setStatus(null);

        // Create the Farm, which fails.
        FarmDTO farmDTO = farmMapper.toDto(farm);

        restFarmMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(farmDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkCreatedAtIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        farm.setCreatedAt(null);

        // Create the Farm, which fails.
        FarmDTO farmDTO = farmMapper.toDto(farm);

        restFarmMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(farmDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllFarms() throws Exception {
        // Initialize the database
        insertedFarm = farmRepository.saveAndFlush(farm);

        // Get all the farmList
        restFarmMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(farm.getId().intValue())))
            .andExpect(jsonPath("$.[*].name").value(hasItem(DEFAULT_NAME)))
            .andExpect(jsonPath("$.[*].code").value(hasItem(DEFAULT_CODE)))
            .andExpect(jsonPath("$.[*].location").value(hasItem(DEFAULT_LOCATION)))
            .andExpect(jsonPath("$.[*].timezone").value(hasItem(DEFAULT_TIMEZONE)))
            .andExpect(jsonPath("$.[*].status").value(hasItem(DEFAULT_STATUS.toString())))
            .andExpect(jsonPath("$.[*].createdAt").value(hasItem(DEFAULT_CREATED_AT.toString())))
            .andExpect(jsonPath("$.[*].updatedAt").value(hasItem(DEFAULT_UPDATED_AT.toString())));
    }

    @Test
    @Transactional
    void getFarm() throws Exception {
        // Initialize the database
        insertedFarm = farmRepository.saveAndFlush(farm);

        // Get the farm
        restFarmMockMvc
            .perform(get(ENTITY_API_URL_ID, farm.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(farm.getId().intValue()))
            .andExpect(jsonPath("$.name").value(DEFAULT_NAME))
            .andExpect(jsonPath("$.code").value(DEFAULT_CODE))
            .andExpect(jsonPath("$.location").value(DEFAULT_LOCATION))
            .andExpect(jsonPath("$.timezone").value(DEFAULT_TIMEZONE))
            .andExpect(jsonPath("$.status").value(DEFAULT_STATUS.toString()))
            .andExpect(jsonPath("$.createdAt").value(DEFAULT_CREATED_AT.toString()))
            .andExpect(jsonPath("$.updatedAt").value(DEFAULT_UPDATED_AT.toString()));
    }

    @Test
    @Transactional
    void getNonExistingFarm() throws Exception {
        // Get the farm
        restFarmMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingFarm() throws Exception {
        // Initialize the database
        insertedFarm = farmRepository.saveAndFlush(farm);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the farm
        Farm updatedFarm = farmRepository.findById(farm.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedFarm are not directly saved in db
        em.detach(updatedFarm);
        updatedFarm
            .name(UPDATED_NAME)
            .code(UPDATED_CODE)
            .location(UPDATED_LOCATION)
            .timezone(UPDATED_TIMEZONE)
            .status(UPDATED_STATUS)
            .createdAt(UPDATED_CREATED_AT)
            .updatedAt(UPDATED_UPDATED_AT);
        FarmDTO farmDTO = farmMapper.toDto(updatedFarm);

        restFarmMockMvc
            .perform(put(ENTITY_API_URL_ID, farmDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(farmDTO)))
            .andExpect(status().isOk());

        // Validate the Farm in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedFarmToMatchAllProperties(updatedFarm);
    }

    @Test
    @Transactional
    void putNonExistingFarm() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        farm.setId(longCount.incrementAndGet());

        // Create the Farm
        FarmDTO farmDTO = farmMapper.toDto(farm);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restFarmMockMvc
            .perform(put(ENTITY_API_URL_ID, farmDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(farmDTO)))
            .andExpect(status().isBadRequest());

        // Validate the Farm in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchFarm() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        farm.setId(longCount.incrementAndGet());

        // Create the Farm
        FarmDTO farmDTO = farmMapper.toDto(farm);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restFarmMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(farmDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Farm in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamFarm() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        farm.setId(longCount.incrementAndGet());

        // Create the Farm
        FarmDTO farmDTO = farmMapper.toDto(farm);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restFarmMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(farmDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Farm in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateFarmWithPatch() throws Exception {
        // Initialize the database
        insertedFarm = farmRepository.saveAndFlush(farm);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the farm using partial update
        Farm partialUpdatedFarm = new Farm();
        partialUpdatedFarm.setId(farm.getId());

        partialUpdatedFarm
            .code(UPDATED_CODE)
            .location(UPDATED_LOCATION)
            .timezone(UPDATED_TIMEZONE)
            .status(UPDATED_STATUS)
            .createdAt(UPDATED_CREATED_AT)
            .updatedAt(UPDATED_UPDATED_AT);

        restFarmMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedFarm.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedFarm))
            )
            .andExpect(status().isOk());

        // Validate the Farm in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertFarmUpdatableFieldsEquals(createUpdateProxyForBean(partialUpdatedFarm, farm), getPersistedFarm(farm));
    }

    @Test
    @Transactional
    void fullUpdateFarmWithPatch() throws Exception {
        // Initialize the database
        insertedFarm = farmRepository.saveAndFlush(farm);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the farm using partial update
        Farm partialUpdatedFarm = new Farm();
        partialUpdatedFarm.setId(farm.getId());

        partialUpdatedFarm
            .name(UPDATED_NAME)
            .code(UPDATED_CODE)
            .location(UPDATED_LOCATION)
            .timezone(UPDATED_TIMEZONE)
            .status(UPDATED_STATUS)
            .createdAt(UPDATED_CREATED_AT)
            .updatedAt(UPDATED_UPDATED_AT);

        restFarmMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedFarm.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedFarm))
            )
            .andExpect(status().isOk());

        // Validate the Farm in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertFarmUpdatableFieldsEquals(partialUpdatedFarm, getPersistedFarm(partialUpdatedFarm));
    }

    @Test
    @Transactional
    void patchNonExistingFarm() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        farm.setId(longCount.incrementAndGet());

        // Create the Farm
        FarmDTO farmDTO = farmMapper.toDto(farm);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restFarmMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, farmDTO.getId()).contentType("application/merge-patch+json").content(om.writeValueAsBytes(farmDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Farm in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchFarm() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        farm.setId(longCount.incrementAndGet());

        // Create the Farm
        FarmDTO farmDTO = farmMapper.toDto(farm);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restFarmMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(farmDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Farm in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamFarm() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        farm.setId(longCount.incrementAndGet());

        // Create the Farm
        FarmDTO farmDTO = farmMapper.toDto(farm);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restFarmMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(farmDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Farm in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteFarm() throws Exception {
        // Initialize the database
        insertedFarm = farmRepository.saveAndFlush(farm);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the farm
        restFarmMockMvc
            .perform(delete(ENTITY_API_URL_ID, farm.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return farmRepository.count();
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

    protected Farm getPersistedFarm(Farm farm) {
        return farmRepository.findById(farm.getId()).orElseThrow();
    }

    protected void assertPersistedFarmToMatchAllProperties(Farm expectedFarm) {
        assertFarmAllPropertiesEquals(expectedFarm, getPersistedFarm(expectedFarm));
    }

    protected void assertPersistedFarmToMatchUpdatableProperties(Farm expectedFarm) {
        assertFarmAllUpdatablePropertiesEquals(expectedFarm, getPersistedFarm(expectedFarm));
    }
}
