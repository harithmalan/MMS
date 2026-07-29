package com.mycotech.backend.web.rest;

import static com.mycotech.backend.domain.FarmMemberAsserts.*;
import static com.mycotech.backend.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mycotech.backend.IntegrationTest;
import com.mycotech.backend.domain.Farm;
import com.mycotech.backend.domain.FarmMember;
import com.mycotech.backend.domain.User;
import com.mycotech.backend.domain.enumeration.MemberRole;
import com.mycotech.backend.repository.FarmMemberRepository;
import com.mycotech.backend.repository.UserRepository;
import com.mycotech.backend.service.FarmMemberService;
import com.mycotech.backend.service.dto.FarmMemberDTO;
import com.mycotech.backend.service.mapper.FarmMemberMapper;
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
 * Integration tests for the {@link FarmMemberResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class FarmMemberResourceIT {

    private static final MemberRole DEFAULT_ROLE = MemberRole.OWNER;
    private static final MemberRole UPDATED_ROLE = MemberRole.MANAGER;

    private static final Boolean DEFAULT_ACTIVE = false;
    private static final Boolean UPDATED_ACTIVE = true;

    private static final Instant DEFAULT_INVITED_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_INVITED_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Instant DEFAULT_JOINED_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_JOINED_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String ENTITY_API_URL = "/api/farm-members";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private FarmMemberRepository farmMemberRepository;

    @Autowired
    private UserRepository userRepository;

    @Mock
    private FarmMemberRepository farmMemberRepositoryMock;

    @Autowired
    private FarmMemberMapper farmMemberMapper;

    @Mock
    private FarmMemberService farmMemberServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restFarmMemberMockMvc;

    private FarmMember farmMember;

    private FarmMember insertedFarmMember;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static FarmMember createEntity(EntityManager em) {
        FarmMember farmMember = new FarmMember()
            .role(DEFAULT_ROLE)
            .active(DEFAULT_ACTIVE)
            .invitedAt(DEFAULT_INVITED_AT)
            .joinedAt(DEFAULT_JOINED_AT);
        // Add required entity
        Farm farm;
        if (TestUtil.findAll(em, Farm.class).isEmpty()) {
            farm = FarmResourceIT.createEntity();
            em.persist(farm);
            em.flush();
        } else {
            farm = TestUtil.findAll(em, Farm.class).get(0);
        }
        farmMember.setFarm(farm);
        // Add required entity
        User user = UserResourceIT.createEntity();
        em.persist(user);
        em.flush();
        farmMember.setUser(user);
        return farmMember;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static FarmMember createUpdatedEntity(EntityManager em) {
        FarmMember updatedFarmMember = new FarmMember()
            .role(UPDATED_ROLE)
            .active(UPDATED_ACTIVE)
            .invitedAt(UPDATED_INVITED_AT)
            .joinedAt(UPDATED_JOINED_AT);
        // Add required entity
        Farm farm;
        if (TestUtil.findAll(em, Farm.class).isEmpty()) {
            farm = FarmResourceIT.createUpdatedEntity();
            em.persist(farm);
            em.flush();
        } else {
            farm = TestUtil.findAll(em, Farm.class).get(0);
        }
        updatedFarmMember.setFarm(farm);
        // Add required entity
        User user = UserResourceIT.createEntity();
        em.persist(user);
        em.flush();
        updatedFarmMember.setUser(user);
        return updatedFarmMember;
    }

    @BeforeEach
    void initTest() {
        farmMember = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedFarmMember != null) {
            farmMemberRepository.delete(insertedFarmMember);
            insertedFarmMember = null;
        }
    }

    @Test
    @Transactional
    void createFarmMember() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the FarmMember
        FarmMemberDTO farmMemberDTO = farmMemberMapper.toDto(farmMember);
        var returnedFarmMemberDTO = om.readValue(
            restFarmMemberMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(farmMemberDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            FarmMemberDTO.class
        );

        // Validate the FarmMember in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedFarmMember = farmMemberMapper.toEntity(returnedFarmMemberDTO);
        assertFarmMemberUpdatableFieldsEquals(returnedFarmMember, getPersistedFarmMember(returnedFarmMember));

        insertedFarmMember = returnedFarmMember;
    }

    @Test
    @Transactional
    void createFarmMemberWithExistingId() throws Exception {
        // Create the FarmMember with an existing ID
        farmMember.setId(1L);
        FarmMemberDTO farmMemberDTO = farmMemberMapper.toDto(farmMember);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restFarmMemberMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(farmMemberDTO)))
            .andExpect(status().isBadRequest());

        // Validate the FarmMember in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkRoleIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        farmMember.setRole(null);

        // Create the FarmMember, which fails.
        FarmMemberDTO farmMemberDTO = farmMemberMapper.toDto(farmMember);

        restFarmMemberMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(farmMemberDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkActiveIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        farmMember.setActive(null);

        // Create the FarmMember, which fails.
        FarmMemberDTO farmMemberDTO = farmMemberMapper.toDto(farmMember);

        restFarmMemberMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(farmMemberDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllFarmMembers() throws Exception {
        // Initialize the database
        insertedFarmMember = farmMemberRepository.saveAndFlush(farmMember);

        // Get all the farmMemberList
        restFarmMemberMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(farmMember.getId().intValue())))
            .andExpect(jsonPath("$.[*].role").value(hasItem(DEFAULT_ROLE.toString())))
            .andExpect(jsonPath("$.[*].active").value(hasItem(DEFAULT_ACTIVE)))
            .andExpect(jsonPath("$.[*].invitedAt").value(hasItem(DEFAULT_INVITED_AT.toString())))
            .andExpect(jsonPath("$.[*].joinedAt").value(hasItem(DEFAULT_JOINED_AT.toString())));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllFarmMembersWithEagerRelationshipsIsEnabled() throws Exception {
        when(farmMemberServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restFarmMemberMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(farmMemberServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllFarmMembersWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(farmMemberServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restFarmMemberMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(farmMemberRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getFarmMember() throws Exception {
        // Initialize the database
        insertedFarmMember = farmMemberRepository.saveAndFlush(farmMember);

        // Get the farmMember
        restFarmMemberMockMvc
            .perform(get(ENTITY_API_URL_ID, farmMember.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(farmMember.getId().intValue()))
            .andExpect(jsonPath("$.role").value(DEFAULT_ROLE.toString()))
            .andExpect(jsonPath("$.active").value(DEFAULT_ACTIVE))
            .andExpect(jsonPath("$.invitedAt").value(DEFAULT_INVITED_AT.toString()))
            .andExpect(jsonPath("$.joinedAt").value(DEFAULT_JOINED_AT.toString()));
    }

    @Test
    @Transactional
    void getNonExistingFarmMember() throws Exception {
        // Get the farmMember
        restFarmMemberMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingFarmMember() throws Exception {
        // Initialize the database
        insertedFarmMember = farmMemberRepository.saveAndFlush(farmMember);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the farmMember
        FarmMember updatedFarmMember = farmMemberRepository.findById(farmMember.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedFarmMember are not directly saved in db
        em.detach(updatedFarmMember);
        updatedFarmMember.role(UPDATED_ROLE).active(UPDATED_ACTIVE).invitedAt(UPDATED_INVITED_AT).joinedAt(UPDATED_JOINED_AT);
        FarmMemberDTO farmMemberDTO = farmMemberMapper.toDto(updatedFarmMember);

        restFarmMemberMockMvc
            .perform(
                put(ENTITY_API_URL_ID, farmMemberDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(farmMemberDTO))
            )
            .andExpect(status().isOk());

        // Validate the FarmMember in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedFarmMemberToMatchAllProperties(updatedFarmMember);
    }

    @Test
    @Transactional
    void putNonExistingFarmMember() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        farmMember.setId(longCount.incrementAndGet());

        // Create the FarmMember
        FarmMemberDTO farmMemberDTO = farmMemberMapper.toDto(farmMember);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restFarmMemberMockMvc
            .perform(
                put(ENTITY_API_URL_ID, farmMemberDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(farmMemberDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the FarmMember in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchFarmMember() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        farmMember.setId(longCount.incrementAndGet());

        // Create the FarmMember
        FarmMemberDTO farmMemberDTO = farmMemberMapper.toDto(farmMember);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restFarmMemberMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(farmMemberDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the FarmMember in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamFarmMember() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        farmMember.setId(longCount.incrementAndGet());

        // Create the FarmMember
        FarmMemberDTO farmMemberDTO = farmMemberMapper.toDto(farmMember);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restFarmMemberMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(farmMemberDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the FarmMember in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateFarmMemberWithPatch() throws Exception {
        // Initialize the database
        insertedFarmMember = farmMemberRepository.saveAndFlush(farmMember);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the farmMember using partial update
        FarmMember partialUpdatedFarmMember = new FarmMember();
        partialUpdatedFarmMember.setId(farmMember.getId());

        partialUpdatedFarmMember.role(UPDATED_ROLE);

        restFarmMemberMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedFarmMember.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedFarmMember))
            )
            .andExpect(status().isOk());

        // Validate the FarmMember in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertFarmMemberUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedFarmMember, farmMember),
            getPersistedFarmMember(farmMember)
        );
    }

    @Test
    @Transactional
    void fullUpdateFarmMemberWithPatch() throws Exception {
        // Initialize the database
        insertedFarmMember = farmMemberRepository.saveAndFlush(farmMember);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the farmMember using partial update
        FarmMember partialUpdatedFarmMember = new FarmMember();
        partialUpdatedFarmMember.setId(farmMember.getId());

        partialUpdatedFarmMember.role(UPDATED_ROLE).active(UPDATED_ACTIVE).invitedAt(UPDATED_INVITED_AT).joinedAt(UPDATED_JOINED_AT);

        restFarmMemberMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedFarmMember.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedFarmMember))
            )
            .andExpect(status().isOk());

        // Validate the FarmMember in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertFarmMemberUpdatableFieldsEquals(partialUpdatedFarmMember, getPersistedFarmMember(partialUpdatedFarmMember));
    }

    @Test
    @Transactional
    void patchNonExistingFarmMember() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        farmMember.setId(longCount.incrementAndGet());

        // Create the FarmMember
        FarmMemberDTO farmMemberDTO = farmMemberMapper.toDto(farmMember);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restFarmMemberMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, farmMemberDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(farmMemberDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the FarmMember in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchFarmMember() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        farmMember.setId(longCount.incrementAndGet());

        // Create the FarmMember
        FarmMemberDTO farmMemberDTO = farmMemberMapper.toDto(farmMember);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restFarmMemberMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(farmMemberDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the FarmMember in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamFarmMember() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        farmMember.setId(longCount.incrementAndGet());

        // Create the FarmMember
        FarmMemberDTO farmMemberDTO = farmMemberMapper.toDto(farmMember);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restFarmMemberMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(farmMemberDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the FarmMember in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteFarmMember() throws Exception {
        // Initialize the database
        insertedFarmMember = farmMemberRepository.saveAndFlush(farmMember);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the farmMember
        restFarmMemberMockMvc
            .perform(delete(ENTITY_API_URL_ID, farmMember.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return farmMemberRepository.count();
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

    protected FarmMember getPersistedFarmMember(FarmMember farmMember) {
        return farmMemberRepository.findById(farmMember.getId()).orElseThrow();
    }

    protected void assertPersistedFarmMemberToMatchAllProperties(FarmMember expectedFarmMember) {
        assertFarmMemberAllPropertiesEquals(expectedFarmMember, getPersistedFarmMember(expectedFarmMember));
    }

    protected void assertPersistedFarmMemberToMatchUpdatableProperties(FarmMember expectedFarmMember) {
        assertFarmMemberAllUpdatablePropertiesEquals(expectedFarmMember, getPersistedFarmMember(expectedFarmMember));
    }
}
