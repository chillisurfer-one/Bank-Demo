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

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.IntStream;
import org.apache.commons.lang3.tuple.Pair;
import org.apache.fineract.infrastructure.core.data.ApiParameterError;
import org.apache.fineract.infrastructure.core.exception.PlatformApiDataValidationException;
import org.apache.fineract.portfolio.loanproduct.domain.PaymentAllocationTransactionType;
import org.springframework.stereotype.Service;

@Service
public class WCPAdvancedPaymentAllocationsValidator {

    public void validate(final List<WCPPaymentAllocationRule> rules) {
        if (hasWCPPaymentAllocationRule(rules)) {
            if (!hasAtLeastOneDefaultPaymentAllocation(rules)) {
                raiseValidationError("wcp-payment-allocation-without-default", "At least one DEFAULT payment allocation must be provided");
            }

            if (hasDuplicateTransactionTypes(rules)) {
                raiseValidationError("wcp-payment-allocation-with-duplicate-transaction-type",
                        "The same transaction type must be provided only once");
            }

            for (final WCPPaymentAllocationRule rule : rules) {
                validateAllocationRule(rule);
            }
        }
    }

    public void validatePairOfOrderAndPaymentAllocationType(final List<Pair<Integer, WCPPaymentAllocationType>> rules) {
        // WCP has 9 allocation types (3 due types * 3 allocation types, no INTEREST)
        final int expectedCount = 9;
        if (rules.size() != expectedCount) {
            raiseValidationError("wcp-payment-allocation-order.must.contain.9.entries",
                    "Each provided payment allocation must contain exactly " + expectedCount + " allocation rules, but " + rules.size()
                            + " were provided");
        }

        // Check for null values (invalid payment allocation types)
        final boolean hasNullValues = rules.stream().anyMatch(pair -> pair.getRight() == null);
        if (hasNullValues) {
            raiseValidationError("wcp-payment-allocation.invalid.allocation.type",
                    "One or more payment allocation types are invalid or not recognized");
        }

        final List<WCPPaymentAllocationType> deduced = rules.stream().map(Pair::getRight).distinct().toList();
        if (deduced.size() != expectedCount) {
            raiseValidationError("wcp-payment-allocation.must.not.have.duplicate.allocation.rule",
                    "The list of provided payment allocation rules must not contain any duplicates");
        }

        if (!Arrays.equals(IntStream.rangeClosed(1, expectedCount).boxed().toArray(), rules.stream().map(Pair::getLeft).toArray())) {
            raiseValidationError("wcp-payment-allocation.invalid.order", "The provided orders must be between 1 and " + expectedCount);
        }
    }

    public void checkGroupingOfAllocationRules(final List<WCPPaymentAllocationRule> wcpPaymentAllocationRules) {
        wcpPaymentAllocationRules.forEach(paymentAllocationRule -> {
            final AtomicInteger pastDueRuleInteger = new AtomicInteger();
            final AtomicInteger dueRuleInteger = new AtomicInteger();
            final AtomicInteger inAdvanceRuleInteger = new AtomicInteger();
            paymentAllocationRule.getAllocationTypes().forEach(paymentAllocationType -> validateAllocationType(paymentAllocationType,
                    pastDueRuleInteger, dueRuleInteger, inAdvanceRuleInteger));
        });
    }

    private void validateAllocationType(final WCPPaymentAllocationType paymentAllocationType, final AtomicInteger pastDueRuleInteger,
            final AtomicInteger dueRuleInteger, final AtomicInteger inAdvanceRuleInteger) {
        switch (paymentAllocationType.getDueType()) {
            case PAST_DUE -> validateDueType(pastDueRuleInteger, dueRuleInteger, inAdvanceRuleInteger);
            case DUE -> validateDueType(dueRuleInteger, pastDueRuleInteger, inAdvanceRuleInteger);
            case IN_ADVANCE -> validateDueType(inAdvanceRuleInteger, pastDueRuleInteger, dueRuleInteger);
        }
    }

    private void validateDueType(final AtomicInteger currentRuleInteger, final AtomicInteger otherRule1Integer,
            final AtomicInteger otherRule2Integer) {
        currentRuleInteger.incrementAndGet();
        if ((otherRule1Integer.get() > 0 && otherRule1Integer.get() < 3) || (otherRule2Integer.get() > 0 && otherRule2Integer.get() < 3)) {
            raiseValidationError("wcp.mixed.due.type.allocation.rules.are.not.supported",
                    "Horizontal repayment schedule processing is not supporting mixed due type allocation rules!");
        }
    }

    private boolean hasDuplicateTransactionTypes(final List<WCPPaymentAllocationRule> rules) {
        return rules != null && rules.stream().map(WCPPaymentAllocationRule::getTransactionType).distinct().toList().size() != rules.size();
    }

    private void validateAllocationRule(final WCPPaymentAllocationRule rule) {
        if (rule.getTransactionType() == null) {
            raiseValidationError("wcp-payment-allocation.with.not.valid.transaction.type",
                    "Payment allocation was provided with a not valid transaction type");
        }
        if (rule.getFutureInstallmentAllocationRule() == null) {
            raiseValidationError("wcp-payment-allocation.with.not.valid.future.installment.allocation.rule",
                    "Payment allocation was provided without a valid future installment allocation rule");
        }
    }

    private boolean hasAtLeastOneDefaultPaymentAllocation(final List<WCPPaymentAllocationRule> rules) {
        return rules != null && !rules.stream() //
                .filter(r -> PaymentAllocationTransactionType.DEFAULT.equals(r.getTransactionType())) //
                .toList() //
                .isEmpty();
    }

    private boolean hasWCPPaymentAllocationRule(final List<WCPPaymentAllocationRule> rules) {
        return rules != null && !rules.isEmpty();
    }

    public void raiseValidationError(final String globalisationMessageCode, final String msg) {
        throw new PlatformApiDataValidationException(List.of(ApiParameterError.generalError(globalisationMessageCode, msg)));
    }

}
