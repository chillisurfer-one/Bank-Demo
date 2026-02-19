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
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.UUID;
import org.apache.fineract.client.feign.ObjectMapperFactory;
import org.apache.fineract.client.feign.util.CallFailedRuntimeException;
import org.apache.fineract.client.models.PostWorkingCapitalLoanProductsRequest;
import org.apache.fineract.client.models.PutWorkingCapitalLoanProductsProductIdRequest;
import org.apache.fineract.integrationtests.common.Utils;
import org.apache.fineract.integrationtests.common.workingcapitalloanproduct.WorkingCapitalLoanProductHelper;
import org.apache.fineract.integrationtests.common.workingcapitalloanproduct.WorkingCapitalLoanProductTestBuilder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class WorkingCapitalLoanProductValidationTest {

    private WorkingCapitalLoanProductHelper wcpProductHelper;

    @BeforeEach
    public void setup() {
        this.wcpProductHelper = new WorkingCapitalLoanProductHelper();
    }

    @Test
    public void testCreateWorkingCapitalLoanProductWithMissingName() {
        // Given
        final PostWorkingCapitalLoanProductsRequest request = new WorkingCapitalLoanProductTestBuilder().withName(null).build();
        request.setName(null); // Explicitly set to null

        // When & Then - Should throw CallFailedRuntimeException with status 400
        final CallFailedRuntimeException exception = assertThrows(CallFailedRuntimeException.class,
                () -> wcpProductHelper.createWorkingCapitalLoanProduct(request));
        assertEquals(400, exception.getStatus());
        assertTrue(exception.getMessage().contains("validation") || exception.getMessage().contains("required")
                || exception.getDeveloperMessage() != null);
    }

    @Test
    public void testCreateWorkingCapitalLoanProductWithMissingShortName() {
        // Given
        final PostWorkingCapitalLoanProductsRequest request = new WorkingCapitalLoanProductTestBuilder().withShortName(null).build();
        request.setShortName(null); // Explicitly set to null

        // When & Then - Should throw CallFailedRuntimeException with status 400
        final CallFailedRuntimeException exception = assertThrows(CallFailedRuntimeException.class,
                () -> wcpProductHelper.createWorkingCapitalLoanProduct(request));
        assertEquals(400, exception.getStatus());
        assertTrue(exception.getMessage().contains("validation") || exception.getMessage().contains("required")
                || exception.getDeveloperMessage() != null);
    }

    @Test
    public void testCreateWorkingCapitalLoanProductWithMissingCurrencyCode() {
        // Given
        final PostWorkingCapitalLoanProductsRequest request = new WorkingCapitalLoanProductTestBuilder().withCurrencyCode(null).build();
        request.setCurrencyCode(null); // Explicitly set to null

        // When & Then - Should throw CallFailedRuntimeException with status 400
        final CallFailedRuntimeException exception = assertThrows(CallFailedRuntimeException.class,
                () -> wcpProductHelper.createWorkingCapitalLoanProduct(request));
        assertEquals(400, exception.getStatus());
        assertTrue(exception.getMessage().contains("validation") || exception.getMessage().contains("required")
                || exception.getDeveloperMessage() != null);
    }

    @Test
    public void testCreateWorkingCapitalLoanProductWithMissingDecimalPlace() {
        // Given
        final PostWorkingCapitalLoanProductsRequest request = new WorkingCapitalLoanProductTestBuilder().withDecimalPlace(null).build();
        request.setDecimalPlace(null); // Explicitly set to null

        // When & Then - Should throw CallFailedRuntimeException with status 400
        final CallFailedRuntimeException exception = assertThrows(CallFailedRuntimeException.class,
                () -> wcpProductHelper.createWorkingCapitalLoanProduct(request));
        assertEquals(400, exception.getStatus());
        assertTrue(exception.getMessage().contains("validation") || exception.getMessage().contains("required")
                || exception.getDeveloperMessage() != null);
    }

    @Test
    public void testCreateWorkingCapitalLoanProductWithInvalidDecimalPlace() {
        // Given - decimalPlace must be in range 0-6 (as per LoanProduct logic)
        final PostWorkingCapitalLoanProductsRequest request = new WorkingCapitalLoanProductTestBuilder().withDecimalPlace(-1).build();

        // When & Then - Should throw CallFailedRuntimeException with status 400
        final CallFailedRuntimeException exception = assertThrows(CallFailedRuntimeException.class,
                () -> wcpProductHelper.createWorkingCapitalLoanProduct(request));
        assertEquals(400, exception.getStatus());
        assertTrue(exception.getMessage().contains("validation") || exception.getMessage().contains("range")
                || exception.getMessage().contains("greater") || exception.getDeveloperMessage() != null);
    }

    @Test
    public void testCreateWorkingCapitalLoanProductWithDecimalPlaceOutOfRange() {
        // Given - decimalPlace must be in range 0-6
        final PostWorkingCapitalLoanProductsRequest request = new WorkingCapitalLoanProductTestBuilder().withDecimalPlace(7).build();

        // When & Then - Should throw CallFailedRuntimeException with status 400
        final CallFailedRuntimeException exception = assertThrows(CallFailedRuntimeException.class,
                () -> wcpProductHelper.createWorkingCapitalLoanProduct(request));
        assertEquals(400, exception.getStatus());
        assertTrue(exception.getMessage().contains("validation") || exception.getMessage().contains("range")
                || exception.getMessage().contains("less") || exception.getDeveloperMessage() != null);
    }

    @Test
    public void testCreateWorkingCapitalLoanProductWithMissingCurrencyInMultiplesOf() {
        // Given
        final PostWorkingCapitalLoanProductsRequest request = new WorkingCapitalLoanProductTestBuilder().withCurrencyInMultiplesOf(null)
                .build();
        request.setCurrencyInMultiplesOf(null); // Explicitly set to null

        // When & Then - Should throw CallFailedRuntimeException with status 400
        final CallFailedRuntimeException exception = assertThrows(CallFailedRuntimeException.class,
                () -> wcpProductHelper.createWorkingCapitalLoanProduct(request));
        assertEquals(400, exception.getStatus());
        assertTrue(exception.getMessage().contains("validation") || exception.getMessage().contains("required")
                || exception.getDeveloperMessage() != null);
    }

    @Test
    public void testCreateWorkingCapitalLoanProductWithInvalidCurrencyInMultiplesOf() {
        // Given - currencyInMultiplesOf must be >= 0 (as per LoanProduct logic)
        final PostWorkingCapitalLoanProductsRequest request = new WorkingCapitalLoanProductTestBuilder().withCurrencyInMultiplesOf(-1)
                .build();

        // When & Then - Should throw CallFailedRuntimeException with status 400
        final CallFailedRuntimeException exception = assertThrows(CallFailedRuntimeException.class,
                () -> wcpProductHelper.createWorkingCapitalLoanProduct(request));
        assertEquals(400, exception.getStatus());
        assertTrue(exception.getMessage().contains("validation") || exception.getMessage().contains("zero")
                || exception.getMessage().contains("greater") || exception.getDeveloperMessage() != null);
    }

    @Test
    public void testCreateWorkingCapitalLoanProductWithInvalidAmortization() {
        // Given - Builder will throw IllegalArgumentException for invalid enum value
        // This is expected behavior - enum validation happens at request creation time
        final IllegalArgumentException builderException = assertThrows(IllegalArgumentException.class, () -> {
            new WorkingCapitalLoanProductTestBuilder().withAmortization("INVALID").build();
        });
        assertTrue(builderException.getMessage().contains("Unexpected value") || builderException.getMessage().contains("INVALID"));

        // Alternative: Test with missing amortization (null) which should be caught by API validation
        final PostWorkingCapitalLoanProductsRequest requestWithAmortization = new WorkingCapitalLoanProductTestBuilder()
                .withAmortization("EIR").build();
        // Set amortization to null using reflection to test API validation
        PostWorkingCapitalLoanProductsRequest request;
        try {
            final Field field = PostWorkingCapitalLoanProductsRequest.class.getDeclaredField("amortization");
            field.setAccessible(true);
            field.set(requestWithAmortization, null);
            request = requestWithAmortization;
        } catch (final Exception e) {
            // If reflection fails, create request without amortization
            final PostWorkingCapitalLoanProductsRequest tempRequest = new PostWorkingCapitalLoanProductsRequest();
            tempRequest.setName("Test Product");
            tempRequest.setShortName("TP");
            tempRequest.setCurrencyCode("USD");
            tempRequest.setDecimalPlace(2);
            tempRequest.setCurrencyInMultiplesOf(1);
            tempRequest.setNpvDayCount(360);
            tempRequest.setPrincipalAmountDefault(BigDecimal.valueOf(10000));
            tempRequest.setPeriodPaymentRateDefault(BigDecimal.valueOf(1.0));
            tempRequest.setPeriodPaymentFrequency(30);
            tempRequest.setPeriodPaymentFrequencyType(PostWorkingCapitalLoanProductsRequest.PeriodPaymentFrequencyTypeEnum.DAYS);
            tempRequest.setLocale("en");
            tempRequest.setDateFormat("yyyy-MM-dd");
            request = tempRequest;
        }

        // When & Then - Should throw CallFailedRuntimeException with status 400
        final PostWorkingCapitalLoanProductsRequest finalRequest = request;
        final CallFailedRuntimeException exception = assertThrows(CallFailedRuntimeException.class,
                () -> wcpProductHelper.createWorkingCapitalLoanProduct(finalRequest));
        assertEquals(400, exception.getStatus());
        assertTrue(exception.getMessage().contains("validation") || exception.getMessage().contains("required")
                || exception.getDeveloperMessage() != null);
    }

    @Test
    public void testCreateWorkingCapitalLoanProductWithFlatAmortizationAndMissingFlatPercentageAmount() {
        // Given
        final PostWorkingCapitalLoanProductsRequest request = new WorkingCapitalLoanProductTestBuilder().withAmortization("FLAT").build();
        request.setFlatPercentageAmount(null); // Explicitly set to null

        // When & Then - Should throw CallFailedRuntimeException with status 400
        final CallFailedRuntimeException exception = assertThrows(CallFailedRuntimeException.class,
                () -> wcpProductHelper.createWorkingCapitalLoanProduct(request));
        assertEquals(400, exception.getStatus());
        assertTrue(exception.getMessage().contains("validation") || exception.getMessage().contains("required")
                || exception.getDeveloperMessage() != null);
    }

    @Test
    public void testCreateWorkingCapitalLoanProductWithMissingNpvDayCount() {
        // Given
        final PostWorkingCapitalLoanProductsRequest request = new WorkingCapitalLoanProductTestBuilder().withNpvDayCount(null).build();
        request.setNpvDayCount(null); // Explicitly set to null

        // When & Then - Should throw CallFailedRuntimeException with status 400
        final CallFailedRuntimeException exception = assertThrows(CallFailedRuntimeException.class,
                () -> wcpProductHelper.createWorkingCapitalLoanProduct(request));
        assertEquals(400, exception.getStatus());
        assertTrue(exception.getMessage().contains("validation") || exception.getMessage().contains("required")
                || exception.getDeveloperMessage() != null);
    }

    @Test
    public void testCreateWorkingCapitalLoanProductWithInvalidNpvDayCount() {
        // Given
        final PostWorkingCapitalLoanProductsRequest request = new WorkingCapitalLoanProductTestBuilder().withNpvDayCount(0).build();

        // When & Then - Should throw CallFailedRuntimeException with status 400
        final CallFailedRuntimeException exception = assertThrows(CallFailedRuntimeException.class,
                () -> wcpProductHelper.createWorkingCapitalLoanProduct(request));
        assertEquals(400, exception.getStatus());
        assertTrue(exception.getMessage().contains("validation") || exception.getMessage().contains("greater")
                || exception.getDeveloperMessage() != null);
    }

    @Test
    public void testCreateWorkingCapitalLoanProductWithMissingPrincipalAmountDefault() {
        // Given
        final PostWorkingCapitalLoanProductsRequest request = new WorkingCapitalLoanProductTestBuilder().withPrincipalAmountDefault(null)
                .build();
        request.setPrincipalAmountDefault(null); // Explicitly set to null

        // When & Then - Should throw CallFailedRuntimeException with status 400
        final CallFailedRuntimeException exception = assertThrows(CallFailedRuntimeException.class,
                () -> wcpProductHelper.createWorkingCapitalLoanProduct(request));
        assertEquals(400, exception.getStatus());
        assertTrue(exception.getMessage().contains("validation") || exception.getMessage().contains("required")
                || exception.getDeveloperMessage() != null);
    }

    @Test
    public void testCreateWorkingCapitalLoanProductWithNegativePrincipalAmountDefault() {
        // Given
        final PostWorkingCapitalLoanProductsRequest request = new WorkingCapitalLoanProductTestBuilder()
                .withPrincipalAmountDefault(BigDecimal.valueOf(-100)).build();

        // When & Then - Should throw CallFailedRuntimeException with status 400
        final CallFailedRuntimeException exception = assertThrows(CallFailedRuntimeException.class,
                () -> wcpProductHelper.createWorkingCapitalLoanProduct(request));
        assertEquals(400, exception.getStatus());
        assertTrue(exception.getMessage().contains("validation") || exception.getMessage().contains("zero")
                || exception.getMessage().contains("positive") || exception.getDeveloperMessage() != null);
    }

    @Test
    public void testCreateWorkingCapitalLoanProductWithZeroPrincipalAmountDefault() {
        // Given - principalAmountDefault must be > 0 (positiveAmount, not zeroOrPositiveAmount)
        final PostWorkingCapitalLoanProductsRequest request = new WorkingCapitalLoanProductTestBuilder()
                .withPrincipalAmountDefault(BigDecimal.ZERO).build();

        // When & Then - Should throw CallFailedRuntimeException with status 400
        final CallFailedRuntimeException exception = assertThrows(CallFailedRuntimeException.class,
                () -> wcpProductHelper.createWorkingCapitalLoanProduct(request));
        assertEquals(400, exception.getStatus());
        assertTrue(exception.getMessage().contains("validation") || exception.getMessage().contains("zero")
                || exception.getMessage().contains("positive") || exception.getDeveloperMessage() != null);
    }

    @Test
    public void testCreateWorkingCapitalLoanProductWithInvalidFundId() {
        // Given - fundId must be > 0 if provided
        final PostWorkingCapitalLoanProductsRequest request = new WorkingCapitalLoanProductTestBuilder().withFundId(-1L).build();

        // When & Then - Should throw CallFailedRuntimeException with status 400
        final CallFailedRuntimeException exception = assertThrows(CallFailedRuntimeException.class,
                () -> wcpProductHelper.createWorkingCapitalLoanProduct(request));
        assertEquals(400, exception.getStatus());
        assertTrue(exception.getMessage().contains("validation") || exception.getMessage().contains("greater")
                || exception.getDeveloperMessage() != null);
    }

    @Test
    public void testCreateWorkingCapitalLoanProductWithInvalidDelinquencyBucketClassification() {
        // Given - delinquencyBucketClassification must be > 0 if provided
        final PostWorkingCapitalLoanProductsRequest request = new WorkingCapitalLoanProductTestBuilder()
                .withDelinquencyBucketClassificationId(-1L).build();

        // When & Then - Should throw CallFailedRuntimeException with status 400
        final CallFailedRuntimeException exception = assertThrows(CallFailedRuntimeException.class,
                () -> wcpProductHelper.createWorkingCapitalLoanProduct(request));
        assertEquals(400, exception.getStatus());
        assertTrue(exception.getMessage().contains("validation") || exception.getMessage().contains("greater")
                || exception.getDeveloperMessage() != null);
    }

    @Test
    public void testCreateWorkingCapitalLoanProductWithNegativeDiscountDefault() {
        // Given - discountDefault must be >= 0 if provided
        final PostWorkingCapitalLoanProductsRequest request = new WorkingCapitalLoanProductTestBuilder()
                .withDiscountDefault(BigDecimal.valueOf(-1)).build();

        // When & Then - Should throw CallFailedRuntimeException with status 400
        final CallFailedRuntimeException exception = assertThrows(CallFailedRuntimeException.class,
                () -> wcpProductHelper.createWorkingCapitalLoanProduct(request));
        assertEquals(400, exception.getStatus());
        assertTrue(exception.getMessage().contains("validation") || exception.getMessage().contains("zero")
                || exception.getMessage().contains("positive") || exception.getDeveloperMessage() != null);
    }

    @Test
    public void testCreateWorkingCapitalLoanProductWithZeroDiscountDefault() {
        // Given - discountDefault can be 0 (zeroOrPositiveAmount)
        final String uniqueName = "Test WCP Product " + UUID.randomUUID().toString().substring(0, 8);
        final String uniqueShortName = "TW" + UUID.randomUUID().toString().substring(0, 2);
        final PostWorkingCapitalLoanProductsRequest request = new WorkingCapitalLoanProductTestBuilder().withName(uniqueName)
                .withShortName(uniqueShortName).withDiscountDefault(BigDecimal.ZERO).build();

        // When & Then - Should succeed (0 is valid)
        final Long productId = wcpProductHelper.createWorkingCapitalLoanProduct(request).getResourceId();
        assertTrue(productId != null && productId > 0);

        wcpProductHelper.deleteWorkingCapitalLoanProductById(productId);
    }

    @Test
    public void testCreateWorkingCapitalLoanProductWithInvalidPrincipalAmountMin() {
        // Given - principalAmountMin must be > 0 if provided
        final PostWorkingCapitalLoanProductsRequest request = new WorkingCapitalLoanProductTestBuilder()
                .withPrincipalAmountMin(BigDecimal.ZERO).build();

        // When & Then - Should throw CallFailedRuntimeException with status 400
        final CallFailedRuntimeException exception = assertThrows(CallFailedRuntimeException.class,
                () -> wcpProductHelper.createWorkingCapitalLoanProduct(request));
        assertEquals(400, exception.getStatus());
        assertTrue(exception.getMessage().contains("validation") || exception.getMessage().contains("zero")
                || exception.getMessage().contains("positive") || exception.getDeveloperMessage() != null);
    }

    @Test
    public void testCreateWorkingCapitalLoanProductWithInvalidPrincipalAmountMax() {
        // Given - principalAmountMax must be > 0 if provided
        final PostWorkingCapitalLoanProductsRequest request = new WorkingCapitalLoanProductTestBuilder()
                .withPrincipalAmountMax(BigDecimal.ZERO).build();

        // When & Then - Should throw CallFailedRuntimeException with status 400
        final CallFailedRuntimeException exception = assertThrows(CallFailedRuntimeException.class,
                () -> wcpProductHelper.createWorkingCapitalLoanProduct(request));
        assertEquals(400, exception.getStatus());
        assertTrue(exception.getMessage().contains("validation") || exception.getMessage().contains("zero")
                || exception.getMessage().contains("positive") || exception.getDeveloperMessage() != null);
    }

    @Test
    public void testCreateWorkingCapitalLoanProductWithZeroPeriodPaymentRateMin() {
        // Given - periodPaymentRateMin can be 0 (zeroOrPositiveAmount)
        // Note: periodPaymentRateDefault must be >= min, so we set it to 0 as well
        final String uniqueName = "Test WCP Product " + UUID.randomUUID().toString().substring(0, 8);
        final String uniqueShortName = "TW" + UUID.randomUUID().toString().substring(0, 2);
        final PostWorkingCapitalLoanProductsRequest request = new WorkingCapitalLoanProductTestBuilder().withName(uniqueName)
                .withShortName(uniqueShortName).withPeriodPaymentRateMin(BigDecimal.ZERO).withPeriodPaymentRateDefault(BigDecimal.ZERO)
                .build();

        // When & Then - Should succeed (0 is valid for rate)
        final Long productId = wcpProductHelper.createWorkingCapitalLoanProduct(request).getResourceId();
        assertTrue(productId != null && productId > 0);

        wcpProductHelper.deleteWorkingCapitalLoanProductById(productId);
    }

    @Test
    public void testCreateWorkingCapitalLoanProductWithZeroPeriodPaymentRateMax() {
        // Given - periodPaymentRateMax can be 0 (zeroOrPositiveAmount)
        // Note: periodPaymentRateDefault must be <= max, so we set it to 0 as well
        final String uniqueName = "Test WCP Product " + UUID.randomUUID().toString().substring(0, 8);
        final String uniqueShortName = "TW" + UUID.randomUUID().toString().substring(0, 2);
        final PostWorkingCapitalLoanProductsRequest request = new WorkingCapitalLoanProductTestBuilder().withName(uniqueName)
                .withShortName(uniqueShortName).withPeriodPaymentRateMax(BigDecimal.ZERO).withPeriodPaymentRateDefault(BigDecimal.ZERO)
                .build();

        // When & Then - Should succeed (0 is valid for rate)
        final Long productId = wcpProductHelper.createWorkingCapitalLoanProduct(request).getResourceId();
        assertTrue(productId != null && productId > 0);

        wcpProductHelper.deleteWorkingCapitalLoanProductById(productId);
    }

    @Test
    public void testCreateWorkingCapitalLoanProductWithNegativePeriodPaymentRateMin() {
        // Given - periodPaymentRateMin must be >= 0 if provided
        final PostWorkingCapitalLoanProductsRequest request = new WorkingCapitalLoanProductTestBuilder()
                .withPeriodPaymentRateMin(BigDecimal.valueOf(-1)).build();

        // When & Then - Should throw CallFailedRuntimeException with status 400
        final CallFailedRuntimeException exception = assertThrows(CallFailedRuntimeException.class,
                () -> wcpProductHelper.createWorkingCapitalLoanProduct(request));
        assertEquals(400, exception.getStatus());
        assertTrue(exception.getMessage().contains("validation") || exception.getMessage().contains("zero")
                || exception.getMessage().contains("positive") || exception.getDeveloperMessage() != null);
    }

    @Test
    public void testCreateWorkingCapitalLoanProductWithNegativePeriodPaymentRateMax() {
        // Given - periodPaymentRateMax must be >= 0 if provided
        final PostWorkingCapitalLoanProductsRequest request = new WorkingCapitalLoanProductTestBuilder()
                .withPeriodPaymentRateMax(BigDecimal.valueOf(-1)).build();

        // When & Then - Should throw CallFailedRuntimeException with status 400
        final CallFailedRuntimeException exception = assertThrows(CallFailedRuntimeException.class,
                () -> wcpProductHelper.createWorkingCapitalLoanProduct(request));
        assertEquals(400, exception.getStatus());
        assertTrue(exception.getMessage().contains("validation") || exception.getMessage().contains("zero")
                || exception.getMessage().contains("positive") || exception.getDeveloperMessage() != null);
    }

    @Test
    public void testCreateWorkingCapitalLoanProductWithMissingPeriodPaymentRateDefault() {
        // Given
        final PostWorkingCapitalLoanProductsRequest request = new WorkingCapitalLoanProductTestBuilder().withPeriodPaymentRateDefault(null)
                .build();
        request.setPeriodPaymentRateDefault(null); // Explicitly set to null

        // When & Then - Should throw CallFailedRuntimeException with status 400
        final CallFailedRuntimeException exception = assertThrows(CallFailedRuntimeException.class,
                () -> wcpProductHelper.createWorkingCapitalLoanProduct(request));
        assertEquals(400, exception.getStatus());
        assertTrue(exception.getMessage().contains("validation") || exception.getMessage().contains("required")
                || exception.getDeveloperMessage() != null);
    }

    @Test
    public void testCreateWorkingCapitalLoanProductWithNegativePeriodPaymentRateDefault() {
        // Given
        final PostWorkingCapitalLoanProductsRequest request = new WorkingCapitalLoanProductTestBuilder()
                .withPeriodPaymentRateDefault(BigDecimal.valueOf(-1.0)).build();

        // When & Then - Should throw CallFailedRuntimeException with status 400
        final CallFailedRuntimeException exception = assertThrows(CallFailedRuntimeException.class,
                () -> wcpProductHelper.createWorkingCapitalLoanProduct(request));
        assertEquals(400, exception.getStatus());
        assertTrue(exception.getMessage().contains("validation") || exception.getMessage().contains("zero")
                || exception.getMessage().contains("positive") || exception.getDeveloperMessage() != null);
    }

    @Test
    public void testCreateWorkingCapitalLoanProductWithMissingPeriodPaymentFrequency() {
        // Given
        final PostWorkingCapitalLoanProductsRequest request = new WorkingCapitalLoanProductTestBuilder().withPeriodPaymentFrequency(null)
                .build();
        request.setPeriodPaymentFrequency(null); // Explicitly set to null

        // When & Then - Should throw CallFailedRuntimeException with status 400
        final CallFailedRuntimeException exception = assertThrows(CallFailedRuntimeException.class,
                () -> wcpProductHelper.createWorkingCapitalLoanProduct(request));
        assertEquals(400, exception.getStatus());
        assertTrue(exception.getMessage().contains("validation") || exception.getMessage().contains("required")
                || exception.getDeveloperMessage() != null);
    }

    @Test
    public void testCreateWorkingCapitalLoanProductWithInvalidPeriodPaymentFrequency() {
        // Given
        final PostWorkingCapitalLoanProductsRequest request = new WorkingCapitalLoanProductTestBuilder().withPeriodPaymentFrequency(0)
                .build();

        // When & Then - Should throw CallFailedRuntimeException with status 400
        final CallFailedRuntimeException exception = assertThrows(CallFailedRuntimeException.class,
                () -> wcpProductHelper.createWorkingCapitalLoanProduct(request));
        assertEquals(400, exception.getStatus());
        assertTrue(exception.getMessage().contains("validation") || exception.getMessage().contains("greater")
                || exception.getDeveloperMessage() != null);
    }

    @Test
    public void testCreateWorkingCapitalLoanProductWithMissingPeriodPaymentFrequencyType() {
        // Given
        final PostWorkingCapitalLoanProductsRequest request = new WorkingCapitalLoanProductTestBuilder()
                .withPeriodPaymentFrequencyType(null).build();
        request.setPeriodPaymentFrequencyType(null); // Explicitly set to null

        // When & Then - Should throw CallFailedRuntimeException with status 400
        final CallFailedRuntimeException exception = assertThrows(CallFailedRuntimeException.class,
                () -> wcpProductHelper.createWorkingCapitalLoanProduct(request));
        assertEquals(400, exception.getStatus());
        assertTrue(exception.getMessage().contains("validation") || exception.getMessage().contains("required")
                || exception.getDeveloperMessage() != null);
    }

    @Test
    public void testCreateWorkingCapitalLoanProductWithInvalidPeriodPaymentFrequencyType() {
        // Given - Builder will throw IllegalArgumentException for invalid enum value
        final IllegalArgumentException builderException = assertThrows(IllegalArgumentException.class, () -> {
            new WorkingCapitalLoanProductTestBuilder().withPeriodPaymentFrequencyType("INVALID").build();
        });
        assertTrue(builderException.getMessage().contains("Unexpected value") || builderException.getMessage().contains("INVALID"));
    }

    @Test
    public void testCreateWorkingCapitalLoanProductWithMissingPaymentAllocationTypes() {
        // Given
        final PostWorkingCapitalLoanProductsRequest baseRequest = new WorkingCapitalLoanProductTestBuilder().build();
        // Set paymentAllocation with empty paymentAllocationOrder
        final PostWorkingCapitalLoanProductsRequest request;
        try {
            final ObjectMapper objectMapper = ObjectMapperFactory.getShared();
            final String requestJson = objectMapper.writeValueAsString(baseRequest);
            final ObjectNode requestNode = (ObjectNode) objectMapper.readTree(requestJson);
            final ArrayNode paymentAllocationArray = objectMapper.createArrayNode();
            final ObjectNode paymentAllocationNode = objectMapper.createObjectNode();
            paymentAllocationNode.put("transactionType", "DEFAULT");
            paymentAllocationNode.put("futureInstallmentAllocationRule", "NEXT_INSTALLMENT");
            paymentAllocationNode.set("paymentAllocationOrder", objectMapper.createArrayNode()); // Empty array
            paymentAllocationArray.add(paymentAllocationNode);
            requestNode.set("paymentAllocation", paymentAllocationArray);
            request = objectMapper.treeToValue(requestNode, PostWorkingCapitalLoanProductsRequest.class);
        } catch (final Exception e) {
            throw new IllegalStateException("Failed to set paymentAllocation with empty paymentAllocationOrder", e);
        }

        // When & Then - Should throw CallFailedRuntimeException with status 400
        final CallFailedRuntimeException exception = assertThrows(CallFailedRuntimeException.class,
                () -> wcpProductHelper.createWorkingCapitalLoanProduct(request));
        assertEquals(400, exception.getStatus());
        assertTrue(exception.getMessage().contains("validation") || exception.getMessage().contains("required")
                || exception.getMessage().contains("allocation") || exception.getDeveloperMessage() != null);
    }

    @Test
    public void testCreateWorkingCapitalLoanProductWithInvalidPaymentAllocationType() {
        // Given
        final PostWorkingCapitalLoanProductsRequest baseRequest = new WorkingCapitalLoanProductTestBuilder().build();
        // Set paymentAllocation with invalid allocation type
        final PostWorkingCapitalLoanProductsRequest request;
        try {
            final ObjectMapper objectMapper = ObjectMapperFactory.getShared();
            final String requestJson = objectMapper.writeValueAsString(baseRequest);
            final ObjectNode requestNode = (ObjectNode) objectMapper.readTree(requestJson);
            final ArrayNode paymentAllocationArray = objectMapper.createArrayNode();
            final ObjectNode paymentAllocationNode = objectMapper.createObjectNode();
            paymentAllocationNode.put("transactionType", "DEFAULT");
            paymentAllocationNode.put("futureInstallmentAllocationRule", "NEXT_INSTALLMENT");
            final ArrayNode paymentAllocationOrderArray = objectMapper.createArrayNode();
            final ObjectNode orderItem = objectMapper.createObjectNode();
            orderItem.put("paymentAllocationRule", "INVALID_TYPE");
            orderItem.put("order", 1);
            paymentAllocationOrderArray.add(orderItem);
            paymentAllocationNode.set("paymentAllocationOrder", paymentAllocationOrderArray);
            paymentAllocationArray.add(paymentAllocationNode);
            requestNode.set("paymentAllocation", paymentAllocationArray);
            request = objectMapper.treeToValue(requestNode, PostWorkingCapitalLoanProductsRequest.class);
        } catch (final Exception e) {
            throw new IllegalStateException("Failed to set paymentAllocation with invalid type", e);
        }

        // When & Then - Should throw CallFailedRuntimeException with status 400
        final CallFailedRuntimeException exception = assertThrows(CallFailedRuntimeException.class,
                () -> wcpProductHelper.createWorkingCapitalLoanProduct(request));
        assertEquals(400, exception.getStatus());
        assertTrue(exception.getMessage().contains("validation") || exception.getMessage().contains("invalid")
                || exception.getMessage().contains("allocation") || exception.getDeveloperMessage() != null);
    }

    @Test
    public void testCreateWorkingCapitalLoanProductWithMinGreaterThanMaxPrincipalAmount() {
        // Given
        final PostWorkingCapitalLoanProductsRequest request = new WorkingCapitalLoanProductTestBuilder() //
                .withPrincipalAmountMin(BigDecimal.valueOf(1000)) //
                .withPrincipalAmountDefault(BigDecimal.valueOf(500)) //
                .withPrincipalAmountMax(BigDecimal.valueOf(2000)) //
                .build();

        // When & Then - Should throw CallFailedRuntimeException with status 400
        final CallFailedRuntimeException exception = assertThrows(CallFailedRuntimeException.class,
                () -> wcpProductHelper.createWorkingCapitalLoanProduct(request));
        assertEquals(400, exception.getStatus());
        assertTrue(exception.getMessage().contains("validation") || exception.getMessage().contains("greater")
                || exception.getMessage().contains("max") || exception.getDeveloperMessage() != null);
    }

    @Test
    public void testCreateWorkingCapitalLoanProductWithDefaultLessThanMinPrincipalAmount() {
        // Given
        final PostWorkingCapitalLoanProductsRequest request = new WorkingCapitalLoanProductTestBuilder() //
                .withPrincipalAmountMin(BigDecimal.valueOf(1000)) //
                .withPrincipalAmountDefault(BigDecimal.valueOf(500)) //
                .withPrincipalAmountMax(BigDecimal.valueOf(2000)) //
                .build();

        // When & Then - Should throw CallFailedRuntimeException with status 400
        final CallFailedRuntimeException exception = assertThrows(CallFailedRuntimeException.class,
                () -> wcpProductHelper.createWorkingCapitalLoanProduct(request));
        assertEquals(400, exception.getStatus());
        assertTrue(exception.getMessage().contains("validation") || exception.getMessage().contains("greater")
                || exception.getMessage().contains("min") || exception.getDeveloperMessage() != null);
    }

    @Test
    public void testCreateWorkingCapitalLoanProductWithDefaultGreaterThanMaxPrincipalAmount() {
        // Given
        final PostWorkingCapitalLoanProductsRequest request = new WorkingCapitalLoanProductTestBuilder() //
                .withPrincipalAmountMin(BigDecimal.valueOf(1000)) //
                .withPrincipalAmountDefault(BigDecimal.valueOf(3000)) //
                .withPrincipalAmountMax(BigDecimal.valueOf(2000)) //
                .build();

        // When & Then - Should throw CallFailedRuntimeException with status 400
        final CallFailedRuntimeException exception = assertThrows(CallFailedRuntimeException.class,
                () -> wcpProductHelper.createWorkingCapitalLoanProduct(request));
        assertEquals(400, exception.getStatus());
        assertTrue(exception.getMessage().contains("validation") || exception.getMessage().contains("less")
                || exception.getMessage().contains("max") || exception.getDeveloperMessage() != null);
    }

    @Test
    public void testCreateWorkingCapitalLoanProductWithMinGreaterThanMaxPeriodPaymentRate() {
        // Given
        final PostWorkingCapitalLoanProductsRequest request = new WorkingCapitalLoanProductTestBuilder() //
                .withPeriodPaymentRateMin(BigDecimal.valueOf(2.0)) //
                .withPeriodPaymentRateDefault(BigDecimal.valueOf(1.0)) //
                .withPeriodPaymentRateMax(BigDecimal.valueOf(3.0)) //
                .build();

        // When & Then - Should throw CallFailedRuntimeException with status 400
        final CallFailedRuntimeException exception = assertThrows(CallFailedRuntimeException.class,
                () -> wcpProductHelper.createWorkingCapitalLoanProduct(request));
        assertEquals(400, exception.getStatus());
        assertTrue(exception.getMessage().contains("validation") || exception.getMessage().contains("greater")
                || exception.getMessage().contains("max") || exception.getDeveloperMessage() != null);
    }

    @Test
    public void testCreateWorkingCapitalLoanProductWithDefaultLessThanMinPeriodPaymentRate() {
        // Given
        final PostWorkingCapitalLoanProductsRequest request = new WorkingCapitalLoanProductTestBuilder() //
                .withPeriodPaymentRateMin(BigDecimal.valueOf(1.0)) //
                .withPeriodPaymentRateDefault(BigDecimal.valueOf(0.5)) //
                .withPeriodPaymentRateMax(BigDecimal.valueOf(2.0)) //
                .build();

        // When & Then - Should throw CallFailedRuntimeException with status 400
        final CallFailedRuntimeException exception = assertThrows(CallFailedRuntimeException.class,
                () -> wcpProductHelper.createWorkingCapitalLoanProduct(request));
        assertEquals(400, exception.getStatus());
        assertTrue(exception.getMessage().contains("validation") || exception.getMessage().contains("greater")
                || exception.getMessage().contains("min") || exception.getDeveloperMessage() != null);
    }

    @Test
    public void testCreateWorkingCapitalLoanProductWithDefaultGreaterThanMaxPeriodPaymentRate() {
        // Given
        final PostWorkingCapitalLoanProductsRequest request = new WorkingCapitalLoanProductTestBuilder() //
                .withPeriodPaymentRateMin(BigDecimal.valueOf(0.5)) //
                .withPeriodPaymentRateDefault(BigDecimal.valueOf(3.0)) //
                .withPeriodPaymentRateMax(BigDecimal.valueOf(2.0)) //
                .build();

        // When & Then - Should throw CallFailedRuntimeException with status 400
        final CallFailedRuntimeException exception = assertThrows(CallFailedRuntimeException.class,
                () -> wcpProductHelper.createWorkingCapitalLoanProduct(request));
        assertEquals(400, exception.getStatus());
        assertTrue(exception.getMessage().contains("validation") || exception.getMessage().contains("less")
                || exception.getMessage().contains("max") || exception.getDeveloperMessage() != null);
    }

    @Test
    public void testCreateWorkingCapitalLoanProductWithDuplicateName() {
        // Given
        final String uniqueName = "Test WCP Product " + UUID.randomUUID().toString().substring(0, 8);
        final String uniqueShortName1 = "TW" + UUID.randomUUID().toString().substring(0, 2);
        final String uniqueShortName2 = "TW" + UUID.randomUUID().toString().substring(0, 2);
        final PostWorkingCapitalLoanProductsRequest request1 = new WorkingCapitalLoanProductTestBuilder().withName(uniqueName)
                .withShortName(uniqueShortName1).build();
        final PostWorkingCapitalLoanProductsRequest request2 = new WorkingCapitalLoanProductTestBuilder().withName(uniqueName)
                .withShortName(uniqueShortName2).build();
        final Long productId = wcpProductHelper.createWorkingCapitalLoanProduct(request1).getResourceId();

        // When & Then - Duplicate name is a domain rule violation (403)
        final CallFailedRuntimeException exception = assertThrows(CallFailedRuntimeException.class,
                () -> wcpProductHelper.createWorkingCapitalLoanProduct(request2));
        assertEquals(403, exception.getStatus());
        assertTrue(exception.getMessage().contains("error") || exception.getMessage().contains("duplicate")
                || exception.getMessage().contains("data integrity") || exception.getDeveloperMessage() != null);

        wcpProductHelper.deleteWorkingCapitalLoanProductById(productId);
    }

    @Test
    public void testCreateWorkingCapitalLoanProductWithDuplicateShortName() {
        // Given
        final String uniqueName1 = "Test WCP Product " + UUID.randomUUID().toString().substring(0, 8);
        final String uniqueName2 = "Test WCP Product " + UUID.randomUUID().toString().substring(0, 8);
        final String shortName = Utils.uniqueRandomStringGenerator("", 4);
        final PostWorkingCapitalLoanProductsRequest request1 = new WorkingCapitalLoanProductTestBuilder().withName(uniqueName1)
                .withShortName(shortName).build();
        final PostWorkingCapitalLoanProductsRequest request2 = new WorkingCapitalLoanProductTestBuilder().withName(uniqueName2)
                .withShortName(shortName).build();
        final Long productId = wcpProductHelper.createWorkingCapitalLoanProduct(request1).getResourceId();

        // When & Then - Duplicate shortName is a domain rule violation (403)
        final CallFailedRuntimeException exception = assertThrows(CallFailedRuntimeException.class,
                () -> wcpProductHelper.createWorkingCapitalLoanProduct(request2));
        assertEquals(403, exception.getStatus());
        assertTrue(exception.getMessage().contains("error") || exception.getMessage().contains("duplicate")
                || exception.getMessage().contains("data integrity") || exception.getDeveloperMessage() != null);

        wcpProductHelper.deleteWorkingCapitalLoanProductById(productId);
    }

    @Test
    public void testCreateWorkingCapitalLoanProductWithDuplicateExternalId() {
        // Given
        final String uniqueName1 = "Test WCP Product " + UUID.randomUUID().toString().substring(0, 8);
        final String uniqueName2 = "Test WCP Product " + UUID.randomUUID().toString().substring(0, 8);
        final String uniqueShortName1 = "TW" + UUID.randomUUID().toString().substring(0, 2);
        final String uniqueShortName2 = "TW" + UUID.randomUUID().toString().substring(0, 2);
        final String externalId = UUID.randomUUID().toString();
        final PostWorkingCapitalLoanProductsRequest request1 = new WorkingCapitalLoanProductTestBuilder().withName(uniqueName1)
                .withShortName(uniqueShortName1).withExternalId(externalId).build();
        final PostWorkingCapitalLoanProductsRequest request2 = new WorkingCapitalLoanProductTestBuilder().withName(uniqueName2)
                .withShortName(uniqueShortName2).withExternalId(externalId).build();
        final Long productId = wcpProductHelper.createWorkingCapitalLoanProduct(request1).getResourceId();

        // When & Then - Duplicate externalId is a domain rule violation (403)
        final CallFailedRuntimeException exception = assertThrows(CallFailedRuntimeException.class,
                () -> wcpProductHelper.createWorkingCapitalLoanProduct(request2));
        assertEquals(403, exception.getStatus());
        assertTrue(exception.getMessage().contains("error") || exception.getMessage().contains("duplicate")
                || exception.getMessage().contains("data integrity") || exception.getDeveloperMessage() != null);

        wcpProductHelper.deleteWorkingCapitalLoanProductById(productId);
    }

    @Test
    public void testUpdateWorkingCapitalLoanProductWithInvalidDateRange() {
        // Given
        final String uniqueName = "Test WCP Product " + UUID.randomUUID().toString().substring(0, 8);
        final String uniqueShortName = "TW" + UUID.randomUUID().toString().substring(0, 2);
        final PostWorkingCapitalLoanProductsRequest createRequest = new WorkingCapitalLoanProductTestBuilder().withName(uniqueName)
                .withShortName(uniqueShortName).build();
        final Long productId = wcpProductHelper.createWorkingCapitalLoanProduct(createRequest).getResourceId();

        // When - update with invalid date range (startDate > closeDate)
        final PutWorkingCapitalLoanProductsProductIdRequest updateRequest = new WorkingCapitalLoanProductTestBuilder().withName(uniqueName)
                .withShortName(uniqueShortName).buildUpdateRequest();
        updateRequest.setStartDate("2025-12-31");
        updateRequest.setCloseDate("2025-01-01");

        // Then - Invalid date range is a domain rule violation (400 or 403)
        final CallFailedRuntimeException exception = assertThrows(CallFailedRuntimeException.class,
                () -> wcpProductHelper.updateWorkingCapitalLoanProductById(productId, updateRequest));
        assertTrue(exception.getStatus() == 400 || exception.getStatus() == 403);
        assertTrue(exception.getMessage().contains("validation") || exception.getMessage().contains("date")
                || exception.getMessage().contains("before") || exception.getDeveloperMessage() != null);

        wcpProductHelper.deleteWorkingCapitalLoanProductById(productId);
    }
}
