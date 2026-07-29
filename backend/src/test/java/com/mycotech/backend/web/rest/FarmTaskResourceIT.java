package com.mycotech.backend.web.rest;

import static com.mycotech.backend.domain.FarmTaskAsserts.*;
import static com.mycotech.backend.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mycotech.backend.IntegrationTest;
import com.mycotech.backend.domain.Farm;
import com.mycotech.backend.domain.FarmTask;
import com.mycotech.backend.domain.enumeration.TaskPriority;
import com.mycotech.backend.domain.enumeration.TaskStatus;
import com.mycotech.backend.repository.FarmTaskRepository;
import com.mycotech.backend.repository.UserRepository;
import com.mycotech.backend.service.FarmTaskService;
import com.mycotech.backend.service.dto.FarmTaskDTO;
import com.mycotech.backend.service.mapper.FarmTaskMapper;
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
 * Integration tests for the {@link FarmTaskResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class FarmTaskResourceIT {

    private static final String DEFAULT_TITLE = "AAAAAAAAAA";
    private static final String UPDATED_TITLE = "BBBBBBBBBB";

    private static final String DEFAULT_DESCRIPTION = "AAAAAAAAAA";
    private static final String UPDATED_DESCRIPTION = "BBBBBBBBBB";

    private static final TaskPriority DEFAULT_PRIORITY = TaskPriority.LOW;
    private static final TaskPriority UPDATED_PRIORITY = TaskPriority.MEDIUM;

    private static final TaskStatus DEFAULT_STATUS = TaskStatus.TODO;
    private static final TaskStatus UPDATED_STATUS = TaskStatus.IN_PROGRESS;

    private static final Instant DEFAULT_DUE_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_DUE_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Instant DEFAULT_COMPLETED_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_COMPLETED_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Instant DEFAULT_CREATED_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_CREATED_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String ENTITY_API_URL = "/api/farm-tasks";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private FarmTaskRepository farmTaskRepository;

    @Autowired
    private UserRepository userRepository;

    @Mock
    private FarmTaskRepository farmTaskRepositoryMock;

    @Autowired
    private FarmTaskMapper farmTaskMapper;

    @Mock
    private FarmTaskService farmTaskServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restFarmTaskMockMvc;

    private FarmTask farmTask;

    private FarmTask insertedFarmTask;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static FarmTask createEntity(EntityManager em) {
        FarmTask farmTask = new FarmTask()
            .title(DEFAULT_TITLE)
            .description(DEFAULT_DESCRIPTION)
            .priority(DEFAULT_PRIORITY)
            .status(DEFAULT_STATUS)
            .dueAt(DEFAULT_DUE_AT)
            .completedAt(DEFAULT_COMPLETED_AT)
            .createdAt(DEFAULT_CREATED_AT);
        // Add required entity
        Farm farm;
        if (TestUtil.findAll(em, Farm.class).isEmpty()) {
            farm = FarmResourceIT.createEntity();
            em.persist(farm);
            em.flush();
        } else {
            farm = TestUtil.findAll(em, Farm.class).get(0);
        }
        farmTask.setFarm(farm);
        return farmTask;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static FarmTask createUpdatedEntity(EntityManager em) {
        FarmTask updatedFarmTask = new FarmTask()
            .title(UPDATED_TITLE)
            .description(UPDATED_DESCRIPTION)
            .priority(UPDATED_PRIORITY)
            .status(UPDATED_STATUS)
            .dueAt(UPDATED_DUE_AT)
            .completedAt(UPDATED_COMPLETED_AT)
            .createdAt(UPDATED_CREATED_AT);
        // Add required entity
        Farm farm;
        if (TestUtil.findAll(em, Farm.class).isEmpty()) {
            farm = FarmResourceIT.createUpdatedEntity();
            em.persist(farm);
            em.flush();
        } else {
            farm = TestUtil.findAll(em, Farm.class).get(0);
        }
        updatedFarmTask.setFarm(farm);
        return updatedFarmTask;
    }

    @BeforeEach
    void initTest() {
        farmTask = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedFarmTask != null) {
            farmTaskRepository.delete(insertedFarmTask);
            insertedFarmTask = null;
        }
    }

    @Test
    @Transactional
    void createFarmTask() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the FarmTask
        FarmTaskDTO farmTaskDTO = farmTaskMapper.toDto(farmTask);
        var returnedFarmTaskDTO = om.readValue(
            restFarmTaskMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(farmTaskDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            FarmTaskDTO.class
        );

        // Validate the FarmTask in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedFarmTask = farmTaskMapper.toEntity(returnedFarmTaskDTO);
        assertFarmTaskUpdatableFieldsEquals(returnedFarmTask, getPersistedFarmTask(returnedFarmTask));

        insertedFarmTask = returnedFarmTask;
    }

    @Test
    @Transactional
    void createFarmTaskWithExistingId() throws Exception {
        // Create the FarmTask with an existing ID
        farmTask.setId(1L);
        FarmTaskDTO farmTaskDTO = farmTaskMapper.toDto(farmTask);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restFarmTaskMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(farmTaskDTO)))
            .andExpect(status().isBadRequest());

        // Validate the FarmTask in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkTitleIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        farmTask.setTitle(null);

        // Create the FarmTask, which fails.
        FarmTaskDTO farmTaskDTO = farmTaskMapper.toDto(farmTask);

        restFarmTaskMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(farmTaskDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkPriorityIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        farmTask.setPriority(null);

        // Create the FarmTask, which fails.
        FarmTaskDTO farmTaskDTO = farmTaskMapper.toDto(farmTask);

        restFarmTaskMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(farmTaskDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkStatusIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        farmTask.setStatus(null);

        // Create the FarmTask, which fails.
        FarmTaskDTO farmTaskDTO = farmTaskMapper.toDto(farmTask);

        restFarmTaskMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(farmTaskDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkCreatedAtIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        farmTask.setCreatedAt(null);

        // Create the FarmTask, which fails.
        FarmTaskDTO farmTaskDTO = farmTaskMapper.toDto(farmTask);

        restFarmTaskMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(farmTaskDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllFarmTasks() throws Exception {
        // Initialize the database
        insertedFarmTask = farmTaskRepository.saveAndFlush(farmTask);

        // Get all the farmTaskList
        restFarmTaskMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(farmTask.getId().intValue())))
            .andExpect(jsonPath("$.[*].title").value(hasItem(DEFAULT_TITLE)))
            .andExpect(jsonPath("$.[*].description").value(hasItem(DEFAULT_DESCRIPTION)))
            .andExpect(jsonPath("$.[*].priority").value(hasItem(DEFAULT_PRIORITY.toString())))
            .andExpect(jsonPath("$.[*].status").value(hasItem(DEFAULT_STATUS.toString())))
            .andExpect(jsonPath("$.[*].dueAt").value(hasItem(DEFAULT_DUE_AT.toString())))
            .andExpect(jsonPath("$.[*].completedAt").value(hasItem(DEFAULT_COMPLETED_AT.toString())))
            .andExpect(jsonPath("$.[*].createdAt").value(hasItem(DEFAULT_CREATED_AT.toString())));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllFarmTasksWithEagerRelationshipsIsEnabled() throws Exception {
        when(farmTaskServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restFarmTaskMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(farmTaskServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllFarmTasksWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(farmTaskServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restFarmTaskMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(farmTaskRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getFarmTask() throws Exception {
        // Initialize the database
        insertedFarmTask = farmTaskRepository.saveAndFlush(farmTask);

        // Get the farmTask
        restFarmTaskMockMvc
            .perform(get(ENTITY_API_URL_ID, farmTask.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(farmTask.getId().intValue()))
            .andExpect(jsonPath("$.title").value(DEFAULT_TITLE))
            .andExpect(jsonPath("$.description").value(DEFAULT_DESCRIPTION))
            .andExpect(jsonPath("$.priority").value(DEFAULT_PRIORITY.toString()))
            .andExpect(jsonPath("$.status").value(DEFAULT_STATUS.toString()))
            .andExpect(jsonPath("$.dueAt").value(DEFAULT_DUE_AT.toString()))
            .andExpect(jsonPath("$.completedAt").value(DEFAULT_COMPLETED_AT.toString()))
            .andExpect(jsonPath("$.createdAt").value(DEFAULT_CREATED_AT.toString()));
    }

    @Test
    @Transactional
    void getNonExistingFarmTask() throws Exception {
        // Get the farmTask
        restFarmTaskMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingFarmTask() throws Exception {
        // Initialize the database
        insertedFarmTask = farmTaskRepository.saveAndFlush(farmTask);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the farmTask
        FarmTask updatedFarmTask = farmTaskRepository.findById(farmTask.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedFarmTask are not directly saved in db
        em.detach(updatedFarmTask);
        updatedFarmTask
            .title(UPDATED_TITLE)
            .description(UPDATED_DESCRIPTION)
            .priority(UPDATED_PRIORITY)
            .status(UPDATED_STATUS)
            .dueAt(UPDATED_DUE_AT)
            .completedAt(UPDATED_COMPLETED_AT)
            .createdAt(UPDATED_CREATED_AT);
        FarmTaskDTO farmTaskDTO = farmTaskMapper.toDto(updatedFarmTask);

        restFarmTaskMockMvc
            .perform(
                put(ENTITY_API_URL_ID, farmTaskDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(farmTaskDTO))
            )
            .andExpect(status().isOk());

        // Validate the FarmTask in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedFarmTaskToMatchAllProperties(updatedFarmTask);
    }

    @Test
    @Transactional
    void putNonExistingFarmTask() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        farmTask.setId(longCount.incrementAndGet());

        // Create the FarmTask
        FarmTaskDTO farmTaskDTO = farmTaskMapper.toDto(farmTask);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restFarmTaskMockMvc
            .perform(
                put(ENTITY_API_URL_ID, farmTaskDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(farmTaskDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the FarmTask in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchFarmTask() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        farmTask.setId(longCount.incrementAndGet());

        // Create the FarmTask
        FarmTaskDTO farmTaskDTO = farmTaskMapper.toDto(farmTask);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restFarmTaskMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(farmTaskDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the FarmTask in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamFarmTask() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        farmTask.setId(longCount.incrementAndGet());

        // Create the FarmTask
        FarmTaskDTO farmTaskDTO = farmTaskMapper.toDto(farmTask);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restFarmTaskMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(farmTaskDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the FarmTask in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateFarmTaskWithPatch() throws Exception {
        // Initialize the database
        insertedFarmTask = farmTaskRepository.saveAndFlush(farmTask);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the farmTask using partial update
        FarmTask partialUpdatedFarmTask = new FarmTask();
        partialUpdatedFarmTask.setId(farmTask.getId());

        partialUpdatedFarmTask.description(UPDATED_DESCRIPTION).status(UPDATED_STATUS).dueAt(UPDATED_DUE_AT);

        restFarmTaskMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedFarmTask.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedFarmTask))
            )
            .andExpect(status().isOk());

        // Validate the FarmTask in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertFarmTaskUpdatableFieldsEquals(createUpdateProxyForBean(partialUpdatedFarmTask, farmTask), getPersistedFarmTask(farmTask));
    }

    @Test
    @Transactional
    void fullUpdateFarmTaskWithPatch() throws Exception {
        // Initialize the database
        insertedFarmTask = farmTaskRepository.saveAndFlush(farmTask);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the farmTask using partial update
        FarmTask partialUpdatedFarmTask = new FarmTask();
        partialUpdatedFarmTask.setId(farmTask.getId());

        partialUpdatedFarmTask
            .title(UPDATED_TITLE)
            .description(UPDATED_DESCRIPTION)
            .priority(UPDATED_PRIORITY)
            .status(UPDATED_STATUS)
            .dueAt(UPDATED_DUE_AT)
            .completedAt(UPDATED_COMPLETED_AT)
            .createdAt(UPDATED_CREATED_AT);

        restFarmTaskMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedFarmTask.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedFarmTask))
            )
            .andExpect(status().isOk());

        // Validate the FarmTask in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertFarmTaskUpdatableFieldsEquals(partialUpdatedFarmTask, getPersistedFarmTask(partialUpdatedFarmTask));
    }

    @Test
    @Transactional
    void patchNonExistingFarmTask() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        farmTask.setId(longCount.incrementAndGet());

        // Create the FarmTask
        FarmTaskDTO farmTaskDTO = farmTaskMapper.toDto(farmTask);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restFarmTaskMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, farmTaskDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(farmTaskDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the FarmTask in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchFarmTask() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        farmTask.setId(longCount.incrementAndGet());

        // Create the FarmTask
        FarmTaskDTO farmTaskDTO = farmTaskMapper.toDto(farmTask);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restFarmTaskMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(farmTaskDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the FarmTask in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamFarmTask() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        farmTask.setId(longCount.incrementAndGet());

        // Create the FarmTask
        FarmTaskDTO farmTaskDTO = farmTaskMapper.toDto(farmTask);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restFarmTaskMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(farmTaskDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the FarmTask in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteFarmTask() throws Exception {
        // Initialize the database
        insertedFarmTask = farmTaskRepository.saveAndFlush(farmTask);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the farmTask
        restFarmTaskMockMvc
            .perform(delete(ENTITY_API_URL_ID, farmTask.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return farmTaskRepository.count();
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

    protected FarmTask getPersistedFarmTask(FarmTask farmTask) {
        return farmTaskRepository.findById(farmTask.getId()).orElseThrow();
    }

    protected void assertPersistedFarmTaskToMatchAllProperties(FarmTask expectedFarmTask) {
        assertFarmTaskAllPropertiesEquals(expectedFarmTask, getPersistedFarmTask(expectedFarmTask));
    }

    protected void assertPersistedFarmTaskToMatchUpdatableProperties(FarmTask expectedFarmTask) {
        assertFarmTaskAllUpdatablePropertiesEquals(expectedFarmTask, getPersistedFarmTask(expectedFarmTask));
    }
}
