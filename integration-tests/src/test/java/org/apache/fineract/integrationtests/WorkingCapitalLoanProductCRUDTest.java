/**
 * Licensed to the Apache Software Foundation (ASF) under one
 * or more contributor license agreements. See the NOTICE file
 * distributed with this work for additional information
 * regarding copyright ownership. The ASF licenses this file
 * to you under the Apache License, Version 2.0 (the
 * "License"); you may not use this file except in compliance
 * with the License. You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing,
 * software distributed under the License is distributed on an
 * "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
 * KIND, either express or implied. See the License for the
 * specific language governing permissions and limitations
 * under the License.
 */
package org.apache.fineract.integrationtests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import org.apache.fineract.client.models.DeleteWorkingCapitalLoanProductsProductIdResponse;
import org.apache.fineract.client.models.DelinquencyBucketData;
import org.apache.fineract.client.models.EnumOptionData;
import org.apache.fineract.client.models.GetWorkingCapitalLoanProductsProductIdResponse;
import org.apache.fineract.client.models.GetWorkingCapitalLoanProductsResponse;
import org.apache.fineract.client.models.GetWorkingCapitalLoanProductsTemplateResponse;
import org.apache.fineract.client.models.PaymentAllocationOrder;
import org.apache.fineract.client.models.PostWorkingCapitalLoanProductsRequest;
import org.apache.fineract.client.models.PostWorkingCapitalLoanProductsResponse;
import org.apache.fineract.client.models.PutWorkingCapitalLoanProductsProductIdRequest;
import org.apache.fineract.client.models.PutWorkingCapitalLoanProductsProductIdResponse;
import org.apache.fineract.integrationtests.common.workingcapitalloanproduct.WorkingCapitalLoanProductHelper;
import org.apache.fineract.integrationtests.common.workingcapitalloanproduct.WorkingCapitalLoanProductTestBuilder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class WorkingCapitalLoanProductCRUDTest {

    private WorkingCapitalLoanProductHelper wcpProductHelper;

    @BeforeEach
    public void setup() {
        this.wcpProductHelper = new WorkingCapitalLoanProductHelper();
    }

    @Test
    public void testCreateWorkingCapitalLoanProduct() {
        // Given
        final String uniqueName = "Test WCP Product " + UUID.randomUUID().toString().substring(0, 8);
        final String uniqueShortName = "TW" + UUID.randomUUID().toString().substring(0, 2);
        final PostWorkingCapitalLoanProductsRequest request = new WorkingCapitalLoanProductTestBuilder().withName(uniqueName)
                .withShortName(uniqueShortName).build();

        // When
        final PostWorkingCapitalLoanProductsResponse response = wcpProductHelper.createWorkingCapitalLoanProduct(request);

        // Then
        assertNotNull(response);
        assertNotNull(response.getResourceId());
        final Long productId = response.getResourceId();
        wcpProductHelper.deleteWorkingCapitalLoanProductById(productId);
    }

    @Test
    public void testRetrieveWorkingCapitalLoanProductById() {
        // Given
        final String uniqueName = "Test WCP Product " + UUID.randomUUID().toString().substring(0, 8);
        final String uniqueShortName = "TW" + UUID.randomUUID().toString().substring(0, 2);
        final PostWorkingCapitalLoanProductsRequest request = new WorkingCapitalLoanProductTestBuilder().withName(uniqueName)
                .withShortName(uniqueShortName).build();
        final PostWorkingCapitalLoanProductsResponse createResponse = wcpProductHelper.createWorkingCapitalLoanProduct(request);
        final Long productId = createResponse.getResourceId();

        // When
        final GetWorkingCapitalLoanProductsProductIdResponse response = wcpProductHelper.retrieveWorkingCapitalLoanProductById(productId);

        // Then
        assertNotNull(response);
        assertEquals(productId, response.getId());
        wcpProductHelper.deleteWorkingCapitalLoanProductById(productId);
    }

    @Test
    public void testRetrieveWorkingCapitalLoanProductByExternalId() {
        // Given
        final String uniqueName = "Test WCP Product " + UUID.randomUUID().toString().substring(0, 8);
        final String uniqueShortName = "TW" + UUID.randomUUID().toString().substring(0, 2);
        final String externalId = UUID.randomUUID().toString();
        final PostWorkingCapitalLoanProductsRequest request = new WorkingCapitalLoanProductTestBuilder().withName(uniqueName)
                .withShortName(uniqueShortName).withExternalId(externalId).build();
        final PostWorkingCapitalLoanProductsResponse createResponse = wcpProductHelper.createWorkingCapitalLoanProduct(request);
        final Long productId = createResponse.getResourceId();

        // When
        final GetWorkingCapitalLoanProductsProductIdResponse response = wcpProductHelper
                .retrieveWorkingCapitalLoanProductByExternalId(externalId);

        // Then
        assertNotNull(response);
        assertEquals(productId, response.getId());
        assertEquals(externalId, response.getExternalId());
        wcpProductHelper.deleteWorkingCapitalLoanProductById(productId);
    }

    @Test
    public void testRetrieveAllWorkingCapitalLoanProducts() {
        // Given
        final String uniqueId1 = UUID.randomUUID().toString().substring(0, 8);
        final String uniqueId2 = UUID.randomUUID().toString().substring(0, 8);
        final PostWorkingCapitalLoanProductsRequest request1 = new WorkingCapitalLoanProductTestBuilder()
                .withName("WCP Product 1 " + uniqueId1).withShortName("W1" + uniqueId1.substring(0, 2)).build();
        final PostWorkingCapitalLoanProductsRequest request2 = new WorkingCapitalLoanProductTestBuilder()
                .withName("WCP Product 2 " + uniqueId2).withShortName("W2" + uniqueId2.substring(0, 2)).build();
        final Long productId1 = wcpProductHelper.createWorkingCapitalLoanProduct(request1).getResourceId();
        final Long productId2 = wcpProductHelper.createWorkingCapitalLoanProduct(request2).getResourceId();

        // When
        final List<GetWorkingCapitalLoanProductsResponse> response = wcpProductHelper.retrieveAllWorkingCapitalLoanProducts();

        // Then
        assertNotNull(response);
        assertTrue(response.size() >= 2);
        assertTrue(response.stream().anyMatch(p -> {
            assertNotNull(p.getId());
            return p.getId().equals(productId1);
        }));
        assertTrue(response.stream().anyMatch(p -> {
            assertNotNull(p.getId());
            return p.getId().equals(productId2);
        }));

        wcpProductHelper.deleteWorkingCapitalLoanProductById(productId1);
        wcpProductHelper.deleteWorkingCapitalLoanProductById(productId2);
    }

    @Test
    public void testRetrieveTemplate() {
        // When
        final GetWorkingCapitalLoanProductsTemplateResponse response = wcpProductHelper.retrieveTemplate();

        // Then
        assertNotNull(response);
        // Verify options are present
        assertNotNull(response.getCurrencyOptions());
        assertFalse(response.getCurrencyOptions().isEmpty(), "Currency options should not be empty");
        assertNotNull(response.getAmortizationTypeOptions());
        assertFalse(response.getAmortizationTypeOptions().isEmpty(), "Amortization type options should not be empty");
        assertNotNull(response.getPeriodFrequencyTypeOptions());
        assertFalse(response.getPeriodFrequencyTypeOptions().isEmpty(), "Period frequency type options should not be empty");
        assertNotNull(response.getPaymentAllocationTypeOptions());
        assertFalse(response.getPaymentAllocationTypeOptions().isEmpty(), "Payment allocation type options should not be empty");
        assertNotNull(response.getPaymentAllocationTransactionTypeOptions());
        assertFalse(response.getPaymentAllocationTransactionTypeOptions().isEmpty(),
                "Payment allocation transaction type options should not be empty");
        assertNotNull(response.getPaymentAllocationFutureInstallmentAllocationRuleOptions());
        assertFalse(response.getPaymentAllocationFutureInstallmentAllocationRuleOptions().isEmpty(),
                "Payment allocation future installment allocation rule options should not be empty");
        // Verify payment allocation types contain expected values
        final List<String> expectedPaymentAllocationTypes = List.of("PAST_DUE_PENALTY", "PAST_DUE_FEE", "PAST_DUE_PRINCIPAL", "DUE_PENALTY",
                "DUE_FEE", "DUE_PRINCIPAL", "IN_ADVANCE_PENALTY", "IN_ADVANCE_FEE", "IN_ADVANCE_PRINCIPAL");
        final List<String> actualPaymentAllocationTypes = response.getPaymentAllocationTypeOptions().stream().map(EnumOptionData::getCode)
                .toList();
        assertTrue(actualPaymentAllocationTypes.containsAll(expectedPaymentAllocationTypes),
                "Payment allocation types should contain all expected types");
        assertEquals(9, actualPaymentAllocationTypes.size(), "Payment allocation types should have exactly 9 types");
    }

    @Test
    public void testUpdateWorkingCapitalLoanProduct() {
        // Given
        final String uniqueName = "Test WCP Product " + UUID.randomUUID().toString().substring(0, 8);
        final String uniqueShortName = "TW" + UUID.randomUUID().toString().substring(0, 2);
        final PostWorkingCapitalLoanProductsRequest createRequest = new WorkingCapitalLoanProductTestBuilder().withName(uniqueName)
                .withShortName(uniqueShortName).build();
        final Long productId = wcpProductHelper.createWorkingCapitalLoanProduct(createRequest).getResourceId();

        // When
        final String updatedName = "Updated WCP Product " + UUID.randomUUID().toString().substring(0, 8);
        final PutWorkingCapitalLoanProductsProductIdRequest updateRequest = new WorkingCapitalLoanProductTestBuilder().withName(updatedName)
                .withShortName(uniqueShortName).buildUpdateRequest();
        final PutWorkingCapitalLoanProductsProductIdResponse updateResponse = wcpProductHelper
                .updateWorkingCapitalLoanProductById(productId, updateRequest);

        // Then
        assertNotNull(updateResponse);
        assertEquals(productId, updateResponse.getResourceId());
        final GetWorkingCapitalLoanProductsProductIdResponse retrieved = wcpProductHelper.retrieveWorkingCapitalLoanProductById(productId);
        assertEquals(updatedName, retrieved.getName());
        wcpProductHelper.deleteWorkingCapitalLoanProductById(productId);
    }

    @Test
    public void testUpdateWorkingCapitalLoanProductByExternalId() {
        // Given
        final String externalId = UUID.randomUUID().toString();
        final String uniqueName = "Test WCP Product " + UUID.randomUUID().toString().substring(0, 8);
        final String uniqueShortName = "TW" + UUID.randomUUID().toString().substring(0, 2);
        final PostWorkingCapitalLoanProductsRequest createRequest = new WorkingCapitalLoanProductTestBuilder().withExternalId(externalId)
                .withName(uniqueName).withShortName(uniqueShortName).build();
        final Long productId = wcpProductHelper.createWorkingCapitalLoanProduct(createRequest).getResourceId();

        // When
        final String updatedName = "Updated WCP Product " + UUID.randomUUID().toString().substring(0, 8);
        final PutWorkingCapitalLoanProductsProductIdRequest updateRequest = new WorkingCapitalLoanProductTestBuilder().withName(updatedName)
                .withShortName(uniqueShortName).buildUpdateRequest();
        final PutWorkingCapitalLoanProductsProductIdResponse updateResponse = wcpProductHelper
                .updateWorkingCapitalLoanProductByExternalId(externalId, updateRequest);

        // Then
        assertNotNull(updateResponse);
        assertEquals(productId, updateResponse.getResourceId());
        final GetWorkingCapitalLoanProductsProductIdResponse retrieved = wcpProductHelper.retrieveWorkingCapitalLoanProductById(productId);
        assertEquals(updatedName, retrieved.getName());
        wcpProductHelper.deleteWorkingCapitalLoanProductById(productId);
    }

    @Test
    public void testDeleteWorkingCapitalLoanProduct() {
        // Given
        final String uniqueName = "Test WCP Product " + UUID.randomUUID().toString().substring(0, 8);
        final String uniqueShortName = "TW" + UUID.randomUUID().toString().substring(0, 2);
        final PostWorkingCapitalLoanProductsRequest request = new WorkingCapitalLoanProductTestBuilder().withName(uniqueName)
                .withShortName(uniqueShortName).build();
        final Long productId = wcpProductHelper.createWorkingCapitalLoanProduct(request).getResourceId();

        // When
        final DeleteWorkingCapitalLoanProductsProductIdResponse response = wcpProductHelper.deleteWorkingCapitalLoanProductById(productId);

        // Then
        assertNotNull(response);
        assertEquals(productId, response.getResourceId());
    }

    @Test
    public void testDeleteWorkingCapitalLoanProductByExternalId() {
        // Given
        final String externalId = UUID.randomUUID().toString();
        final String uniqueName = "Test WCP Product " + UUID.randomUUID().toString().substring(0, 8);
        final String uniqueShortName = "TW" + UUID.randomUUID().toString().substring(0, 2);
        final PostWorkingCapitalLoanProductsRequest request = new WorkingCapitalLoanProductTestBuilder().withExternalId(externalId)
                .withName(uniqueName).withShortName(uniqueShortName).build();
        final Long productId = wcpProductHelper.createWorkingCapitalLoanProduct(request).getResourceId();

        // When
        final DeleteWorkingCapitalLoanProductsProductIdResponse response = wcpProductHelper
                .deleteWorkingCapitalLoanProductByExternalId(externalId);

        // Then
        assertNotNull(response);
        assertEquals(productId, response.getResourceId());
    }

    @Test
    public void testCreateWorkingCapitalLoanProductWithAllFields() {
        // Given
        final String uniqueId = UUID.randomUUID().toString().substring(0, 8);
        final String externalId = UUID.randomUUID().toString();
        final List<String> paymentAllocationTypes = List.of("PAST_DUE_PENALTY", "PAST_DUE_FEE", "PAST_DUE_PRINCIPAL", "DUE_PENALTY",
                "DUE_FEE", "DUE_PRINCIPAL", "IN_ADVANCE_PENALTY", "IN_ADVANCE_FEE", "IN_ADVANCE_PRINCIPAL");
        final HashMap<String, Boolean> allowAttributeOverrides = new HashMap<>();
        allowAttributeOverrides.put("amortizationType", true);
        allowAttributeOverrides.put("interestType", false);

        // Get fund and delinquency bucket from template
        final GetWorkingCapitalLoanProductsTemplateResponse template = wcpProductHelper.retrieveTemplate();
        Long fundId = null;
        if (template.getFundOptions() != null && !template.getFundOptions().isEmpty()) {
            fundId = template.getFundOptions().getFirst().getId();
        }
        Long delinquencyBucketId = null;
        if (template.getDelinquencyBucketOptions() != null && !template.getDelinquencyBucketOptions().isEmpty()) {
            final DelinquencyBucketData firstBucket = template.getDelinquencyBucketOptions().getFirst();
            if (firstBucket != null && firstBucket.getId() != null) {
                delinquencyBucketId = firstBucket.getId();
            }
        }

        final PostWorkingCapitalLoanProductsRequest request = new WorkingCapitalLoanProductTestBuilder() //
                .withName("Full WCP Product " + uniqueId) //
                .withShortName("FW" + uniqueId.substring(0, 2)) //
                .withDescription("Full description") //
                .withExternalId(externalId) //
                .withFundId(fundId) //
                .withAmortization("FLAT") //
                .withFlatPercentageAmount(BigDecimal.valueOf(5.0)) //
                .withDelinquencyBucketClassificationId(delinquencyBucketId) //
                .withNpvDayCount(365) //
                .withPaymentAllocationTypes(paymentAllocationTypes) //
                .withPrincipalAmountMin(BigDecimal.valueOf(1000)) //
                .withPrincipalAmountDefault(BigDecimal.valueOf(5000)) //
                .withPrincipalAmountMax(BigDecimal.valueOf(10000)) //
                .withPeriodPaymentRateMin(BigDecimal.valueOf(0.5)) //
                .withPeriodPaymentRateDefault(BigDecimal.valueOf(1.0)) //
                .withPeriodPaymentRateMax(BigDecimal.valueOf(2.0)) //
                .withDiscountDefault(BigDecimal.valueOf(0.1)) //
                .withPeriodPaymentFrequency(60) //
                .withPeriodPaymentFrequencyType("DAYS") //
                .withAllowAttributeOverrides(allowAttributeOverrides) //
                .build();

        // When
        final PostWorkingCapitalLoanProductsResponse response = wcpProductHelper.createWorkingCapitalLoanProduct(request);

        // Then
        assertNotNull(response);
        assertNotNull(response.getResourceId());
        final Long productId = response.getResourceId();
        final GetWorkingCapitalLoanProductsProductIdResponse retrieved = wcpProductHelper.retrieveWorkingCapitalLoanProductById(productId);
        assertNotNull(retrieved.getName());
        assertTrue(retrieved.getName().startsWith("Full WCP Product"));
        assertEquals(externalId, retrieved.getExternalId());
        wcpProductHelper.deleteWorkingCapitalLoanProductById(productId);
    }

    @Test
    public void testHappyPath_CreateAndRetrieve_VerifyAllFields() {
        // Given - Create product with ALL possible fields
        final String productName = "Happy Path WCP Product " + UUID.randomUUID().toString().substring(0, 8);
        final String shortName = "HP" + UUID.randomUUID().toString().substring(0, 2);
        final String externalId = UUID.randomUUID().toString();
        final String description = "Comprehensive test product with all fields";
        final List<String> paymentAllocationTypes = List.of("PAST_DUE_PENALTY", "PAST_DUE_FEE", "PAST_DUE_PRINCIPAL", "DUE_PENALTY",
                "DUE_FEE", "DUE_PRINCIPAL", "IN_ADVANCE_PENALTY", "IN_ADVANCE_FEE", "IN_ADVANCE_PRINCIPAL");

        // Get fund and delinquency bucket from template
        final GetWorkingCapitalLoanProductsTemplateResponse template = wcpProductHelper.retrieveTemplate();
        Long fundId = null;
        String fundName = null;
        if (template.getFundOptions() != null && !template.getFundOptions().isEmpty()) {
            fundId = template.getFundOptions().getFirst().getId();
            fundName = template.getFundOptions().getFirst().getName();
        }
        Long delinquencyBucketId = null;
        String delinquencyBucketName = null;
        if (template.getDelinquencyBucketOptions() != null && !template.getDelinquencyBucketOptions().isEmpty()) {
            final DelinquencyBucketData firstBucket = template.getDelinquencyBucketOptions().getFirst();
            if (firstBucket != null && firstBucket.getId() != null) {
                delinquencyBucketId = firstBucket.getId();
                delinquencyBucketName = firstBucket.getName();
            }
        }

        // All configurable attributes (standard + WCP-specific)
        final HashMap<String, Boolean> allowAttributeOverrides = new HashMap<>();
        allowAttributeOverrides.put("amortizationType", true);
        allowAttributeOverrides.put("interestType", true);
        allowAttributeOverrides.put("transactionProcessingStrategyCode", false);
        allowAttributeOverrides.put("interestCalculationPeriodType", true);
        allowAttributeOverrides.put("inArrearsTolerance", false);
        allowAttributeOverrides.put("repaymentEvery", true);
        allowAttributeOverrides.put("graceOnPrincipalAndInterestPayment", false);
        allowAttributeOverrides.put("graceOnArrearsAgeing", true);
        // WCP-specific overridable fields
        allowAttributeOverrides.put("flatPercentageAmount", true);
        allowAttributeOverrides.put("delinquencyBucketClassification", false);
        allowAttributeOverrides.put("discountDefault", true);
        allowAttributeOverrides.put("periodPaymentFrequency", false);
        allowAttributeOverrides.put("periodPaymentFrequencyType", true);

        final PostWorkingCapitalLoanProductsRequest request = new WorkingCapitalLoanProductTestBuilder() //
                // Details category
                .withName(productName) //
                .withShortName(shortName) //
                .withDescription(description) //
                .withExternalId(externalId) //
                .withFundId(fundId) //
                // Currency category
                .withCurrencyCode("USD") //
                .withDecimalPlace(2) //
                .withCurrencyInMultiplesOf(1) //
                // Settings category
                .withAmortization("FLAT") //
                .withFlatPercentageAmount(BigDecimal.valueOf(5.5)) //
                .withDelinquencyBucketClassificationId(delinquencyBucketId) //
                .withNpvDayCount(365) //
                .withPaymentAllocationTypes(paymentAllocationTypes) //
                // Term category
                .withPrincipalAmountMin(BigDecimal.valueOf(1000)) //
                .withPrincipalAmountDefault(BigDecimal.valueOf(5000)) //
                .withPrincipalAmountMax(BigDecimal.valueOf(10000)) //
                .withPeriodPaymentRateMin(BigDecimal.valueOf(0.5)) //
                .withPeriodPaymentRateDefault(BigDecimal.valueOf(1.0)) //
                .withPeriodPaymentRateMax(BigDecimal.valueOf(2.0)) //
                .withDiscountDefault(BigDecimal.valueOf(0.1)) //
                .withPeriodPaymentFrequency(30) //
                .withPeriodPaymentFrequencyType("DAYS") //
                // Configurable attributes
                .withAllowAttributeOverrides(allowAttributeOverrides) //
                .build();

        // When - Create product
        final PostWorkingCapitalLoanProductsResponse createResponse = wcpProductHelper.createWorkingCapitalLoanProduct(request);
        assertNotNull(createResponse);
        assertNotNull(createResponse.getResourceId());
        final Long productId = createResponse.getResourceId();
        assertTrue(productId > 0);

        // Then - Retrieve and verify ALL fields
        final GetWorkingCapitalLoanProductsProductIdResponse retrieved = wcpProductHelper.retrieveWorkingCapitalLoanProductById(productId);
        assertNotNull(retrieved);

        // Verify Details category
        assertEquals(productId, retrieved.getId());
        assertEquals(productName, retrieved.getName());
        assertEquals(shortName, retrieved.getShortName());
        assertEquals(externalId, retrieved.getExternalId());
        assertEquals(description, retrieved.getDescription());
        if (fundId != null) {
            assertEquals(fundId, retrieved.getFundId());
            assertEquals(fundName, retrieved.getFundName());
        }
        if (delinquencyBucketId != null) {
            assertEquals(delinquencyBucketId, retrieved.getDelinquencyBucketClassificationId());
            assertEquals(delinquencyBucketName, retrieved.getDelinquencyBucketClassificationName());
        }

        // Verify Currency category
        assertNotNull(retrieved.getCurrency());
        assertEquals("USD", retrieved.getCurrency().getCode());
        assertEquals(2, retrieved.getCurrency().getDecimalPlaces());
        assertEquals(1, retrieved.getCurrency().getInMultiplesOf());

        // Verify Settings category
        assertNotNull(retrieved.getAmortization());
        assertEquals("FLAT", retrieved.getAmortization().getCode());
        if (retrieved.getFlatPercentageAmount() != null) {
            assertEquals(0, BigDecimal.valueOf(5.5).compareTo(retrieved.getFlatPercentageAmount()));
        }
        assertEquals(365, retrieved.getNpvDayCount());

        // Verify Payment Allocation (if present)
        if (retrieved.getPaymentAllocation() != null && !retrieved.getPaymentAllocation().isEmpty()) {
            assertFalse(retrieved.getPaymentAllocation().isEmpty());
            final var paymentAllocation = retrieved.getPaymentAllocation().getFirst();
            assertNotNull(paymentAllocation.getTransactionType());
            assertNotNull(paymentAllocation.getFutureInstallmentAllocationRule());
            assertNotNull(paymentAllocation.getPaymentAllocationOrder());
            assertFalse(paymentAllocation.getPaymentAllocationOrder().isEmpty());
            // Verify that paymentAllocationOrder contains the expected allocation types
            final List<String> expectedTypes = List.of("PAST_DUE_PENALTY", "PAST_DUE_FEE", "PAST_DUE_PRINCIPAL", "DUE_PENALTY", "DUE_FEE",
                    "DUE_PRINCIPAL", "IN_ADVANCE_PENALTY", "IN_ADVANCE_FEE", "IN_ADVANCE_PRINCIPAL");
            final List<String> actualTypes = paymentAllocation.getPaymentAllocationOrder().stream()
                    .map(PaymentAllocationOrder::getPaymentAllocationRule).filter(Objects::nonNull).toList();
            assertTrue(actualTypes.containsAll(expectedTypes) || actualTypes.containsAll(paymentAllocationTypes));
        }

        // Verify Term category
        if (retrieved.getPrincipalAmountMin() != null) {
            assertEquals(0, BigDecimal.valueOf(1000).compareTo(retrieved.getPrincipalAmountMin()));
        }
        assertEquals(0, BigDecimal.valueOf(5000).compareTo(retrieved.getPrincipalAmountDefault()));
        if (retrieved.getPrincipalAmountMax() != null) {
            assertEquals(0, BigDecimal.valueOf(10000).compareTo(retrieved.getPrincipalAmountMax()));
        }
        if (retrieved.getPeriodPaymentRateMin() != null) {
            assertEquals(0, BigDecimal.valueOf(0.5).compareTo(retrieved.getPeriodPaymentRateMin()));
        }
        assertEquals(0, BigDecimal.valueOf(1.0).compareTo(retrieved.getPeriodPaymentRateDefault()));
        if (retrieved.getPeriodPaymentRateMax() != null) {
            assertEquals(0, BigDecimal.valueOf(2.0).compareTo(retrieved.getPeriodPaymentRateMax()));
        }
        if (retrieved.getDiscountDefault() != null) {
            assertEquals(0, BigDecimal.valueOf(0.1).compareTo(retrieved.getDiscountDefault()));
        }
        assertEquals(30, retrieved.getPeriodPaymentFrequency());
        assertNotNull(retrieved.getPeriodPaymentFrequencyType());
        assertEquals("DAYS", retrieved.getPeriodPaymentFrequencyType().getCode());

        // Verify Configurable Attributes (allowAttributeOverrides)
        if (retrieved.getAllowAttributeOverrides() != null) {
            // Standard configurable attributes
            assertEquals(Boolean.TRUE, retrieved.getAllowAttributeOverrides().getAmortizationType());
            assertEquals(Boolean.TRUE, retrieved.getAllowAttributeOverrides().getInterestType());
            assertEquals(Boolean.FALSE, retrieved.getAllowAttributeOverrides().getTransactionProcessingStrategyCode());
            assertEquals(Boolean.TRUE, retrieved.getAllowAttributeOverrides().getInterestCalculationPeriodType());
            assertEquals(Boolean.FALSE, retrieved.getAllowAttributeOverrides().getInArrearsTolerance());
            assertEquals(Boolean.TRUE, retrieved.getAllowAttributeOverrides().getRepaymentEvery());
            assertEquals(Boolean.FALSE, retrieved.getAllowAttributeOverrides().getGraceOnPrincipalAndInterestPayment());
            assertEquals(Boolean.TRUE, retrieved.getAllowAttributeOverrides().getGraceOnArrearsAgeing());
            // WCP-specific overridable fields
            assertEquals(Boolean.TRUE, retrieved.getAllowAttributeOverrides().getFlatPercentageAmount());
            assertEquals(Boolean.FALSE, retrieved.getAllowAttributeOverrides().getDelinquencyBucketClassification());
            assertEquals(Boolean.TRUE, retrieved.getAllowAttributeOverrides().getDiscountDefault());
            assertEquals(Boolean.FALSE, retrieved.getAllowAttributeOverrides().getPeriodPaymentFrequency());
            assertEquals(Boolean.TRUE, retrieved.getAllowAttributeOverrides().getPeriodPaymentFrequencyType());
        }

        wcpProductHelper.deleteWorkingCapitalLoanProductById(productId);
    }
}
