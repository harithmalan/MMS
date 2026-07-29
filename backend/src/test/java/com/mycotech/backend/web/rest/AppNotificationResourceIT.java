package com.mycotech.backend.web.rest;

import static com.mycotech.backend.domain.AppNotificationAsserts.*;
import static com.mycotech.backend.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mycotech.backend.IntegrationTest;
import com.mycotech.backend.domain.AppNotification;
import com.mycotech.backend.domain.Farm;
import com.mycotech.backend.domain.enumeration.NotificationStatus;
import com.mycotech.backend.domain.enumeration.NotificationType;
import com.mycotech.backend.repository.AppNotificationRepository;
import com.mycotech.backend.repository.UserRepository;
import com.mycotech.backend.service.AppNotificationService;
import com.mycotech.backend.service.dto.AppNotificationDTO;
import com.mycotech.backend.service.mapper.AppNotificationMapper;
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
 * Integration tests for the {@link AppNotificationResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class AppNotificationResourceIT {

    private static final NotificationType DEFAULT_NOTIFICATION_TYPE = NotificationType.TASK;
    private static final NotificationType UPDATED_NOTIFICATION_TYPE = NotificationType.INVENTORY;

    private static final NotificationStatus DEFAULT_STATUS = NotificationStatus.UNREAD;
    private static final NotificationStatus UPDATED_STATUS = NotificationStatus.READ;

    private static final String DEFAULT_TITLE = "AAAAAAAAAA";
    private static final String UPDATED_TITLE = "BBBBBBBBBB";

    private static final String DEFAULT_MESSAGE = "AAAAAAAAAA";
    private static final String UPDATED_MESSAGE = "BBBBBBBBBB";

    private static final String DEFAULT_ACTION_URL = "AAAAAAAAAA";
    private static final String UPDATED_ACTION_URL = "BBBBBBBBBB";

    private static final Instant DEFAULT_CREATED_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_CREATED_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Instant DEFAULT_READ_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_READ_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String ENTITY_API_URL = "/api/app-notifications";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private AppNotificationRepository appNotificationRepository;

    @Autowired
    private UserRepository userRepository;

    @Mock
    private AppNotificationRepository appNotificationRepositoryMock;

    @Autowired
    private AppNotificationMapper appNotificationMapper;

    @Mock
    private AppNotificationService appNotificationServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restAppNotificationMockMvc;

    private AppNotification appNotification;

    private AppNotification insertedAppNotification;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static AppNotification createEntity(EntityManager em) {
        AppNotification appNotification = new AppNotification()
            .notificationType(DEFAULT_NOTIFICATION_TYPE)
            .status(DEFAULT_STATUS)
            .title(DEFAULT_TITLE)
            .message(DEFAULT_MESSAGE)
            .actionUrl(DEFAULT_ACTION_URL)
            .createdAt(DEFAULT_CREATED_AT)
            .readAt(DEFAULT_READ_AT);
        // Add required entity
        Farm farm;
        if (TestUtil.findAll(em, Farm.class).isEmpty()) {
            farm = FarmResourceIT.createEntity();
            em.persist(farm);
            em.flush();
        } else {
            farm = TestUtil.findAll(em, Farm.class).get(0);
        }
        appNotification.setFarm(farm);
        return appNotification;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static AppNotification createUpdatedEntity(EntityManager em) {
        AppNotification updatedAppNotification = new AppNotification()
            .notificationType(UPDATED_NOTIFICATION_TYPE)
            .status(UPDATED_STATUS)
            .title(UPDATED_TITLE)
            .message(UPDATED_MESSAGE)
            .actionUrl(UPDATED_ACTION_URL)
            .createdAt(UPDATED_CREATED_AT)
            .readAt(UPDATED_READ_AT);
        // Add required entity
        Farm farm;
        if (TestUtil.findAll(em, Farm.class).isEmpty()) {
            farm = FarmResourceIT.createUpdatedEntity();
            em.persist(farm);
            em.flush();
        } else {
            farm = TestUtil.findAll(em, Farm.class).get(0);
        }
        updatedAppNotification.setFarm(farm);
        return updatedAppNotification;
    }

    @BeforeEach
    void initTest() {
        appNotification = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedAppNotification != null) {
            appNotificationRepository.delete(insertedAppNotification);
            insertedAppNotification = null;
        }
    }

    @Test
    @Transactional
    void createAppNotification() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the AppNotification
        AppNotificationDTO appNotificationDTO = appNotificationMapper.toDto(appNotification);
        var returnedAppNotificationDTO = om.readValue(
            restAppNotificationMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(appNotificationDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            AppNotificationDTO.class
        );

        // Validate the AppNotification in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedAppNotification = appNotificationMapper.toEntity(returnedAppNotificationDTO);
        assertAppNotificationUpdatableFieldsEquals(returnedAppNotification, getPersistedAppNotification(returnedAppNotification));

        insertedAppNotification = returnedAppNotification;
    }

    @Test
    @Transactional
    void createAppNotificationWithExistingId() throws Exception {
        // Create the AppNotification with an existing ID
        appNotification.setId(1L);
        AppNotificationDTO appNotificationDTO = appNotificationMapper.toDto(appNotification);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restAppNotificationMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(appNotificationDTO)))
            .andExpect(status().isBadRequest());

        // Validate the AppNotification in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkNotificationTypeIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        appNotification.setNotificationType(null);

        // Create the AppNotification, which fails.
        AppNotificationDTO appNotificationDTO = appNotificationMapper.toDto(appNotification);

        restAppNotificationMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(appNotificationDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkStatusIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        appNotification.setStatus(null);

        // Create the AppNotification, which fails.
        AppNotificationDTO appNotificationDTO = appNotificationMapper.toDto(appNotification);

        restAppNotificationMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(appNotificationDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkTitleIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        appNotification.setTitle(null);

        // Create the AppNotification, which fails.
        AppNotificationDTO appNotificationDTO = appNotificationMapper.toDto(appNotification);

        restAppNotificationMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(appNotificationDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkCreatedAtIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        appNotification.setCreatedAt(null);

        // Create the AppNotification, which fails.
        AppNotificationDTO appNotificationDTO = appNotificationMapper.toDto(appNotification);

        restAppNotificationMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(appNotificationDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllAppNotifications() throws Exception {
        // Initialize the database
        insertedAppNotification = appNotificationRepository.saveAndFlush(appNotification);

        // Get all the appNotificationList
        restAppNotificationMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(appNotification.getId().intValue())))
            .andExpect(jsonPath("$.[*].notificationType").value(hasItem(DEFAULT_NOTIFICATION_TYPE.toString())))
            .andExpect(jsonPath("$.[*].status").value(hasItem(DEFAULT_STATUS.toString())))
            .andExpect(jsonPath("$.[*].title").value(hasItem(DEFAULT_TITLE)))
            .andExpect(jsonPath("$.[*].message").value(hasItem(DEFAULT_MESSAGE)))
            .andExpect(jsonPath("$.[*].actionUrl").value(hasItem(DEFAULT_ACTION_URL)))
            .andExpect(jsonPath("$.[*].createdAt").value(hasItem(DEFAULT_CREATED_AT.toString())))
            .andExpect(jsonPath("$.[*].readAt").value(hasItem(DEFAULT_READ_AT.toString())));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllAppNotificationsWithEagerRelationshipsIsEnabled() throws Exception {
        when(appNotificationServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restAppNotificationMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(appNotificationServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllAppNotificationsWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(appNotificationServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restAppNotificationMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(appNotificationRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getAppNotification() throws Exception {
        // Initialize the database
        insertedAppNotification = appNotificationRepository.saveAndFlush(appNotification);

        // Get the appNotification
        restAppNotificationMockMvc
            .perform(get(ENTITY_API_URL_ID, appNotification.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(appNotification.getId().intValue()))
            .andExpect(jsonPath("$.notificationType").value(DEFAULT_NOTIFICATION_TYPE.toString()))
            .andExpect(jsonPath("$.status").value(DEFAULT_STATUS.toString()))
            .andExpect(jsonPath("$.title").value(DEFAULT_TITLE))
            .andExpect(jsonPath("$.message").value(DEFAULT_MESSAGE))
            .andExpect(jsonPath("$.actionUrl").value(DEFAULT_ACTION_URL))
            .andExpect(jsonPath("$.createdAt").value(DEFAULT_CREATED_AT.toString()))
            .andExpect(jsonPath("$.readAt").value(DEFAULT_READ_AT.toString()));
    }

    @Test
    @Transactional
    void getNonExistingAppNotification() throws Exception {
        // Get the appNotification
        restAppNotificationMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingAppNotification() throws Exception {
        // Initialize the database
        insertedAppNotification = appNotificationRepository.saveAndFlush(appNotification);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the appNotification
        AppNotification updatedAppNotification = appNotificationRepository.findById(appNotification.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedAppNotification are not directly saved in db
        em.detach(updatedAppNotification);
        updatedAppNotification
            .notificationType(UPDATED_NOTIFICATION_TYPE)
            .status(UPDATED_STATUS)
            .title(UPDATED_TITLE)
            .message(UPDATED_MESSAGE)
            .actionUrl(UPDATED_ACTION_URL)
            .createdAt(UPDATED_CREATED_AT)
            .readAt(UPDATED_READ_AT);
        AppNotificationDTO appNotificationDTO = appNotificationMapper.toDto(updatedAppNotification);

        restAppNotificationMockMvc
            .perform(
                put(ENTITY_API_URL_ID, appNotificationDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(appNotificationDTO))
            )
            .andExpect(status().isOk());

        // Validate the AppNotification in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedAppNotificationToMatchAllProperties(updatedAppNotification);
    }

    @Test
    @Transactional
    void putNonExistingAppNotification() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        appNotification.setId(longCount.incrementAndGet());

        // Create the AppNotification
        AppNotificationDTO appNotificationDTO = appNotificationMapper.toDto(appNotification);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restAppNotificationMockMvc
            .perform(
                put(ENTITY_API_URL_ID, appNotificationDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(appNotificationDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the AppNotification in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchAppNotification() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        appNotification.setId(longCount.incrementAndGet());

        // Create the AppNotification
        AppNotificationDTO appNotificationDTO = appNotificationMapper.toDto(appNotification);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restAppNotificationMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(appNotificationDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the AppNotification in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamAppNotification() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        appNotification.setId(longCount.incrementAndGet());

        // Create the AppNotification
        AppNotificationDTO appNotificationDTO = appNotificationMapper.toDto(appNotification);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restAppNotificationMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(appNotificationDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the AppNotification in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateAppNotificationWithPatch() throws Exception {
        // Initialize the database
        insertedAppNotification = appNotificationRepository.saveAndFlush(appNotification);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the appNotification using partial update
        AppNotification partialUpdatedAppNotification = new AppNotification();
        partialUpdatedAppNotification.setId(appNotification.getId());

        partialUpdatedAppNotification
            .notificationType(UPDATED_NOTIFICATION_TYPE)
            .status(UPDATED_STATUS)
            .title(UPDATED_TITLE)
            .message(UPDATED_MESSAGE)
            .actionUrl(UPDATED_ACTION_URL)
            .readAt(UPDATED_READ_AT);

        restAppNotificationMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedAppNotification.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedAppNotification))
            )
            .andExpect(status().isOk());

        // Validate the AppNotification in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertAppNotificationUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedAppNotification, appNotification),
            getPersistedAppNotification(appNotification)
        );
    }

    @Test
    @Transactional
    void fullUpdateAppNotificationWithPatch() throws Exception {
        // Initialize the database
        insertedAppNotification = appNotificationRepository.saveAndFlush(appNotification);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the appNotification using partial update
        AppNotification partialUpdatedAppNotification = new AppNotification();
        partialUpdatedAppNotification.setId(appNotification.getId());

        partialUpdatedAppNotification
            .notificationType(UPDATED_NOTIFICATION_TYPE)
            .status(UPDATED_STATUS)
            .title(UPDATED_TITLE)
            .message(UPDATED_MESSAGE)
            .actionUrl(UPDATED_ACTION_URL)
            .createdAt(UPDATED_CREATED_AT)
            .readAt(UPDATED_READ_AT);

        restAppNotificationMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedAppNotification.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedAppNotification))
            )
            .andExpect(status().isOk());

        // Validate the AppNotification in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertAppNotificationUpdatableFieldsEquals(
            partialUpdatedAppNotification,
            getPersistedAppNotification(partialUpdatedAppNotification)
        );
    }

    @Test
    @Transactional
    void patchNonExistingAppNotification() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        appNotification.setId(longCount.incrementAndGet());

        // Create the AppNotification
        AppNotificationDTO appNotificationDTO = appNotificationMapper.toDto(appNotification);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restAppNotificationMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, appNotificationDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(appNotificationDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the AppNotification in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchAppNotification() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        appNotification.setId(longCount.incrementAndGet());

        // Create the AppNotification
        AppNotificationDTO appNotificationDTO = appNotificationMapper.toDto(appNotification);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restAppNotificationMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(appNotificationDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the AppNotification in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamAppNotification() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        appNotification.setId(longCount.incrementAndGet());

        // Create the AppNotification
        AppNotificationDTO appNotificationDTO = appNotificationMapper.toDto(appNotification);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restAppNotificationMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(appNotificationDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the AppNotification in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteAppNotification() throws Exception {
        // Initialize the database
        insertedAppNotification = appNotificationRepository.saveAndFlush(appNotification);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the appNotification
        restAppNotificationMockMvc
            .perform(delete(ENTITY_API_URL_ID, appNotification.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return appNotificationRepository.count();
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

    protected AppNotification getPersistedAppNotification(AppNotification appNotification) {
        return appNotificationRepository.findById(appNotification.getId()).orElseThrow();
    }

    protected void assertPersistedAppNotificationToMatchAllProperties(AppNotification expectedAppNotification) {
        assertAppNotificationAllPropertiesEquals(expectedAppNotification, getPersistedAppNotification(expectedAppNotification));
    }

    protected void assertPersistedAppNotificationToMatchUpdatableProperties(AppNotification expectedAppNotification) {
        assertAppNotificationAllUpdatablePropertiesEquals(expectedAppNotification, getPersistedAppNotification(expectedAppNotification));
    }
}
