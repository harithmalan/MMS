package com.mycotech.backend.web.rest;

import static com.mycotech.backend.domain.CultivationLogAsserts.*;
import static com.mycotech.backend.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mycotech.backend.IntegrationTest;
import com.mycotech.backend.domain.CultivationLog;
import com.mycotech.backend.domain.Farm;
import com.mycotech.backend.domain.enumeration.LogCategory;
import com.mycotech.backend.repository.CultivationLogRepository;
import com.mycotech.backend.repository.UserRepository;
import com.mycotech.backend.service.CultivationLogService;
import com.mycotech.backend.service.dto.CultivationLogDTO;
import com.mycotech.backend.service.mapper.CultivationLogMapper;
import jakarta.persistence.EntityManager;
import java.time.Instant;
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
 * Integration tests for the {@link CultivationLogResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class CultivationLogResourceIT {

    private static final Instant DEFAULT_LOGGED_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_LOGGED_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final LogCategory DEFAULT_CATEGORY = LogCategory.WATERING;
    private static final LogCategory UPDATED_CATEGORY = LogCategory.CLEANING;

    private static final String DEFAULT_TITLE = "AAAAAAAAAA";
    private static final String UPDATED_TITLE = "BBBBBBBBBB";

    private static final String DEFAULT_DESCRIPTION = "AAAAAAAAAA";
    private static final String UPDATED_DESCRIPTION = "BBBBBBBBBB";

    private static final String DEFAULT_TEMPERATURE_NOTE = "AAAAAAAAAA";
    private static final String UPDATED_TEMPERATURE_NOTE = "BBBBBBBBBB";

    private static final String DEFAULT_HUMIDITY_NOTE = "AAAAAAAAAA";
    private static final String UPDATED_HUMIDITY_NOTE = "BBBBBBBBBB";

    private static final String DEFAULT_IMAGE_URL = "AAAAAAAAAA";
    private static final String UPDATED_IMAGE_URL = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/cultivation-logs";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private CultivationLogRepository cultivationLogRepository;

    @Autowired
    private UserRepository userRepository;

    @Mock
    private CultivationLogRepository cultivationLogRepositoryMock;

    @Autowired
    private CultivationLogMapper cultivationLogMapper;

    @Mock
    private CultivationLogService cultivationLogServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restCultivationLogMockMvc;

    private CultivationLog cultivationLog;

    private CultivationLog insertedCultivationLog;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static CultivationLog createEntity(EntityManager em) {
        CultivationLog cultivationLog = new CultivationLog()
            .loggedAt(DEFAULT_LOGGED_AT)
            .category(DEFAULT_CATEGORY)
            .title(DEFAULT_TITLE)
            .description(DEFAULT_DESCRIPTION)
            .temperatureNote(DEFAULT_TEMPERATURE_NOTE)
            .humidityNote(DEFAULT_HUMIDITY_NOTE)
            .imageUrl(DEFAULT_IMAGE_URL);
        // Add required entity
        Farm farm;
        if (TestUtil.findAll(em, Farm.class).isEmpty()) {
            farm = FarmResourceIT.createEntity();
            em.persist(farm);
            em.flush();
        } else {
            farm = TestUtil.findAll(em, Farm.class).get(0);
        }
        cultivationLog.setFarm(farm);
        return cultivationLog;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static CultivationLog createUpdatedEntity(EntityManager em) {
        CultivationLog updatedCultivationLog = new CultivationLog()
            .loggedAt(UPDATED_LOGGED_AT)
            .category(UPDATED_CATEGORY)
            .title(UPDATED_TITLE)
            .description(UPDATED_DESCRIPTION)
            .temperatureNote(UPDATED_TEMPERATURE_NOTE)
            .humidityNote(UPDATED_HUMIDITY_NOTE)
            .imageUrl(UPDATED_IMAGE_URL);
        // Add required entity
        Farm farm;
        if (TestUtil.findAll(em, Farm.class).isEmpty()) {
            farm = FarmResourceIT.createUpdatedEntity();
            em.persist(farm);
            em.flush();
        } else {
            farm = TestUtil.findAll(em, Farm.class).get(0);
        }
        updatedCultivationLog.setFarm(farm);
        return updatedCultivationLog;
    }

    @BeforeEach
    void initTest() {
        cultivationLog = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedCultivationLog != null) {
            cultivationLogRepository.delete(insertedCultivationLog);
            insertedCultivationLog = null;
        }
    }

    @Test
    @Transactional
    void createCultivationLog() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the CultivationLog
        CultivationLogDTO cultivationLogDTO = cultivationLogMapper.toDto(cultivationLog);
        var returnedCultivationLogDTO = om.readValue(
            restCultivationLogMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(cultivationLogDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            CultivationLogDTO.class
        );

        // Validate the CultivationLog in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedCultivationLog = cultivationLogMapper.toEntity(returnedCultivationLogDTO);
        assertCultivationLogUpdatableFieldsEquals(returnedCultivationLog, getPersistedCultivationLog(returnedCultivationLog));

        insertedCultivationLog = returnedCultivationLog;
    }

    @Test
    @Transactional
    void createCultivationLogWithExistingId() throws Exception {
        // Create the CultivationLog with an existing ID
        cultivationLog.setId(1L);
        CultivationLogDTO cultivationLogDTO = cultivationLogMapper.toDto(cultivationLog);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restCultivationLogMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(cultivationLogDTO)))
            .andExpect(status().isBadRequest());

        // Validate the CultivationLog in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkLoggedAtIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        cultivationLog.setLoggedAt(null);

        // Create the CultivationLog, which fails.
        CultivationLogDTO cultivationLogDTO = cultivationLogMapper.toDto(cultivationLog);

        restCultivationLogMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(cultivationLogDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkCategoryIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        cultivationLog.setCategory(null);

        // Create the CultivationLog, which fails.
        CultivationLogDTO cultivationLogDTO = cultivationLogMapper.toDto(cultivationLog);

        restCultivationLogMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(cultivationLogDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkTitleIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        cultivationLog.setTitle(null);

        // Create the CultivationLog, which fails.
        CultivationLogDTO cultivationLogDTO = cultivationLogMapper.toDto(cultivationLog);

        restCultivationLogMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(cultivationLogDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllCultivationLogs() throws Exception {
        // Initialize the database
        insertedCultivationLog = cultivationLogRepository.saveAndFlush(cultivationLog);

        // Get all the cultivationLogList
        restCultivationLogMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(cultivationLog.getId().intValue())))
            .andExpect(jsonPath("$.[*].loggedAt").value(hasItem(DEFAULT_LOGGED_AT.toString())))
            .andExpect(jsonPath("$.[*].category").value(hasItem(DEFAULT_CATEGORY.toString())))
            .andExpect(jsonPath("$.[*].title").value(hasItem(DEFAULT_TITLE)))
            .andExpect(jsonPath("$.[*].description").value(hasItem(DEFAULT_DESCRIPTION)))
            .andExpect(jsonPath("$.[*].temperatureNote").value(hasItem(DEFAULT_TEMPERATURE_NOTE)))
            .andExpect(jsonPath("$.[*].humidityNote").value(hasItem(DEFAULT_HUMIDITY_NOTE)))
            .andExpect(jsonPath("$.[*].imageUrl").value(hasItem(DEFAULT_IMAGE_URL)));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllCultivationLogsWithEagerRelationshipsIsEnabled() throws Exception {
        when(cultivationLogServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restCultivationLogMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(cultivationLogServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllCultivationLogsWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(cultivationLogServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restCultivationLogMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(cultivationLogRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getCultivationLog() throws Exception {
        // Initialize the database
        insertedCultivationLog = cultivationLogRepository.saveAndFlush(cultivationLog);

        // Get the cultivationLog
        restCultivationLogMockMvc
            .perform(get(ENTITY_API_URL_ID, cultivationLog.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(cultivationLog.getId().intValue()))
            .andExpect(jsonPath("$.loggedAt").value(DEFAULT_LOGGED_AT.toString()))
            .andExpect(jsonPath("$.category").value(DEFAULT_CATEGORY.toString()))
            .andExpect(jsonPath("$.title").value(DEFAULT_TITLE))
            .andExpect(jsonPath("$.description").value(DEFAULT_DESCRIPTION))
            .andExpect(jsonPath("$.temperatureNote").value(DEFAULT_TEMPERATURE_NOTE))
            .andExpect(jsonPath("$.humidityNote").value(DEFAULT_HUMIDITY_NOTE))
            .andExpect(jsonPath("$.imageUrl").value(DEFAULT_IMAGE_URL));
    }

    @Test
    @Transactional
    void getNonExistingCultivationLog() throws Exception {
        // Get the cultivationLog
        restCultivationLogMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingCultivationLog() throws Exception {
        // Initialize the database
        insertedCultivationLog = cultivationLogRepository.saveAndFlush(cultivationLog);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the cultivationLog
        CultivationLog updatedCultivationLog = cultivationLogRepository.findById(cultivationLog.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedCultivationLog are not directly saved in db
        em.detach(updatedCultivationLog);
        updatedCultivationLog
            .loggedAt(UPDATED_LOGGED_AT)
            .category(UPDATED_CATEGORY)
            .title(UPDATED_TITLE)
            .description(UPDATED_DESCRIPTION)
            .temperatureNote(UPDATED_TEMPERATURE_NOTE)
            .humidityNote(UPDATED_HUMIDITY_NOTE)
            .imageUrl(UPDATED_IMAGE_URL);
        CultivationLogDTO cultivationLogDTO = cultivationLogMapper.toDto(updatedCultivationLog);

        restCultivationLogMockMvc
            .perform(
                put(ENTITY_API_URL_ID, cultivationLogDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(cultivationLogDTO))
            )
            .andExpect(status().isOk());

        // Validate the CultivationLog in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedCultivationLogToMatchAllProperties(updatedCultivationLog);
    }

    @Test
    @Transactional
    void putNonExistingCultivationLog() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        cultivationLog.setId(longCount.incrementAndGet());

        // Create the CultivationLog
        CultivationLogDTO cultivationLogDTO = cultivationLogMapper.toDto(cultivationLog);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restCultivationLogMockMvc
            .perform(
                put(ENTITY_API_URL_ID, cultivationLogDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(cultivationLogDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the CultivationLog in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchCultivationLog() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        cultivationLog.setId(longCount.incrementAndGet());

        // Create the CultivationLog
        CultivationLogDTO cultivationLogDTO = cultivationLogMapper.toDto(cultivationLog);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restCultivationLogMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(cultivationLogDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the CultivationLog in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamCultivationLog() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        cultivationLog.setId(longCount.incrementAndGet());

        // Create the CultivationLog
        CultivationLogDTO cultivationLogDTO = cultivationLogMapper.toDto(cultivationLog);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restCultivationLogMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(cultivationLogDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the CultivationLog in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateCultivationLogWithPatch() throws Exception {
        // Initialize the database
        insertedCultivationLog = cultivationLogRepository.saveAndFlush(cultivationLog);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the cultivationLog using partial update
        CultivationLog partialUpdatedCultivationLog = new CultivationLog();
        partialUpdatedCultivationLog.setId(cultivationLog.getId());

        partialUpdatedCultivationLog
            .description(UPDATED_DESCRIPTION)
            .temperatureNote(UPDATED_TEMPERATURE_NOTE)
            .humidityNote(UPDATED_HUMIDITY_NOTE)
            .imageUrl(UPDATED_IMAGE_URL);

        restCultivationLogMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedCultivationLog.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedCultivationLog))
            )
            .andExpect(status().isOk());

        // Validate the CultivationLog in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertCultivationLogUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedCultivationLog, cultivationLog),
            getPersistedCultivationLog(cultivationLog)
        );
    }

    @Test
    @Transactional
    void fullUpdateCultivationLogWithPatch() throws Exception {
        // Initialize the database
        insertedCultivationLog = cultivationLogRepository.saveAndFlush(cultivationLog);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the cultivationLog using partial update
        CultivationLog partialUpdatedCultivationLog = new CultivationLog();
        partialUpdatedCultivationLog.setId(cultivationLog.getId());

        partialUpdatedCultivationLog
            .loggedAt(UPDATED_LOGGED_AT)
            .category(UPDATED_CATEGORY)
            .title(UPDATED_TITLE)
            .description(UPDATED_DESCRIPTION)
            .temperatureNote(UPDATED_TEMPERATURE_NOTE)
            .humidityNote(UPDATED_HUMIDITY_NOTE)
            .imageUrl(UPDATED_IMAGE_URL);

        restCultivationLogMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedCultivationLog.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedCultivationLog))
            )
            .andExpect(status().isOk());

        // Validate the CultivationLog in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertCultivationLogUpdatableFieldsEquals(partialUpdatedCultivationLog, getPersistedCultivationLog(partialUpdatedCultivationLog));
    }

    @Test
    @Transactional
    void patchNonExistingCultivationLog() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        cultivationLog.setId(longCount.incrementAndGet());

        // Create the CultivationLog
        CultivationLogDTO cultivationLogDTO = cultivationLogMapper.toDto(cultivationLog);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restCultivationLogMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, cultivationLogDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(cultivationLogDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the CultivationLog in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchCultivationLog() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        cultivationLog.setId(longCount.incrementAndGet());

        // Create the CultivationLog
        CultivationLogDTO cultivationLogDTO = cultivationLogMapper.toDto(cultivationLog);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restCultivationLogMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(cultivationLogDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the CultivationLog in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamCultivationLog() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        cultivationLog.setId(longCount.incrementAndGet());

        // Create the CultivationLog
        CultivationLogDTO cultivationLogDTO = cultivationLogMapper.toDto(cultivationLog);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restCultivationLogMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(cultivationLogDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the CultivationLog in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteCultivationLog() throws Exception {
        // Initialize the database
        insertedCultivationLog = cultivationLogRepository.saveAndFlush(cultivationLog);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the cultivationLog
        restCultivationLogMockMvc
            .perform(delete(ENTITY_API_URL_ID, cultivationLog.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return cultivationLogRepository.count();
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

    protected CultivationLog getPersistedCultivationLog(CultivationLog cultivationLog) {
        return cultivationLogRepository.findById(cultivationLog.getId()).orElseThrow();
    }

    protected void assertPersistedCultivationLogToMatchAllProperties(CultivationLog expectedCultivationLog) {
        assertCultivationLogAllPropertiesEquals(expectedCultivationLog, getPersistedCultivationLog(expectedCultivationLog));
    }

    protected void assertPersistedCultivationLogToMatchUpdatableProperties(CultivationLog expectedCultivationLog) {
        assertCultivationLogAllUpdatablePropertiesEquals(expectedCultivationLog, getPersistedCultivationLog(expectedCultivationLog));
    }
}
