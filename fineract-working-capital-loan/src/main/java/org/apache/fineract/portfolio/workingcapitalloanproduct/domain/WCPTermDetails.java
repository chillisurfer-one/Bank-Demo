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

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.apache.fineract.infrastructure.core.api.JsonCommand;
import org.apache.fineract.portfolio.workingcapitalloanproduct.WCPConstants;

/**
 * Term details for Working Capital Loan Product.
 */
@Embeddable
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class WCPTermDetails {

    @Column(name = "principal_amount_min", scale = 6, precision = 19)
    private BigDecimal principalAmountMin;

    @Column(name = "principal_amount_default", scale = 6, precision = 19, nullable = false)
    private BigDecimal principalAmountDefault;

    @Column(name = "principal_amount_max", scale = 6, precision = 19)
    private BigDecimal principalAmountMax;

    @Column(name = "period_payment_rate_min", scale = 6, precision = 19)
    private BigDecimal periodPaymentRateMin;

    @Column(name = "period_payment_rate_default", scale = 6, precision = 19, nullable = false)
    private BigDecimal periodPaymentRateDefault;

    @Column(name = "period_payment_rate_max", scale = 6, precision = 19)
    private BigDecimal periodPaymentRateMax;

    @Column(name = "discount_default", scale = 6, precision = 19)
    private BigDecimal discountDefault;

    @Column(name = "period_payment_frequency", nullable = false)
    private Integer periodPaymentFrequency;

    @Enumerated(EnumType.STRING)
    @Column(name = "period_payment_frequency_type", nullable = false)
    private WCPPeriodFrequencyType periodPaymentFrequencyType;

    public Map<String, Object> update(final JsonCommand command) {
        final Map<String, Object> changes = new HashMap<>();
        if (command.isChangeInBigDecimalParameterNamed(WCPConstants.principalAmountMinParamName, this.principalAmountMin)) {
            final BigDecimal newValue = command.bigDecimalValueOfParameterNamed(WCPConstants.principalAmountMinParamName);
            changes.put(WCPConstants.principalAmountMinParamName, newValue);
            this.principalAmountMin = newValue;
        }
        if (command.isChangeInBigDecimalParameterNamed(WCPConstants.principalAmountDefaultParamName, this.principalAmountDefault)) {
            final BigDecimal newValue = command.bigDecimalValueOfParameterNamed(WCPConstants.principalAmountDefaultParamName);
            changes.put(WCPConstants.principalAmountDefaultParamName, newValue);
            this.principalAmountDefault = newValue;
        }
        if (command.isChangeInBigDecimalParameterNamed(WCPConstants.principalAmountMaxParamName, this.principalAmountMax)) {
            final BigDecimal newValue = command.bigDecimalValueOfParameterNamed(WCPConstants.principalAmountMaxParamName);
            changes.put(WCPConstants.principalAmountMaxParamName, newValue);
            this.principalAmountMax = newValue;
        }
        if (command.isChangeInBigDecimalParameterNamed(WCPConstants.periodPaymentRateMinParamName, this.periodPaymentRateMin)) {
            final BigDecimal newValue = command.bigDecimalValueOfParameterNamed(WCPConstants.periodPaymentRateMinParamName);
            changes.put(WCPConstants.periodPaymentRateMinParamName, newValue);
            this.periodPaymentRateMin = newValue;
        }
        if (command.isChangeInBigDecimalParameterNamed(WCPConstants.periodPaymentRateDefaultParamName, this.periodPaymentRateDefault)) {
            final BigDecimal newValue = command.bigDecimalValueOfParameterNamed(WCPConstants.periodPaymentRateDefaultParamName);
            changes.put(WCPConstants.periodPaymentRateDefaultParamName, newValue);
            this.periodPaymentRateDefault = newValue;
        }
        if (command.isChangeInBigDecimalParameterNamed(WCPConstants.periodPaymentRateMaxParamName, this.periodPaymentRateMax)) {
            final BigDecimal newValue = command.bigDecimalValueOfParameterNamed(WCPConstants.periodPaymentRateMaxParamName);
            changes.put(WCPConstants.periodPaymentRateMaxParamName, newValue);
            this.periodPaymentRateMax = newValue;
        }
        if (command.isChangeInBigDecimalParameterNamed(WCPConstants.discountDefaultParamName, this.discountDefault)) {
            final BigDecimal newValue = command.bigDecimalValueOfParameterNamed(WCPConstants.discountDefaultParamName);
            changes.put(WCPConstants.discountDefaultParamName, newValue);
            this.discountDefault = newValue;
        }
        if (command.isChangeInIntegerParameterNamed(WCPConstants.periodPaymentFrequencyParamName, this.periodPaymentFrequency)) {
            final Integer newValue = command.integerValueOfParameterNamed(WCPConstants.periodPaymentFrequencyParamName);
            changes.put(WCPConstants.periodPaymentFrequencyParamName, newValue);
            this.periodPaymentFrequency = newValue;
        }
        if (command.isChangeInStringParameterNamed(WCPConstants.periodPaymentFrequencyTypeParamName,
                this.periodPaymentFrequencyType.name())) {
            final String newValue = command.stringValueOfParameterNamed(WCPConstants.periodPaymentFrequencyTypeParamName);
            changes.put(WCPConstants.periodPaymentFrequencyTypeParamName, newValue);
            this.periodPaymentFrequencyType = WCPPeriodFrequencyType.valueOf(newValue);
        }
        return changes;
    }
}
