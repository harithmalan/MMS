package com.mycotech.backend.web.rest;

import static com.mycotech.backend.domain.MushroomStrainAsserts.*;
import static com.mycotech.backend.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mycotech.backend.IntegrationTest;
import com.mycotech.backend.domain.MushroomStrain;
import com.mycotech.backend.repository.MushroomStrainRepository;
import com.mycotech.backend.service.MushroomStrainService;
import com.mycotech.backend.service.dto.MushroomStrainDTO;
import com.mycotech.backend.service.mapper.MushroomStrainMapper;
import jakarta.persistence.EntityManager;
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
 * Integration tests for the {@link MushroomStrainResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class MushroomStrainResourceIT {

    private static final String DEFAULT_NAME = "AAAAAAAAAA";
    private static final String UPDATED_NAME = "BBBBBBBBBB";

    private static final String DEFAULT_SPECIES = "AAAAAAAAAA";
    private static final String UPDATED_SPECIES = "BBBBBBBBBB";

    private static final String DEFAULT_SUPPLIER_NAME = "AAAAAAAAAA";
    private static final String UPDATED_SUPPLIER_NAME = "BBBBBBBBBB";

    private static final String DEFAULT_IDEAL_SUBSTRATE = "AAAAAAAAAA";
    private static final String UPDATED_IDEAL_SUBSTRATE = "BBBBBBBBBB";

    private static final Integer DEFAULT_EXPECTED_INCUBATION_DAYS = 0;
    private static final Integer UPDATED_EXPECTED_INCUBATION_DAYS = 1;

    private static final Integer DEFAULT_EXPECTED_FRUITING_DAYS = 0;
    private static final Integer UPDATED_EXPECTED_FRUITING_DAYS = 1;

    private static final String DEFAULT_NOTES = "AAAAAAAAAA";
    private static final String UPDATED_NOTES = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/mushroom-strains";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private MushroomStrainRepository mushroomStrainRepository;

    @Mock
    private MushroomStrainRepository mushroomStrainRepositoryMock;

    @Autowired
    private MushroomStrainMapper mushroomStrainMapper;

    @Mock
    private MushroomStrainService mushroomStrainServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restMushroomStrainMockMvc;

    private MushroomStrain mushroomStrain;

    private MushroomStrain insertedMushroomStrain;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static MushroomStrain createEntity() {
        return new MushroomStrain()
            .name(DEFAULT_NAME)
            .species(DEFAULT_SPECIES)
            .supplierName(DEFAULT_SUPPLIER_NAME)
            .idealSubstrate(DEFAULT_IDEAL_SUBSTRATE)
            .expectedIncubationDays(DEFAULT_EXPECTED_INCUBATION_DAYS)
            .expectedFruitingDays(DEFAULT_EXPECTED_FRUITING_DAYS)
            .notes(DEFAULT_NOTES);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static MushroomStrain createUpdatedEntity() {
        return new MushroomStrain()
            .name(UPDATED_NAME)
            .species(UPDATED_SPECIES)
            .supplierName(UPDATED_SUPPLIER_NAME)
            .idealSubstrate(UPDATED_IDEAL_SUBSTRATE)
            .expectedIncubationDays(UPDATED_EXPECTED_INCUBATION_DAYS)
            .expectedFruitingDays(UPDATED_EXPECTED_FRUITING_DAYS)
            .notes(UPDATED_NOTES);
    }

    @BeforeEach
    void initTest() {
        mushroomStrain = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedMushroomStrain != null) {
            mushroomStrainRepository.delete(insertedMushroomStrain);
            insertedMushroomStrain = null;
        }
    }

    @Test
    @Transactional
    void createMushroomStrain() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the MushroomStrain
        MushroomStrainDTO mushroomStrainDTO = mushroomStrainMapper.toDto(mushroomStrain);
        var returnedMushroomStrainDTO = om.readValue(
            restMushroomStrainMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(mushroomStrainDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            MushroomStrainDTO.class
        );

        // Validate the MushroomStrain in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedMushroomStrain = mushroomStrainMapper.toEntity(returnedMushroomStrainDTO);
        assertMushroomStrainUpdatableFieldsEquals(returnedMushroomStrain, getPersistedMushroomStrain(returnedMushroomStrain));

        insertedMushroomStrain = returnedMushroomStrain;
    }

    @Test
    @Transactional
    void createMushroomStrainWithExistingId() throws Exception {
        // Create the MushroomStrain with an existing ID
        mushroomStrain.setId(1L);
        MushroomStrainDTO mushroomStrainDTO = mushroomStrainMapper.toDto(mushroomStrain);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restMushroomStrainMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(mushroomStrainDTO)))
            .andExpect(status().isBadRequest());

        // Validate the MushroomStrain in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkNameIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        mushroomStrain.setName(null);

        // Create the MushroomStrain, which fails.
        MushroomStrainDTO mushroomStrainDTO = mushroomStrainMapper.toDto(mushroomStrain);

        restMushroomStrainMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(mushroomStrainDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllMushroomStrains() throws Exception {
        // Initialize the database
        insertedMushroomStrain = mushroomStrainRepository.saveAndFlush(mushroomStrain);

        // Get all the mushroomStrainList
        restMushroomStrainMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(mushroomStrain.getId().intValue())))
            .andExpect(jsonPath("$.[*].name").value(hasItem(DEFAULT_NAME)))
            .andExpect(jsonPath("$.[*].species").value(hasItem(DEFAULT_SPECIES)))
            .andExpect(jsonPath("$.[*].supplierName").value(hasItem(DEFAULT_SUPPLIER_NAME)))
            .andExpect(jsonPath("$.[*].idealSubstrate").value(hasItem(DEFAULT_IDEAL_SUBSTRATE)))
            .andExpect(jsonPath("$.[*].expectedIncubationDays").value(hasItem(DEFAULT_EXPECTED_INCUBATION_DAYS)))
            .andExpect(jsonPath("$.[*].expectedFruitingDays").value(hasItem(DEFAULT_EXPECTED_FRUITING_DAYS)))
            .andExpect(jsonPath("$.[*].notes").value(hasItem(DEFAULT_NOTES)));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllMushroomStrainsWithEagerRelationshipsIsEnabled() throws Exception {
        when(mushroomStrainServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restMushroomStrainMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(mushroomStrainServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllMushroomStrainsWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(mushroomStrainServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restMushroomStrainMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(mushroomStrainRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getMushroomStrain() throws Exception {
        // Initialize the database
        insertedMushroomStrain = mushroomStrainRepository.saveAndFlush(mushroomStrain);

        // Get the mushroomStrain
        restMushroomStrainMockMvc
            .perform(get(ENTITY_API_URL_ID, mushroomStrain.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(mushroomStrain.getId().intValue()))
            .andExpect(jsonPath("$.name").value(DEFAULT_NAME))
            .andExpect(jsonPath("$.species").value(DEFAULT_SPECIES))
            .andExpect(jsonPath("$.supplierName").value(DEFAULT_SUPPLIER_NAME))
            .andExpect(jsonPath("$.idealSubstrate").value(DEFAULT_IDEAL_SUBSTRATE))
            .andExpect(jsonPath("$.expectedIncubationDays").value(DEFAULT_EXPECTED_INCUBATION_DAYS))
            .andExpect(jsonPath("$.expectedFruitingDays").value(DEFAULT_EXPECTED_FRUITING_DAYS))
            .andExpect(jsonPath("$.notes").value(DEFAULT_NOTES));
    }

    @Test
    @Transactional
    void getNonExistingMushroomStrain() throws Exception {
        // Get the mushroomStrain
        restMushroomStrainMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingMushroomStrain() throws Exception {
        // Initialize the database
        insertedMushroomStrain = mushroomStrainRepository.saveAndFlush(mushroomStrain);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the mushroomStrain
        MushroomStrain updatedMushroomStrain = mushroomStrainRepository.findById(mushroomStrain.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedMushroomStrain are not directly saved in db
        em.detach(updatedMushroomStrain);
        updatedMushroomStrain
            .name(UPDATED_NAME)
            .species(UPDATED_SPECIES)
            .supplierName(UPDATED_SUPPLIER_NAME)
            .idealSubstrate(UPDATED_IDEAL_SUBSTRATE)
            .expectedIncubationDays(UPDATED_EXPECTED_INCUBATION_DAYS)
            .expectedFruitingDays(UPDATED_EXPECTED_FRUITING_DAYS)
            .notes(UPDATED_NOTES);
        MushroomStrainDTO mushroomStrainDTO = mushroomStrainMapper.toDto(updatedMushroomStrain);

        restMushroomStrainMockMvc
            .perform(
                put(ENTITY_API_URL_ID, mushroomStrainDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(mushroomStrainDTO))
            )
            .andExpect(status().isOk());

        // Validate the MushroomStrain in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedMushroomStrainToMatchAllProperties(updatedMushroomStrain);
    }

    @Test
    @Transactional
    void putNonExistingMushroomStrain() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        mushroomStrain.setId(longCount.incrementAndGet());

        // Create the MushroomStrain
        MushroomStrainDTO mushroomStrainDTO = mushroomStrainMapper.toDto(mushroomStrain);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restMushroomStrainMockMvc
            .perform(
                put(ENTITY_API_URL_ID, mushroomStrainDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(mushroomStrainDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the MushroomStrain in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchMushroomStrain() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        mushroomStrain.setId(longCount.incrementAndGet());

        // Create the MushroomStrain
        MushroomStrainDTO mushroomStrainDTO = mushroomStrainMapper.toDto(mushroomStrain);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restMushroomStrainMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(mushroomStrainDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the MushroomStrain in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamMushroomStrain() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        mushroomStrain.setId(longCount.incrementAndGet());

        // Create the MushroomStrain
        MushroomStrainDTO mushroomStrainDTO = mushroomStrainMapper.toDto(mushroomStrain);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restMushroomStrainMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(mushroomStrainDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the MushroomStrain in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateMushroomStrainWithPatch() throws Exception {
        // Initialize the database
        insertedMushroomStrain = mushroomStrainRepository.saveAndFlush(mushroomStrain);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the mushroomStrain using partial update
        MushroomStrain partialUpdatedMushroomStrain = new MushroomStrain();
        partialUpdatedMushroomStrain.setId(mushroomStrain.getId());

        partialUpdatedMushroomStrain.name(UPDATED_NAME).species(UPDATED_SPECIES);

        restMushroomStrainMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedMushroomStrain.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedMushroomStrain))
            )
            .andExpect(status().isOk());

        // Validate the MushroomStrain in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertMushroomStrainUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedMushroomStrain, mushroomStrain),
            getPersistedMushroomStrain(mushroomStrain)
        );
    }

    @Test
    @Transactional
    void fullUpdateMushroomStrainWithPatch() throws Exception {
        // Initialize the database
        insertedMushroomStrain = mushroomStrainRepository.saveAndFlush(mushroomStrain);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the mushroomStrain using partial update
        MushroomStrain partialUpdatedMushroomStrain = new MushroomStrain();
        partialUpdatedMushroomStrain.setId(mushroomStrain.getId());

        partialUpdatedMushroomStrain
            .name(UPDATED_NAME)
            .species(UPDATED_SPECIES)
            .supplierName(UPDATED_SUPPLIER_NAME)
            .idealSubstrate(UPDATED_IDEAL_SUBSTRATE)
            .expectedIncubationDays(UPDATED_EXPECTED_INCUBATION_DAYS)
            .expectedFruitingDays(UPDATED_EXPECTED_FRUITING_DAYS)
            .notes(UPDATED_NOTES);

        restMushroomStrainMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedMushroomStrain.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedMushroomStrain))
            )
            .andExpect(status().isOk());

        // Validate the MushroomStrain in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertMushroomStrainUpdatableFieldsEquals(partialUpdatedMushroomStrain, getPersistedMushroomStrain(partialUpdatedMushroomStrain));
    }

    @Test
    @Transactional
    void patchNonExistingMushroomStrain() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        mushroomStrain.setId(longCount.incrementAndGet());

        // Create the MushroomStrain
        MushroomStrainDTO mushroomStrainDTO = mushroomStrainMapper.toDto(mushroomStrain);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restMushroomStrainMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, mushroomStrainDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(mushroomStrainDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the MushroomStrain in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchMushroomStrain() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        mushroomStrain.setId(longCount.incrementAndGet());

        // Create the MushroomStrain
        MushroomStrainDTO mushroomStrainDTO = mushroomStrainMapper.toDto(mushroomStrain);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restMushroomStrainMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(mushroomStrainDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the MushroomStrain in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamMushroomStrain() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        mushroomStrain.setId(longCount.incrementAndGet());

        // Create the MushroomStrain
        MushroomStrainDTO mushroomStrainDTO = mushroomStrainMapper.toDto(mushroomStrain);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restMushroomStrainMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(mushroomStrainDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the MushroomStrain in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteMushroomStrain() throws Exception {
        // Initialize the database
        insertedMushroomStrain = mushroomStrainRepository.saveAndFlush(mushroomStrain);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the mushroomStrain
        restMushroomStrainMockMvc
            .perform(delete(ENTITY_API_URL_ID, mushroomStrain.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return mushroomStrainRepository.count();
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

    protected MushroomStrain getPersistedMushroomStrain(MushroomStrain mushroomStrain) {
        return mushroomStrainRepository.findById(mushroomStrain.getId()).orElseThrow();
    }

    protected void assertPersistedMushroomStrainToMatchAllProperties(MushroomStrain expectedMushroomStrain) {
        assertMushroomStrainAllPropertiesEquals(expectedMushroomStrain, getPersistedMushroomStrain(expectedMushroomStrain));
    }

    protected void assertPersistedMushroomStrainToMatchUpdatableProperties(MushroomStrain expectedMushroomStrain) {
        assertMushroomStrainAllUpdatablePropertiesEquals(expectedMushroomStrain, getPersistedMushroomStrain(expectedMushroomStrain));
    }
}
