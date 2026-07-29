package com.mycotech.backend.web.rest;

import static com.mycotech.backend.domain.ScanEventAsserts.*;
import static com.mycotech.backend.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mycotech.backend.IntegrationTest;
import com.mycotech.backend.domain.Farm;
import com.mycotech.backend.domain.ScanEvent;
import com.mycotech.backend.domain.enumeration.ScanResultStatus;
import com.mycotech.backend.domain.enumeration.ScanType;
import com.mycotech.backend.repository.ScanEventRepository;
import com.mycotech.backend.repository.UserRepository;
import com.mycotech.backend.service.ScanEventService;
import com.mycotech.backend.service.dto.ScanEventDTO;
import com.mycotech.backend.service.mapper.ScanEventMapper;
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
 * Integration tests for the {@link ScanEventResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class ScanEventResourceIT {

    private static final Instant DEFAULT_SCANNED_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_SCANNED_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final ScanType DEFAULT_SCAN_TYPE = ScanType.BATCH_QR;
    private static final ScanType UPDATED_SCAN_TYPE = ScanType.INVENTORY_QR;

    private static final String DEFAULT_TARGET_CODE = "AAAAAAAAAA";
    private static final String UPDATED_TARGET_CODE = "BBBBBBBBBB";

    private static final ScanResultStatus DEFAULT_RESULT_STATUS = ScanResultStatus.SUCCESS;
    private static final ScanResultStatus UPDATED_RESULT_STATUS = ScanResultStatus.WARNING;

    private static final String DEFAULT_RESULT_MESSAGE = "AAAAAAAAAA";
    private static final String UPDATED_RESULT_MESSAGE = "BBBBBBBBBB";

    private static final String DEFAULT_IMAGE_URL = "AAAAAAAAAA";
    private static final String UPDATED_IMAGE_URL = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/scan-events";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private ScanEventRepository scanEventRepository;

    @Autowired
    private UserRepository userRepository;

    @Mock
    private ScanEventRepository scanEventRepositoryMock;

    @Autowired
    private ScanEventMapper scanEventMapper;

    @Mock
    private ScanEventService scanEventServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restScanEventMockMvc;

    private ScanEvent scanEvent;

    private ScanEvent insertedScanEvent;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static ScanEvent createEntity(EntityManager em) {
        ScanEvent scanEvent = new ScanEvent()
            .scannedAt(DEFAULT_SCANNED_AT)
            .scanType(DEFAULT_SCAN_TYPE)
            .targetCode(DEFAULT_TARGET_CODE)
            .resultStatus(DEFAULT_RESULT_STATUS)
            .resultMessage(DEFAULT_RESULT_MESSAGE)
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
        scanEvent.setFarm(farm);
        return scanEvent;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static ScanEvent createUpdatedEntity(EntityManager em) {
        ScanEvent updatedScanEvent = new ScanEvent()
            .scannedAt(UPDATED_SCANNED_AT)
            .scanType(UPDATED_SCAN_TYPE)
            .targetCode(UPDATED_TARGET_CODE)
            .resultStatus(UPDATED_RESULT_STATUS)
            .resultMessage(UPDATED_RESULT_MESSAGE)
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
        updatedScanEvent.setFarm(farm);
        return updatedScanEvent;
    }

    @BeforeEach
    void initTest() {
        scanEvent = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedScanEvent != null) {
            scanEventRepository.delete(insertedScanEvent);
            insertedScanEvent = null;
        }
    }

    @Test
    @Transactional
    void createScanEvent() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the ScanEvent
        ScanEventDTO scanEventDTO = scanEventMapper.toDto(scanEvent);
        var returnedScanEventDTO = om.readValue(
            restScanEventMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(scanEventDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            ScanEventDTO.class
        );

        // Validate the ScanEvent in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedScanEvent = scanEventMapper.toEntity(returnedScanEventDTO);
        assertScanEventUpdatableFieldsEquals(returnedScanEvent, getPersistedScanEvent(returnedScanEvent));

        insertedScanEvent = returnedScanEvent;
    }

    @Test
    @Transactional
    void createScanEventWithExistingId() throws Exception {
        // Create the ScanEvent with an existing ID
        scanEvent.setId(1L);
        ScanEventDTO scanEventDTO = scanEventMapper.toDto(scanEvent);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restScanEventMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(scanEventDTO)))
            .andExpect(status().isBadRequest());

        // Validate the ScanEvent in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkScannedAtIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        scanEvent.setScannedAt(null);

        // Create the ScanEvent, which fails.
        ScanEventDTO scanEventDTO = scanEventMapper.toDto(scanEvent);

        restScanEventMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(scanEventDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkScanTypeIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        scanEvent.setScanType(null);

        // Create the ScanEvent, which fails.
        ScanEventDTO scanEventDTO = scanEventMapper.toDto(scanEvent);

        restScanEventMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(scanEventDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkResultStatusIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        scanEvent.setResultStatus(null);

        // Create the ScanEvent, which fails.
        ScanEventDTO scanEventDTO = scanEventMapper.toDto(scanEvent);

        restScanEventMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(scanEventDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllScanEvents() throws Exception {
        // Initialize the database
        insertedScanEvent = scanEventRepository.saveAndFlush(scanEvent);

        // Get all the scanEventList
        restScanEventMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(scanEvent.getId().intValue())))
            .andExpect(jsonPath("$.[*].scannedAt").value(hasItem(DEFAULT_SCANNED_AT.toString())))
            .andExpect(jsonPath("$.[*].scanType").value(hasItem(DEFAULT_SCAN_TYPE.toString())))
            .andExpect(jsonPath("$.[*].targetCode").value(hasItem(DEFAULT_TARGET_CODE)))
            .andExpect(jsonPath("$.[*].resultStatus").value(hasItem(DEFAULT_RESULT_STATUS.toString())))
            .andExpect(jsonPath("$.[*].resultMessage").value(hasItem(DEFAULT_RESULT_MESSAGE)))
            .andExpect(jsonPath("$.[*].imageUrl").value(hasItem(DEFAULT_IMAGE_URL)));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllScanEventsWithEagerRelationshipsIsEnabled() throws Exception {
        when(scanEventServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restScanEventMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(scanEventServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllScanEventsWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(scanEventServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restScanEventMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(scanEventRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getScanEvent() throws Exception {
        // Initialize the database
        insertedScanEvent = scanEventRepository.saveAndFlush(scanEvent);

        // Get the scanEvent
        restScanEventMockMvc
            .perform(get(ENTITY_API_URL_ID, scanEvent.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(scanEvent.getId().intValue()))
            .andExpect(jsonPath("$.scannedAt").value(DEFAULT_SCANNED_AT.toString()))
            .andExpect(jsonPath("$.scanType").value(DEFAULT_SCAN_TYPE.toString()))
            .andExpect(jsonPath("$.targetCode").value(DEFAULT_TARGET_CODE))
            .andExpect(jsonPath("$.resultStatus").value(DEFAULT_RESULT_STATUS.toString()))
            .andExpect(jsonPath("$.resultMessage").value(DEFAULT_RESULT_MESSAGE))
            .andExpect(jsonPath("$.imageUrl").value(DEFAULT_IMAGE_URL));
    }

    @Test
    @Transactional
    void getNonExistingScanEvent() throws Exception {
        // Get the scanEvent
        restScanEventMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingScanEvent() throws Exception {
        // Initialize the database
        insertedScanEvent = scanEventRepository.saveAndFlush(scanEvent);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the scanEvent
        ScanEvent updatedScanEvent = scanEventRepository.findById(scanEvent.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedScanEvent are not directly saved in db
        em.detach(updatedScanEvent);
        updatedScanEvent
            .scannedAt(UPDATED_SCANNED_AT)
            .scanType(UPDATED_SCAN_TYPE)
            .targetCode(UPDATED_TARGET_CODE)
            .resultStatus(UPDATED_RESULT_STATUS)
            .resultMessage(UPDATED_RESULT_MESSAGE)
            .imageUrl(UPDATED_IMAGE_URL);
        ScanEventDTO scanEventDTO = scanEventMapper.toDto(updatedScanEvent);

        restScanEventMockMvc
            .perform(
                put(ENTITY_API_URL_ID, scanEventDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(scanEventDTO))
            )
            .andExpect(status().isOk());

        // Validate the ScanEvent in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedScanEventToMatchAllProperties(updatedScanEvent);
    }

    @Test
    @Transactional
    void putNonExistingScanEvent() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        scanEvent.setId(longCount.incrementAndGet());

        // Create the ScanEvent
        ScanEventDTO scanEventDTO = scanEventMapper.toDto(scanEvent);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restScanEventMockMvc
            .perform(
                put(ENTITY_API_URL_ID, scanEventDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(scanEventDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ScanEvent in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchScanEvent() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        scanEvent.setId(longCount.incrementAndGet());

        // Create the ScanEvent
        ScanEventDTO scanEventDTO = scanEventMapper.toDto(scanEvent);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restScanEventMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(scanEventDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ScanEvent in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamScanEvent() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        scanEvent.setId(longCount.incrementAndGet());

        // Create the ScanEvent
        ScanEventDTO scanEventDTO = scanEventMapper.toDto(scanEvent);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restScanEventMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(scanEventDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the ScanEvent in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateScanEventWithPatch() throws Exception {
        // Initialize the database
        insertedScanEvent = scanEventRepository.saveAndFlush(scanEvent);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the scanEvent using partial update
        ScanEvent partialUpdatedScanEvent = new ScanEvent();
        partialUpdatedScanEvent.setId(scanEvent.getId());

        partialUpdatedScanEvent.targetCode(UPDATED_TARGET_CODE).resultStatus(UPDATED_RESULT_STATUS).resultMessage(UPDATED_RESULT_MESSAGE);

        restScanEventMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedScanEvent.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedScanEvent))
            )
            .andExpect(status().isOk());

        // Validate the ScanEvent in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertScanEventUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedScanEvent, scanEvent),
            getPersistedScanEvent(scanEvent)
        );
    }

    @Test
    @Transactional
    void fullUpdateScanEventWithPatch() throws Exception {
        // Initialize the database
        insertedScanEvent = scanEventRepository.saveAndFlush(scanEvent);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the scanEvent using partial update
        ScanEvent partialUpdatedScanEvent = new ScanEvent();
        partialUpdatedScanEvent.setId(scanEvent.getId());

        partialUpdatedScanEvent
            .scannedAt(UPDATED_SCANNED_AT)
            .scanType(UPDATED_SCAN_TYPE)
            .targetCode(UPDATED_TARGET_CODE)
            .resultStatus(UPDATED_RESULT_STATUS)
            .resultMessage(UPDATED_RESULT_MESSAGE)
            .imageUrl(UPDATED_IMAGE_URL);

        restScanEventMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedScanEvent.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedScanEvent))
            )
            .andExpect(status().isOk());

        // Validate the ScanEvent in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertScanEventUpdatableFieldsEquals(partialUpdatedScanEvent, getPersistedScanEvent(partialUpdatedScanEvent));
    }

    @Test
    @Transactional
    void patchNonExistingScanEvent() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        scanEvent.setId(longCount.incrementAndGet());

        // Create the ScanEvent
        ScanEventDTO scanEventDTO = scanEventMapper.toDto(scanEvent);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restScanEventMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, scanEventDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(scanEventDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ScanEvent in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchScanEvent() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        scanEvent.setId(longCount.incrementAndGet());

        // Create the ScanEvent
        ScanEventDTO scanEventDTO = scanEventMapper.toDto(scanEvent);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restScanEventMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(scanEventDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ScanEvent in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamScanEvent() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        scanEvent.setId(longCount.incrementAndGet());

        // Create the ScanEvent
        ScanEventDTO scanEventDTO = scanEventMapper.toDto(scanEvent);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restScanEventMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(scanEventDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the ScanEvent in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteScanEvent() throws Exception {
        // Initialize the database
        insertedScanEvent = scanEventRepository.saveAndFlush(scanEvent);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the scanEvent
        restScanEventMockMvc
            .perform(delete(ENTITY_API_URL_ID, scanEvent.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return scanEventRepository.count();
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

    protected ScanEvent getPersistedScanEvent(ScanEvent scanEvent) {
        return scanEventRepository.findById(scanEvent.getId()).orElseThrow();
    }

    protected void assertPersistedScanEventToMatchAllProperties(ScanEvent expectedScanEvent) {
        assertScanEventAllPropertiesEquals(expectedScanEvent, getPersistedScanEvent(expectedScanEvent));
    }

    protected void assertPersistedScanEventToMatchUpdatableProperties(ScanEvent expectedScanEvent) {
        assertScanEventAllUpdatablePropertiesEquals(expectedScanEvent, getPersistedScanEvent(expectedScanEvent));
    }
}
