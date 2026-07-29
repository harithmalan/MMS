package com.mycotech.backend.web.rest;

import static com.mycotech.backend.domain.HarvestRecordAsserts.*;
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
import com.mycotech.backend.domain.HarvestRecord;
import com.mycotech.backend.domain.enumeration.HarvestGrade;
import com.mycotech.backend.repository.HarvestRecordRepository;
import com.mycotech.backend.repository.UserRepository;
import com.mycotech.backend.service.HarvestRecordService;
import com.mycotech.backend.service.dto.HarvestRecordDTO;
import com.mycotech.backend.service.mapper.HarvestRecordMapper;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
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
 * Integration tests for the {@link HarvestRecordResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class HarvestRecordResourceIT {

    private static final Instant DEFAULT_HARVESTED_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_HARVESTED_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final BigDecimal DEFAULT_QUANTITY_KG = new BigDecimal(0);
    private static final BigDecimal UPDATED_QUANTITY_KG = new BigDecimal(1);

    private static final HarvestGrade DEFAULT_GRADE = HarvestGrade.PREMIUM;
    private static final HarvestGrade UPDATED_GRADE = HarvestGrade.STANDARD;

    private static final BigDecimal DEFAULT_WASTE_KG = new BigDecimal(0);
    private static final BigDecimal UPDATED_WASTE_KG = new BigDecimal(1);

    private static final String DEFAULT_NOTES = "AAAAAAAAAA";
    private static final String UPDATED_NOTES = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/harvest-records";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private HarvestRecordRepository harvestRecordRepository;

    @Autowired
    private UserRepository userRepository;

    @Mock
    private HarvestRecordRepository harvestRecordRepositoryMock;

    @Autowired
    private HarvestRecordMapper harvestRecordMapper;

    @Mock
    private HarvestRecordService harvestRecordServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restHarvestRecordMockMvc;

    private HarvestRecord harvestRecord;

    private HarvestRecord insertedHarvestRecord;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static HarvestRecord createEntity(EntityManager em) {
        HarvestRecord harvestRecord = new HarvestRecord()
            .harvestedAt(DEFAULT_HARVESTED_AT)
            .quantityKg(DEFAULT_QUANTITY_KG)
            .grade(DEFAULT_GRADE)
            .wasteKg(DEFAULT_WASTE_KG)
            .notes(DEFAULT_NOTES);
        // Add required entity
        Farm farm;
        if (TestUtil.findAll(em, Farm.class).isEmpty()) {
            farm = FarmResourceIT.createEntity();
            em.persist(farm);
            em.flush();
        } else {
            farm = TestUtil.findAll(em, Farm.class).get(0);
        }
        harvestRecord.setFarm(farm);
        // Add required entity
        CultivationBatch cultivationBatch;
        if (TestUtil.findAll(em, CultivationBatch.class).isEmpty()) {
            cultivationBatch = CultivationBatchResourceIT.createEntity(em);
            em.persist(cultivationBatch);
            em.flush();
        } else {
            cultivationBatch = TestUtil.findAll(em, CultivationBatch.class).get(0);
        }
        harvestRecord.setBatch(cultivationBatch);
        return harvestRecord;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static HarvestRecord createUpdatedEntity(EntityManager em) {
        HarvestRecord updatedHarvestRecord = new HarvestRecord()
            .harvestedAt(UPDATED_HARVESTED_AT)
            .quantityKg(UPDATED_QUANTITY_KG)
            .grade(UPDATED_GRADE)
            .wasteKg(UPDATED_WASTE_KG)
            .notes(UPDATED_NOTES);
        // Add required entity
        Farm farm;
        if (TestUtil.findAll(em, Farm.class).isEmpty()) {
            farm = FarmResourceIT.createUpdatedEntity();
            em.persist(farm);
            em.flush();
        } else {
            farm = TestUtil.findAll(em, Farm.class).get(0);
        }
        updatedHarvestRecord.setFarm(farm);
        // Add required entity
        CultivationBatch cultivationBatch;
        if (TestUtil.findAll(em, CultivationBatch.class).isEmpty()) {
            cultivationBatch = CultivationBatchResourceIT.createUpdatedEntity(em);
            em.persist(cultivationBatch);
            em.flush();
        } else {
            cultivationBatch = TestUtil.findAll(em, CultivationBatch.class).get(0);
        }
        updatedHarvestRecord.setBatch(cultivationBatch);
        return updatedHarvestRecord;
    }

    @BeforeEach
    void initTest() {
        harvestRecord = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedHarvestRecord != null) {
            harvestRecordRepository.delete(insertedHarvestRecord);
            insertedHarvestRecord = null;
        }
    }

    @Test
    @Transactional
    void createHarvestRecord() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the HarvestRecord
        HarvestRecordDTO harvestRecordDTO = harvestRecordMapper.toDto(harvestRecord);
        var returnedHarvestRecordDTO = om.readValue(
            restHarvestRecordMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(harvestRecordDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            HarvestRecordDTO.class
        );

        // Validate the HarvestRecord in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedHarvestRecord = harvestRecordMapper.toEntity(returnedHarvestRecordDTO);
        assertHarvestRecordUpdatableFieldsEquals(returnedHarvestRecord, getPersistedHarvestRecord(returnedHarvestRecord));

        insertedHarvestRecord = returnedHarvestRecord;
    }

    @Test
    @Transactional
    void createHarvestRecordWithExistingId() throws Exception {
        // Create the HarvestRecord with an existing ID
        harvestRecord.setId(1L);
        HarvestRecordDTO harvestRecordDTO = harvestRecordMapper.toDto(harvestRecord);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restHarvestRecordMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(harvestRecordDTO)))
            .andExpect(status().isBadRequest());

        // Validate the HarvestRecord in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkHarvestedAtIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        harvestRecord.setHarvestedAt(null);

        // Create the HarvestRecord, which fails.
        HarvestRecordDTO harvestRecordDTO = harvestRecordMapper.toDto(harvestRecord);

        restHarvestRecordMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(harvestRecordDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkQuantityKgIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        harvestRecord.setQuantityKg(null);

        // Create the HarvestRecord, which fails.
        HarvestRecordDTO harvestRecordDTO = harvestRecordMapper.toDto(harvestRecord);

        restHarvestRecordMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(harvestRecordDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkGradeIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        harvestRecord.setGrade(null);

        // Create the HarvestRecord, which fails.
        HarvestRecordDTO harvestRecordDTO = harvestRecordMapper.toDto(harvestRecord);

        restHarvestRecordMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(harvestRecordDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllHarvestRecords() throws Exception {
        // Initialize the database
        insertedHarvestRecord = harvestRecordRepository.saveAndFlush(harvestRecord);

        // Get all the harvestRecordList
        restHarvestRecordMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(harvestRecord.getId().intValue())))
            .andExpect(jsonPath("$.[*].harvestedAt").value(hasItem(DEFAULT_HARVESTED_AT.toString())))
            .andExpect(jsonPath("$.[*].quantityKg").value(hasItem(sameNumber(DEFAULT_QUANTITY_KG))))
            .andExpect(jsonPath("$.[*].grade").value(hasItem(DEFAULT_GRADE.toString())))
            .andExpect(jsonPath("$.[*].wasteKg").value(hasItem(sameNumber(DEFAULT_WASTE_KG))))
            .andExpect(jsonPath("$.[*].notes").value(hasItem(DEFAULT_NOTES)));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllHarvestRecordsWithEagerRelationshipsIsEnabled() throws Exception {
        when(harvestRecordServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restHarvestRecordMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(harvestRecordServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllHarvestRecordsWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(harvestRecordServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restHarvestRecordMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(harvestRecordRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getHarvestRecord() throws Exception {
        // Initialize the database
        insertedHarvestRecord = harvestRecordRepository.saveAndFlush(harvestRecord);

        // Get the harvestRecord
        restHarvestRecordMockMvc
            .perform(get(ENTITY_API_URL_ID, harvestRecord.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(harvestRecord.getId().intValue()))
            .andExpect(jsonPath("$.harvestedAt").value(DEFAULT_HARVESTED_AT.toString()))
            .andExpect(jsonPath("$.quantityKg").value(sameNumber(DEFAULT_QUANTITY_KG)))
            .andExpect(jsonPath("$.grade").value(DEFAULT_GRADE.toString()))
            .andExpect(jsonPath("$.wasteKg").value(sameNumber(DEFAULT_WASTE_KG)))
            .andExpect(jsonPath("$.notes").value(DEFAULT_NOTES));
    }

    @Test
    @Transactional
    void getNonExistingHarvestRecord() throws Exception {
        // Get the harvestRecord
        restHarvestRecordMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingHarvestRecord() throws Exception {
        // Initialize the database
        insertedHarvestRecord = harvestRecordRepository.saveAndFlush(harvestRecord);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the harvestRecord
        HarvestRecord updatedHarvestRecord = harvestRecordRepository.findById(harvestRecord.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedHarvestRecord are not directly saved in db
        em.detach(updatedHarvestRecord);
        updatedHarvestRecord
            .harvestedAt(UPDATED_HARVESTED_AT)
            .quantityKg(UPDATED_QUANTITY_KG)
            .grade(UPDATED_GRADE)
            .wasteKg(UPDATED_WASTE_KG)
            .notes(UPDATED_NOTES);
        HarvestRecordDTO harvestRecordDTO = harvestRecordMapper.toDto(updatedHarvestRecord);

        restHarvestRecordMockMvc
            .perform(
                put(ENTITY_API_URL_ID, harvestRecordDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(harvestRecordDTO))
            )
            .andExpect(status().isOk());

        // Validate the HarvestRecord in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedHarvestRecordToMatchAllProperties(updatedHarvestRecord);
    }

    @Test
    @Transactional
    void putNonExistingHarvestRecord() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        harvestRecord.setId(longCount.incrementAndGet());

        // Create the HarvestRecord
        HarvestRecordDTO harvestRecordDTO = harvestRecordMapper.toDto(harvestRecord);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restHarvestRecordMockMvc
            .perform(
                put(ENTITY_API_URL_ID, harvestRecordDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(harvestRecordDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the HarvestRecord in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchHarvestRecord() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        harvestRecord.setId(longCount.incrementAndGet());

        // Create the HarvestRecord
        HarvestRecordDTO harvestRecordDTO = harvestRecordMapper.toDto(harvestRecord);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restHarvestRecordMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(harvestRecordDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the HarvestRecord in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamHarvestRecord() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        harvestRecord.setId(longCount.incrementAndGet());

        // Create the HarvestRecord
        HarvestRecordDTO harvestRecordDTO = harvestRecordMapper.toDto(harvestRecord);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restHarvestRecordMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(harvestRecordDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the HarvestRecord in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateHarvestRecordWithPatch() throws Exception {
        // Initialize the database
        insertedHarvestRecord = harvestRecordRepository.saveAndFlush(harvestRecord);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the harvestRecord using partial update
        HarvestRecord partialUpdatedHarvestRecord = new HarvestRecord();
        partialUpdatedHarvestRecord.setId(harvestRecord.getId());

        partialUpdatedHarvestRecord.quantityKg(UPDATED_QUANTITY_KG).wasteKg(UPDATED_WASTE_KG).notes(UPDATED_NOTES);

        restHarvestRecordMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedHarvestRecord.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedHarvestRecord))
            )
            .andExpect(status().isOk());

        // Validate the HarvestRecord in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertHarvestRecordUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedHarvestRecord, harvestRecord),
            getPersistedHarvestRecord(harvestRecord)
        );
    }

    @Test
    @Transactional
    void fullUpdateHarvestRecordWithPatch() throws Exception {
        // Initialize the database
        insertedHarvestRecord = harvestRecordRepository.saveAndFlush(harvestRecord);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the harvestRecord using partial update
        HarvestRecord partialUpdatedHarvestRecord = new HarvestRecord();
        partialUpdatedHarvestRecord.setId(harvestRecord.getId());

        partialUpdatedHarvestRecord
            .harvestedAt(UPDATED_HARVESTED_AT)
            .quantityKg(UPDATED_QUANTITY_KG)
            .grade(UPDATED_GRADE)
            .wasteKg(UPDATED_WASTE_KG)
            .notes(UPDATED_NOTES);

        restHarvestRecordMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedHarvestRecord.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedHarvestRecord))
            )
            .andExpect(status().isOk());

        // Validate the HarvestRecord in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertHarvestRecordUpdatableFieldsEquals(partialUpdatedHarvestRecord, getPersistedHarvestRecord(partialUpdatedHarvestRecord));
    }

    @Test
    @Transactional
    void patchNonExistingHarvestRecord() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        harvestRecord.setId(longCount.incrementAndGet());

        // Create the HarvestRecord
        HarvestRecordDTO harvestRecordDTO = harvestRecordMapper.toDto(harvestRecord);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restHarvestRecordMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, harvestRecordDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(harvestRecordDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the HarvestRecord in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchHarvestRecord() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        harvestRecord.setId(longCount.incrementAndGet());

        // Create the HarvestRecord
        HarvestRecordDTO harvestRecordDTO = harvestRecordMapper.toDto(harvestRecord);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restHarvestRecordMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(harvestRecordDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the HarvestRecord in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamHarvestRecord() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        harvestRecord.setId(longCount.incrementAndGet());

        // Create the HarvestRecord
        HarvestRecordDTO harvestRecordDTO = harvestRecordMapper.toDto(harvestRecord);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restHarvestRecordMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(harvestRecordDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the HarvestRecord in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteHarvestRecord() throws Exception {
        // Initialize the database
        insertedHarvestRecord = harvestRecordRepository.saveAndFlush(harvestRecord);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the harvestRecord
        restHarvestRecordMockMvc
            .perform(delete(ENTITY_API_URL_ID, harvestRecord.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return harvestRecordRepository.count();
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

    protected HarvestRecord getPersistedHarvestRecord(HarvestRecord harvestRecord) {
        return harvestRecordRepository.findById(harvestRecord.getId()).orElseThrow();
    }

    protected void assertPersistedHarvestRecordToMatchAllProperties(HarvestRecord expectedHarvestRecord) {
        assertHarvestRecordAllPropertiesEquals(expectedHarvestRecord, getPersistedHarvestRecord(expectedHarvestRecord));
    }

    protected void assertPersistedHarvestRecordToMatchUpdatableProperties(HarvestRecord expectedHarvestRecord) {
        assertHarvestRecordAllUpdatablePropertiesEquals(expectedHarvestRecord, getPersistedHarvestRecord(expectedHarvestRecord));
    }
}
