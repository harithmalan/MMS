package com.mycotech.backend.web.rest;

import static com.mycotech.backend.domain.SalesOrderAsserts.*;
import static com.mycotech.backend.web.rest.TestUtil.createUpdateProxyForBean;
import static com.mycotech.backend.web.rest.TestUtil.sameNumber;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mycotech.backend.IntegrationTest;
import com.mycotech.backend.domain.Customer;
import com.mycotech.backend.domain.Farm;
import com.mycotech.backend.domain.SalesOrder;
import com.mycotech.backend.domain.enumeration.OrderStatus;
import com.mycotech.backend.domain.enumeration.PaymentStatus;
import com.mycotech.backend.repository.SalesOrderRepository;
import com.mycotech.backend.service.SalesOrderService;
import com.mycotech.backend.service.dto.SalesOrderDTO;
import com.mycotech.backend.service.mapper.SalesOrderMapper;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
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
 * Integration tests for the {@link SalesOrderResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class SalesOrderResourceIT {

    private static final String DEFAULT_ORDER_NUMBER = "AAAAAAAAAA";
    private static final String UPDATED_ORDER_NUMBER = "BBBBBBBBBB";

    private static final OrderStatus DEFAULT_STATUS = OrderStatus.DRAFT;
    private static final OrderStatus UPDATED_STATUS = OrderStatus.CONFIRMED;

    private static final PaymentStatus DEFAULT_PAYMENT_STATUS = PaymentStatus.UNPAID;
    private static final PaymentStatus UPDATED_PAYMENT_STATUS = PaymentStatus.PARTIAL;

    private static final String DEFAULT_CHANNEL = "AAAAAAAAAA";
    private static final String UPDATED_CHANNEL = "BBBBBBBBBB";

    private static final Instant DEFAULT_ORDERED_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_ORDERED_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final LocalDate DEFAULT_REQUESTED_DELIVERY_DATE = LocalDate.ofEpochDay(0L);
    private static final LocalDate UPDATED_REQUESTED_DELIVERY_DATE = LocalDate.now(ZoneId.systemDefault());

    private static final BigDecimal DEFAULT_SUBTOTAL_AMOUNT = new BigDecimal(0);
    private static final BigDecimal UPDATED_SUBTOTAL_AMOUNT = new BigDecimal(1);

    private static final BigDecimal DEFAULT_DISCOUNT_AMOUNT = new BigDecimal(0);
    private static final BigDecimal UPDATED_DISCOUNT_AMOUNT = new BigDecimal(1);

    private static final BigDecimal DEFAULT_TOTAL_AMOUNT = new BigDecimal(0);
    private static final BigDecimal UPDATED_TOTAL_AMOUNT = new BigDecimal(1);

    private static final String DEFAULT_NOTES = "AAAAAAAAAA";
    private static final String UPDATED_NOTES = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/sales-orders";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private SalesOrderRepository salesOrderRepository;

    @Mock
    private SalesOrderRepository salesOrderRepositoryMock;

    @Autowired
    private SalesOrderMapper salesOrderMapper;

    @Mock
    private SalesOrderService salesOrderServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restSalesOrderMockMvc;

    private SalesOrder salesOrder;

    private SalesOrder insertedSalesOrder;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static SalesOrder createEntity(EntityManager em) {
        SalesOrder salesOrder = new SalesOrder()
            .orderNumber(DEFAULT_ORDER_NUMBER)
            .status(DEFAULT_STATUS)
            .paymentStatus(DEFAULT_PAYMENT_STATUS)
            .channel(DEFAULT_CHANNEL)
            .orderedAt(DEFAULT_ORDERED_AT)
            .requestedDeliveryDate(DEFAULT_REQUESTED_DELIVERY_DATE)
            .subtotalAmount(DEFAULT_SUBTOTAL_AMOUNT)
            .discountAmount(DEFAULT_DISCOUNT_AMOUNT)
            .totalAmount(DEFAULT_TOTAL_AMOUNT)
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
        salesOrder.setFarm(farm);
        // Add required entity
        Customer customer;
        if (TestUtil.findAll(em, Customer.class).isEmpty()) {
            customer = CustomerResourceIT.createEntity(em);
            em.persist(customer);
            em.flush();
        } else {
            customer = TestUtil.findAll(em, Customer.class).get(0);
        }
        salesOrder.setCustomer(customer);
        return salesOrder;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static SalesOrder createUpdatedEntity(EntityManager em) {
        SalesOrder updatedSalesOrder = new SalesOrder()
            .orderNumber(UPDATED_ORDER_NUMBER)
            .status(UPDATED_STATUS)
            .paymentStatus(UPDATED_PAYMENT_STATUS)
            .channel(UPDATED_CHANNEL)
            .orderedAt(UPDATED_ORDERED_AT)
            .requestedDeliveryDate(UPDATED_REQUESTED_DELIVERY_DATE)
            .subtotalAmount(UPDATED_SUBTOTAL_AMOUNT)
            .discountAmount(UPDATED_DISCOUNT_AMOUNT)
            .totalAmount(UPDATED_TOTAL_AMOUNT)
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
        updatedSalesOrder.setFarm(farm);
        // Add required entity
        Customer customer;
        if (TestUtil.findAll(em, Customer.class).isEmpty()) {
            customer = CustomerResourceIT.createUpdatedEntity(em);
            em.persist(customer);
            em.flush();
        } else {
            customer = TestUtil.findAll(em, Customer.class).get(0);
        }
        updatedSalesOrder.setCustomer(customer);
        return updatedSalesOrder;
    }

    @BeforeEach
    void initTest() {
        salesOrder = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedSalesOrder != null) {
            salesOrderRepository.delete(insertedSalesOrder);
            insertedSalesOrder = null;
        }
    }

    @Test
    @Transactional
    void createSalesOrder() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the SalesOrder
        SalesOrderDTO salesOrderDTO = salesOrderMapper.toDto(salesOrder);
        var returnedSalesOrderDTO = om.readValue(
            restSalesOrderMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(salesOrderDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            SalesOrderDTO.class
        );

        // Validate the SalesOrder in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedSalesOrder = salesOrderMapper.toEntity(returnedSalesOrderDTO);
        assertSalesOrderUpdatableFieldsEquals(returnedSalesOrder, getPersistedSalesOrder(returnedSalesOrder));

        insertedSalesOrder = returnedSalesOrder;
    }

    @Test
    @Transactional
    void createSalesOrderWithExistingId() throws Exception {
        // Create the SalesOrder with an existing ID
        salesOrder.setId(1L);
        SalesOrderDTO salesOrderDTO = salesOrderMapper.toDto(salesOrder);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restSalesOrderMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(salesOrderDTO)))
            .andExpect(status().isBadRequest());

        // Validate the SalesOrder in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkOrderNumberIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        salesOrder.setOrderNumber(null);

        // Create the SalesOrder, which fails.
        SalesOrderDTO salesOrderDTO = salesOrderMapper.toDto(salesOrder);

        restSalesOrderMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(salesOrderDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkStatusIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        salesOrder.setStatus(null);

        // Create the SalesOrder, which fails.
        SalesOrderDTO salesOrderDTO = salesOrderMapper.toDto(salesOrder);

        restSalesOrderMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(salesOrderDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkPaymentStatusIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        salesOrder.setPaymentStatus(null);

        // Create the SalesOrder, which fails.
        SalesOrderDTO salesOrderDTO = salesOrderMapper.toDto(salesOrder);

        restSalesOrderMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(salesOrderDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkOrderedAtIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        salesOrder.setOrderedAt(null);

        // Create the SalesOrder, which fails.
        SalesOrderDTO salesOrderDTO = salesOrderMapper.toDto(salesOrder);

        restSalesOrderMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(salesOrderDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllSalesOrders() throws Exception {
        // Initialize the database
        insertedSalesOrder = salesOrderRepository.saveAndFlush(salesOrder);

        // Get all the salesOrderList
        restSalesOrderMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(salesOrder.getId().intValue())))
            .andExpect(jsonPath("$.[*].orderNumber").value(hasItem(DEFAULT_ORDER_NUMBER)))
            .andExpect(jsonPath("$.[*].status").value(hasItem(DEFAULT_STATUS.toString())))
            .andExpect(jsonPath("$.[*].paymentStatus").value(hasItem(DEFAULT_PAYMENT_STATUS.toString())))
            .andExpect(jsonPath("$.[*].channel").value(hasItem(DEFAULT_CHANNEL)))
            .andExpect(jsonPath("$.[*].orderedAt").value(hasItem(DEFAULT_ORDERED_AT.toString())))
            .andExpect(jsonPath("$.[*].requestedDeliveryDate").value(hasItem(DEFAULT_REQUESTED_DELIVERY_DATE.toString())))
            .andExpect(jsonPath("$.[*].subtotalAmount").value(hasItem(sameNumber(DEFAULT_SUBTOTAL_AMOUNT))))
            .andExpect(jsonPath("$.[*].discountAmount").value(hasItem(sameNumber(DEFAULT_DISCOUNT_AMOUNT))))
            .andExpect(jsonPath("$.[*].totalAmount").value(hasItem(sameNumber(DEFAULT_TOTAL_AMOUNT))))
            .andExpect(jsonPath("$.[*].notes").value(hasItem(DEFAULT_NOTES)));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllSalesOrdersWithEagerRelationshipsIsEnabled() throws Exception {
        when(salesOrderServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restSalesOrderMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(salesOrderServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllSalesOrdersWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(salesOrderServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restSalesOrderMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(salesOrderRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getSalesOrder() throws Exception {
        // Initialize the database
        insertedSalesOrder = salesOrderRepository.saveAndFlush(salesOrder);

        // Get the salesOrder
        restSalesOrderMockMvc
            .perform(get(ENTITY_API_URL_ID, salesOrder.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(salesOrder.getId().intValue()))
            .andExpect(jsonPath("$.orderNumber").value(DEFAULT_ORDER_NUMBER))
            .andExpect(jsonPath("$.status").value(DEFAULT_STATUS.toString()))
            .andExpect(jsonPath("$.paymentStatus").value(DEFAULT_PAYMENT_STATUS.toString()))
            .andExpect(jsonPath("$.channel").value(DEFAULT_CHANNEL))
            .andExpect(jsonPath("$.orderedAt").value(DEFAULT_ORDERED_AT.toString()))
            .andExpect(jsonPath("$.requestedDeliveryDate").value(DEFAULT_REQUESTED_DELIVERY_DATE.toString()))
            .andExpect(jsonPath("$.subtotalAmount").value(sameNumber(DEFAULT_SUBTOTAL_AMOUNT)))
            .andExpect(jsonPath("$.discountAmount").value(sameNumber(DEFAULT_DISCOUNT_AMOUNT)))
            .andExpect(jsonPath("$.totalAmount").value(sameNumber(DEFAULT_TOTAL_AMOUNT)))
            .andExpect(jsonPath("$.notes").value(DEFAULT_NOTES));
    }

    @Test
    @Transactional
    void getNonExistingSalesOrder() throws Exception {
        // Get the salesOrder
        restSalesOrderMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingSalesOrder() throws Exception {
        // Initialize the database
        insertedSalesOrder = salesOrderRepository.saveAndFlush(salesOrder);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the salesOrder
        SalesOrder updatedSalesOrder = salesOrderRepository.findById(salesOrder.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedSalesOrder are not directly saved in db
        em.detach(updatedSalesOrder);
        updatedSalesOrder
            .orderNumber(UPDATED_ORDER_NUMBER)
            .status(UPDATED_STATUS)
            .paymentStatus(UPDATED_PAYMENT_STATUS)
            .channel(UPDATED_CHANNEL)
            .orderedAt(UPDATED_ORDERED_AT)
            .requestedDeliveryDate(UPDATED_REQUESTED_DELIVERY_DATE)
            .subtotalAmount(UPDATED_SUBTOTAL_AMOUNT)
            .discountAmount(UPDATED_DISCOUNT_AMOUNT)
            .totalAmount(UPDATED_TOTAL_AMOUNT)
            .notes(UPDATED_NOTES);
        SalesOrderDTO salesOrderDTO = salesOrderMapper.toDto(updatedSalesOrder);

        restSalesOrderMockMvc
            .perform(
                put(ENTITY_API_URL_ID, salesOrderDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(salesOrderDTO))
            )
            .andExpect(status().isOk());

        // Validate the SalesOrder in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedSalesOrderToMatchAllProperties(updatedSalesOrder);
    }

    @Test
    @Transactional
    void putNonExistingSalesOrder() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        salesOrder.setId(longCount.incrementAndGet());

        // Create the SalesOrder
        SalesOrderDTO salesOrderDTO = salesOrderMapper.toDto(salesOrder);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restSalesOrderMockMvc
            .perform(
                put(ENTITY_API_URL_ID, salesOrderDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(salesOrderDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the SalesOrder in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchSalesOrder() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        salesOrder.setId(longCount.incrementAndGet());

        // Create the SalesOrder
        SalesOrderDTO salesOrderDTO = salesOrderMapper.toDto(salesOrder);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restSalesOrderMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(salesOrderDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the SalesOrder in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamSalesOrder() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        salesOrder.setId(longCount.incrementAndGet());

        // Create the SalesOrder
        SalesOrderDTO salesOrderDTO = salesOrderMapper.toDto(salesOrder);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restSalesOrderMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(salesOrderDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the SalesOrder in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateSalesOrderWithPatch() throws Exception {
        // Initialize the database
        insertedSalesOrder = salesOrderRepository.saveAndFlush(salesOrder);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the salesOrder using partial update
        SalesOrder partialUpdatedSalesOrder = new SalesOrder();
        partialUpdatedSalesOrder.setId(salesOrder.getId());

        partialUpdatedSalesOrder
            .orderNumber(UPDATED_ORDER_NUMBER)
            .channel(UPDATED_CHANNEL)
            .orderedAt(UPDATED_ORDERED_AT)
            .requestedDeliveryDate(UPDATED_REQUESTED_DELIVERY_DATE)
            .subtotalAmount(UPDATED_SUBTOTAL_AMOUNT)
            .discountAmount(UPDATED_DISCOUNT_AMOUNT)
            .totalAmount(UPDATED_TOTAL_AMOUNT)
            .notes(UPDATED_NOTES);

        restSalesOrderMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedSalesOrder.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedSalesOrder))
            )
            .andExpect(status().isOk());

        // Validate the SalesOrder in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertSalesOrderUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedSalesOrder, salesOrder),
            getPersistedSalesOrder(salesOrder)
        );
    }

    @Test
    @Transactional
    void fullUpdateSalesOrderWithPatch() throws Exception {
        // Initialize the database
        insertedSalesOrder = salesOrderRepository.saveAndFlush(salesOrder);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the salesOrder using partial update
        SalesOrder partialUpdatedSalesOrder = new SalesOrder();
        partialUpdatedSalesOrder.setId(salesOrder.getId());

        partialUpdatedSalesOrder
            .orderNumber(UPDATED_ORDER_NUMBER)
            .status(UPDATED_STATUS)
            .paymentStatus(UPDATED_PAYMENT_STATUS)
            .channel(UPDATED_CHANNEL)
            .orderedAt(UPDATED_ORDERED_AT)
            .requestedDeliveryDate(UPDATED_REQUESTED_DELIVERY_DATE)
            .subtotalAmount(UPDATED_SUBTOTAL_AMOUNT)
            .discountAmount(UPDATED_DISCOUNT_AMOUNT)
            .totalAmount(UPDATED_TOTAL_AMOUNT)
            .notes(UPDATED_NOTES);

        restSalesOrderMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedSalesOrder.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedSalesOrder))
            )
            .andExpect(status().isOk());

        // Validate the SalesOrder in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertSalesOrderUpdatableFieldsEquals(partialUpdatedSalesOrder, getPersistedSalesOrder(partialUpdatedSalesOrder));
    }

    @Test
    @Transactional
    void patchNonExistingSalesOrder() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        salesOrder.setId(longCount.incrementAndGet());

        // Create the SalesOrder
        SalesOrderDTO salesOrderDTO = salesOrderMapper.toDto(salesOrder);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restSalesOrderMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, salesOrderDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(salesOrderDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the SalesOrder in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchSalesOrder() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        salesOrder.setId(longCount.incrementAndGet());

        // Create the SalesOrder
        SalesOrderDTO salesOrderDTO = salesOrderMapper.toDto(salesOrder);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restSalesOrderMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(salesOrderDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the SalesOrder in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamSalesOrder() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        salesOrder.setId(longCount.incrementAndGet());

        // Create the SalesOrder
        SalesOrderDTO salesOrderDTO = salesOrderMapper.toDto(salesOrder);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restSalesOrderMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(salesOrderDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the SalesOrder in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteSalesOrder() throws Exception {
        // Initialize the database
        insertedSalesOrder = salesOrderRepository.saveAndFlush(salesOrder);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the salesOrder
        restSalesOrderMockMvc
            .perform(delete(ENTITY_API_URL_ID, salesOrder.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return salesOrderRepository.count();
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

    protected SalesOrder getPersistedSalesOrder(SalesOrder salesOrder) {
        return salesOrderRepository.findById(salesOrder.getId()).orElseThrow();
    }

    protected void assertPersistedSalesOrderToMatchAllProperties(SalesOrder expectedSalesOrder) {
        assertSalesOrderAllPropertiesEquals(expectedSalesOrder, getPersistedSalesOrder(expectedSalesOrder));
    }

    protected void assertPersistedSalesOrderToMatchUpdatableProperties(SalesOrder expectedSalesOrder) {
        assertSalesOrderAllUpdatablePropertiesEquals(expectedSalesOrder, getPersistedSalesOrder(expectedSalesOrder));
    }
}
