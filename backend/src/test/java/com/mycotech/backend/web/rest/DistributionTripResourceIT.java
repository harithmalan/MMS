package com.mycotech.backend.web.rest;

import static com.mycotech.backend.domain.DistributionTripAsserts.*;
import static com.mycotech.backend.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mycotech.backend.IntegrationTest;
import com.mycotech.backend.domain.DistributionTrip;
import com.mycotech.backend.domain.Farm;
import com.mycotech.backend.domain.enumeration.DeliveryStatus;
import com.mycotech.backend.repository.DistributionTripRepository;
import com.mycotech.backend.service.DistributionTripService;
import com.mycotech.backend.service.dto.DistributionTripDTO;
import com.mycotech.backend.service.mapper.DistributionTripMapper;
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
 * Integration tests for the {@link DistributionTripResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class DistributionTripResourceIT {

    private static final String DEFAULT_TRIP_CODE = "AAAAAAAAAA";
    private static final String UPDATED_TRIP_CODE = "BBBBBBBBBB";

    private static final String DEFAULT_ROUTE_NAME = "AAAAAAAAAA";
    private static final String UPDATED_ROUTE_NAME = "BBBBBBBBBB";

    private static final String DEFAULT_VEHICLE_NUMBER = "AAAAAAAAAA";
    private static final String UPDATED_VEHICLE_NUMBER = "BBBBBBBBBB";

    private static final String DEFAULT_DRIVER_NAME = "AAAAAAAAAA";
    private static final String UPDATED_DRIVER_NAME = "BBBBBBBBBB";

    private static final DeliveryStatus DEFAULT_STATUS = DeliveryStatus.PLANNED;
    private static final DeliveryStatus UPDATED_STATUS = DeliveryStatus.LOADING;

    private static final Instant DEFAULT_SCHEDULED_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_SCHEDULED_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Instant DEFAULT_STARTED_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_STARTED_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Instant DEFAULT_COMPLETED_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_COMPLETED_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String DEFAULT_NOTES = "AAAAAAAAAA";
    private static final String UPDATED_NOTES = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/distribution-trips";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private DistributionTripRepository distributionTripRepository;

    @Mock
    private DistributionTripRepository distributionTripRepositoryMock;

    @Autowired
    private DistributionTripMapper distributionTripMapper;

    @Mock
    private DistributionTripService distributionTripServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restDistributionTripMockMvc;

    private DistributionTrip distributionTrip;

    private DistributionTrip insertedDistributionTrip;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static DistributionTrip createEntity(EntityManager em) {
        DistributionTrip distributionTrip = new DistributionTrip()
            .tripCode(DEFAULT_TRIP_CODE)
            .routeName(DEFAULT_ROUTE_NAME)
            .vehicleNumber(DEFAULT_VEHICLE_NUMBER)
            .driverName(DEFAULT_DRIVER_NAME)
            .status(DEFAULT_STATUS)
            .scheduledAt(DEFAULT_SCHEDULED_AT)
            .startedAt(DEFAULT_STARTED_AT)
            .completedAt(DEFAULT_COMPLETED_AT)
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
        distributionTrip.setFarm(farm);
        return distributionTrip;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static DistributionTrip createUpdatedEntity(EntityManager em) {
        DistributionTrip updatedDistributionTrip = new DistributionTrip()
            .tripCode(UPDATED_TRIP_CODE)
            .routeName(UPDATED_ROUTE_NAME)
            .vehicleNumber(UPDATED_VEHICLE_NUMBER)
            .driverName(UPDATED_DRIVER_NAME)
            .status(UPDATED_STATUS)
            .scheduledAt(UPDATED_SCHEDULED_AT)
            .startedAt(UPDATED_STARTED_AT)
            .completedAt(UPDATED_COMPLETED_AT)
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
        updatedDistributionTrip.setFarm(farm);
        return updatedDistributionTrip;
    }

    @BeforeEach
    void initTest() {
        distributionTrip = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedDistributionTrip != null) {
            distributionTripRepository.delete(insertedDistributionTrip);
            insertedDistributionTrip = null;
        }
    }

    @Test
    @Transactional
    void createDistributionTrip() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the DistributionTrip
        DistributionTripDTO distributionTripDTO = distributionTripMapper.toDto(distributionTrip);
        var returnedDistributionTripDTO = om.readValue(
            restDistributionTripMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(distributionTripDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            DistributionTripDTO.class
        );

        // Validate the DistributionTrip in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedDistributionTrip = distributionTripMapper.toEntity(returnedDistributionTripDTO);
        assertDistributionTripUpdatableFieldsEquals(returnedDistributionTrip, getPersistedDistributionTrip(returnedDistributionTrip));

        insertedDistributionTrip = returnedDistributionTrip;
    }

    @Test
    @Transactional
    void createDistributionTripWithExistingId() throws Exception {
        // Create the DistributionTrip with an existing ID
        distributionTrip.setId(1L);
        DistributionTripDTO distributionTripDTO = distributionTripMapper.toDto(distributionTrip);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restDistributionTripMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(distributionTripDTO)))
            .andExpect(status().isBadRequest());

        // Validate the DistributionTrip in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkTripCodeIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        distributionTrip.setTripCode(null);

        // Create the DistributionTrip, which fails.
        DistributionTripDTO distributionTripDTO = distributionTripMapper.toDto(distributionTrip);

        restDistributionTripMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(distributionTripDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkStatusIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        distributionTrip.setStatus(null);

        // Create the DistributionTrip, which fails.
        DistributionTripDTO distributionTripDTO = distributionTripMapper.toDto(distributionTrip);

        restDistributionTripMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(distributionTripDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkScheduledAtIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        distributionTrip.setScheduledAt(null);

        // Create the DistributionTrip, which fails.
        DistributionTripDTO distributionTripDTO = distributionTripMapper.toDto(distributionTrip);

        restDistributionTripMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(distributionTripDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllDistributionTrips() throws Exception {
        // Initialize the database
        insertedDistributionTrip = distributionTripRepository.saveAndFlush(distributionTrip);

        // Get all the distributionTripList
        restDistributionTripMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(distributionTrip.getId().intValue())))
            .andExpect(jsonPath("$.[*].tripCode").value(hasItem(DEFAULT_TRIP_CODE)))
            .andExpect(jsonPath("$.[*].routeName").value(hasItem(DEFAULT_ROUTE_NAME)))
            .andExpect(jsonPath("$.[*].vehicleNumber").value(hasItem(DEFAULT_VEHICLE_NUMBER)))
            .andExpect(jsonPath("$.[*].driverName").value(hasItem(DEFAULT_DRIVER_NAME)))
            .andExpect(jsonPath("$.[*].status").value(hasItem(DEFAULT_STATUS.toString())))
            .andExpect(jsonPath("$.[*].scheduledAt").value(hasItem(DEFAULT_SCHEDULED_AT.toString())))
            .andExpect(jsonPath("$.[*].startedAt").value(hasItem(DEFAULT_STARTED_AT.toString())))
            .andExpect(jsonPath("$.[*].completedAt").value(hasItem(DEFAULT_COMPLETED_AT.toString())))
            .andExpect(jsonPath("$.[*].notes").value(hasItem(DEFAULT_NOTES)));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllDistributionTripsWithEagerRelationshipsIsEnabled() throws Exception {
        when(distributionTripServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restDistributionTripMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(distributionTripServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllDistributionTripsWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(distributionTripServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restDistributionTripMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(distributionTripRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getDistributionTrip() throws Exception {
        // Initialize the database
        insertedDistributionTrip = distributionTripRepository.saveAndFlush(distributionTrip);

        // Get the distributionTrip
        restDistributionTripMockMvc
            .perform(get(ENTITY_API_URL_ID, distributionTrip.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(distributionTrip.getId().intValue()))
            .andExpect(jsonPath("$.tripCode").value(DEFAULT_TRIP_CODE))
            .andExpect(jsonPath("$.routeName").value(DEFAULT_ROUTE_NAME))
            .andExpect(jsonPath("$.vehicleNumber").value(DEFAULT_VEHICLE_NUMBER))
            .andExpect(jsonPath("$.driverName").value(DEFAULT_DRIVER_NAME))
            .andExpect(jsonPath("$.status").value(DEFAULT_STATUS.toString()))
            .andExpect(jsonPath("$.scheduledAt").value(DEFAULT_SCHEDULED_AT.toString()))
            .andExpect(jsonPath("$.startedAt").value(DEFAULT_STARTED_AT.toString()))
            .andExpect(jsonPath("$.completedAt").value(DEFAULT_COMPLETED_AT.toString()))
            .andExpect(jsonPath("$.notes").value(DEFAULT_NOTES));
    }

    @Test
    @Transactional
    void getNonExistingDistributionTrip() throws Exception {
        // Get the distributionTrip
        restDistributionTripMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingDistributionTrip() throws Exception {
        // Initialize the database
        insertedDistributionTrip = distributionTripRepository.saveAndFlush(distributionTrip);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the distributionTrip
        DistributionTrip updatedDistributionTrip = distributionTripRepository.findById(distributionTrip.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedDistributionTrip are not directly saved in db
        em.detach(updatedDistributionTrip);
        updatedDistributionTrip
            .tripCode(UPDATED_TRIP_CODE)
            .routeName(UPDATED_ROUTE_NAME)
            .vehicleNumber(UPDATED_VEHICLE_NUMBER)
            .driverName(UPDATED_DRIVER_NAME)
            .status(UPDATED_STATUS)
            .scheduledAt(UPDATED_SCHEDULED_AT)
            .startedAt(UPDATED_STARTED_AT)
            .completedAt(UPDATED_COMPLETED_AT)
            .notes(UPDATED_NOTES);
        DistributionTripDTO distributionTripDTO = distributionTripMapper.toDto(updatedDistributionTrip);

        restDistributionTripMockMvc
            .perform(
                put(ENTITY_API_URL_ID, distributionTripDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(distributionTripDTO))
            )
            .andExpect(status().isOk());

        // Validate the DistributionTrip in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedDistributionTripToMatchAllProperties(updatedDistributionTrip);
    }

    @Test
    @Transactional
    void putNonExistingDistributionTrip() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        distributionTrip.setId(longCount.incrementAndGet());

        // Create the DistributionTrip
        DistributionTripDTO distributionTripDTO = distributionTripMapper.toDto(distributionTrip);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restDistributionTripMockMvc
            .perform(
                put(ENTITY_API_URL_ID, distributionTripDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(distributionTripDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the DistributionTrip in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchDistributionTrip() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        distributionTrip.setId(longCount.incrementAndGet());

        // Create the DistributionTrip
        DistributionTripDTO distributionTripDTO = distributionTripMapper.toDto(distributionTrip);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restDistributionTripMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(distributionTripDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the DistributionTrip in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamDistributionTrip() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        distributionTrip.setId(longCount.incrementAndGet());

        // Create the DistributionTrip
        DistributionTripDTO distributionTripDTO = distributionTripMapper.toDto(distributionTrip);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restDistributionTripMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(distributionTripDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the DistributionTrip in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateDistributionTripWithPatch() throws Exception {
        // Initialize the database
        insertedDistributionTrip = distributionTripRepository.saveAndFlush(distributionTrip);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the distributionTrip using partial update
        DistributionTrip partialUpdatedDistributionTrip = new DistributionTrip();
        partialUpdatedDistributionTrip.setId(distributionTrip.getId());

        partialUpdatedDistributionTrip.tripCode(UPDATED_TRIP_CODE).routeName(UPDATED_ROUTE_NAME).startedAt(UPDATED_STARTED_AT);

        restDistributionTripMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedDistributionTrip.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedDistributionTrip))
            )
            .andExpect(status().isOk());

        // Validate the DistributionTrip in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertDistributionTripUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedDistributionTrip, distributionTrip),
            getPersistedDistributionTrip(distributionTrip)
        );
    }

    @Test
    @Transactional
    void fullUpdateDistributionTripWithPatch() throws Exception {
        // Initialize the database
        insertedDistributionTrip = distributionTripRepository.saveAndFlush(distributionTrip);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the distributionTrip using partial update
        DistributionTrip partialUpdatedDistributionTrip = new DistributionTrip();
        partialUpdatedDistributionTrip.setId(distributionTrip.getId());

        partialUpdatedDistributionTrip
            .tripCode(UPDATED_TRIP_CODE)
            .routeName(UPDATED_ROUTE_NAME)
            .vehicleNumber(UPDATED_VEHICLE_NUMBER)
            .driverName(UPDATED_DRIVER_NAME)
            .status(UPDATED_STATUS)
            .scheduledAt(UPDATED_SCHEDULED_AT)
            .startedAt(UPDATED_STARTED_AT)
            .completedAt(UPDATED_COMPLETED_AT)
            .notes(UPDATED_NOTES);

        restDistributionTripMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedDistributionTrip.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedDistributionTrip))
            )
            .andExpect(status().isOk());

        // Validate the DistributionTrip in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertDistributionTripUpdatableFieldsEquals(
            partialUpdatedDistributionTrip,
            getPersistedDistributionTrip(partialUpdatedDistributionTrip)
        );
    }

    @Test
    @Transactional
    void patchNonExistingDistributionTrip() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        distributionTrip.setId(longCount.incrementAndGet());

        // Create the DistributionTrip
        DistributionTripDTO distributionTripDTO = distributionTripMapper.toDto(distributionTrip);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restDistributionTripMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, distributionTripDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(distributionTripDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the DistributionTrip in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchDistributionTrip() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        distributionTrip.setId(longCount.incrementAndGet());

        // Create the DistributionTrip
        DistributionTripDTO distributionTripDTO = distributionTripMapper.toDto(distributionTrip);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restDistributionTripMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(distributionTripDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the DistributionTrip in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamDistributionTrip() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        distributionTrip.setId(longCount.incrementAndGet());

        // Create the DistributionTrip
        DistributionTripDTO distributionTripDTO = distributionTripMapper.toDto(distributionTrip);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restDistributionTripMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(distributionTripDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the DistributionTrip in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteDistributionTrip() throws Exception {
        // Initialize the database
        insertedDistributionTrip = distributionTripRepository.saveAndFlush(distributionTrip);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the distributionTrip
        restDistributionTripMockMvc
            .perform(delete(ENTITY_API_URL_ID, distributionTrip.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return distributionTripRepository.count();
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

    protected DistributionTrip getPersistedDistributionTrip(DistributionTrip distributionTrip) {
        return distributionTripRepository.findById(distributionTrip.getId()).orElseThrow();
    }

    protected void assertPersistedDistributionTripToMatchAllProperties(DistributionTrip expectedDistributionTrip) {
        assertDistributionTripAllPropertiesEquals(expectedDistributionTrip, getPersistedDistributionTrip(expectedDistributionTrip));
    }

    protected void assertPersistedDistributionTripToMatchUpdatableProperties(DistributionTrip expectedDistributionTrip) {
        assertDistributionTripAllUpdatablePropertiesEquals(
            expectedDistributionTrip,
            getPersistedDistributionTrip(expectedDistributionTrip)
        );
    }
}
