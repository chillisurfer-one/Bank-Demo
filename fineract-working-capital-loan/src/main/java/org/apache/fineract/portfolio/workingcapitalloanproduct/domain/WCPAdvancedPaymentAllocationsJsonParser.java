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
package org.apache.fineract.portfolio.workingcapitalloanproduct.domain;

import com.google.common.base.Enums;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.tuple.Pair;
import org.apache.fineract.infrastructure.core.api.JsonCommand;
import org.apache.fineract.portfolio.loanproduct.domain.FutureInstallmentAllocationRule;
import org.apache.fineract.portfolio.loanproduct.domain.PaymentAllocationTransactionType;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class WCPAdvancedPaymentAllocationsJsonParser {

    public final WCPAdvancedPaymentAllocationsValidator wcpAdvancedPaymentAllocationsValidator;

    public List<WCPPaymentAllocationRule> assembleWCPPaymentAllocationRules(final JsonCommand command) {
        final JsonArray paymentAllocations = command.arrayOfParameterNamed("paymentAllocation");
        List<WCPPaymentAllocationRule> productPaymentAllocationRules = null;
        if (paymentAllocations != null) {
            productPaymentAllocationRules = paymentAllocations.asList().stream().map(json -> {
                final Map<String, JsonElement> map = json.getAsJsonObject().asMap();
                final WCPPaymentAllocationRule wcpPaymentAllocationRule = new WCPPaymentAllocationRule();
                populatePaymentAllocationRules(map, wcpPaymentAllocationRule);
                populateFutureInstallment(map, wcpPaymentAllocationRule);
                populateTransactionType(map, wcpPaymentAllocationRule);
                return wcpPaymentAllocationRule;
            }).toList();
        }
        wcpAdvancedPaymentAllocationsValidator.validate(productPaymentAllocationRules);
        return productPaymentAllocationRules;
    }

    private void populatePaymentAllocationRules(final Map<String, JsonElement> map,
            final WCPPaymentAllocationRule wcpPaymentAllocationRule) {
        final JsonArray paymentAllocationOrder = asJsonArrayOrNull(map.get("paymentAllocationOrder"));
        if (paymentAllocationOrder != null) {
            wcpPaymentAllocationRule.setAllocationTypes(getPaymentAllocationTypes(paymentAllocationOrder));
        }
    }

    private void populateFutureInstallment(final Map<String, JsonElement> map, final WCPPaymentAllocationRule wcpPaymentAllocationRule) {
        final String futureInstallmentAllocationRule = asStringOrNull(map.get("futureInstallmentAllocationRule"));
        if (futureInstallmentAllocationRule != null) {
            wcpPaymentAllocationRule.setFutureInstallmentAllocationRule(
                    Enums.getIfPresent(FutureInstallmentAllocationRule.class, futureInstallmentAllocationRule).orNull());
        }
    }

    private void populateTransactionType(final Map<String, JsonElement> map, final WCPPaymentAllocationRule wcpPaymentAllocationRule) {
        final String transactionType = asStringOrNull(map.get("transactionType"));
        if (transactionType != null) {
            wcpPaymentAllocationRule
                    .setTransactionType(Enums.getIfPresent(PaymentAllocationTransactionType.class, transactionType).orNull());
        }
    }

    @NonNull
    private List<WCPPaymentAllocationType> getPaymentAllocationTypes(final JsonArray paymentAllocationOrder) {
        if (paymentAllocationOrder != null) {
            // Validate that paymentAllocationOrder is not empty
            if (paymentAllocationOrder.isEmpty()) {
                wcpAdvancedPaymentAllocationsValidator.raiseValidationError("wcp-payment-allocation-order.cannot.be.empty",
                        "Payment allocation order cannot be empty");
            }
            final List<Pair<Integer, WCPPaymentAllocationType>> parsedListWithOrder = paymentAllocationOrder.asList().stream().map(json -> {
                final Map<String, JsonElement> map = json.getAsJsonObject().asMap();
                WCPPaymentAllocationType paymentAllocationType = null;
                final String paymentAllocationRule = asStringOrNull(map.get("paymentAllocationRule"));
                if (paymentAllocationRule != null) {
                    paymentAllocationType = Enums.getIfPresent(WCPPaymentAllocationType.class, paymentAllocationRule).orNull();
                }
                return Pair.of(asIntegerOrNull(map.get("order")), paymentAllocationType);
            }).sorted(Comparator.comparing(Pair::getLeft)).toList();
            wcpAdvancedPaymentAllocationsValidator.validatePairOfOrderAndPaymentAllocationType(parsedListWithOrder);
            return parsedListWithOrder.stream().map(Pair::getRight).toList();
        } else {
            return List.of();
        }
    }

    private Integer asIntegerOrNull(final JsonElement element) {
        if (element != null && !element.isJsonNull() && element.isJsonPrimitive()) {
            return element.getAsInt();
        }
        return null;
    }

    private String asStringOrNull(final JsonElement element) {
        if (element != null && !element.isJsonNull() && element.isJsonPrimitive()) {
            return element.getAsString();
        }
        return null;
    }

    private JsonArray asJsonArrayOrNull(final JsonElement element) {
        if (element != null && !element.isJsonNull() && element.isJsonArray()) {
            return element.getAsJsonArray();
        }
        return null;
    }

}
