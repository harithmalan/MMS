package com.mycotech.backend.web.rest;

import static com.mycotech.backend.domain.GrowingRoomAsserts.*;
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
import com.mycotech.backend.domain.GrowingRoom;
import com.mycotech.backend.domain.enumeration.RoomStatus;
import com.mycotech.backend.domain.enumeration.RoomType;
import com.mycotech.backend.repository.GrowingRoomRepository;
import com.mycotech.backend.service.GrowingRoomService;
import com.mycotech.backend.service.dto.GrowingRoomDTO;
import com.mycotech.backend.service.mapper.GrowingRoomMapper;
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
 * Integration tests for the {@link GrowingRoomResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class GrowingRoomResourceIT {

    private static final String DEFAULT_NAME = "AAAAAAAAAA";
    private static final String UPDATED_NAME = "BBBBBBBBBB";

    private static final String DEFAULT_CODE = "AAAAAAAAAA";
    private static final String UPDATED_CODE = "BBBBBBBBBB";

    private static final RoomType DEFAULT_ROOM_TYPE = RoomType.INCUBATION;
    private static final RoomType UPDATED_ROOM_TYPE = RoomType.FRUITING;

    private static final RoomStatus DEFAULT_STATUS = RoomStatus.ACTIVE;
    private static final RoomStatus UPDATED_STATUS = RoomStatus.MAINTENANCE;

    private static final BigDecimal DEFAULT_AREA_SQUARE_METERS = new BigDecimal(0);
    private static final BigDecimal UPDATED_AREA_SQUARE_METERS = new BigDecimal(1);

    private static final Integer DEFAULT_RACK_COUNT = 0;
    private static final Integer UPDATED_RACK_COUNT = 1;

    private static final BigDecimal DEFAULT_CAPACITY_KG = new BigDecimal(0);
    private static final BigDecimal UPDATED_CAPACITY_KG = new BigDecimal(1);

    private static final String DEFAULT_NOTES = "AAAAAAAAAA";
    private static final String UPDATED_NOTES = "BBBBBBBBBB";

    private static final Instant DEFAULT_CREATED_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_CREATED_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String ENTITY_API_URL = "/api/growing-rooms";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private GrowingRoomRepository growingRoomRepository;

    @Mock
    private GrowingRoomRepository growingRoomRepositoryMock;

    @Autowired
    private GrowingRoomMapper growingRoomMapper;

    @Mock
    private GrowingRoomService growingRoomServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restGrowingRoomMockMvc;

    private GrowingRoom growingRoom;

    private GrowingRoom insertedGrowingRoom;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static GrowingRoom createEntity(EntityManager em) {
        GrowingRoom growingRoom = new GrowingRoom()
            .name(DEFAULT_NAME)
            .code(DEFAULT_CODE)
            .roomType(DEFAULT_ROOM_TYPE)
            .status(DEFAULT_STATUS)
            .areaSquareMeters(DEFAULT_AREA_SQUARE_METERS)
            .rackCount(DEFAULT_RACK_COUNT)
            .capacityKg(DEFAULT_CAPACITY_KG)
            .notes(DEFAULT_NOTES)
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
        growingRoom.setFarm(farm);
        return growingRoom;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static GrowingRoom createUpdatedEntity(EntityManager em) {
        GrowingRoom updatedGrowingRoom = new GrowingRoom()
            .name(UPDATED_NAME)
            .code(UPDATED_CODE)
            .roomType(UPDATED_ROOM_TYPE)
            .status(UPDATED_STATUS)
            .areaSquareMeters(UPDATED_AREA_SQUARE_METERS)
            .rackCount(UPDATED_RACK_COUNT)
            .capacityKg(UPDATED_CAPACITY_KG)
            .notes(UPDATED_NOTES)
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
        updatedGrowingRoom.setFarm(farm);
        return updatedGrowingRoom;
    }

    @BeforeEach
    void initTest() {
        growingRoom = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedGrowingRoom != null) {
            growingRoomRepository.delete(insertedGrowingRoom);
            insertedGrowingRoom = null;
        }
    }

    @Test
    @Transactional
    void createGrowingRoom() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the GrowingRoom
        GrowingRoomDTO growingRoomDTO = growingRoomMapper.toDto(growingRoom);
        var returnedGrowingRoomDTO = om.readValue(
            restGrowingRoomMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(growingRoomDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            GrowingRoomDTO.class
        );

        // Validate the GrowingRoom in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedGrowingRoom = growingRoomMapper.toEntity(returnedGrowingRoomDTO);
        assertGrowingRoomUpdatableFieldsEquals(returnedGrowingRoom, getPersistedGrowingRoom(returnedGrowingRoom));

        insertedGrowingRoom = returnedGrowingRoom;
    }

    @Test
    @Transactional
    void createGrowingRoomWithExistingId() throws Exception {
        // Create the GrowingRoom with an existing ID
        growingRoom.setId(1L);
        GrowingRoomDTO growingRoomDTO = growingRoomMapper.toDto(growingRoom);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restGrowingRoomMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(growingRoomDTO)))
            .andExpect(status().isBadRequest());

        // Validate the GrowingRoom in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkNameIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        growingRoom.setName(null);

        // Create the GrowingRoom, which fails.
        GrowingRoomDTO growingRoomDTO = growingRoomMapper.toDto(growingRoom);

        restGrowingRoomMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(growingRoomDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkCodeIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        growingRoom.setCode(null);

        // Create the GrowingRoom, which fails.
        GrowingRoomDTO growingRoomDTO = growingRoomMapper.toDto(growingRoom);

        restGrowingRoomMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(growingRoomDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkRoomTypeIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        growingRoom.setRoomType(null);

        // Create the GrowingRoom, which fails.
        GrowingRoomDTO growingRoomDTO = growingRoomMapper.toDto(growingRoom);

        restGrowingRoomMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(growingRoomDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkStatusIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        growingRoom.setStatus(null);

        // Create the GrowingRoom, which fails.
        GrowingRoomDTO growingRoomDTO = growingRoomMapper.toDto(growingRoom);

        restGrowingRoomMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(growingRoomDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkCreatedAtIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        growingRoom.setCreatedAt(null);

        // Create the GrowingRoom, which fails.
        GrowingRoomDTO growingRoomDTO = growingRoomMapper.toDto(growingRoom);

        restGrowingRoomMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(growingRoomDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllGrowingRooms() throws Exception {
        // Initialize the database
        insertedGrowingRoom = growingRoomRepository.saveAndFlush(growingRoom);

        // Get all the growingRoomList
        restGrowingRoomMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(growingRoom.getId().intValue())))
            .andExpect(jsonPath("$.[*].name").value(hasItem(DEFAULT_NAME)))
            .andExpect(jsonPath("$.[*].code").value(hasItem(DEFAULT_CODE)))
            .andExpect(jsonPath("$.[*].roomType").value(hasItem(DEFAULT_ROOM_TYPE.toString())))
            .andExpect(jsonPath("$.[*].status").value(hasItem(DEFAULT_STATUS.toString())))
            .andExpect(jsonPath("$.[*].areaSquareMeters").value(hasItem(sameNumber(DEFAULT_AREA_SQUARE_METERS))))
            .andExpect(jsonPath("$.[*].rackCount").value(hasItem(DEFAULT_RACK_COUNT)))
            .andExpect(jsonPath("$.[*].capacityKg").value(hasItem(sameNumber(DEFAULT_CAPACITY_KG))))
            .andExpect(jsonPath("$.[*].notes").value(hasItem(DEFAULT_NOTES)))
            .andExpect(jsonPath("$.[*].createdAt").value(hasItem(DEFAULT_CREATED_AT.toString())));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllGrowingRoomsWithEagerRelationshipsIsEnabled() throws Exception {
        when(growingRoomServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restGrowingRoomMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(growingRoomServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllGrowingRoomsWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(growingRoomServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restGrowingRoomMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(growingRoomRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getGrowingRoom() throws Exception {
        // Initialize the database
        insertedGrowingRoom = growingRoomRepository.saveAndFlush(growingRoom);

        // Get the growingRoom
        restGrowingRoomMockMvc
            .perform(get(ENTITY_API_URL_ID, growingRoom.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(growingRoom.getId().intValue()))
            .andExpect(jsonPath("$.name").value(DEFAULT_NAME))
            .andExpect(jsonPath("$.code").value(DEFAULT_CODE))
            .andExpect(jsonPath("$.roomType").value(DEFAULT_ROOM_TYPE.toString()))
            .andExpect(jsonPath("$.status").value(DEFAULT_STATUS.toString()))
            .andExpect(jsonPath("$.areaSquareMeters").value(sameNumber(DEFAULT_AREA_SQUARE_METERS)))
            .andExpect(jsonPath("$.rackCount").value(DEFAULT_RACK_COUNT))
            .andExpect(jsonPath("$.capacityKg").value(sameNumber(DEFAULT_CAPACITY_KG)))
            .andExpect(jsonPath("$.notes").value(DEFAULT_NOTES))
            .andExpect(jsonPath("$.createdAt").value(DEFAULT_CREATED_AT.toString()));
    }

    @Test
    @Transactional
    void getNonExistingGrowingRoom() throws Exception {
        // Get the growingRoom
        restGrowingRoomMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingGrowingRoom() throws Exception {
        // Initialize the database
        insertedGrowingRoom = growingRoomRepository.saveAndFlush(growingRoom);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the growingRoom
        GrowingRoom updatedGrowingRoom = growingRoomRepository.findById(growingRoom.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedGrowingRoom are not directly saved in db
        em.detach(updatedGrowingRoom);
        updatedGrowingRoom
            .name(UPDATED_NAME)
            .code(UPDATED_CODE)
            .roomType(UPDATED_ROOM_TYPE)
            .status(UPDATED_STATUS)
            .areaSquareMeters(UPDATED_AREA_SQUARE_METERS)
            .rackCount(UPDATED_RACK_COUNT)
            .capacityKg(UPDATED_CAPACITY_KG)
            .notes(UPDATED_NOTES)
            .createdAt(UPDATED_CREATED_AT);
        GrowingRoomDTO growingRoomDTO = growingRoomMapper.toDto(updatedGrowingRoom);

        restGrowingRoomMockMvc
            .perform(
                put(ENTITY_API_URL_ID, growingRoomDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(growingRoomDTO))
            )
            .andExpect(status().isOk());

        // Validate the GrowingRoom in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedGrowingRoomToMatchAllProperties(updatedGrowingRoom);
    }

    @Test
    @Transactional
    void putNonExistingGrowingRoom() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        growingRoom.setId(longCount.incrementAndGet());

        // Create the GrowingRoom
        GrowingRoomDTO growingRoomDTO = growingRoomMapper.toDto(growingRoom);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restGrowingRoomMockMvc
            .perform(
                put(ENTITY_API_URL_ID, growingRoomDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(growingRoomDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the GrowingRoom in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchGrowingRoom() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        growingRoom.setId(longCount.incrementAndGet());

        // Create the GrowingRoom
        GrowingRoomDTO growingRoomDTO = growingRoomMapper.toDto(growingRoom);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restGrowingRoomMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(growingRoomDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the GrowingRoom in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamGrowingRoom() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        growingRoom.setId(longCount.incrementAndGet());

        // Create the GrowingRoom
        GrowingRoomDTO growingRoomDTO = growingRoomMapper.toDto(growingRoom);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restGrowingRoomMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(growingRoomDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the GrowingRoom in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateGrowingRoomWithPatch() throws Exception {
        // Initialize the database
        insertedGrowingRoom = growingRoomRepository.saveAndFlush(growingRoom);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the growingRoom using partial update
        GrowingRoom partialUpdatedGrowingRoom = new GrowingRoom();
        partialUpdatedGrowingRoom.setId(growingRoom.getId());

        partialUpdatedGrowingRoom
            .name(UPDATED_NAME)
            .roomType(UPDATED_ROOM_TYPE)
            .areaSquareMeters(UPDATED_AREA_SQUARE_METERS)
            .rackCount(UPDATED_RACK_COUNT)
            .createdAt(UPDATED_CREATED_AT);

        restGrowingRoomMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedGrowingRoom.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedGrowingRoom))
            )
            .andExpect(status().isOk());

        // Validate the GrowingRoom in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertGrowingRoomUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedGrowingRoom, growingRoom),
            getPersistedGrowingRoom(growingRoom)
        );
    }

    @Test
    @Transactional
    void fullUpdateGrowingRoomWithPatch() throws Exception {
        // Initialize the database
        insertedGrowingRoom = growingRoomRepository.saveAndFlush(growingRoom);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the growingRoom using partial update
        GrowingRoom partialUpdatedGrowingRoom = new GrowingRoom();
        partialUpdatedGrowingRoom.setId(growingRoom.getId());

        partialUpdatedGrowingRoom
            .name(UPDATED_NAME)
            .code(UPDATED_CODE)
            .roomType(UPDATED_ROOM_TYPE)
            .status(UPDATED_STATUS)
            .areaSquareMeters(UPDATED_AREA_SQUARE_METERS)
            .rackCount(UPDATED_RACK_COUNT)
            .capacityKg(UPDATED_CAPACITY_KG)
            .notes(UPDATED_NOTES)
            .createdAt(UPDATED_CREATED_AT);

        restGrowingRoomMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedGrowingRoom.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedGrowingRoom))
            )
            .andExpect(status().isOk());

        // Validate the GrowingRoom in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertGrowingRoomUpdatableFieldsEquals(partialUpdatedGrowingRoom, getPersistedGrowingRoom(partialUpdatedGrowingRoom));
    }

    @Test
    @Transactional
    void patchNonExistingGrowingRoom() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        growingRoom.setId(longCount.incrementAndGet());

        // Create the GrowingRoom
        GrowingRoomDTO growingRoomDTO = growingRoomMapper.toDto(growingRoom);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restGrowingRoomMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, growingRoomDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(growingRoomDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the GrowingRoom in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchGrowingRoom() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        growingRoom.setId(longCount.incrementAndGet());

        // Create the GrowingRoom
        GrowingRoomDTO growingRoomDTO = growingRoomMapper.toDto(growingRoom);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restGrowingRoomMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(growingRoomDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the GrowingRoom in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamGrowingRoom() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        growingRoom.setId(longCount.incrementAndGet());

        // Create the GrowingRoom
        GrowingRoomDTO growingRoomDTO = growingRoomMapper.toDto(growingRoom);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restGrowingRoomMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(growingRoomDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the GrowingRoom in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteGrowingRoom() throws Exception {
        // Initialize the database
        insertedGrowingRoom = growingRoomRepository.saveAndFlush(growingRoom);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the growingRoom
        restGrowingRoomMockMvc
            .perform(delete(ENTITY_API_URL_ID, growingRoom.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return growingRoomRepository.count();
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

    protected GrowingRoom getPersistedGrowingRoom(GrowingRoom growingRoom) {
        return growingRoomRepository.findById(growingRoom.getId()).orElseThrow();
    }

    protected void assertPersistedGrowingRoomToMatchAllProperties(GrowingRoom expectedGrowingRoom) {
        assertGrowingRoomAllPropertiesEquals(expectedGrowingRoom, getPersistedGrowingRoom(expectedGrowingRoom));
    }

    protected void assertPersistedGrowingRoomToMatchUpdatableProperties(GrowingRoom expectedGrowingRoom) {
        assertGrowingRoomAllUpdatablePropertiesEquals(expectedGrowingRoom, getPersistedGrowingRoom(expectedGrowingRoom));
    }
}
