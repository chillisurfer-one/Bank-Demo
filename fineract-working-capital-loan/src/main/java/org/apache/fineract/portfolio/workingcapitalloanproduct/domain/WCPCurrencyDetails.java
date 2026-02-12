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

import jakarta.persistence.Embeddable;
import jakarta.persistence.Embedded;
import java.util.HashMap;
import java.util.Map;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.apache.fineract.infrastructure.core.api.JsonCommand;
import org.apache.fineract.organisation.monetary.domain.MonetaryCurrency;
import org.apache.fineract.portfolio.workingcapitalloanproduct.WCPConstants;

/**
 * Currency details for Working Capital Loan Product.
 */
@Embeddable
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class WCPCurrencyDetails {

    @Embedded
    private MonetaryCurrency currency;

    public Map<String, Object> update(final JsonCommand command) {
        final Map<String, Object> changes = new HashMap<>();
        if (command.isChangeInStringParameterNamed(WCPConstants.currencyCodeParamName, this.currency.getCode())) {
            final String newCurrencyCode = command.stringValueOfParameterNamed(WCPConstants.currencyCodeParamName);
            changes.put(WCPConstants.currencyCodeParamName, newCurrencyCode);
            this.currency = new MonetaryCurrency(newCurrencyCode, this.currency.getDigitsAfterDecimal(), this.currency.getInMultiplesOf());
        }
        if (command.isChangeInIntegerParameterNamed(WCPConstants.decimalPlaceParamName, this.currency.getDigitsAfterDecimal())) {
            final Integer newValue = command.integerValueOfParameterNamed(WCPConstants.decimalPlaceParamName);
            changes.put(WCPConstants.decimalPlaceParamName, newValue);
            this.currency = new MonetaryCurrency(this.currency.getCode(), newValue, this.currency.getInMultiplesOf());
        }
        if (command.isChangeInIntegerParameterNamed(WCPConstants.currencyInMultiplesOfParamName, this.currency.getInMultiplesOf())) {
            final Integer newValue = command.integerValueOfParameterNamed(WCPConstants.currencyInMultiplesOfParamName);
            changes.put(WCPConstants.currencyInMultiplesOfParamName, newValue);
            this.currency = new MonetaryCurrency(this.currency.getCode(), this.currency.getDigitsAfterDecimal(), newValue);
        }
        return changes;
    }
}
