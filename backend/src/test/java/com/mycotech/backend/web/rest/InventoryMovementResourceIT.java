package com.mycotech.backend.web.rest;

import static com.mycotech.backend.domain.InventoryMovementAsserts.*;
import static com.mycotech.backend.web.rest.TestUtil.createUpdateProxyForBean;
import static com.mycotech.backend.web.rest.TestUtil.sameNumber;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mycotech.backend.IntegrationTest;
import com.mycotech.backend.domain.Farm;
import com.mycotech.backend.domain.InventoryItem;
import com.mycotech.backend.domain.InventoryMovement;
import com.mycotech.backend.domain.enumeration.InventoryMovementType;
import com.mycotech.backend.repository.InventoryMovementRepository;
import com.mycotech.backend.repository.UserRepository;
import com.mycotech.backend.service.InventoryMovementService;
import com.mycotech.backend.service.dto.InventoryMovementDTO;
import com.mycotech.backend.service.mapper.InventoryMovementMapper;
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
 * Integration tests for the {@link InventoryMovementResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class InventoryMovementResourceIT {

    private static final InventoryMovementType DEFAULT_MOVEMENT_TYPE = InventoryMovementType.STOCK_IN;
    private static final InventoryMovementType UPDATED_MOVEMENT_TYPE = InventoryMovementType.STOCK_OUT;

    private static final BigDecimal DEFAULT_QUANTITY = new BigDecimal(0);
    private static final BigDecimal UPDATED_QUANTITY = new BigDecimal(1);

    private static final BigDecimal DEFAULT_UNIT_COST = new BigDecimal(0);
    private static final BigDecimal UPDATED_UNIT_COST = new BigDecimal(1);

    private static final String DEFAULT_REASON = "AAAAAAAAAA";
    private static final String UPDATED_REASON = "BBBBBBBBBB";

    private static final Instant DEFAULT_HAPPENED_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_HAPPENED_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String ENTITY_API_URL = "/api/inventory-movements";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private InventoryMovementRepository inventoryMovementRepository;

    @Autowired
    private UserRepository userRepository;

    @Mock
    private InventoryMovementRepository inventoryMovementRepositoryMock;

    @Autowired
    private InventoryMovementMapper inventoryMovementMapper;

    @Mock
    private InventoryMovementService inventoryMovementServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restInventoryMovementMockMvc;

    private InventoryMovement inventoryMovement;

    private InventoryMovement insertedInventoryMovement;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static InventoryMovement createEntity(EntityManager em) {
        InventoryMovement inventoryMovement = new InventoryMovement()
            .movementType(DEFAULT_MOVEMENT_TYPE)
            .quantity(DEFAULT_QUANTITY)
            .unitCost(DEFAULT_UNIT_COST)
            .reason(DEFAULT_REASON)
            .happenedAt(DEFAULT_HAPPENED_AT);
        // Add required entity
        Farm farm;
        if (TestUtil.findAll(em, Farm.class).isEmpty()) {
            farm = FarmResourceIT.createEntity();
            em.persist(farm);
            em.flush();
        } else {
            farm = TestUtil.findAll(em, Farm.class).get(0);
        }
        inventoryMovement.setFarm(farm);
        // Add required entity
        InventoryItem inventoryItem;
        if (TestUtil.findAll(em, InventoryItem.class).isEmpty()) {
            inventoryItem = InventoryItemResourceIT.createEntity(em);
            em.persist(inventoryItem);
            em.flush();
        } else {
            inventoryItem = TestUtil.findAll(em, InventoryItem.class).get(0);
        }
        inventoryMovement.setItem(inventoryItem);
        return inventoryMovement;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static InventoryMovement createUpdatedEntity(EntityManager em) {
        InventoryMovement updatedInventoryMovement = new InventoryMovement()
            .movementType(UPDATED_MOVEMENT_TYPE)
            .quantity(UPDATED_QUANTITY)
            .unitCost(UPDATED_UNIT_COST)
            .reason(UPDATED_REASON)
            .happenedAt(UPDATED_HAPPENED_AT);
        // Add required entity
        Farm farm;
        if (TestUtil.findAll(em, Farm.class).isEmpty()) {
            farm = FarmResourceIT.createUpdatedEntity();
            em.persist(farm);
            em.flush();
        } else {
            farm = TestUtil.findAll(em, Farm.class).get(0);
        }
        updatedInventoryMovement.setFarm(farm);
        // Add required entity
        InventoryItem inventoryItem;
        if (TestUtil.findAll(em, InventoryItem.class).isEmpty()) {
            inventoryItem = InventoryItemResourceIT.createUpdatedEntity(em);
            em.persist(inventoryItem);
            em.flush();
        } else {
            inventoryItem = TestUtil.findAll(em, InventoryItem.class).get(0);
        }
        updatedInventoryMovement.setItem(inventoryItem);
        return updatedInventoryMovement;
    }

    @BeforeEach
    void initTest() {
        inventoryMovement = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedInventoryMovement != null) {
            inventoryMovementRepository.delete(insertedInventoryMovement);
            insertedInventoryMovement = null;
        }
    }

    @Test
    @Transactional
    void createInventoryMovement() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the InventoryMovement
        InventoryMovementDTO inventoryMovementDTO = inventoryMovementMapper.toDto(inventoryMovement);
        var returnedInventoryMovementDTO = om.readValue(
            restInventoryMovementMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(inventoryMovementDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            InventoryMovementDTO.class
        );

        // Validate the InventoryMovement in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedInventoryMovement = inventoryMovementMapper.toEntity(returnedInventoryMovementDTO);
        assertInventoryMovementUpdatableFieldsEquals(returnedInventoryMovement, getPersistedInventoryMovement(returnedInventoryMovement));

        insertedInventoryMovement = returnedInventoryMovement;
    }

    @Test
    @Transactional
    void createInventoryMovementWithExistingId() throws Exception {
        // Create the InventoryMovement with an existing ID
        inventoryMovement.setId(1L);
        InventoryMovementDTO inventoryMovementDTO = inventoryMovementMapper.toDto(inventoryMovement);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restInventoryMovementMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(inventoryMovementDTO)))
            .andExpect(status().isBadRequest());

        // Validate the InventoryMovement in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkMovementTypeIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        inventoryMovement.setMovementType(null);

        // Create the InventoryMovement, which fails.
        InventoryMovementDTO inventoryMovementDTO = inventoryMovementMapper.toDto(inventoryMovement);

        restInventoryMovementMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(inventoryMovementDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkQuantityIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        inventoryMovement.setQuantity(null);

        // Create the InventoryMovement, which fails.
        InventoryMovementDTO inventoryMovementDTO = inventoryMovementMapper.toDto(inventoryMovement);

        restInventoryMovementMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(inventoryMovementDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkHappenedAtIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        inventoryMovement.setHappenedAt(null);

        // Create the InventoryMovement, which fails.
        InventoryMovementDTO inventoryMovementDTO = inventoryMovementMapper.toDto(inventoryMovement);

        restInventoryMovementMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(inventoryMovementDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllInventoryMovements() throws Exception {
        // Initialize the database
        insertedInventoryMovement = inventoryMovementRepository.saveAndFlush(inventoryMovement);

        // Get all the inventoryMovementList
        restInventoryMovementMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(inventoryMovement.getId().intValue())))
            .andExpect(jsonPath("$.[*].movementType").value(hasItem(DEFAULT_MOVEMENT_TYPE.toString())))
            .andExpect(jsonPath("$.[*].quantity").value(hasItem(sameNumber(DEFAULT_QUANTITY))))
            .andExpect(jsonPath("$.[*].unitCost").value(hasItem(sameNumber(DEFAULT_UNIT_COST))))
            .andExpect(jsonPath("$.[*].reason").value(hasItem(DEFAULT_REASON)))
            .andExpect(jsonPath("$.[*].happenedAt").value(hasItem(DEFAULT_HAPPENED_AT.toString())));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllInventoryMovementsWithEagerRelationshipsIsEnabled() throws Exception {
        when(inventoryMovementServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restInventoryMovementMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(inventoryMovementServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllInventoryMovementsWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(inventoryMovementServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restInventoryMovementMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(inventoryMovementRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getInventoryMovement() throws Exception {
        // Initialize the database
        insertedInventoryMovement = inventoryMovementRepository.saveAndFlush(inventoryMovement);

        // Get the inventoryMovement
        restInventoryMovementMockMvc
            .perform(get(ENTITY_API_URL_ID, inventoryMovement.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(inventoryMovement.getId().intValue()))
            .andExpect(jsonPath("$.movementType").value(DEFAULT_MOVEMENT_TYPE.toString()))
            .andExpect(jsonPath("$.quantity").value(sameNumber(DEFAULT_QUANTITY)))
            .andExpect(jsonPath("$.unitCost").value(sameNumber(DEFAULT_UNIT_COST)))
            .andExpect(jsonPath("$.reason").value(DEFAULT_REASON))
            .andExpect(jsonPath("$.happenedAt").value(DEFAULT_HAPPENED_AT.toString()));
    }

    @Test
    @Transactional
    void getNonExistingInventoryMovement() throws Exception {
        // Get the inventoryMovement
        restInventoryMovementMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingInventoryMovement() throws Exception {
        // Initialize the database
        insertedInventoryMovement = inventoryMovementRepository.saveAndFlush(inventoryMovement);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the inventoryMovement
        InventoryMovement updatedInventoryMovement = inventoryMovementRepository.findById(inventoryMovement.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedInventoryMovement are not directly saved in db
        em.detach(updatedInventoryMovement);
        updatedInventoryMovement
            .movementType(UPDATED_MOVEMENT_TYPE)
            .quantity(UPDATED_QUANTITY)
            .unitCost(UPDATED_UNIT_COST)
            .reason(UPDATED_REASON)
            .happenedAt(UPDATED_HAPPENED_AT);
        InventoryMovementDTO inventoryMovementDTO = inventoryMovementMapper.toDto(updatedInventoryMovement);

        restInventoryMovementMockMvc
            .perform(
                put(ENTITY_API_URL_ID, inventoryMovementDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(inventoryMovementDTO))
            )
            .andExpect(status().isOk());

        // Validate the InventoryMovement in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedInventoryMovementToMatchAllProperties(updatedInventoryMovement);
    }

    @Test
    @Transactional
    void putNonExistingInventoryMovement() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        inventoryMovement.setId(longCount.incrementAndGet());

        // Create the InventoryMovement
        InventoryMovementDTO inventoryMovementDTO = inventoryMovementMapper.toDto(inventoryMovement);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restInventoryMovementMockMvc
            .perform(
                put(ENTITY_API_URL_ID, inventoryMovementDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(inventoryMovementDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the InventoryMovement in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchInventoryMovement() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        inventoryMovement.setId(longCount.incrementAndGet());

        // Create the InventoryMovement
        InventoryMovementDTO inventoryMovementDTO = inventoryMovementMapper.toDto(inventoryMovement);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restInventoryMovementMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(inventoryMovementDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the InventoryMovement in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamInventoryMovement() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        inventoryMovement.setId(longCount.incrementAndGet());

        // Create the InventoryMovement
        InventoryMovementDTO inventoryMovementDTO = inventoryMovementMapper.toDto(inventoryMovement);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restInventoryMovementMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(inventoryMovementDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the InventoryMovement in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateInventoryMovementWithPatch() throws Exception {
        // Initialize the database
        insertedInventoryMovement = inventoryMovementRepository.saveAndFlush(inventoryMovement);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the inventoryMovement using partial update
        InventoryMovement partialUpdatedInventoryMovement = new InventoryMovement();
        partialUpdatedInventoryMovement.setId(inventoryMovement.getId());

        partialUpdatedInventoryMovement.movementType(UPDATED_MOVEMENT_TYPE).quantity(UPDATED_QUANTITY).happenedAt(UPDATED_HAPPENED_AT);

        restInventoryMovementMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedInventoryMovement.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedInventoryMovement))
            )
            .andExpect(status().isOk());

        // Validate the InventoryMovement in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertInventoryMovementUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedInventoryMovement, inventoryMovement),
            getPersistedInventoryMovement(inventoryMovement)
        );
    }

    @Test
    @Transactional
    void fullUpdateInventoryMovementWithPatch() throws Exception {
        // Initialize the database
        insertedInventoryMovement = inventoryMovementRepository.saveAndFlush(inventoryMovement);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the inventoryMovement using partial update
        InventoryMovement partialUpdatedInventoryMovement = new InventoryMovement();
        partialUpdatedInventoryMovement.setId(inventoryMovement.getId());

        partialUpdatedInventoryMovement
            .movementType(UPDATED_MOVEMENT_TYPE)
            .quantity(UPDATED_QUANTITY)
            .unitCost(UPDATED_UNIT_COST)
            .reason(UPDATED_REASON)
            .happenedAt(UPDATED_HAPPENED_AT);

        restInventoryMovementMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedInventoryMovement.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedInventoryMovement))
            )
            .andExpect(status().isOk());

        // Validate the InventoryMovement in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertInventoryMovementUpdatableFieldsEquals(
            partialUpdatedInventoryMovement,
            getPersistedInventoryMovement(partialUpdatedInventoryMovement)
        );
    }

    @Test
    @Transactional
    void patchNonExistingInventoryMovement() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        inventoryMovement.setId(longCount.incrementAndGet());

        // Create the InventoryMovement
        InventoryMovementDTO inventoryMovementDTO = inventoryMovementMapper.toDto(inventoryMovement);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restInventoryMovementMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, inventoryMovementDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(inventoryMovementDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the InventoryMovement in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchInventoryMovement() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        inventoryMovement.setId(longCount.incrementAndGet());

        // Create the InventoryMovement
        InventoryMovementDTO inventoryMovementDTO = inventoryMovementMapper.toDto(inventoryMovement);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restInventoryMovementMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(inventoryMovementDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the InventoryMovement in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamInventoryMovement() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        inventoryMovement.setId(longCount.incrementAndGet());

        // Create the InventoryMovement
        InventoryMovementDTO inventoryMovementDTO = inventoryMovementMapper.toDto(inventoryMovement);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restInventoryMovementMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(inventoryMovementDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the InventoryMovement in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteInventoryMovement() throws Exception {
        // Initialize the database
        insertedInventoryMovement = inventoryMovementRepository.saveAndFlush(inventoryMovement);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the inventoryMovement
        restInventoryMovementMockMvc
            .perform(delete(ENTITY_API_URL_ID, inventoryMovement.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return inventoryMovementRepository.count();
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

    protected InventoryMovement getPersistedInventoryMovement(InventoryMovement inventoryMovement) {
        return inventoryMovementRepository.findById(inventoryMovement.getId()).orElseThrow();
    }

    protected void assertPersistedInventoryMovementToMatchAllProperties(InventoryMovement expectedInventoryMovement) {
        assertInventoryMovementAllPropertiesEquals(expectedInventoryMovement, getPersistedInventoryMovement(expectedInventoryMovement));
    }

    protected void assertPersistedInventoryMovementToMatchUpdatableProperties(InventoryMovement expectedInventoryMovement) {
        assertInventoryMovementAllUpdatablePropertiesEquals(
            expectedInventoryMovement,
            getPersistedInventoryMovement(expectedInventoryMovement)
        );
    }
}
