package com.mycotech.backend.web.rest;

import static com.mycotech.backend.domain.BatchIssueAsserts.*;
import static com.mycotech.backend.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mycotech.backend.IntegrationTest;
import com.mycotech.backend.domain.BatchIssue;
import com.mycotech.backend.domain.Farm;
import com.mycotech.backend.domain.enumeration.IssueSeverity;
import com.mycotech.backend.domain.enumeration.IssueStatus;
import com.mycotech.backend.repository.BatchIssueRepository;
import com.mycotech.backend.repository.UserRepository;
import com.mycotech.backend.service.BatchIssueService;
import com.mycotech.backend.service.dto.BatchIssueDTO;
import com.mycotech.backend.service.mapper.BatchIssueMapper;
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
 * Integration tests for the {@link BatchIssueResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class BatchIssueResourceIT {

    private static final Instant DEFAULT_DETECTED_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_DETECTED_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String DEFAULT_TITLE = "AAAAAAAAAA";
    private static final String UPDATED_TITLE = "BBBBBBBBBB";

    private static final String DEFAULT_ISSUE_TYPE = "AAAAAAAAAA";
    private static final String UPDATED_ISSUE_TYPE = "BBBBBBBBBB";

    private static final IssueSeverity DEFAULT_SEVERITY = IssueSeverity.LOW;
    private static final IssueSeverity UPDATED_SEVERITY = IssueSeverity.MEDIUM;

    private static final IssueStatus DEFAULT_STATUS = IssueStatus.OPEN;
    private static final IssueStatus UPDATED_STATUS = IssueStatus.MONITORING;

    private static final String DEFAULT_NOTES = "AAAAAAAAAA";
    private static final String UPDATED_NOTES = "BBBBBBBBBB";

    private static final String DEFAULT_IMAGE_URL = "AAAAAAAAAA";
    private static final String UPDATED_IMAGE_URL = "BBBBBBBBBB";

    private static final Instant DEFAULT_RESOLVED_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_RESOLVED_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String ENTITY_API_URL = "/api/batch-issues";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private BatchIssueRepository batchIssueRepository;

    @Autowired
    private UserRepository userRepository;

    @Mock
    private BatchIssueRepository batchIssueRepositoryMock;

    @Autowired
    private BatchIssueMapper batchIssueMapper;

    @Mock
    private BatchIssueService batchIssueServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restBatchIssueMockMvc;

    private BatchIssue batchIssue;

    private BatchIssue insertedBatchIssue;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static BatchIssue createEntity(EntityManager em) {
        BatchIssue batchIssue = new BatchIssue()
            .detectedAt(DEFAULT_DETECTED_AT)
            .title(DEFAULT_TITLE)
            .issueType(DEFAULT_ISSUE_TYPE)
            .severity(DEFAULT_SEVERITY)
            .status(DEFAULT_STATUS)
            .notes(DEFAULT_NOTES)
            .imageUrl(DEFAULT_IMAGE_URL)
            .resolvedAt(DEFAULT_RESOLVED_AT);
        // Add required entity
        Farm farm;
        if (TestUtil.findAll(em, Farm.class).isEmpty()) {
            farm = FarmResourceIT.createEntity();
            em.persist(farm);
            em.flush();
        } else {
            farm = TestUtil.findAll(em, Farm.class).get(0);
        }
        batchIssue.setFarm(farm);
        return batchIssue;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static BatchIssue createUpdatedEntity(EntityManager em) {
        BatchIssue updatedBatchIssue = new BatchIssue()
            .detectedAt(UPDATED_DETECTED_AT)
            .title(UPDATED_TITLE)
            .issueType(UPDATED_ISSUE_TYPE)
            .severity(UPDATED_SEVERITY)
            .status(UPDATED_STATUS)
            .notes(UPDATED_NOTES)
            .imageUrl(UPDATED_IMAGE_URL)
            .resolvedAt(UPDATED_RESOLVED_AT);
        // Add required entity
        Farm farm;
        if (TestUtil.findAll(em, Farm.class).isEmpty()) {
            farm = FarmResourceIT.createUpdatedEntity();
            em.persist(farm);
            em.flush();
        } else {
            farm = TestUtil.findAll(em, Farm.class).get(0);
        }
        updatedBatchIssue.setFarm(farm);
        return updatedBatchIssue;
    }

    @BeforeEach
    void initTest() {
        batchIssue = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedBatchIssue != null) {
            batchIssueRepository.delete(insertedBatchIssue);
            insertedBatchIssue = null;
        }
    }

    @Test
    @Transactional
    void createBatchIssue() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the BatchIssue
        BatchIssueDTO batchIssueDTO = batchIssueMapper.toDto(batchIssue);
        var returnedBatchIssueDTO = om.readValue(
            restBatchIssueMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(batchIssueDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            BatchIssueDTO.class
        );

        // Validate the BatchIssue in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedBatchIssue = batchIssueMapper.toEntity(returnedBatchIssueDTO);
        assertBatchIssueUpdatableFieldsEquals(returnedBatchIssue, getPersistedBatchIssue(returnedBatchIssue));

        insertedBatchIssue = returnedBatchIssue;
    }

    @Test
    @Transactional
    void createBatchIssueWithExistingId() throws Exception {
        // Create the BatchIssue with an existing ID
        batchIssue.setId(1L);
        BatchIssueDTO batchIssueDTO = batchIssueMapper.toDto(batchIssue);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restBatchIssueMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(batchIssueDTO)))
            .andExpect(status().isBadRequest());

        // Validate the BatchIssue in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkDetectedAtIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        batchIssue.setDetectedAt(null);

        // Create the BatchIssue, which fails.
        BatchIssueDTO batchIssueDTO = batchIssueMapper.toDto(batchIssue);

        restBatchIssueMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(batchIssueDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkTitleIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        batchIssue.setTitle(null);

        // Create the BatchIssue, which fails.
        BatchIssueDTO batchIssueDTO = batchIssueMapper.toDto(batchIssue);

        restBatchIssueMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(batchIssueDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkSeverityIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        batchIssue.setSeverity(null);

        // Create the BatchIssue, which fails.
        BatchIssueDTO batchIssueDTO = batchIssueMapper.toDto(batchIssue);

        restBatchIssueMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(batchIssueDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkStatusIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        batchIssue.setStatus(null);

        // Create the BatchIssue, which fails.
        BatchIssueDTO batchIssueDTO = batchIssueMapper.toDto(batchIssue);

        restBatchIssueMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(batchIssueDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllBatchIssues() throws Exception {
        // Initialize the database
        insertedBatchIssue = batchIssueRepository.saveAndFlush(batchIssue);

        // Get all the batchIssueList
        restBatchIssueMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(batchIssue.getId().intValue())))
            .andExpect(jsonPath("$.[*].detectedAt").value(hasItem(DEFAULT_DETECTED_AT.toString())))
            .andExpect(jsonPath("$.[*].title").value(hasItem(DEFAULT_TITLE)))
            .andExpect(jsonPath("$.[*].issueType").value(hasItem(DEFAULT_ISSUE_TYPE)))
            .andExpect(jsonPath("$.[*].severity").value(hasItem(DEFAULT_SEVERITY.toString())))
            .andExpect(jsonPath("$.[*].status").value(hasItem(DEFAULT_STATUS.toString())))
            .andExpect(jsonPath("$.[*].notes").value(hasItem(DEFAULT_NOTES)))
            .andExpect(jsonPath("$.[*].imageUrl").value(hasItem(DEFAULT_IMAGE_URL)))
            .andExpect(jsonPath("$.[*].resolvedAt").value(hasItem(DEFAULT_RESOLVED_AT.toString())));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllBatchIssuesWithEagerRelationshipsIsEnabled() throws Exception {
        when(batchIssueServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restBatchIssueMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(batchIssueServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllBatchIssuesWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(batchIssueServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restBatchIssueMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(batchIssueRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getBatchIssue() throws Exception {
        // Initialize the database
        insertedBatchIssue = batchIssueRepository.saveAndFlush(batchIssue);

        // Get the batchIssue
        restBatchIssueMockMvc
            .perform(get(ENTITY_API_URL_ID, batchIssue.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(batchIssue.getId().intValue()))
            .andExpect(jsonPath("$.detectedAt").value(DEFAULT_DETECTED_AT.toString()))
            .andExpect(jsonPath("$.title").value(DEFAULT_TITLE))
            .andExpect(jsonPath("$.issueType").value(DEFAULT_ISSUE_TYPE))
            .andExpect(jsonPath("$.severity").value(DEFAULT_SEVERITY.toString()))
            .andExpect(jsonPath("$.status").value(DEFAULT_STATUS.toString()))
            .andExpect(jsonPath("$.notes").value(DEFAULT_NOTES))
            .andExpect(jsonPath("$.imageUrl").value(DEFAULT_IMAGE_URL))
            .andExpect(jsonPath("$.resolvedAt").value(DEFAULT_RESOLVED_AT.toString()));
    }

    @Test
    @Transactional
    void getNonExistingBatchIssue() throws Exception {
        // Get the batchIssue
        restBatchIssueMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingBatchIssue() throws Exception {
        // Initialize the database
        insertedBatchIssue = batchIssueRepository.saveAndFlush(batchIssue);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the batchIssue
        BatchIssue updatedBatchIssue = batchIssueRepository.findById(batchIssue.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedBatchIssue are not directly saved in db
        em.detach(updatedBatchIssue);
        updatedBatchIssue
            .detectedAt(UPDATED_DETECTED_AT)
            .title(UPDATED_TITLE)
            .issueType(UPDATED_ISSUE_TYPE)
            .severity(UPDATED_SEVERITY)
            .status(UPDATED_STATUS)
            .notes(UPDATED_NOTES)
            .imageUrl(UPDATED_IMAGE_URL)
            .resolvedAt(UPDATED_RESOLVED_AT);
        BatchIssueDTO batchIssueDTO = batchIssueMapper.toDto(updatedBatchIssue);

        restBatchIssueMockMvc
            .perform(
                put(ENTITY_API_URL_ID, batchIssueDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(batchIssueDTO))
            )
            .andExpect(status().isOk());

        // Validate the BatchIssue in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedBatchIssueToMatchAllProperties(updatedBatchIssue);
    }

    @Test
    @Transactional
    void putNonExistingBatchIssue() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        batchIssue.setId(longCount.incrementAndGet());

        // Create the BatchIssue
        BatchIssueDTO batchIssueDTO = batchIssueMapper.toDto(batchIssue);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restBatchIssueMockMvc
            .perform(
                put(ENTITY_API_URL_ID, batchIssueDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(batchIssueDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the BatchIssue in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchBatchIssue() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        batchIssue.setId(longCount.incrementAndGet());

        // Create the BatchIssue
        BatchIssueDTO batchIssueDTO = batchIssueMapper.toDto(batchIssue);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restBatchIssueMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(batchIssueDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the BatchIssue in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamBatchIssue() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        batchIssue.setId(longCount.incrementAndGet());

        // Create the BatchIssue
        BatchIssueDTO batchIssueDTO = batchIssueMapper.toDto(batchIssue);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restBatchIssueMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(batchIssueDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the BatchIssue in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateBatchIssueWithPatch() throws Exception {
        // Initialize the database
        insertedBatchIssue = batchIssueRepository.saveAndFlush(batchIssue);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the batchIssue using partial update
        BatchIssue partialUpdatedBatchIssue = new BatchIssue();
        partialUpdatedBatchIssue.setId(batchIssue.getId());

        restBatchIssueMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedBatchIssue.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedBatchIssue))
            )
            .andExpect(status().isOk());

        // Validate the BatchIssue in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertBatchIssueUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedBatchIssue, batchIssue),
            getPersistedBatchIssue(batchIssue)
        );
    }

    @Test
    @Transactional
    void fullUpdateBatchIssueWithPatch() throws Exception {
        // Initialize the database
        insertedBatchIssue = batchIssueRepository.saveAndFlush(batchIssue);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the batchIssue using partial update
        BatchIssue partialUpdatedBatchIssue = new BatchIssue();
        partialUpdatedBatchIssue.setId(batchIssue.getId());

        partialUpdatedBatchIssue
            .detectedAt(UPDATED_DETECTED_AT)
            .title(UPDATED_TITLE)
            .issueType(UPDATED_ISSUE_TYPE)
            .severity(UPDATED_SEVERITY)
            .status(UPDATED_STATUS)
            .notes(UPDATED_NOTES)
            .imageUrl(UPDATED_IMAGE_URL)
            .resolvedAt(UPDATED_RESOLVED_AT);

        restBatchIssueMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedBatchIssue.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedBatchIssue))
            )
            .andExpect(status().isOk());

        // Validate the BatchIssue in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertBatchIssueUpdatableFieldsEquals(partialUpdatedBatchIssue, getPersistedBatchIssue(partialUpdatedBatchIssue));
    }

    @Test
    @Transactional
    void patchNonExistingBatchIssue() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        batchIssue.setId(longCount.incrementAndGet());

        // Create the BatchIssue
        BatchIssueDTO batchIssueDTO = batchIssueMapper.toDto(batchIssue);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restBatchIssueMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, batchIssueDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(batchIssueDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the BatchIssue in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchBatchIssue() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        batchIssue.setId(longCount.incrementAndGet());

        // Create the BatchIssue
        BatchIssueDTO batchIssueDTO = batchIssueMapper.toDto(batchIssue);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restBatchIssueMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(batchIssueDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the BatchIssue in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamBatchIssue() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        batchIssue.setId(longCount.incrementAndGet());

        // Create the BatchIssue
        BatchIssueDTO batchIssueDTO = batchIssueMapper.toDto(batchIssue);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restBatchIssueMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(batchIssueDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the BatchIssue in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteBatchIssue() throws Exception {
        // Initialize the database
        insertedBatchIssue = batchIssueRepository.saveAndFlush(batchIssue);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the batchIssue
        restBatchIssueMockMvc
            .perform(delete(ENTITY_API_URL_ID, batchIssue.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return batchIssueRepository.count();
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

    protected BatchIssue getPersistedBatchIssue(BatchIssue batchIssue) {
        return batchIssueRepository.findById(batchIssue.getId()).orElseThrow();
    }

    protected void assertPersistedBatchIssueToMatchAllProperties(BatchIssue expectedBatchIssue) {
        assertBatchIssueAllPropertiesEquals(expectedBatchIssue, getPersistedBatchIssue(expectedBatchIssue));
    }

    protected void assertPersistedBatchIssueToMatchUpdatableProperties(BatchIssue expectedBatchIssue) {
        assertBatchIssueAllUpdatablePropertiesEquals(expectedBatchIssue, getPersistedBatchIssue(expectedBatchIssue));
    }
}
