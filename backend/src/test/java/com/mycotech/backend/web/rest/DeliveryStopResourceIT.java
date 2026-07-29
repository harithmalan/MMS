package com.mycotech.backend.web.rest;

import static com.mycotech.backend.domain.DeliveryStopAsserts.*;
import static com.mycotech.backend.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mycotech.backend.IntegrationTest;
import com.mycotech.backend.domain.DeliveryStop;
import com.mycotech.backend.domain.DistributionTrip;
import com.mycotech.backend.domain.enumeration.DeliveryStatus;
import com.mycotech.backend.repository.DeliveryStopRepository;
import com.mycotech.backend.service.DeliveryStopService;
import com.mycotech.backend.service.dto.DeliveryStopDTO;
import com.mycotech.backend.service.mapper.DeliveryStopMapper;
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
 * Integration tests for the {@link DeliveryStopResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class DeliveryStopResourceIT {

    private static final Integer DEFAULT_STOP_ORDER = 1;
    private static final Integer UPDATED_STOP_ORDER = 2;

    private static final DeliveryStatus DEFAULT_STATUS = DeliveryStatus.PLANNED;
    private static final DeliveryStatus UPDATED_STATUS = DeliveryStatus.LOADING;

    private static final String DEFAULT_ADDRESS = "AAAAAAAAAA";
    private static final String UPDATED_ADDRESS = "BBBBBBBBBB";

    private static final Instant DEFAULT_PLANNED_ARRIVAL_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_PLANNED_ARRIVAL_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Instant DEFAULT_DELIVERED_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_DELIVERED_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String DEFAULT_PROOF_IMAGE_URL = "AAAAAAAAAA";
    private static final String UPDATED_PROOF_IMAGE_URL = "BBBBBBBBBB";

    private static final String DEFAULT_NOTES = "AAAAAAAAAA";
    private static final String UPDATED_NOTES = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/delivery-stops";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private DeliveryStopRepository deliveryStopRepository;

    @Mock
    private DeliveryStopRepository deliveryStopRepositoryMock;

    @Autowired
    private DeliveryStopMapper deliveryStopMapper;

    @Mock
    private DeliveryStopService deliveryStopServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restDeliveryStopMockMvc;

    private DeliveryStop deliveryStop;

    private DeliveryStop insertedDeliveryStop;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static DeliveryStop createEntity(EntityManager em) {
        DeliveryStop deliveryStop = new DeliveryStop()
            .stopOrder(DEFAULT_STOP_ORDER)
            .status(DEFAULT_STATUS)
            .address(DEFAULT_ADDRESS)
            .plannedArrivalAt(DEFAULT_PLANNED_ARRIVAL_AT)
            .deliveredAt(DEFAULT_DELIVERED_AT)
            .proofImageUrl(DEFAULT_PROOF_IMAGE_URL)
            .notes(DEFAULT_NOTES);
        // Add required entity
        DistributionTrip distributionTrip;
        if (TestUtil.findAll(em, DistributionTrip.class).isEmpty()) {
            distributionTrip = DistributionTripResourceIT.createEntity(em);
            em.persist(distributionTrip);
            em.flush();
        } else {
            distributionTrip = TestUtil.findAll(em, DistributionTrip.class).get(0);
        }
        deliveryStop.setTrip(distributionTrip);
        return deliveryStop;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static DeliveryStop createUpdatedEntity(EntityManager em) {
        DeliveryStop updatedDeliveryStop = new DeliveryStop()
            .stopOrder(UPDATED_STOP_ORDER)
            .status(UPDATED_STATUS)
            .address(UPDATED_ADDRESS)
            .plannedArrivalAt(UPDATED_PLANNED_ARRIVAL_AT)
            .deliveredAt(UPDATED_DELIVERED_AT)
            .proofImageUrl(UPDATED_PROOF_IMAGE_URL)
            .notes(UPDATED_NOTES);
        // Add required entity
        DistributionTrip distributionTrip;
        if (TestUtil.findAll(em, DistributionTrip.class).isEmpty()) {
            distributionTrip = DistributionTripResourceIT.createUpdatedEntity(em);
            em.persist(distributionTrip);
            em.flush();
        } else {
            distributionTrip = TestUtil.findAll(em, DistributionTrip.class).get(0);
        }
        updatedDeliveryStop.setTrip(distributionTrip);
        return updatedDeliveryStop;
    }

    @BeforeEach
    void initTest() {
        deliveryStop = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedDeliveryStop != null) {
            deliveryStopRepository.delete(insertedDeliveryStop);
            insertedDeliveryStop = null;
        }
    }

    @Test
    @Transactional
    void createDeliveryStop() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the DeliveryStop
        DeliveryStopDTO deliveryStopDTO = deliveryStopMapper.toDto(deliveryStop);
        var returnedDeliveryStopDTO = om.readValue(
            restDeliveryStopMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(deliveryStopDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            DeliveryStopDTO.class
        );

        // Validate the DeliveryStop in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedDeliveryStop = deliveryStopMapper.toEntity(returnedDeliveryStopDTO);
        assertDeliveryStopUpdatableFieldsEquals(returnedDeliveryStop, getPersistedDeliveryStop(returnedDeliveryStop));

        insertedDeliveryStop = returnedDeliveryStop;
    }

    @Test
    @Transactional
    void createDeliveryStopWithExistingId() throws Exception {
        // Create the DeliveryStop with an existing ID
        deliveryStop.setId(1L);
        DeliveryStopDTO deliveryStopDTO = deliveryStopMapper.toDto(deliveryStop);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restDeliveryStopMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(deliveryStopDTO)))
            .andExpect(status().isBadRequest());

        // Validate the DeliveryStop in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkStopOrderIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        deliveryStop.setStopOrder(null);

        // Create the DeliveryStop, which fails.
        DeliveryStopDTO deliveryStopDTO = deliveryStopMapper.toDto(deliveryStop);

        restDeliveryStopMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(deliveryStopDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkStatusIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        deliveryStop.setStatus(null);

        // Create the DeliveryStop, which fails.
        DeliveryStopDTO deliveryStopDTO = deliveryStopMapper.toDto(deliveryStop);

        restDeliveryStopMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(deliveryStopDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllDeliveryStops() throws Exception {
        // Initialize the database
        insertedDeliveryStop = deliveryStopRepository.saveAndFlush(deliveryStop);

        // Get all the deliveryStopList
        restDeliveryStopMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(deliveryStop.getId().intValue())))
            .andExpect(jsonPath("$.[*].stopOrder").value(hasItem(DEFAULT_STOP_ORDER)))
            .andExpect(jsonPath("$.[*].status").value(hasItem(DEFAULT_STATUS.toString())))
            .andExpect(jsonPath("$.[*].address").value(hasItem(DEFAULT_ADDRESS)))
            .andExpect(jsonPath("$.[*].plannedArrivalAt").value(hasItem(DEFAULT_PLANNED_ARRIVAL_AT.toString())))
            .andExpect(jsonPath("$.[*].deliveredAt").value(hasItem(DEFAULT_DELIVERED_AT.toString())))
            .andExpect(jsonPath("$.[*].proofImageUrl").value(hasItem(DEFAULT_PROOF_IMAGE_URL)))
            .andExpect(jsonPath("$.[*].notes").value(hasItem(DEFAULT_NOTES)));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllDeliveryStopsWithEagerRelationshipsIsEnabled() throws Exception {
        when(deliveryStopServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restDeliveryStopMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(deliveryStopServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllDeliveryStopsWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(deliveryStopServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restDeliveryStopMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(deliveryStopRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getDeliveryStop() throws Exception {
        // Initialize the database
        insertedDeliveryStop = deliveryStopRepository.saveAndFlush(deliveryStop);

        // Get the deliveryStop
        restDeliveryStopMockMvc
            .perform(get(ENTITY_API_URL_ID, deliveryStop.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(deliveryStop.getId().intValue()))
            .andExpect(jsonPath("$.stopOrder").value(DEFAULT_STOP_ORDER))
            .andExpect(jsonPath("$.status").value(DEFAULT_STATUS.toString()))
            .andExpect(jsonPath("$.address").value(DEFAULT_ADDRESS))
            .andExpect(jsonPath("$.plannedArrivalAt").value(DEFAULT_PLANNED_ARRIVAL_AT.toString()))
            .andExpect(jsonPath("$.deliveredAt").value(DEFAULT_DELIVERED_AT.toString()))
            .andExpect(jsonPath("$.proofImageUrl").value(DEFAULT_PROOF_IMAGE_URL))
            .andExpect(jsonPath("$.notes").value(DEFAULT_NOTES));
    }

    @Test
    @Transactional
    void getNonExistingDeliveryStop() throws Exception {
        // Get the deliveryStop
        restDeliveryStopMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingDeliveryStop() throws Exception {
        // Initialize the database
        insertedDeliveryStop = deliveryStopRepository.saveAndFlush(deliveryStop);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the deliveryStop
        DeliveryStop updatedDeliveryStop = deliveryStopRepository.findById(deliveryStop.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedDeliveryStop are not directly saved in db
        em.detach(updatedDeliveryStop);
        updatedDeliveryStop
            .stopOrder(UPDATED_STOP_ORDER)
            .status(UPDATED_STATUS)
            .address(UPDATED_ADDRESS)
            .plannedArrivalAt(UPDATED_PLANNED_ARRIVAL_AT)
            .deliveredAt(UPDATED_DELIVERED_AT)
            .proofImageUrl(UPDATED_PROOF_IMAGE_URL)
            .notes(UPDATED_NOTES);
        DeliveryStopDTO deliveryStopDTO = deliveryStopMapper.toDto(updatedDeliveryStop);

        restDeliveryStopMockMvc
            .perform(
                put(ENTITY_API_URL_ID, deliveryStopDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(deliveryStopDTO))
            )
            .andExpect(status().isOk());

        // Validate the DeliveryStop in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedDeliveryStopToMatchAllProperties(updatedDeliveryStop);
    }

    @Test
    @Transactional
    void putNonExistingDeliveryStop() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        deliveryStop.setId(longCount.incrementAndGet());

        // Create the DeliveryStop
        DeliveryStopDTO deliveryStopDTO = deliveryStopMapper.toDto(deliveryStop);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restDeliveryStopMockMvc
            .perform(
                put(ENTITY_API_URL_ID, deliveryStopDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(deliveryStopDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the DeliveryStop in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchDeliveryStop() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        deliveryStop.setId(longCount.incrementAndGet());

        // Create the DeliveryStop
        DeliveryStopDTO deliveryStopDTO = deliveryStopMapper.toDto(deliveryStop);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restDeliveryStopMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(deliveryStopDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the DeliveryStop in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamDeliveryStop() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        deliveryStop.setId(longCount.incrementAndGet());

        // Create the DeliveryStop
        DeliveryStopDTO deliveryStopDTO = deliveryStopMapper.toDto(deliveryStop);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restDeliveryStopMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(deliveryStopDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the DeliveryStop in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateDeliveryStopWithPatch() throws Exception {
        // Initialize the database
        insertedDeliveryStop = deliveryStopRepository.saveAndFlush(deliveryStop);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the deliveryStop using partial update
        DeliveryStop partialUpdatedDeliveryStop = new DeliveryStop();
        partialUpdatedDeliveryStop.setId(deliveryStop.getId());

        partialUpdatedDeliveryStop
            .address(UPDATED_ADDRESS)
            .plannedArrivalAt(UPDATED_PLANNED_ARRIVAL_AT)
            .proofImageUrl(UPDATED_PROOF_IMAGE_URL)
            .notes(UPDATED_NOTES);

        restDeliveryStopMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedDeliveryStop.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedDeliveryStop))
            )
            .andExpect(status().isOk());

        // Validate the DeliveryStop in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertDeliveryStopUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedDeliveryStop, deliveryStop),
            getPersistedDeliveryStop(deliveryStop)
        );
    }

    @Test
    @Transactional
    void fullUpdateDeliveryStopWithPatch() throws Exception {
        // Initialize the database
        insertedDeliveryStop = deliveryStopRepository.saveAndFlush(deliveryStop);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the deliveryStop using partial update
        DeliveryStop partialUpdatedDeliveryStop = new DeliveryStop();
        partialUpdatedDeliveryStop.setId(deliveryStop.getId());

        partialUpdatedDeliveryStop
            .stopOrder(UPDATED_STOP_ORDER)
            .status(UPDATED_STATUS)
            .address(UPDATED_ADDRESS)
            .plannedArrivalAt(UPDATED_PLANNED_ARRIVAL_AT)
            .deliveredAt(UPDATED_DELIVERED_AT)
            .proofImageUrl(UPDATED_PROOF_IMAGE_URL)
            .notes(UPDATED_NOTES);

        restDeliveryStopMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedDeliveryStop.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedDeliveryStop))
            )
            .andExpect(status().isOk());

        // Validate the DeliveryStop in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertDeliveryStopUpdatableFieldsEquals(partialUpdatedDeliveryStop, getPersistedDeliveryStop(partialUpdatedDeliveryStop));
    }

    @Test
    @Transactional
    void patchNonExistingDeliveryStop() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        deliveryStop.setId(longCount.incrementAndGet());

        // Create the DeliveryStop
        DeliveryStopDTO deliveryStopDTO = deliveryStopMapper.toDto(deliveryStop);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restDeliveryStopMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, deliveryStopDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(deliveryStopDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the DeliveryStop in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchDeliveryStop() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        deliveryStop.setId(longCount.incrementAndGet());

        // Create the DeliveryStop
        DeliveryStopDTO deliveryStopDTO = deliveryStopMapper.toDto(deliveryStop);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restDeliveryStopMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(deliveryStopDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the DeliveryStop in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamDeliveryStop() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        deliveryStop.setId(longCount.incrementAndGet());

        // Create the DeliveryStop
        DeliveryStopDTO deliveryStopDTO = deliveryStopMapper.toDto(deliveryStop);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restDeliveryStopMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(deliveryStopDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the DeliveryStop in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteDeliveryStop() throws Exception {
        // Initialize the database
        insertedDeliveryStop = deliveryStopRepository.saveAndFlush(deliveryStop);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the deliveryStop
        restDeliveryStopMockMvc
            .perform(delete(ENTITY_API_URL_ID, deliveryStop.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return deliveryStopRepository.count();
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

    protected DeliveryStop getPersistedDeliveryStop(DeliveryStop deliveryStop) {
        return deliveryStopRepository.findById(deliveryStop.getId()).orElseThrow();
    }

    protected void assertPersistedDeliveryStopToMatchAllProperties(DeliveryStop expectedDeliveryStop) {
        assertDeliveryStopAllPropertiesEquals(expectedDeliveryStop, getPersistedDeliveryStop(expectedDeliveryStop));
    }

    protected void assertPersistedDeliveryStopToMatchUpdatableProperties(DeliveryStop expectedDeliveryStop) {
        assertDeliveryStopAllUpdatablePropertiesEquals(expectedDeliveryStop, getPersistedDeliveryStop(expectedDeliveryStop));
    }
}
