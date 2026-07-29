package com.mycotech.backend.web.rest;

import static com.mycotech.backend.domain.DailySummaryAsserts.*;
import static com.mycotech.backend.web.rest.TestUtil.createUpdateProxyForBean;
import static com.mycotech.backend.web.rest.TestUtil.sameNumber;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mycotech.backend.IntegrationTest;
import com.mycotech.backend.domain.DailySummary;
import com.mycotech.backend.domain.Farm;
import com.mycotech.backend.repository.DailySummaryRepository;
import com.mycotech.backend.service.DailySummaryService;
import com.mycotech.backend.service.dto.DailySummaryDTO;
import com.mycotech.backend.service.mapper.DailySummaryMapper;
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
 * Integration tests for the {@link DailySummaryResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class DailySummaryResourceIT {

    private static final LocalDate DEFAULT_SUMMARY_DATE = LocalDate.ofEpochDay(0L);
    private static final LocalDate UPDATED_SUMMARY_DATE = LocalDate.now(ZoneId.systemDefault());

    private static final BigDecimal DEFAULT_TOTAL_HARVEST_KG = new BigDecimal(0);
    private static final BigDecimal UPDATED_TOTAL_HARVEST_KG = new BigDecimal(1);

    private static final BigDecimal DEFAULT_TOTAL_SALES_AMOUNT = new BigDecimal(0);
    private static final BigDecimal UPDATED_TOTAL_SALES_AMOUNT = new BigDecimal(1);

    private static final Integer DEFAULT_ACTIVE_BATCH_COUNT = 0;
    private static final Integer UPDATED_ACTIVE_BATCH_COUNT = 1;

    private static final Integer DEFAULT_OPEN_ISSUE_COUNT = 0;
    private static final Integer UPDATED_OPEN_ISSUE_COUNT = 1;

    private static final Integer DEFAULT_COMPLETED_TASK_COUNT = 0;
    private static final Integer UPDATED_COMPLETED_TASK_COUNT = 1;

    private static final Integer DEFAULT_LOW_STOCK_ITEM_COUNT = 0;
    private static final Integer UPDATED_LOW_STOCK_ITEM_COUNT = 1;

    private static final String DEFAULT_NOTES = "AAAAAAAAAA";
    private static final String UPDATED_NOTES = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/daily-summaries";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private DailySummaryRepository dailySummaryRepository;

    @Mock
    private DailySummaryRepository dailySummaryRepositoryMock;

    @Autowired
    private DailySummaryMapper dailySummaryMapper;

    @Mock
    private DailySummaryService dailySummaryServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restDailySummaryMockMvc;

    private DailySummary dailySummary;

    private DailySummary insertedDailySummary;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static DailySummary createEntity(EntityManager em) {
        DailySummary dailySummary = new DailySummary()
            .summaryDate(DEFAULT_SUMMARY_DATE)
            .totalHarvestKg(DEFAULT_TOTAL_HARVEST_KG)
            .totalSalesAmount(DEFAULT_TOTAL_SALES_AMOUNT)
            .activeBatchCount(DEFAULT_ACTIVE_BATCH_COUNT)
            .openIssueCount(DEFAULT_OPEN_ISSUE_COUNT)
            .completedTaskCount(DEFAULT_COMPLETED_TASK_COUNT)
            .lowStockItemCount(DEFAULT_LOW_STOCK_ITEM_COUNT)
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
        dailySummary.setFarm(farm);
        return dailySummary;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static DailySummary createUpdatedEntity(EntityManager em) {
        DailySummary updatedDailySummary = new DailySummary()
            .summaryDate(UPDATED_SUMMARY_DATE)
            .totalHarvestKg(UPDATED_TOTAL_HARVEST_KG)
            .totalSalesAmount(UPDATED_TOTAL_SALES_AMOUNT)
            .activeBatchCount(UPDATED_ACTIVE_BATCH_COUNT)
            .openIssueCount(UPDATED_OPEN_ISSUE_COUNT)
            .completedTaskCount(UPDATED_COMPLETED_TASK_COUNT)
            .lowStockItemCount(UPDATED_LOW_STOCK_ITEM_COUNT)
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
        updatedDailySummary.setFarm(farm);
        return updatedDailySummary;
    }

    @BeforeEach
    void initTest() {
        dailySummary = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedDailySummary != null) {
            dailySummaryRepository.delete(insertedDailySummary);
            insertedDailySummary = null;
        }
    }

    @Test
    @Transactional
    void createDailySummary() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the DailySummary
        DailySummaryDTO dailySummaryDTO = dailySummaryMapper.toDto(dailySummary);
        var returnedDailySummaryDTO = om.readValue(
            restDailySummaryMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(dailySummaryDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            DailySummaryDTO.class
        );

        // Validate the DailySummary in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedDailySummary = dailySummaryMapper.toEntity(returnedDailySummaryDTO);
        assertDailySummaryUpdatableFieldsEquals(returnedDailySummary, getPersistedDailySummary(returnedDailySummary));

        insertedDailySummary = returnedDailySummary;
    }

    @Test
    @Transactional
    void createDailySummaryWithExistingId() throws Exception {
        // Create the DailySummary with an existing ID
        dailySummary.setId(1L);
        DailySummaryDTO dailySummaryDTO = dailySummaryMapper.toDto(dailySummary);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restDailySummaryMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(dailySummaryDTO)))
            .andExpect(status().isBadRequest());

        // Validate the DailySummary in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkSummaryDateIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        dailySummary.setSummaryDate(null);

        // Create the DailySummary, which fails.
        DailySummaryDTO dailySummaryDTO = dailySummaryMapper.toDto(dailySummary);

        restDailySummaryMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(dailySummaryDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllDailySummaries() throws Exception {
        // Initialize the database
        insertedDailySummary = dailySummaryRepository.saveAndFlush(dailySummary);

        // Get all the dailySummaryList
        restDailySummaryMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(dailySummary.getId().intValue())))
            .andExpect(jsonPath("$.[*].summaryDate").value(hasItem(DEFAULT_SUMMARY_DATE.toString())))
            .andExpect(jsonPath("$.[*].totalHarvestKg").value(hasItem(sameNumber(DEFAULT_TOTAL_HARVEST_KG))))
            .andExpect(jsonPath("$.[*].totalSalesAmount").value(hasItem(sameNumber(DEFAULT_TOTAL_SALES_AMOUNT))))
            .andExpect(jsonPath("$.[*].activeBatchCount").value(hasItem(DEFAULT_ACTIVE_BATCH_COUNT)))
            .andExpect(jsonPath("$.[*].openIssueCount").value(hasItem(DEFAULT_OPEN_ISSUE_COUNT)))
            .andExpect(jsonPath("$.[*].completedTaskCount").value(hasItem(DEFAULT_COMPLETED_TASK_COUNT)))
            .andExpect(jsonPath("$.[*].lowStockItemCount").value(hasItem(DEFAULT_LOW_STOCK_ITEM_COUNT)))
            .andExpect(jsonPath("$.[*].notes").value(hasItem(DEFAULT_NOTES)));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllDailySummariesWithEagerRelationshipsIsEnabled() throws Exception {
        when(dailySummaryServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restDailySummaryMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(dailySummaryServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllDailySummariesWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(dailySummaryServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restDailySummaryMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(dailySummaryRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getDailySummary() throws Exception {
        // Initialize the database
        insertedDailySummary = dailySummaryRepository.saveAndFlush(dailySummary);

        // Get the dailySummary
        restDailySummaryMockMvc
            .perform(get(ENTITY_API_URL_ID, dailySummary.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(dailySummary.getId().intValue()))
            .andExpect(jsonPath("$.summaryDate").value(DEFAULT_SUMMARY_DATE.toString()))
            .andExpect(jsonPath("$.totalHarvestKg").value(sameNumber(DEFAULT_TOTAL_HARVEST_KG)))
            .andExpect(jsonPath("$.totalSalesAmount").value(sameNumber(DEFAULT_TOTAL_SALES_AMOUNT)))
            .andExpect(jsonPath("$.activeBatchCount").value(DEFAULT_ACTIVE_BATCH_COUNT))
            .andExpect(jsonPath("$.openIssueCount").value(DEFAULT_OPEN_ISSUE_COUNT))
            .andExpect(jsonPath("$.completedTaskCount").value(DEFAULT_COMPLETED_TASK_COUNT))
            .andExpect(jsonPath("$.lowStockItemCount").value(DEFAULT_LOW_STOCK_ITEM_COUNT))
            .andExpect(jsonPath("$.notes").value(DEFAULT_NOTES));
    }

    @Test
    @Transactional
    void getNonExistingDailySummary() throws Exception {
        // Get the dailySummary
        restDailySummaryMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingDailySummary() throws Exception {
        // Initialize the database
        insertedDailySummary = dailySummaryRepository.saveAndFlush(dailySummary);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the dailySummary
        DailySummary updatedDailySummary = dailySummaryRepository.findById(dailySummary.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedDailySummary are not directly saved in db
        em.detach(updatedDailySummary);
        updatedDailySummary
            .summaryDate(UPDATED_SUMMARY_DATE)
            .totalHarvestKg(UPDATED_TOTAL_HARVEST_KG)
            .totalSalesAmount(UPDATED_TOTAL_SALES_AMOUNT)
            .activeBatchCount(UPDATED_ACTIVE_BATCH_COUNT)
            .openIssueCount(UPDATED_OPEN_ISSUE_COUNT)
            .completedTaskCount(UPDATED_COMPLETED_TASK_COUNT)
            .lowStockItemCount(UPDATED_LOW_STOCK_ITEM_COUNT)
            .notes(UPDATED_NOTES);
        DailySummaryDTO dailySummaryDTO = dailySummaryMapper.toDto(updatedDailySummary);

        restDailySummaryMockMvc
            .perform(
                put(ENTITY_API_URL_ID, dailySummaryDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(dailySummaryDTO))
            )
            .andExpect(status().isOk());

        // Validate the DailySummary in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedDailySummaryToMatchAllProperties(updatedDailySummary);
    }

    @Test
    @Transactional
    void putNonExistingDailySummary() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        dailySummary.setId(longCount.incrementAndGet());

        // Create the DailySummary
        DailySummaryDTO dailySummaryDTO = dailySummaryMapper.toDto(dailySummary);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restDailySummaryMockMvc
            .perform(
                put(ENTITY_API_URL_ID, dailySummaryDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(dailySummaryDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the DailySummary in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchDailySummary() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        dailySummary.setId(longCount.incrementAndGet());

        // Create the DailySummary
        DailySummaryDTO dailySummaryDTO = dailySummaryMapper.toDto(dailySummary);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restDailySummaryMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(dailySummaryDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the DailySummary in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamDailySummary() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        dailySummary.setId(longCount.incrementAndGet());

        // Create the DailySummary
        DailySummaryDTO dailySummaryDTO = dailySummaryMapper.toDto(dailySummary);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restDailySummaryMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(dailySummaryDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the DailySummary in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateDailySummaryWithPatch() throws Exception {
        // Initialize the database
        insertedDailySummary = dailySummaryRepository.saveAndFlush(dailySummary);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the dailySummary using partial update
        DailySummary partialUpdatedDailySummary = new DailySummary();
        partialUpdatedDailySummary.setId(dailySummary.getId());

        partialUpdatedDailySummary
            .summaryDate(UPDATED_SUMMARY_DATE)
            .activeBatchCount(UPDATED_ACTIVE_BATCH_COUNT)
            .lowStockItemCount(UPDATED_LOW_STOCK_ITEM_COUNT);

        restDailySummaryMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedDailySummary.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedDailySummary))
            )
            .andExpect(status().isOk());

        // Validate the DailySummary in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertDailySummaryUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedDailySummary, dailySummary),
            getPersistedDailySummary(dailySummary)
        );
    }

    @Test
    @Transactional
    void fullUpdateDailySummaryWithPatch() throws Exception {
        // Initialize the database
        insertedDailySummary = dailySummaryRepository.saveAndFlush(dailySummary);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the dailySummary using partial update
        DailySummary partialUpdatedDailySummary = new DailySummary();
        partialUpdatedDailySummary.setId(dailySummary.getId());

        partialUpdatedDailySummary
            .summaryDate(UPDATED_SUMMARY_DATE)
            .totalHarvestKg(UPDATED_TOTAL_HARVEST_KG)
            .totalSalesAmount(UPDATED_TOTAL_SALES_AMOUNT)
            .activeBatchCount(UPDATED_ACTIVE_BATCH_COUNT)
            .openIssueCount(UPDATED_OPEN_ISSUE_COUNT)
            .completedTaskCount(UPDATED_COMPLETED_TASK_COUNT)
            .lowStockItemCount(UPDATED_LOW_STOCK_ITEM_COUNT)
            .notes(UPDATED_NOTES);

        restDailySummaryMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedDailySummary.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedDailySummary))
            )
            .andExpect(status().isOk());

        // Validate the DailySummary in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertDailySummaryUpdatableFieldsEquals(partialUpdatedDailySummary, getPersistedDailySummary(partialUpdatedDailySummary));
    }

    @Test
    @Transactional
    void patchNonExistingDailySummary() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        dailySummary.setId(longCount.incrementAndGet());

        // Create the DailySummary
        DailySummaryDTO dailySummaryDTO = dailySummaryMapper.toDto(dailySummary);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restDailySummaryMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, dailySummaryDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(dailySummaryDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the DailySummary in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchDailySummary() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        dailySummary.setId(longCount.incrementAndGet());

        // Create the DailySummary
        DailySummaryDTO dailySummaryDTO = dailySummaryMapper.toDto(dailySummary);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restDailySummaryMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(dailySummaryDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the DailySummary in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamDailySummary() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        dailySummary.setId(longCount.incrementAndGet());

        // Create the DailySummary
        DailySummaryDTO dailySummaryDTO = dailySummaryMapper.toDto(dailySummary);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restDailySummaryMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(dailySummaryDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the DailySummary in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteDailySummary() throws Exception {
        // Initialize the database
        insertedDailySummary = dailySummaryRepository.saveAndFlush(dailySummary);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the dailySummary
        restDailySummaryMockMvc
            .perform(delete(ENTITY_API_URL_ID, dailySummary.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return dailySummaryRepository.count();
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

    protected DailySummary getPersistedDailySummary(DailySummary dailySummary) {
        return dailySummaryRepository.findById(dailySummary.getId()).orElseThrow();
    }

    protected void assertPersistedDailySummaryToMatchAllProperties(DailySummary expectedDailySummary) {
        assertDailySummaryAllPropertiesEquals(expectedDailySummary, getPersistedDailySummary(expectedDailySummary));
    }

    protected void assertPersistedDailySummaryToMatchUpdatableProperties(DailySummary expectedDailySummary) {
        assertDailySummaryAllUpdatablePropertiesEquals(expectedDailySummary, getPersistedDailySummary(expectedDailySummary));
    }
}
