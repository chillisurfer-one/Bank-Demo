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
 * Settings details for Working Capital Loan Product.
 */
@Embeddable
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class WCPSettingsDetails {

    @Enumerated(EnumType.STRING)
    @Column(name = "amortization", nullable = false)
    private WCPAmortizationType amortization;

    @Column(name = "flat_percentage_amount", scale = 6, precision = 19)
    private BigDecimal flatPercentageAmount;

    @Column(name = "npv_day_count", nullable = false)
    private Integer npvDayCount;

    public Map<String, Object> update(final JsonCommand command) {
        final Map<String, Object> changes = new HashMap<>();
        if (command.isChangeInStringParameterNamed(WCPConstants.amortizationParamName, this.amortization.name())) {
            final String newValue = command.stringValueOfParameterNamed(WCPConstants.amortizationParamName);
            changes.put(WCPConstants.amortizationParamName, newValue);
            this.amortization = WCPAmortizationType.valueOf(newValue);
        }
        if (command.isChangeInBigDecimalParameterNamed(WCPConstants.flatPercentageAmountParamName, this.flatPercentageAmount)) {
            final BigDecimal newValue = command.bigDecimalValueOfParameterNamed(WCPConstants.flatPercentageAmountParamName);
            changes.put(WCPConstants.flatPercentageAmountParamName, newValue);
            this.flatPercentageAmount = newValue;
        }
        if (command.isChangeInIntegerParameterNamed(WCPConstants.npvDayCountParamName, this.npvDayCount)) {
            final Integer newValue = command.integerValueOfParameterNamed(WCPConstants.npvDayCountParamName);
            changes.put(WCPConstants.npvDayCountParamName, newValue);
            this.npvDayCount = newValue;
        }
        return changes;
    }
}
