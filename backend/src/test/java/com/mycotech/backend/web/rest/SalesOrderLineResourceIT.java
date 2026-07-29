package com.mycotech.backend.web.rest;

import static com.mycotech.backend.domain.SalesOrderLineAsserts.*;
import static com.mycotech.backend.web.rest.TestUtil.createUpdateProxyForBean;
import static com.mycotech.backend.web.rest.TestUtil.sameNumber;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mycotech.backend.IntegrationTest;
import com.mycotech.backend.domain.Product;
import com.mycotech.backend.domain.SalesOrder;
import com.mycotech.backend.domain.SalesOrderLine;
import com.mycotech.backend.repository.SalesOrderLineRepository;
import com.mycotech.backend.service.SalesOrderLineService;
import com.mycotech.backend.service.dto.SalesOrderLineDTO;
import com.mycotech.backend.service.mapper.SalesOrderLineMapper;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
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
 * Integration tests for the {@link SalesOrderLineResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class SalesOrderLineResourceIT {

    private static final BigDecimal DEFAULT_QUANTITY = new BigDecimal(0);
    private static final BigDecimal UPDATED_QUANTITY = new BigDecimal(1);

    private static final BigDecimal DEFAULT_UNIT_PRICE = new BigDecimal(0);
    private static final BigDecimal UPDATED_UNIT_PRICE = new BigDecimal(1);

    private static final BigDecimal DEFAULT_LINE_TOTAL = new BigDecimal(0);
    private static final BigDecimal UPDATED_LINE_TOTAL = new BigDecimal(1);

    private static final String ENTITY_API_URL = "/api/sales-order-lines";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private SalesOrderLineRepository salesOrderLineRepository;

    @Mock
    private SalesOrderLineRepository salesOrderLineRepositoryMock;

    @Autowired
    private SalesOrderLineMapper salesOrderLineMapper;

    @Mock
    private SalesOrderLineService salesOrderLineServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restSalesOrderLineMockMvc;

    private SalesOrderLine salesOrderLine;

    private SalesOrderLine insertedSalesOrderLine;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static SalesOrderLine createEntity(EntityManager em) {
        SalesOrderLine salesOrderLine = new SalesOrderLine()
            .quantity(DEFAULT_QUANTITY)
            .unitPrice(DEFAULT_UNIT_PRICE)
            .lineTotal(DEFAULT_LINE_TOTAL);
        // Add required entity
        SalesOrder salesOrder;
        if (TestUtil.findAll(em, SalesOrder.class).isEmpty()) {
            salesOrder = SalesOrderResourceIT.createEntity(em);
            em.persist(salesOrder);
            em.flush();
        } else {
            salesOrder = TestUtil.findAll(em, SalesOrder.class).get(0);
        }
        salesOrderLine.setSalesOrder(salesOrder);
        // Add required entity
        Product product;
        if (TestUtil.findAll(em, Product.class).isEmpty()) {
            product = ProductResourceIT.createEntity(em);
            em.persist(product);
            em.flush();
        } else {
            product = TestUtil.findAll(em, Product.class).get(0);
        }
        salesOrderLine.setProduct(product);
        return salesOrderLine;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static SalesOrderLine createUpdatedEntity(EntityManager em) {
        SalesOrderLine updatedSalesOrderLine = new SalesOrderLine()
            .quantity(UPDATED_QUANTITY)
            .unitPrice(UPDATED_UNIT_PRICE)
            .lineTotal(UPDATED_LINE_TOTAL);
        // Add required entity
        SalesOrder salesOrder;
        if (TestUtil.findAll(em, SalesOrder.class).isEmpty()) {
            salesOrder = SalesOrderResourceIT.createUpdatedEntity(em);
            em.persist(salesOrder);
            em.flush();
        } else {
            salesOrder = TestUtil.findAll(em, SalesOrder.class).get(0);
        }
        updatedSalesOrderLine.setSalesOrder(salesOrder);
        // Add required entity
        Product product;
        if (TestUtil.findAll(em, Product.class).isEmpty()) {
            product = ProductResourceIT.createUpdatedEntity(em);
            em.persist(product);
            em.flush();
        } else {
            product = TestUtil.findAll(em, Product.class).get(0);
        }
        updatedSalesOrderLine.setProduct(product);
        return updatedSalesOrderLine;
    }

    @BeforeEach
    void initTest() {
        salesOrderLine = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedSalesOrderLine != null) {
            salesOrderLineRepository.delete(insertedSalesOrderLine);
            insertedSalesOrderLine = null;
        }
    }

    @Test
    @Transactional
    void createSalesOrderLine() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the SalesOrderLine
        SalesOrderLineDTO salesOrderLineDTO = salesOrderLineMapper.toDto(salesOrderLine);
        var returnedSalesOrderLineDTO = om.readValue(
            restSalesOrderLineMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(salesOrderLineDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            SalesOrderLineDTO.class
        );

        // Validate the SalesOrderLine in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedSalesOrderLine = salesOrderLineMapper.toEntity(returnedSalesOrderLineDTO);
        assertSalesOrderLineUpdatableFieldsEquals(returnedSalesOrderLine, getPersistedSalesOrderLine(returnedSalesOrderLine));

        insertedSalesOrderLine = returnedSalesOrderLine;
    }

    @Test
    @Transactional
    void createSalesOrderLineWithExistingId() throws Exception {
        // Create the SalesOrderLine with an existing ID
        salesOrderLine.setId(1L);
        SalesOrderLineDTO salesOrderLineDTO = salesOrderLineMapper.toDto(salesOrderLine);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restSalesOrderLineMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(salesOrderLineDTO)))
            .andExpect(status().isBadRequest());

        // Validate the SalesOrderLine in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkQuantityIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        salesOrderLine.setQuantity(null);

        // Create the SalesOrderLine, which fails.
        SalesOrderLineDTO salesOrderLineDTO = salesOrderLineMapper.toDto(salesOrderLine);

        restSalesOrderLineMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(salesOrderLineDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkUnitPriceIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        salesOrderLine.setUnitPrice(null);

        // Create the SalesOrderLine, which fails.
        SalesOrderLineDTO salesOrderLineDTO = salesOrderLineMapper.toDto(salesOrderLine);

        restSalesOrderLineMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(salesOrderLineDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkLineTotalIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        salesOrderLine.setLineTotal(null);

        // Create the SalesOrderLine, which fails.
        SalesOrderLineDTO salesOrderLineDTO = salesOrderLineMapper.toDto(salesOrderLine);

        restSalesOrderLineMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(salesOrderLineDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllSalesOrderLines() throws Exception {
        // Initialize the database
        insertedSalesOrderLine = salesOrderLineRepository.saveAndFlush(salesOrderLine);

        // Get all the salesOrderLineList
        restSalesOrderLineMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(salesOrderLine.getId().intValue())))
            .andExpect(jsonPath("$.[*].quantity").value(hasItem(sameNumber(DEFAULT_QUANTITY))))
            .andExpect(jsonPath("$.[*].unitPrice").value(hasItem(sameNumber(DEFAULT_UNIT_PRICE))))
            .andExpect(jsonPath("$.[*].lineTotal").value(hasItem(sameNumber(DEFAULT_LINE_TOTAL))));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllSalesOrderLinesWithEagerRelationshipsIsEnabled() throws Exception {
        when(salesOrderLineServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restSalesOrderLineMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(salesOrderLineServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllSalesOrderLinesWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(salesOrderLineServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restSalesOrderLineMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(salesOrderLineRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getSalesOrderLine() throws Exception {
        // Initialize the database
        insertedSalesOrderLine = salesOrderLineRepository.saveAndFlush(salesOrderLine);

        // Get the salesOrderLine
        restSalesOrderLineMockMvc
            .perform(get(ENTITY_API_URL_ID, salesOrderLine.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(salesOrderLine.getId().intValue()))
            .andExpect(jsonPath("$.quantity").value(sameNumber(DEFAULT_QUANTITY)))
            .andExpect(jsonPath("$.unitPrice").value(sameNumber(DEFAULT_UNIT_PRICE)))
            .andExpect(jsonPath("$.lineTotal").value(sameNumber(DEFAULT_LINE_TOTAL)));
    }

    @Test
    @Transactional
    void getNonExistingSalesOrderLine() throws Exception {
        // Get the salesOrderLine
        restSalesOrderLineMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingSalesOrderLine() throws Exception {
        // Initialize the database
        insertedSalesOrderLine = salesOrderLineRepository.saveAndFlush(salesOrderLine);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the salesOrderLine
        SalesOrderLine updatedSalesOrderLine = salesOrderLineRepository.findById(salesOrderLine.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedSalesOrderLine are not directly saved in db
        em.detach(updatedSalesOrderLine);
        updatedSalesOrderLine.quantity(UPDATED_QUANTITY).unitPrice(UPDATED_UNIT_PRICE).lineTotal(UPDATED_LINE_TOTAL);
        SalesOrderLineDTO salesOrderLineDTO = salesOrderLineMapper.toDto(updatedSalesOrderLine);

        restSalesOrderLineMockMvc
            .perform(
                put(ENTITY_API_URL_ID, salesOrderLineDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(salesOrderLineDTO))
            )
            .andExpect(status().isOk());

        // Validate the SalesOrderLine in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedSalesOrderLineToMatchAllProperties(updatedSalesOrderLine);
    }

    @Test
    @Transactional
    void putNonExistingSalesOrderLine() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        salesOrderLine.setId(longCount.incrementAndGet());

        // Create the SalesOrderLine
        SalesOrderLineDTO salesOrderLineDTO = salesOrderLineMapper.toDto(salesOrderLine);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restSalesOrderLineMockMvc
            .perform(
                put(ENTITY_API_URL_ID, salesOrderLineDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(salesOrderLineDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the SalesOrderLine in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchSalesOrderLine() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        salesOrderLine.setId(longCount.incrementAndGet());

        // Create the SalesOrderLine
        SalesOrderLineDTO salesOrderLineDTO = salesOrderLineMapper.toDto(salesOrderLine);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restSalesOrderLineMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(salesOrderLineDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the SalesOrderLine in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamSalesOrderLine() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        salesOrderLine.setId(longCount.incrementAndGet());

        // Create the SalesOrderLine
        SalesOrderLineDTO salesOrderLineDTO = salesOrderLineMapper.toDto(salesOrderLine);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restSalesOrderLineMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(salesOrderLineDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the SalesOrderLine in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateSalesOrderLineWithPatch() throws Exception {
        // Initialize the database
        insertedSalesOrderLine = salesOrderLineRepository.saveAndFlush(salesOrderLine);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the salesOrderLine using partial update
        SalesOrderLine partialUpdatedSalesOrderLine = new SalesOrderLine();
        partialUpdatedSalesOrderLine.setId(salesOrderLine.getId());

        partialUpdatedSalesOrderLine.lineTotal(UPDATED_LINE_TOTAL);

        restSalesOrderLineMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedSalesOrderLine.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedSalesOrderLine))
            )
            .andExpect(status().isOk());

        // Validate the SalesOrderLine in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertSalesOrderLineUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedSalesOrderLine, salesOrderLine),
            getPersistedSalesOrderLine(salesOrderLine)
        );
    }

    @Test
    @Transactional
    void fullUpdateSalesOrderLineWithPatch() throws Exception {
        // Initialize the database
        insertedSalesOrderLine = salesOrderLineRepository.saveAndFlush(salesOrderLine);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the salesOrderLine using partial update
        SalesOrderLine partialUpdatedSalesOrderLine = new SalesOrderLine();
        partialUpdatedSalesOrderLine.setId(salesOrderLine.getId());

        partialUpdatedSalesOrderLine.quantity(UPDATED_QUANTITY).unitPrice(UPDATED_UNIT_PRICE).lineTotal(UPDATED_LINE_TOTAL);

        restSalesOrderLineMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedSalesOrderLine.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedSalesOrderLine))
            )
            .andExpect(status().isOk());

        // Validate the SalesOrderLine in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertSalesOrderLineUpdatableFieldsEquals(partialUpdatedSalesOrderLine, getPersistedSalesOrderLine(partialUpdatedSalesOrderLine));
    }

    @Test
    @Transactional
    void patchNonExistingSalesOrderLine() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        salesOrderLine.setId(longCount.incrementAndGet());

        // Create the SalesOrderLine
        SalesOrderLineDTO salesOrderLineDTO = salesOrderLineMapper.toDto(salesOrderLine);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restSalesOrderLineMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, salesOrderLineDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(salesOrderLineDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the SalesOrderLine in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchSalesOrderLine() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        salesOrderLine.setId(longCount.incrementAndGet());

        // Create the SalesOrderLine
        SalesOrderLineDTO salesOrderLineDTO = salesOrderLineMapper.toDto(salesOrderLine);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restSalesOrderLineMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(salesOrderLineDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the SalesOrderLine in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamSalesOrderLine() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        salesOrderLine.setId(longCount.incrementAndGet());

        // Create the SalesOrderLine
        SalesOrderLineDTO salesOrderLineDTO = salesOrderLineMapper.toDto(salesOrderLine);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restSalesOrderLineMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(salesOrderLineDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the SalesOrderLine in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteSalesOrderLine() throws Exception {
        // Initialize the database
        insertedSalesOrderLine = salesOrderLineRepository.saveAndFlush(salesOrderLine);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the salesOrderLine
        restSalesOrderLineMockMvc
            .perform(delete(ENTITY_API_URL_ID, salesOrderLine.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return salesOrderLineRepository.count();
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

    protected SalesOrderLine getPersistedSalesOrderLine(SalesOrderLine salesOrderLine) {
        return salesOrderLineRepository.findById(salesOrderLine.getId()).orElseThrow();
    }

    protected void assertPersistedSalesOrderLineToMatchAllProperties(SalesOrderLine expectedSalesOrderLine) {
        assertSalesOrderLineAllPropertiesEquals(expectedSalesOrderLine, getPersistedSalesOrderLine(expectedSalesOrderLine));
    }

    protected void assertPersistedSalesOrderLineToMatchUpdatableProperties(SalesOrderLine expectedSalesOrderLine) {
        assertSalesOrderLineAllUpdatablePropertiesEquals(expectedSalesOrderLine, getPersistedSalesOrderLine(expectedSalesOrderLine));
    }
}
