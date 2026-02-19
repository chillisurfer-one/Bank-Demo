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
package org.apache.fineract.portfolio.workingcapitalloanproduct.mapper;

import java.util.List;
import org.apache.fineract.infrastructure.core.config.MapstructMapperConfig;
import org.apache.fineract.infrastructure.core.data.EnumOptionData;
import org.apache.fineract.infrastructure.core.domain.ExternalId;
import org.apache.fineract.organisation.monetary.data.CurrencyData;
import org.apache.fineract.organisation.monetary.domain.MonetaryCurrency;
import org.apache.fineract.portfolio.workingcapitalloanproduct.data.WCPConfigurableAttributesData;
import org.apache.fineract.portfolio.workingcapitalloanproduct.data.WCPPaymentAllocationData;
import org.apache.fineract.portfolio.workingcapitalloanproduct.data.WorkingCapitalLoanProductData;
import org.apache.fineract.portfolio.workingcapitalloanproduct.domain.WCPAmortizationType;
import org.apache.fineract.portfolio.workingcapitalloanproduct.domain.WCPConfigurableAttributes;
import org.apache.fineract.portfolio.workingcapitalloanproduct.domain.WCPPaymentAllocationRule;
import org.apache.fineract.portfolio.workingcapitalloanproduct.domain.WCPPaymentAllocationType;
import org.apache.fineract.portfolio.workingcapitalloanproduct.domain.WCPPeriodFrequencyType;
import org.apache.fineract.portfolio.workingcapitalloanproduct.domain.WorkingCapitalLoanProduct;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

@Mapper(config = MapstructMapperConfig.class)
public interface WorkingCapitalLoanProductMapper {

    @Mapping(target = "fundId", source = "fund.id")
    @Mapping(target = "fundName", source = "fund.name")
    @Mapping(target = "externalId", source = "externalId", qualifiedByName = "externalIdToString")
    @Mapping(target = "currency", source = "currencyDetails.currency", qualifiedByName = "monetaryCurrencyToCurrencyData")
    @Mapping(target = "amortization", source = "settingsDetails.amortization", qualifiedByName = "amortizationToEnumOptionData")
    @Mapping(target = "flatPercentageAmount", source = "settingsDetails.flatPercentageAmount")
    @Mapping(target = "delinquencyBucketClassificationId", source = "delinquencyBucket.id")
    @Mapping(target = "delinquencyBucketClassificationName", source = "delinquencyBucket.name")
    @Mapping(target = "npvDayCount", source = "settingsDetails.npvDayCount")
    @Mapping(target = "paymentAllocation", source = "paymentAllocationRules", qualifiedByName = "paymentAllocationRulesToData")
    @Mapping(target = "principalAmountMin", source = "termDetails.principalAmountMin")
    @Mapping(target = "principalAmountDefault", source = "termDetails.principalAmountDefault")
    @Mapping(target = "principalAmountMax", source = "termDetails.principalAmountMax")
    @Mapping(target = "periodPaymentRateMin", source = "termDetails.periodPaymentRateMin")
    @Mapping(target = "periodPaymentRateDefault", source = "termDetails.periodPaymentRateDefault")
    @Mapping(target = "periodPaymentRateMax", source = "termDetails.periodPaymentRateMax")
    @Mapping(target = "discountDefault", source = "termDetails.discountDefault")
    @Mapping(target = "periodPaymentFrequency", source = "termDetails.periodPaymentFrequency")
    @Mapping(target = "periodPaymentFrequencyType", source = "termDetails.periodPaymentFrequencyType", qualifiedByName = "periodFrequencyTypeToEnumOptionData")
    @Mapping(target = "allowAttributeOverrides", source = "configurableAttributes", qualifiedByName = "configurableAttributesToData")
    @Mapping(target = "fundOptions", ignore = true)
    @Mapping(target = "currencyOptions", ignore = true)
    @Mapping(target = "amortizationTypeOptions", ignore = true)
    @Mapping(target = "periodFrequencyTypeOptions", ignore = true)
    @Mapping(target = "paymentAllocationTypeOptions", ignore = true)
    @Mapping(target = "delinquencyBucketOptions", ignore = true)
    @Mapping(target = "paymentAllocationTransactionTypeOptions", ignore = true)
    @Mapping(target = "paymentAllocationFutureInstallmentAllocationRuleOptions", ignore = true)
    WorkingCapitalLoanProductData toData(WorkingCapitalLoanProduct entity);

