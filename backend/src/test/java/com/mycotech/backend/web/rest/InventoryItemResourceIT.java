package com.mycotech.backend.web.rest;

import static com.mycotech.backend.domain.InventoryItemAsserts.*;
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
import com.mycotech.backend.domain.enumeration.InventoryCategory;
import com.mycotech.backend.repository.InventoryItemRepository;
import com.mycotech.backend.service.InventoryItemService;
import com.mycotech.backend.service.dto.InventoryItemDTO;
import com.mycotech.backend.service.mapper.InventoryItemMapper;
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
 * Integration tests for the {@link InventoryItemResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class InventoryItemResourceIT {

    private static final String DEFAULT_NAME = "AAAAAAAAAA";
    private static final String UPDATED_NAME = "BBBBBBBBBB";

    private static final String DEFAULT_SKU = "AAAAAAAAAA";
    private static final String UPDATED_SKU = "BBBBBBBBBB";

    private static final InventoryCategory DEFAULT_CATEGORY = InventoryCategory.SUBSTRATE;
    private static final InventoryCategory UPDATED_CATEGORY = InventoryCategory.SPAWN;

    private static final String DEFAULT_UNIT = "AAAAAAAAAA";
    private static final String UPDATED_UNIT = "BBBBBBBBBB";

    private static final BigDecimal DEFAULT_QUANTITY_ON_HAND = new BigDecimal(0);
    private static final BigDecimal UPDATED_QUANTITY_ON_HAND = new BigDecimal(1);

    private static final BigDecimal DEFAULT_REORDER_LEVEL = new BigDecimal(0);
    private static final BigDecimal UPDATED_REORDER_LEVEL = new BigDecimal(1);

    private static final String DEFAULT_STORAGE_LOCATION = "AAAAAAAAAA";
    private static final String UPDATED_STORAGE_LOCATION = "BBBBBBBBBB";

    private static final LocalDate DEFAULT_EXPIRY_DATE = LocalDate.ofEpochDay(0L);
    private static final LocalDate UPDATED_EXPIRY_DATE = LocalDate.now(ZoneId.systemDefault());

    private static final Boolean DEFAULT_ACTIVE = false;
    private static final Boolean UPDATED_ACTIVE = true;

    private static final String ENTITY_API_URL = "/api/inventory-items";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private InventoryItemRepository inventoryItemRepository;

    @Mock
    private InventoryItemRepository inventoryItemRepositoryMock;

    @Autowired
    private InventoryItemMapper inventoryItemMapper;

    @Mock
    private InventoryItemService inventoryItemServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restInventoryItemMockMvc;

    private InventoryItem inventoryItem;

    private InventoryItem insertedInventoryItem;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static InventoryItem createEntity(EntityManager em) {
        InventoryItem inventoryItem = new InventoryItem()
            .name(DEFAULT_NAME)
            .sku(DEFAULT_SKU)
            .category(DEFAULT_CATEGORY)
            .unit(DEFAULT_UNIT)
            .quantityOnHand(DEFAULT_QUANTITY_ON_HAND)
            .reorderLevel(DEFAULT_REORDER_LEVEL)
            .storageLocation(DEFAULT_STORAGE_LOCATION)
            .expiryDate(DEFAULT_EXPIRY_DATE)
            .active(DEFAULT_ACTIVE);
        // Add required entity
        Farm farm;
        if (TestUtil.findAll(em, Farm.class).isEmpty()) {
            farm = FarmResourceIT.createEntity();
            em.persist(farm);
            em.flush();
        } else {
            farm = TestUtil.findAll(em, Farm.class).get(0);
        }
        inventoryItem.setFarm(farm);
        return inventoryItem;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static InventoryItem createUpdatedEntity(EntityManager em) {
        InventoryItem updatedInventoryItem = new InventoryItem()
            .name(UPDATED_NAME)
            .sku(UPDATED_SKU)
            .category(UPDATED_CATEGORY)
            .unit(UPDATED_UNIT)
            .quantityOnHand(UPDATED_QUANTITY_ON_HAND)
            .reorderLevel(UPDATED_REORDER_LEVEL)
            .storageLocation(UPDATED_STORAGE_LOCATION)
            .expiryDate(UPDATED_EXPIRY_DATE)
            .active(UPDATED_ACTIVE);
        // Add required entity
        Farm farm;
        if (TestUtil.findAll(em, Farm.class).isEmpty()) {
            farm = FarmResourceIT.createUpdatedEntity();
            em.persist(farm);
            em.flush();
        } else {
            farm = TestUtil.findAll(em, Farm.class).get(0);
        }
        updatedInventoryItem.setFarm(farm);
        return updatedInventoryItem;
    }

    @BeforeEach
    void initTest() {
        inventoryItem = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedInventoryItem != null) {
            inventoryItemRepository.delete(insertedInventoryItem);
            insertedInventoryItem = null;
        }
    }

    @Test
    @Transactional
    void createInventoryItem() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the InventoryItem
        InventoryItemDTO inventoryItemDTO = inventoryItemMapper.toDto(inventoryItem);
        var returnedInventoryItemDTO = om.readValue(
            restInventoryItemMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(inventoryItemDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            InventoryItemDTO.class
        );

        // Validate the InventoryItem in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedInventoryItem = inventoryItemMapper.toEntity(returnedInventoryItemDTO);
        assertInventoryItemUpdatableFieldsEquals(returnedInventoryItem, getPersistedInventoryItem(returnedInventoryItem));

        insertedInventoryItem = returnedInventoryItem;
    }

    @Test
    @Transactional
    void createInventoryItemWithExistingId() throws Exception {
        // Create the InventoryItem with an existing ID
        inventoryItem.setId(1L);
        InventoryItemDTO inventoryItemDTO = inventoryItemMapper.toDto(inventoryItem);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restInventoryItemMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(inventoryItemDTO)))
            .andExpect(status().isBadRequest());

        // Validate the InventoryItem in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkNameIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        inventoryItem.setName(null);

        // Create the InventoryItem, which fails.
        InventoryItemDTO inventoryItemDTO = inventoryItemMapper.toDto(inventoryItem);

        restInventoryItemMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(inventoryItemDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkCategoryIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        inventoryItem.setCategory(null);

        // Create the InventoryItem, which fails.
        InventoryItemDTO inventoryItemDTO = inventoryItemMapper.toDto(inventoryItem);

        restInventoryItemMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(inventoryItemDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkUnitIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        inventoryItem.setUnit(null);

        // Create the InventoryItem, which fails.
        InventoryItemDTO inventoryItemDTO = inventoryItemMapper.toDto(inventoryItem);

        restInventoryItemMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(inventoryItemDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkQuantityOnHandIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        inventoryItem.setQuantityOnHand(null);

        // Create the InventoryItem, which fails.
        InventoryItemDTO inventoryItemDTO = inventoryItemMapper.toDto(inventoryItem);

        restInventoryItemMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(inventoryItemDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkActiveIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        inventoryItem.setActive(null);

        // Create the InventoryItem, which fails.
        InventoryItemDTO inventoryItemDTO = inventoryItemMapper.toDto(inventoryItem);

        restInventoryItemMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(inventoryItemDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllInventoryItems() throws Exception {
        // Initialize the database
        insertedInventoryItem = inventoryItemRepository.saveAndFlush(inventoryItem);

        // Get all the inventoryItemList
        restInventoryItemMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(inventoryItem.getId().intValue())))
            .andExpect(jsonPath("$.[*].name").value(hasItem(DEFAULT_NAME)))
            .andExpect(jsonPath("$.[*].sku").value(hasItem(DEFAULT_SKU)))
            .andExpect(jsonPath("$.[*].category").value(hasItem(DEFAULT_CATEGORY.toString())))
            .andExpect(jsonPath("$.[*].unit").value(hasItem(DEFAULT_UNIT)))
            .andExpect(jsonPath("$.[*].quantityOnHand").value(hasItem(sameNumber(DEFAULT_QUANTITY_ON_HAND))))
            .andExpect(jsonPath("$.[*].reorderLevel").value(hasItem(sameNumber(DEFAULT_REORDER_LEVEL))))
            .andExpect(jsonPath("$.[*].storageLocation").value(hasItem(DEFAULT_STORAGE_LOCATION)))
            .andExpect(jsonPath("$.[*].expiryDate").value(hasItem(DEFAULT_EXPIRY_DATE.toString())))
            .andExpect(jsonPath("$.[*].active").value(hasItem(DEFAULT_ACTIVE)));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllInventoryItemsWithEagerRelationshipsIsEnabled() throws Exception {
        when(inventoryItemServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restInventoryItemMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(inventoryItemServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllInventoryItemsWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(inventoryItemServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restInventoryItemMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(inventoryItemRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getInventoryItem() throws Exception {
        // Initialize the database
        insertedInventoryItem = inventoryItemRepository.saveAndFlush(inventoryItem);

        // Get the inventoryItem
        restInventoryItemMockMvc
            .perform(get(ENTITY_API_URL_ID, inventoryItem.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(inventoryItem.getId().intValue()))
            .andExpect(jsonPath("$.name").value(DEFAULT_NAME))
            .andExpect(jsonPath("$.sku").value(DEFAULT_SKU))
            .andExpect(jsonPath("$.category").value(DEFAULT_CATEGORY.toString()))
            .andExpect(jsonPath("$.unit").value(DEFAULT_UNIT))
            .andExpect(jsonPath("$.quantityOnHand").value(sameNumber(DEFAULT_QUANTITY_ON_HAND)))
            .andExpect(jsonPath("$.reorderLevel").value(sameNumber(DEFAULT_REORDER_LEVEL)))
            .andExpect(jsonPath("$.storageLocation").value(DEFAULT_STORAGE_LOCATION))
            .andExpect(jsonPath("$.expiryDate").value(DEFAULT_EXPIRY_DATE.toString()))
            .andExpect(jsonPath("$.active").value(DEFAULT_ACTIVE));
    }

    @Test
    @Transactional
    void getNonExistingInventoryItem() throws Exception {
        // Get the inventoryItem
        restInventoryItemMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingInventoryItem() throws Exception {
        // Initialize the database
        insertedInventoryItem = inventoryItemRepository.saveAndFlush(inventoryItem);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the inventoryItem
        InventoryItem updatedInventoryItem = inventoryItemRepository.findById(inventoryItem.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedInventoryItem are not directly saved in db
        em.detach(updatedInventoryItem);
        updatedInventoryItem
            .name(UPDATED_NAME)
            .sku(UPDATED_SKU)
            .category(UPDATED_CATEGORY)
            .unit(UPDATED_UNIT)
            .quantityOnHand(UPDATED_QUANTITY_ON_HAND)
            .reorderLevel(UPDATED_REORDER_LEVEL)
            .storageLocation(UPDATED_STORAGE_LOCATION)
            .expiryDate(UPDATED_EXPIRY_DATE)
            .active(UPDATED_ACTIVE);
        InventoryItemDTO inventoryItemDTO = inventoryItemMapper.toDto(updatedInventoryItem);

        restInventoryItemMockMvc
            .perform(
                put(ENTITY_API_URL_ID, inventoryItemDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(inventoryItemDTO))
            )
            .andExpect(status().isOk());

        // Validate the InventoryItem in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedInventoryItemToMatchAllProperties(updatedInventoryItem);
    }

    @Test
    @Transactional
    void putNonExistingInventoryItem() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        inventoryItem.setId(longCount.incrementAndGet());

        // Create the InventoryItem
        InventoryItemDTO inventoryItemDTO = inventoryItemMapper.toDto(inventoryItem);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restInventoryItemMockMvc
            .perform(
                put(ENTITY_API_URL_ID, inventoryItemDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(inventoryItemDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the InventoryItem in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchInventoryItem() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        inventoryItem.setId(longCount.incrementAndGet());

        // Create the InventoryItem
        InventoryItemDTO inventoryItemDTO = inventoryItemMapper.toDto(inventoryItem);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restInventoryItemMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(inventoryItemDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the InventoryItem in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamInventoryItem() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        inventoryItem.setId(longCount.incrementAndGet());

        // Create the InventoryItem
        InventoryItemDTO inventoryItemDTO = inventoryItemMapper.toDto(inventoryItem);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restInventoryItemMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(inventoryItemDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the InventoryItem in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateInventoryItemWithPatch() throws Exception {
        // Initialize the database
        insertedInventoryItem = inventoryItemRepository.saveAndFlush(inventoryItem);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the inventoryItem using partial update
        InventoryItem partialUpdatedInventoryItem = new InventoryItem();
        partialUpdatedInventoryItem.setId(inventoryItem.getId());

        partialUpdatedInventoryItem.sku(UPDATED_SKU).storageLocation(UPDATED_STORAGE_LOCATION).active(UPDATED_ACTIVE);

        restInventoryItemMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedInventoryItem.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedInventoryItem))
            )
            .andExpect(status().isOk());

        // Validate the InventoryItem in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertInventoryItemUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedInventoryItem, inventoryItem),
            getPersistedInventoryItem(inventoryItem)
        );
    }

    @Test
    @Transactional
    void fullUpdateInventoryItemWithPatch() throws Exception {
        // Initialize the database
        insertedInventoryItem = inventoryItemRepository.saveAndFlush(inventoryItem);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the inventoryItem using partial update
        InventoryItem partialUpdatedInventoryItem = new InventoryItem();
        partialUpdatedInventoryItem.setId(inventoryItem.getId());

        partialUpdatedInventoryItem
            .name(UPDATED_NAME)
            .sku(UPDATED_SKU)
            .category(UPDATED_CATEGORY)
            .unit(UPDATED_UNIT)
            .quantityOnHand(UPDATED_QUANTITY_ON_HAND)
            .reorderLevel(UPDATED_REORDER_LEVEL)
            .storageLocation(UPDATED_STORAGE_LOCATION)
            .expiryDate(UPDATED_EXPIRY_DATE)
            .active(UPDATED_ACTIVE);

        restInventoryItemMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedInventoryItem.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedInventoryItem))
            )
            .andExpect(status().isOk());

        // Validate the InventoryItem in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertInventoryItemUpdatableFieldsEquals(partialUpdatedInventoryItem, getPersistedInventoryItem(partialUpdatedInventoryItem));
    }

    @Test
    @Transactional
    void patchNonExistingInventoryItem() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        inventoryItem.setId(longCount.incrementAndGet());

        // Create the InventoryItem
        InventoryItemDTO inventoryItemDTO = inventoryItemMapper.toDto(inventoryItem);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restInventoryItemMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, inventoryItemDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(inventoryItemDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the InventoryItem in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchInventoryItem() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        inventoryItem.setId(longCount.incrementAndGet());

        // Create the InventoryItem
        InventoryItemDTO inventoryItemDTO = inventoryItemMapper.toDto(inventoryItem);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restInventoryItemMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(inventoryItemDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the InventoryItem in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamInventoryItem() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        inventoryItem.setId(longCount.incrementAndGet());

        // Create the InventoryItem
        InventoryItemDTO inventoryItemDTO = inventoryItemMapper.toDto(inventoryItem);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restInventoryItemMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(inventoryItemDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the InventoryItem in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteInventoryItem() throws Exception {
        // Initialize the database
        insertedInventoryItem = inventoryItemRepository.saveAndFlush(inventoryItem);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the inventoryItem
        restInventoryItemMockMvc
            .perform(delete(ENTITY_API_URL_ID, inventoryItem.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return inventoryItemRepository.count();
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

    protected InventoryItem getPersistedInventoryItem(InventoryItem inventoryItem) {
        return inventoryItemRepository.findById(inventoryItem.getId()).orElseThrow();
    }

    protected void assertPersistedInventoryItemToMatchAllProperties(InventoryItem expectedInventoryItem) {
        assertInventoryItemAllPropertiesEquals(expectedInventoryItem, getPersistedInventoryItem(expectedInventoryItem));
    }

    protected void assertPersistedInventoryItemToMatchUpdatableProperties(InventoryItem expectedInventoryItem) {
        assertInventoryItemAllUpdatablePropertiesEquals(expectedInventoryItem, getPersistedInventoryItem(expectedInventoryItem));
    }
}
