package com.mycotech.backend.web.rest;

import static com.mycotech.backend.domain.DemandRecordAsserts.*;
import static com.mycotech.backend.web.rest.TestUtil.createUpdateProxyForBean;
import static com.mycotech.backend.web.rest.TestUtil.sameNumber;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mycotech.backend.IntegrationTest;
import com.mycotech.backend.domain.DemandRecord;
import com.mycotech.backend.domain.Farm;
import com.mycotech.backend.domain.enumeration.DemandSource;
import com.mycotech.backend.repository.DemandRecordRepository;
import com.mycotech.backend.service.DemandRecordService;
import com.mycotech.backend.service.dto.DemandRecordDTO;
import com.mycotech.backend.service.mapper.DemandRecordMapper;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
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
 * Integration tests for the {@link DemandRecordResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class DemandRecordResourceIT {

    private static final LocalDate DEFAULT_DEMAND_DATE = LocalDate.ofEpochDay(0L);
    private static final LocalDate UPDATED_DEMAND_DATE = LocalDate.now(ZoneId.systemDefault());

    private static final DemandSource DEFAULT_SOURCE = DemandSource.MANUAL;
    private static final DemandSource UPDATED_SOURCE = DemandSource.SALES_HISTORY;

    private static final BigDecimal DEFAULT_EXPECTED_QUANTITY_KG = new BigDecimal(0);
    private static final BigDecimal UPDATED_EXPECTED_QUANTITY_KG = new BigDecimal(1);

    private static final BigDecimal DEFAULT_ACTUAL_QUANTITY_KG = new BigDecimal(0);
    private static final BigDecimal UPDATED_ACTUAL_QUANTITY_KG = new BigDecimal(1);

    private static final BigDecimal DEFAULT_MARKET_PRICE = new BigDecimal(0);
    private static final BigDecimal UPDATED_MARKET_PRICE = new BigDecimal(1);

    private static final String DEFAULT_NOTES = "AAAAAAAAAA";
    private static final String UPDATED_NOTES = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/demand-records";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private DemandRecordRepository demandRecordRepository;

    @Mock
    private DemandRecordRepository demandRecordRepositoryMock;

    @Autowired
    private DemandRecordMapper demandRecordMapper;

    @Mock
    private DemandRecordService demandRecordServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restDemandRecordMockMvc;

    private DemandRecord demandRecord;

    private DemandRecord insertedDemandRecord;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static DemandRecord createEntity(EntityManager em) {
        DemandRecord demandRecord = new DemandRecord()
            .demandDate(DEFAULT_DEMAND_DATE)
            .source(DEFAULT_SOURCE)
            .expectedQuantityKg(DEFAULT_EXPECTED_QUANTITY_KG)
            .actualQuantityKg(DEFAULT_ACTUAL_QUANTITY_KG)
            .marketPrice(DEFAULT_MARKET_PRICE)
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
        demandRecord.setFarm(farm);
        return demandRecord;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static DemandRecord createUpdatedEntity(EntityManager em) {
        DemandRecord updatedDemandRecord = new DemandRecord()
            .demandDate(UPDATED_DEMAND_DATE)
            .source(UPDATED_SOURCE)
            .expectedQuantityKg(UPDATED_EXPECTED_QUANTITY_KG)
            .actualQuantityKg(UPDATED_ACTUAL_QUANTITY_KG)
            .marketPrice(UPDATED_MARKET_PRICE)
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
        updatedDemandRecord.setFarm(farm);
        return updatedDemandRecord;
    }

    @BeforeEach
    void initTest() {
        demandRecord = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedDemandRecord != null) {
            demandRecordRepository.delete(insertedDemandRecord);
            insertedDemandRecord = null;
        }
    }

    @Test
    @Transactional
    void createDemandRecord() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the DemandRecord
        DemandRecordDTO demandRecordDTO = demandRecordMapper.toDto(demandRecord);
        var returnedDemandRecordDTO = om.readValue(
            restDemandRecordMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(demandRecordDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            DemandRecordDTO.class
        );

        // Validate the DemandRecord in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedDemandRecord = demandRecordMapper.toEntity(returnedDemandRecordDTO);
        assertDemandRecordUpdatableFieldsEquals(returnedDemandRecord, getPersistedDemandRecord(returnedDemandRecord));

        insertedDemandRecord = returnedDemandRecord;
    }

    @Test
    @Transactional
    void createDemandRecordPersistsDistrict() throws Exception {
        // The district column replaced the old workaround of storing the
        // district name inside notes - verify it actually round-trips
        // through the REST API and lands in the database correctly.
        demandRecord.setDistrict("Neluwa");
        DemandRecordDTO demandRecordDTO = demandRecordMapper.toDto(demandRecord);

        var returnedDemandRecordDTO = om.readValue(
            restDemandRecordMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(demandRecordDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            DemandRecordDTO.class
        );

        assertThat(returnedDemandRecordDTO.getDistrict()).isEqualTo("Neluwa");

        var returnedDemandRecord = demandRecordMapper.toEntity(returnedDemandRecordDTO);
        assertThat(getPersistedDemandRecord(returnedDemandRecord).getDistrict()).isEqualTo("Neluwa");

        insertedDemandRecord = returnedDemandRecord;
    }

    @Test
    @Transactional
    void createDemandRecordWithExistingId() throws Exception {
        // Create the DemandRecord with an existing ID
        demandRecord.setId(1L);
        DemandRecordDTO demandRecordDTO = demandRecordMapper.toDto(demandRecord);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restDemandRecordMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(demandRecordDTO)))
            .andExpect(status().isBadRequest());

        // Validate the DemandRecord in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkDemandDateIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        demandRecord.setDemandDate(null);

        // Create the DemandRecord, which fails.
        DemandRecordDTO demandRecordDTO = demandRecordMapper.toDto(demandRecord);

        restDemandRecordMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(demandRecordDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkSourceIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        demandRecord.setSource(null);

        // Create the DemandRecord, which fails.
        DemandRecordDTO demandRecordDTO = demandRecordMapper.toDto(demandRecord);

        restDemandRecordMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(demandRecordDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllDemandRecords() throws Exception {
        // Initialize the database
        insertedDemandRecord = demandRecordRepository.saveAndFlush(demandRecord);

        // Get all the demandRecordList
        restDemandRecordMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(demandRecord.getId().intValue())))
            .andExpect(jsonPath("$.[*].demandDate").value(hasItem(DEFAULT_DEMAND_DATE.toString())))
            .andExpect(jsonPath("$.[*].source").value(hasItem(DEFAULT_SOURCE.toString())))
            .andExpect(jsonPath("$.[*].expectedQuantityKg").value(hasItem(sameNumber(DEFAULT_EXPECTED_QUANTITY_KG))))
            .andExpect(jsonPath("$.[*].actualQuantityKg").value(hasItem(sameNumber(DEFAULT_ACTUAL_QUANTITY_KG))))
            .andExpect(jsonPath("$.[*].marketPrice").value(hasItem(sameNumber(DEFAULT_MARKET_PRICE))))
            .andExpect(jsonPath("$.[*].notes").value(hasItem(DEFAULT_NOTES)));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllDemandRecordsWithEagerRelationshipsIsEnabled() throws Exception {
        when(demandRecordServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restDemandRecordMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(demandRecordServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllDemandRecordsWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(demandRecordServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restDemandRecordMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(demandRecordRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getDemandRecord() throws Exception {
        // Initialize the database
        insertedDemandRecord = demandRecordRepository.saveAndFlush(demandRecord);

        // Get the demandRecord
        restDemandRecordMockMvc
            .perform(get(ENTITY_API_URL_ID, demandRecord.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(demandRecord.getId().intValue()))
            .andExpect(jsonPath("$.demandDate").value(DEFAULT_DEMAND_DATE.toString()))
            .andExpect(jsonPath("$.source").value(DEFAULT_SOURCE.toString()))
            .andExpect(jsonPath("$.expectedQuantityKg").value(sameNumber(DEFAULT_EXPECTED_QUANTITY_KG)))
            .andExpect(jsonPath("$.actualQuantityKg").value(sameNumber(DEFAULT_ACTUAL_QUANTITY_KG)))
            .andExpect(jsonPath("$.marketPrice").value(sameNumber(DEFAULT_MARKET_PRICE)))
            .andExpect(jsonPath("$.notes").value(DEFAULT_NOTES));
    }

    @Test
    @Transactional
    void getNonExistingDemandRecord() throws Exception {
        // Get the demandRecord
        restDemandRecordMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingDemandRecord() throws Exception {
        // Initialize the database
        insertedDemandRecord = demandRecordRepository.saveAndFlush(demandRecord);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the demandRecord
        DemandRecord updatedDemandRecord = demandRecordRepository.findById(demandRecord.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedDemandRecord are not directly saved in db
        em.detach(updatedDemandRecord);
        updatedDemandRecord
            .demandDate(UPDATED_DEMAND_DATE)
            .source(UPDATED_SOURCE)
            .expectedQuantityKg(UPDATED_EXPECTED_QUANTITY_KG)
            .actualQuantityKg(UPDATED_ACTUAL_QUANTITY_KG)
            .marketPrice(UPDATED_MARKET_PRICE)
            .notes(UPDATED_NOTES);
        DemandRecordDTO demandRecordDTO = demandRecordMapper.toDto(updatedDemandRecord);

        restDemandRecordMockMvc
            .perform(
                put(ENTITY_API_URL_ID, demandRecordDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(demandRecordDTO))
            )
            .andExpect(status().isOk());

        // Validate the DemandRecord in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedDemandRecordToMatchAllProperties(updatedDemandRecord);
    }

    @Test
    @Transactional
    void putNonExistingDemandRecord() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        demandRecord.setId(longCount.incrementAndGet());

        // Create the DemandRecord
        DemandRecordDTO demandRecordDTO = demandRecordMapper.toDto(demandRecord);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restDemandRecordMockMvc
            .perform(
                put(ENTITY_API_URL_ID, demandRecordDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(demandRecordDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the DemandRecord in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchDemandRecord() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        demandRecord.setId(longCount.incrementAndGet());

        // Create the DemandRecord
        DemandRecordDTO demandRecordDTO = demandRecordMapper.toDto(demandRecord);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restDemandRecordMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(demandRecordDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the DemandRecord in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamDemandRecord() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        demandRecord.setId(longCount.incrementAndGet());

        // Create the DemandRecord
        DemandRecordDTO demandRecordDTO = demandRecordMapper.toDto(demandRecord);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restDemandRecordMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(demandRecordDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the DemandRecord in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateDemandRecordWithPatch() throws Exception {
        // Initialize the database
        insertedDemandRecord = demandRecordRepository.saveAndFlush(demandRecord);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the demandRecord using partial update
        DemandRecord partialUpdatedDemandRecord = new DemandRecord();
        partialUpdatedDemandRecord.setId(demandRecord.getId());

        partialUpdatedDemandRecord.demandDate(UPDATED_DEMAND_DATE).source(UPDATED_SOURCE).expectedQuantityKg(UPDATED_EXPECTED_QUANTITY_KG);

        restDemandRecordMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedDemandRecord.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedDemandRecord))
            )
            .andExpect(status().isOk());

        // Validate the DemandRecord in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertDemandRecordUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedDemandRecord, demandRecord),
            getPersistedDemandRecord(demandRecord)
        );
    }

    @Test
    @Transactional
    void fullUpdateDemandRecordWithPatch() throws Exception {
        // Initialize the database
        insertedDemandRecord = demandRecordRepository.saveAndFlush(demandRecord);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the demandRecord using partial update
        DemandRecord partialUpdatedDemandRecord = new DemandRecord();
        partialUpdatedDemandRecord.setId(demandRecord.getId());

        partialUpdatedDemandRecord
            .demandDate(UPDATED_DEMAND_DATE)
            .source(UPDATED_SOURCE)
            .expectedQuantityKg(UPDATED_EXPECTED_QUANTITY_KG)
            .actualQuantityKg(UPDATED_ACTUAL_QUANTITY_KG)
            .marketPrice(UPDATED_MARKET_PRICE)
            .notes(UPDATED_NOTES);

        restDemandRecordMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedDemandRecord.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedDemandRecord))
            )
            .andExpect(status().isOk());

        // Validate the DemandRecord in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertDemandRecordUpdatableFieldsEquals(partialUpdatedDemandRecord, getPersistedDemandRecord(partialUpdatedDemandRecord));
    }

    @Test
    @Transactional
    void patchNonExistingDemandRecord() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        demandRecord.setId(longCount.incrementAndGet());

        // Create the DemandRecord
        DemandRecordDTO demandRecordDTO = demandRecordMapper.toDto(demandRecord);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restDemandRecordMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, demandRecordDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(demandRecordDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the DemandRecord in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchDemandRecord() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        demandRecord.setId(longCount.incrementAndGet());

        // Create the DemandRecord
        DemandRecordDTO demandRecordDTO = demandRecordMapper.toDto(demandRecord);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restDemandRecordMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(demandRecordDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the DemandRecord in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamDemandRecord() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        demandRecord.setId(longCount.incrementAndGet());

        // Create the DemandRecord
        DemandRecordDTO demandRecordDTO = demandRecordMapper.toDto(demandRecord);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restDemandRecordMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(demandRecordDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the DemandRecord in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteDemandRecord() throws Exception {
        // Initialize the database
        insertedDemandRecord = demandRecordRepository.saveAndFlush(demandRecord);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the demandRecord
        restDemandRecordMockMvc
            .perform(delete(ENTITY_API_URL_ID, demandRecord.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return demandRecordRepository.count();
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

    protected DemandRecord getPersistedDemandRecord(DemandRecord demandRecord) {
        return demandRecordRepository.findById(demandRecord.getId()).orElseThrow();
    }

    protected void assertPersistedDemandRecordToMatchAllProperties(DemandRecord expectedDemandRecord) {
        assertDemandRecordAllPropertiesEquals(expectedDemandRecord, getPersistedDemandRecord(expectedDemandRecord));
    }

    protected void assertPersistedDemandRecordToMatchUpdatableProperties(DemandRecord expectedDemandRecord) {
        assertDemandRecordAllUpdatablePropertiesEquals(expectedDemandRecord, getPersistedDemandRecord(expectedDemandRecord));
    }
}