    List<WorkingCapitalLoanProductData> toDataList(List<WorkingCapitalLoanProduct> entities);

    @Named("externalIdToString")
    default String externalIdToString(final ExternalId externalId) {
        return externalId != null ? externalId.getValue() : null;
    }

    @Named("monetaryCurrencyToCurrencyData")
    default CurrencyData monetaryCurrencyToCurrencyData(final MonetaryCurrency currency) {
        if (currency == null) {
            return null;
        }
        return new CurrencyData(currency.getCode(), null, currency.getDigitsAfterDecimal(), currency.getInMultiplesOf(), null, null);
    }

    @Named("amortizationToEnumOptionData")
    default EnumOptionData amortizationToEnumOptionData(final WCPAmortizationType amortization) {
        return amortization != null ? amortization.getEnumOptionData() : null;
    }

    @Named("periodFrequencyTypeToEnumOptionData")
    default EnumOptionData periodFrequencyTypeToEnumOptionData(WCPPeriodFrequencyType periodFrequencyType) {
        return periodFrequencyType != null ? periodFrequencyType.getEnumOptionData() : null;
    }

    @Named("paymentAllocationRulesToData")
    default List<WCPPaymentAllocationData> paymentAllocationRulesToData(final List<WCPPaymentAllocationRule> rules) {
        if (rules == null || rules.isEmpty()) {
            return null;
        }
        return rules.stream().map(rule -> {
            final List<WCPPaymentAllocationData.PaymentAllocationOrder> paymentAllocationOrder = new java.util.ArrayList<>();
            int order = 1;
            for (final WCPPaymentAllocationType allocationType : rule.getAllocationTypes()) {
                paymentAllocationOrder.add(new WCPPaymentAllocationData.PaymentAllocationOrder(allocationType.name(), order++));
            }
            return new WCPPaymentAllocationData(rule.getTransactionType() != null ? rule.getTransactionType().name() : null,
                    rule.getFutureInstallmentAllocationRule() != null ? rule.getFutureInstallmentAllocationRule().name() : null,
                    paymentAllocationOrder);
        }).toList();
    }

    @Named("configurableAttributesToData")
    default WCPConfigurableAttributesData configurableAttributesToData(final WCPConfigurableAttributes configurableAttributes) {
        if (configurableAttributes == null) {
            return null;
        }
        return WCPConfigurableAttributesData.builder() //
                .amortizationType(configurableAttributes.getAmortizationType()) //
                .interestType(configurableAttributes.getInterestType()) //
                .transactionProcessingStrategyCode(configurableAttributes.getTransactionProcessingStrategyCode()) //
                .interestCalculationPeriodType(configurableAttributes.getInterestCalculationPeriodType()) //
                .inArrearsTolerance(configurableAttributes.getInArrearsTolerance()) //
                .repaymentEvery(configurableAttributes.getRepaymentEvery()) //
                .graceOnPrincipalAndInterestPayment(configurableAttributes.getGraceOnPrincipalAndInterestPayment()) //
                .graceOnArrearsAgeing(configurableAttributes.getGraceOnArrearsAgeing()) //
                // WCP-specific overridable fields
                .flatPercentageAmount(configurableAttributes.getFlatPercentageAmount()) //
                .delinquencyBucketClassification(configurableAttributes.getDelinquencyBucketClassification()) //
                .discountDefault(configurableAttributes.getDiscountDefault()) //
                .periodPaymentFrequency(configurableAttributes.getPeriodPaymentFrequency()) //
                .periodPaymentFrequencyType(configurableAttributes.getPeriodPaymentFrequencyType()) //
                .build();
    }
}
