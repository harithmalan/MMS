package com.mycotech.backend.web.rest;

import static com.mycotech.backend.domain.DatasetFileAsserts.*;
import static com.mycotech.backend.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mycotech.backend.IntegrationTest;
import com.mycotech.backend.domain.DatasetFile;
import com.mycotech.backend.domain.Farm;
import com.mycotech.backend.domain.enumeration.DatasetType;
import com.mycotech.backend.domain.enumeration.ImportStatus;
import com.mycotech.backend.repository.DatasetFileRepository;
import com.mycotech.backend.repository.UserRepository;
import com.mycotech.backend.service.DatasetFileService;
import com.mycotech.backend.service.dto.DatasetFileDTO;
import com.mycotech.backend.service.mapper.DatasetFileMapper;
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
 * Integration tests for the {@link DatasetFileResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class DatasetFileResourceIT {

    private static final String DEFAULT_FILE_NAME = "AAAAAAAAAA";
    private static final String UPDATED_FILE_NAME = "BBBBBBBBBB";

    private static final String DEFAULT_STORAGE_PATH = "AAAAAAAAAA";
    private static final String UPDATED_STORAGE_PATH = "BBBBBBBBBB";

    private static final String DEFAULT_CONTENT_TYPE = "AAAAAAAAAA";
    private static final String UPDATED_CONTENT_TYPE = "BBBBBBBBBB";

    private static final DatasetType DEFAULT_DATASET_TYPE = DatasetType.CULTIVATION;
    private static final DatasetType UPDATED_DATASET_TYPE = DatasetType.HARVEST;

    private static final ImportStatus DEFAULT_STATUS = ImportStatus.UPLOADED;
    private static final ImportStatus UPDATED_STATUS = ImportStatus.VALIDATING;

    private static final Long DEFAULT_ROW_COUNT = 0L;
    private static final Long UPDATED_ROW_COUNT = 1L;

    private static final Instant DEFAULT_UPLOADED_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_UPLOADED_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Instant DEFAULT_IMPORTED_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_IMPORTED_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String DEFAULT_ERROR_SUMMARY = "AAAAAAAAAA";
    private static final String UPDATED_ERROR_SUMMARY = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/dataset-files";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private DatasetFileRepository datasetFileRepository;

    @Autowired
    private UserRepository userRepository;

    @Mock
    private DatasetFileRepository datasetFileRepositoryMock;

    @Autowired
    private DatasetFileMapper datasetFileMapper;

    @Mock
    private DatasetFileService datasetFileServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restDatasetFileMockMvc;

    private DatasetFile datasetFile;

    private DatasetFile insertedDatasetFile;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static DatasetFile createEntity(EntityManager em) {
        DatasetFile datasetFile = new DatasetFile()
            .fileName(DEFAULT_FILE_NAME)
            .storagePath(DEFAULT_STORAGE_PATH)
            .contentType(DEFAULT_CONTENT_TYPE)
            .datasetType(DEFAULT_DATASET_TYPE)
            .status(DEFAULT_STATUS)
            .rowCount(DEFAULT_ROW_COUNT)
            .uploadedAt(DEFAULT_UPLOADED_AT)
            .importedAt(DEFAULT_IMPORTED_AT)
            .errorSummary(DEFAULT_ERROR_SUMMARY);
        // Add required entity
        Farm farm;
        if (TestUtil.findAll(em, Farm.class).isEmpty()) {
            farm = FarmResourceIT.createEntity();
            em.persist(farm);
            em.flush();
        } else {
            farm = TestUtil.findAll(em, Farm.class).get(0);
        }
        datasetFile.setFarm(farm);
        return datasetFile;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static DatasetFile createUpdatedEntity(EntityManager em) {
        DatasetFile updatedDatasetFile = new DatasetFile()
            .fileName(UPDATED_FILE_NAME)
            .storagePath(UPDATED_STORAGE_PATH)
            .contentType(UPDATED_CONTENT_TYPE)
            .datasetType(UPDATED_DATASET_TYPE)
            .status(UPDATED_STATUS)
            .rowCount(UPDATED_ROW_COUNT)
            .uploadedAt(UPDATED_UPLOADED_AT)
            .importedAt(UPDATED_IMPORTED_AT)
            .errorSummary(UPDATED_ERROR_SUMMARY);
        // Add required entity
        Farm farm;
        if (TestUtil.findAll(em, Farm.class).isEmpty()) {
            farm = FarmResourceIT.createUpdatedEntity();
            em.persist(farm);
            em.flush();
        } else {
            farm = TestUtil.findAll(em, Farm.class).get(0);
        }
        updatedDatasetFile.setFarm(farm);
        return updatedDatasetFile;
    }

    @BeforeEach
    void initTest() {
        datasetFile = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedDatasetFile != null) {
            datasetFileRepository.delete(insertedDatasetFile);
            insertedDatasetFile = null;
        }
    }

    @Test
    @Transactional
    void createDatasetFile() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the DatasetFile
        DatasetFileDTO datasetFileDTO = datasetFileMapper.toDto(datasetFile);
        var returnedDatasetFileDTO = om.readValue(
            restDatasetFileMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(datasetFileDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            DatasetFileDTO.class
        );

        // Validate the DatasetFile in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedDatasetFile = datasetFileMapper.toEntity(returnedDatasetFileDTO);
        assertDatasetFileUpdatableFieldsEquals(returnedDatasetFile, getPersistedDatasetFile(returnedDatasetFile));

        insertedDatasetFile = returnedDatasetFile;
    }

    @Test
    @Transactional
    void createDatasetFileWithExistingId() throws Exception {
        // Create the DatasetFile with an existing ID
        datasetFile.setId(1L);
        DatasetFileDTO datasetFileDTO = datasetFileMapper.toDto(datasetFile);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restDatasetFileMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(datasetFileDTO)))
            .andExpect(status().isBadRequest());

        // Validate the DatasetFile in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkFileNameIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        datasetFile.setFileName(null);

        // Create the DatasetFile, which fails.
        DatasetFileDTO datasetFileDTO = datasetFileMapper.toDto(datasetFile);

        restDatasetFileMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(datasetFileDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkStoragePathIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        datasetFile.setStoragePath(null);

        // Create the DatasetFile, which fails.
        DatasetFileDTO datasetFileDTO = datasetFileMapper.toDto(datasetFile);

        restDatasetFileMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(datasetFileDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkDatasetTypeIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        datasetFile.setDatasetType(null);

        // Create the DatasetFile, which fails.
        DatasetFileDTO datasetFileDTO = datasetFileMapper.toDto(datasetFile);

        restDatasetFileMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(datasetFileDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkStatusIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        datasetFile.setStatus(null);

        // Create the DatasetFile, which fails.
        DatasetFileDTO datasetFileDTO = datasetFileMapper.toDto(datasetFile);

        restDatasetFileMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(datasetFileDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkUploadedAtIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        datasetFile.setUploadedAt(null);

        // Create the DatasetFile, which fails.
        DatasetFileDTO datasetFileDTO = datasetFileMapper.toDto(datasetFile);

        restDatasetFileMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(datasetFileDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllDatasetFiles() throws Exception {
        // Initialize the database
        insertedDatasetFile = datasetFileRepository.saveAndFlush(datasetFile);

        // Get all the datasetFileList
        restDatasetFileMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(datasetFile.getId().intValue())))
            .andExpect(jsonPath("$.[*].fileName").value(hasItem(DEFAULT_FILE_NAME)))
            .andExpect(jsonPath("$.[*].storagePath").value(hasItem(DEFAULT_STORAGE_PATH)))
            .andExpect(jsonPath("$.[*].contentType").value(hasItem(DEFAULT_CONTENT_TYPE)))
            .andExpect(jsonPath("$.[*].datasetType").value(hasItem(DEFAULT_DATASET_TYPE.toString())))
            .andExpect(jsonPath("$.[*].status").value(hasItem(DEFAULT_STATUS.toString())))
            .andExpect(jsonPath("$.[*].rowCount").value(hasItem(DEFAULT_ROW_COUNT.intValue())))
            .andExpect(jsonPath("$.[*].uploadedAt").value(hasItem(DEFAULT_UPLOADED_AT.toString())))
            .andExpect(jsonPath("$.[*].importedAt").value(hasItem(DEFAULT_IMPORTED_AT.toString())))
            .andExpect(jsonPath("$.[*].errorSummary").value(hasItem(DEFAULT_ERROR_SUMMARY)));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllDatasetFilesWithEagerRelationshipsIsEnabled() throws Exception {
        when(datasetFileServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restDatasetFileMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(datasetFileServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllDatasetFilesWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(datasetFileServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restDatasetFileMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(datasetFileRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getDatasetFile() throws Exception {
        // Initialize the database
        insertedDatasetFile = datasetFileRepository.saveAndFlush(datasetFile);

        // Get the datasetFile
        restDatasetFileMockMvc
            .perform(get(ENTITY_API_URL_ID, datasetFile.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(datasetFile.getId().intValue()))
            .andExpect(jsonPath("$.fileName").value(DEFAULT_FILE_NAME))
            .andExpect(jsonPath("$.storagePath").value(DEFAULT_STORAGE_PATH))
            .andExpect(jsonPath("$.contentType").value(DEFAULT_CONTENT_TYPE))
            .andExpect(jsonPath("$.datasetType").value(DEFAULT_DATASET_TYPE.toString()))
            .andExpect(jsonPath("$.status").value(DEFAULT_STATUS.toString()))
            .andExpect(jsonPath("$.rowCount").value(DEFAULT_ROW_COUNT.intValue()))
            .andExpect(jsonPath("$.uploadedAt").value(DEFAULT_UPLOADED_AT.toString()))
            .andExpect(jsonPath("$.importedAt").value(DEFAULT_IMPORTED_AT.toString()))
            .andExpect(jsonPath("$.errorSummary").value(DEFAULT_ERROR_SUMMARY));
    }

    @Test
    @Transactional
    void getNonExistingDatasetFile() throws Exception {
        // Get the datasetFile
        restDatasetFileMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingDatasetFile() throws Exception {
        // Initialize the database
        insertedDatasetFile = datasetFileRepository.saveAndFlush(datasetFile);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the datasetFile
        DatasetFile updatedDatasetFile = datasetFileRepository.findById(datasetFile.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedDatasetFile are not directly saved in db
        em.detach(updatedDatasetFile);
        updatedDatasetFile
            .fileName(UPDATED_FILE_NAME)
            .storagePath(UPDATED_STORAGE_PATH)
            .contentType(UPDATED_CONTENT_TYPE)
            .datasetType(UPDATED_DATASET_TYPE)
            .status(UPDATED_STATUS)
            .rowCount(UPDATED_ROW_COUNT)
            .uploadedAt(UPDATED_UPLOADED_AT)
            .importedAt(UPDATED_IMPORTED_AT)
            .errorSummary(UPDATED_ERROR_SUMMARY);
        DatasetFileDTO datasetFileDTO = datasetFileMapper.toDto(updatedDatasetFile);

        restDatasetFileMockMvc
            .perform(
                put(ENTITY_API_URL_ID, datasetFileDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(datasetFileDTO))
            )
            .andExpect(status().isOk());

        // Validate the DatasetFile in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedDatasetFileToMatchAllProperties(updatedDatasetFile);
    }

    @Test
    @Transactional
    void putNonExistingDatasetFile() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        datasetFile.setId(longCount.incrementAndGet());

        // Create the DatasetFile
        DatasetFileDTO datasetFileDTO = datasetFileMapper.toDto(datasetFile);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restDatasetFileMockMvc
            .perform(
                put(ENTITY_API_URL_ID, datasetFileDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(datasetFileDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the DatasetFile in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchDatasetFile() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        datasetFile.setId(longCount.incrementAndGet());

        // Create the DatasetFile
        DatasetFileDTO datasetFileDTO = datasetFileMapper.toDto(datasetFile);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restDatasetFileMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(datasetFileDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the DatasetFile in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamDatasetFile() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        datasetFile.setId(longCount.incrementAndGet());

        // Create the DatasetFile
        DatasetFileDTO datasetFileDTO = datasetFileMapper.toDto(datasetFile);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restDatasetFileMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(datasetFileDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the DatasetFile in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateDatasetFileWithPatch() throws Exception {
        // Initialize the database
        insertedDatasetFile = datasetFileRepository.saveAndFlush(datasetFile);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the datasetFile using partial update
        DatasetFile partialUpdatedDatasetFile = new DatasetFile();
        partialUpdatedDatasetFile.setId(datasetFile.getId());

        partialUpdatedDatasetFile
            .contentType(UPDATED_CONTENT_TYPE)
            .datasetType(UPDATED_DATASET_TYPE)
            .status(UPDATED_STATUS)
            .uploadedAt(UPDATED_UPLOADED_AT)
            .importedAt(UPDATED_IMPORTED_AT);

        restDatasetFileMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedDatasetFile.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedDatasetFile))
            )
            .andExpect(status().isOk());

        // Validate the DatasetFile in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertDatasetFileUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedDatasetFile, datasetFile),
            getPersistedDatasetFile(datasetFile)
        );
    }

    @Test
    @Transactional
    void fullUpdateDatasetFileWithPatch() throws Exception {
        // Initialize the database
        insertedDatasetFile = datasetFileRepository.saveAndFlush(datasetFile);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the datasetFile using partial update
        DatasetFile partialUpdatedDatasetFile = new DatasetFile();
        partialUpdatedDatasetFile.setId(datasetFile.getId());

        partialUpdatedDatasetFile
            .fileName(UPDATED_FILE_NAME)
            .storagePath(UPDATED_STORAGE_PATH)
            .contentType(UPDATED_CONTENT_TYPE)
            .datasetType(UPDATED_DATASET_TYPE)
            .status(UPDATED_STATUS)
            .rowCount(UPDATED_ROW_COUNT)
            .uploadedAt(UPDATED_UPLOADED_AT)
            .importedAt(UPDATED_IMPORTED_AT)
            .errorSummary(UPDATED_ERROR_SUMMARY);

        restDatasetFileMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedDatasetFile.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedDatasetFile))
            )
            .andExpect(status().isOk());

        // Validate the DatasetFile in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertDatasetFileUpdatableFieldsEquals(partialUpdatedDatasetFile, getPersistedDatasetFile(partialUpdatedDatasetFile));
    }

    @Test
    @Transactional
    void patchNonExistingDatasetFile() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        datasetFile.setId(longCount.incrementAndGet());

        // Create the DatasetFile
        DatasetFileDTO datasetFileDTO = datasetFileMapper.toDto(datasetFile);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restDatasetFileMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, datasetFileDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(datasetFileDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the DatasetFile in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchDatasetFile() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        datasetFile.setId(longCount.incrementAndGet());

        // Create the DatasetFile
        DatasetFileDTO datasetFileDTO = datasetFileMapper.toDto(datasetFile);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restDatasetFileMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(datasetFileDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the DatasetFile in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamDatasetFile() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        datasetFile.setId(longCount.incrementAndGet());

        // Create the DatasetFile
        DatasetFileDTO datasetFileDTO = datasetFileMapper.toDto(datasetFile);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restDatasetFileMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(datasetFileDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the DatasetFile in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteDatasetFile() throws Exception {
        // Initialize the database
        insertedDatasetFile = datasetFileRepository.saveAndFlush(datasetFile);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the datasetFile
        restDatasetFileMockMvc
            .perform(delete(ENTITY_API_URL_ID, datasetFile.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return datasetFileRepository.count();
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

    protected DatasetFile getPersistedDatasetFile(DatasetFile datasetFile) {
        return datasetFileRepository.findById(datasetFile.getId()).orElseThrow();
    }

    protected void assertPersistedDatasetFileToMatchAllProperties(DatasetFile expectedDatasetFile) {
        assertDatasetFileAllPropertiesEquals(expectedDatasetFile, getPersistedDatasetFile(expectedDatasetFile));
    }

    protected void assertPersistedDatasetFileToMatchUpdatableProperties(DatasetFile expectedDatasetFile) {
        assertDatasetFileAllUpdatablePropertiesEquals(expectedDatasetFile, getPersistedDatasetFile(expectedDatasetFile));
    }
}
