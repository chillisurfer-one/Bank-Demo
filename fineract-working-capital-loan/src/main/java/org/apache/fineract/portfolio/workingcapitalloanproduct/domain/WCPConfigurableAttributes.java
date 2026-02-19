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

import com.google.gson.JsonObject;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Supplier;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.apache.fineract.infrastructure.core.api.JsonCommand;
import org.apache.fineract.infrastructure.core.domain.AbstractPersistableCustom;
import org.apache.fineract.portfolio.workingcapitalloanproduct.WCPConstants;

/**
 * Configurable attributes for Working Capital Loan Product. Fields that can be overridden during loan creation.
 */
@Entity
@Table(name = "m_wcp_product_configurable_attributes")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class WCPConfigurableAttributes extends AbstractPersistableCustom<Long> {

    @OneToOne
    @JoinColumn(name = "wcp_product_id", nullable = false)
    private WorkingCapitalLoanProduct wcpProduct;

    @Column(name = "amortization_method_enum")
    private Boolean amortizationType;

    @Column(name = "interest_method_enum")
    private Boolean interestType;

    @Column(name = "loan_transaction_strategy_code")
    private Boolean transactionProcessingStrategyCode;

    @Column(name = "interest_calculated_in_period_enum")
    private Boolean interestCalculationPeriodType;

    @Column(name = "arrearstolerance_amount")
    private Boolean inArrearsTolerance;

    @Column(name = "repay_every")
    private Boolean repaymentEvery;

    @Column(name = "moratorium")
    private Boolean graceOnPrincipalAndInterestPayment;

    @Column(name = "grace_on_arrears_ageing")
    private Boolean graceOnArrearsAgeing;

    // WCP-specific overridable fields
    @Column(name = "flat_percentage_amount_overridable")
    private Boolean flatPercentageAmount;

    @Column(name = "delinquency_bucket_classification_overridable")
    private Boolean delinquencyBucketClassification;

    @Column(name = "discount_default_overridable")
    private Boolean discountDefault;

    @Column(name = "period_payment_frequency_overridable")
    private Boolean periodPaymentFrequency;

    @Column(name = "period_payment_frequency_type_overridable")
    private Boolean periodPaymentFrequencyType;

    public Map<String, Object> update(final JsonCommand command) {
        final Map<String, Object> changes = new HashMap<>();
        if (command.parameterExists(WCPConstants.allowAttributeOverridesParamName)) {
            final JsonObject allowOverrides = command.parsedJson().getAsJsonObject()
                    .getAsJsonObject(WCPConstants.allowAttributeOverridesParamName);
            if (allowOverrides != null && !allowOverrides.isJsonNull()) {
                updateBooleanField(allowOverrides, WCPConstants.amortizationTypeParamName, this::setAmortizationType,
                        this::getAmortizationType, changes);
                updateBooleanField(allowOverrides, WCPConstants.interestTypeParamName, this::setInterestType, this::getInterestType,
                        changes);
                updateBooleanField(allowOverrides, WCPConstants.transactionProcessingStrategyCodeParamName,
                        this::setTransactionProcessingStrategyCode, this::getTransactionProcessingStrategyCode, changes);
                updateBooleanField(allowOverrides, WCPConstants.interestCalculationPeriodTypeParamName,
                        this::setInterestCalculationPeriodType, this::getInterestCalculationPeriodType, changes);
                updateBooleanField(allowOverrides, WCPConstants.inArrearsToleranceParamName, this::setInArrearsTolerance,
                        this::getInArrearsTolerance, changes);
                updateBooleanField(allowOverrides, WCPConstants.repaymentEveryParamName, this::setRepaymentEvery, this::getRepaymentEvery,
                        changes);
                updateBooleanField(allowOverrides, WCPConstants.graceOnPrincipalAndInterestPaymentParamName,
                        this::setGraceOnPrincipalAndInterestPayment, this::getGraceOnPrincipalAndInterestPayment, changes);
                updateBooleanField(allowOverrides, WCPConstants.graceOnArrearsAgeingParamName, this::setGraceOnArrearsAgeing,
                        this::getGraceOnArrearsAgeing, changes);
                // WCP-specific overridable fields
                updateBooleanField(allowOverrides, WCPConstants.flatPercentageAmountOverridableParamName, this::setFlatPercentageAmount,
                        this::getFlatPercentageAmount, changes);
                updateBooleanField(allowOverrides, WCPConstants.delinquencyBucketClassificationOverridableParamName,
                        this::setDelinquencyBucketClassification, this::getDelinquencyBucketClassification, changes);
                updateBooleanField(allowOverrides, WCPConstants.discountDefaultOverridableParamName, this::setDiscountDefault,
                        this::getDiscountDefault, changes);
                updateBooleanField(allowOverrides, WCPConstants.periodPaymentFrequencyOverridableParamName, this::setPeriodPaymentFrequency,
                        this::getPeriodPaymentFrequency, changes);
                updateBooleanField(allowOverrides, WCPConstants.periodPaymentFrequencyTypeOverridableParamName,
                        this::setPeriodPaymentFrequencyType, this::getPeriodPaymentFrequencyType, changes);
            }
        }
        return changes;
    }

    private void updateBooleanField(final JsonObject allowOverrides, final String paramName, final Consumer<Boolean> setter,
            final Supplier<Boolean> getter, final Map<String, Object> changes) {
        if (allowOverrides.has(paramName)) {
            final Boolean newValue = allowOverrides.get(paramName).getAsBoolean();
            if (!Objects.equals(getter.get(), newValue)) {
                changes.put(paramName, newValue);
                setter.accept(newValue);
            }
        }
    }
}
