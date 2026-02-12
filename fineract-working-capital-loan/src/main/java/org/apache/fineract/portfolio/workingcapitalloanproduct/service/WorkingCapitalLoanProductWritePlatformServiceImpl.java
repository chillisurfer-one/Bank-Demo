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
package org.apache.fineract.portfolio.workingcapitalloanproduct.service;

import com.google.gson.JsonObject;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.apache.fineract.infrastructure.core.api.JsonCommand;
import org.apache.fineract.infrastructure.core.data.CommandProcessingResult;
import org.apache.fineract.infrastructure.core.data.CommandProcessingResultBuilder;
import org.apache.fineract.infrastructure.core.domain.ExternalId;
import org.apache.fineract.infrastructure.core.service.ExternalIdFactory;
import org.apache.fineract.infrastructure.security.service.PlatformSecurityContext;
import org.apache.fineract.organisation.monetary.domain.MonetaryCurrency;
import org.apache.fineract.portfolio.delinquency.domain.DelinquencyBucket;
import org.apache.fineract.portfolio.delinquency.domain.DelinquencyBucketRepository;
import org.apache.fineract.portfolio.delinquency.exception.DelinquencyBucketNotFoundException;
import org.apache.fineract.portfolio.fund.domain.Fund;
import org.apache.fineract.portfolio.fund.domain.FundRepository;
import org.apache.fineract.portfolio.fund.exception.FundNotFoundException;
import org.apache.fineract.portfolio.workingcapitalloanproduct.WCPConstants;
import org.apache.fineract.portfolio.workingcapitalloanproduct.domain.WCPAdvancedPaymentAllocationsJsonParser;
import org.apache.fineract.portfolio.workingcapitalloanproduct.domain.WCPAmortizationType;
import org.apache.fineract.portfolio.workingcapitalloanproduct.domain.WCPConfigurableAttributes;
import org.apache.fineract.portfolio.workingcapitalloanproduct.domain.WCPCurrencyDetails;
import org.apache.fineract.portfolio.workingcapitalloanproduct.domain.WCPPaymentAllocationRule;
import org.apache.fineract.portfolio.workingcapitalloanproduct.domain.WCPPeriodFrequencyType;
import org.apache.fineract.portfolio.workingcapitalloanproduct.domain.WCPSettingsDetails;
import org.apache.fineract.portfolio.workingcapitalloanproduct.domain.WCPTermDetails;
import org.apache.fineract.portfolio.workingcapitalloanproduct.domain.WorkingCapitalLoanProduct;
import org.apache.fineract.portfolio.workingcapitalloanproduct.exception.WorkingCapitalLoanProductDuplicateExternalIdException;
import org.apache.fineract.portfolio.workingcapitalloanproduct.exception.WorkingCapitalLoanProductDuplicateNameException;
import org.apache.fineract.portfolio.workingcapitalloanproduct.exception.WorkingCapitalLoanProductDuplicateShortNameException;
import org.apache.fineract.portfolio.workingcapitalloanproduct.exception.WorkingCapitalLoanProductNotFoundException;
import org.apache.fineract.portfolio.workingcapitalloanproduct.repository.WorkingCapitalLoanProductRepository;
import org.apache.fineract.portfolio.workingcapitalloanproduct.serialization.WorkingCapitalLoanProductDataValidator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class WorkingCapitalLoanProductWritePlatformServiceImpl implements WorkingCapitalLoanProductWritePlatformService {

    private final PlatformSecurityContext context;
    private final WorkingCapitalLoanProductDataValidator validator;
    private final WorkingCapitalLoanProductRepository repository;
    private final FundRepository fundRepository;
    private final DelinquencyBucketRepository delinquencyBucketRepository;
    private final WCPAdvancedPaymentAllocationsJsonParser wcpAdvancedPaymentAllocationsJsonParser;

    @Transactional
    @Override
    public CommandProcessingResult createWorkingCapitalLoanProduct(final JsonCommand command) {
        this.validator.validateForCreate(command.json());

        final Fund fund = findFundByIdIfProvided(
                command.parameterExists(WCPConstants.fundIdParamName) ? command.longValueOfParameterNamed(WCPConstants.fundIdParamName)
                        : null);
        final DelinquencyBucket delinquencyBucket = findDelinquencyBucketByIdIfProvided(
                command.parameterExists(WCPConstants.delinquencyBucketClassificationParamName)
                        ? command.longValueOfParameterNamed(WCPConstants.delinquencyBucketClassificationParamName)
                        : null);
        final List<WCPPaymentAllocationRule> paymentAllocationRules = this.wcpAdvancedPaymentAllocationsJsonParser
                .assembleWCPPaymentAllocationRules(command);
        final WorkingCapitalLoanProduct product = createProductFromCommand(fund, delinquencyBucket, command, paymentAllocationRules);

        this.repository.saveAndFlush(product);

        return new CommandProcessingResultBuilder() //
                .withCommandId(command.commandId()) //
                .withEntityId(product.getId()) //
                .build();
    }

    @Transactional
    @Override
    public CommandProcessingResult updateWorkingCapitalLoanProduct(final Long productId, final JsonCommand command) {
        final WorkingCapitalLoanProduct product = this.repository.findById(productId)
                .orElseThrow(() -> new WorkingCapitalLoanProductNotFoundException(productId));

        this.validator.validateForUpdate(command.json());

        // Check for duplicates before updating (only if values are being changed)
        if (command.parameterExists(WCPConstants.externalIdParamName)) {
            final String externalIdValue = command.stringValueOfParameterNamed(WCPConstants.externalIdParamName);
            if (externalIdValue != null && !externalIdValue.isBlank()) {
                final ExternalId externalId = ExternalIdFactory.produce(externalIdValue);
                if (this.repository.existsByExternalId(externalId) && !externalId.equals(product.getExternalId())) {
                    throw new WorkingCapitalLoanProductDuplicateExternalIdException(externalIdValue);
                }
            }
        }

        if (command.parameterExists(WCPConstants.nameParamName)) {
            final String name = command.stringValueOfParameterNamed(WCPConstants.nameParamName);
            if (name != null && !name.isBlank() && this.repository.existsByName(name) && !name.equals(product.getName())) {
                throw new WorkingCapitalLoanProductDuplicateNameException(name);
            }
        }

        if (command.parameterExists(WCPConstants.shortNameParamName)) {
            final String shortName = command.stringValueOfParameterNamed(WCPConstants.shortNameParamName);
            if (shortName != null && !shortName.isBlank() && this.repository.existsByShortName(shortName)
                    && !shortName.equals(product.getShortName())) {
                throw new WorkingCapitalLoanProductDuplicateShortNameException(shortName);
            }
        }

        final Map<String, Object> changes = updateProductFields(product, command);

        if (!changes.isEmpty()) {
            this.repository.saveAndFlush(product);
        }

        return new CommandProcessingResultBuilder() //
                .withCommandId(command.commandId()) //
                .withEntityId(productId) //
                .with(changes) //
                .build();
    }

    @Transactional
    @Override
    public CommandProcessingResult deleteWorkingCapitalLoanProduct(final Long productId) {
        final WorkingCapitalLoanProduct product = this.repository.findById(productId)
                .orElseThrow(() -> new WorkingCapitalLoanProductNotFoundException(productId));

        // TODO: Check if product is used in any loans (when Working Capital Loan entity is created)
        // if (isProductInUse(productId)) {
        // throw new WorkingCapitalLoanProductCannotBeDeletedException(productId);
        // }

        this.repository.delete(product);

        return new CommandProcessingResultBuilder() //
                .withEntityId(productId) //
                .build();
    }

    private Map<String, Object> updateProductFields(final WorkingCapitalLoanProduct product, final JsonCommand command) {
        final Map<String, Object> changes = new HashMap<>();

        // Update Details category
        if (command.isChangeInStringParameterNamed(WCPConstants.nameParamName, product.getName())) {
            final String newValue = command.stringValueOfParameterNamed(WCPConstants.nameParamName);
            changes.put(WCPConstants.nameParamName, newValue);
            product.setName(newValue);
        }

        if (command.isChangeInStringParameterNamed(WCPConstants.shortNameParamName, product.getShortName())) {
            final String newValue = command.stringValueOfParameterNamed(WCPConstants.shortNameParamName);
            changes.put(WCPConstants.shortNameParamName, newValue);
            product.setShortName(newValue);
        }

        if (command.isChangeInStringParameterNamed(WCPConstants.descriptionParamName, product.getDescription())) {
            final String newValue = command.stringValueOfParameterNamed(WCPConstants.descriptionParamName);
            changes.put(WCPConstants.descriptionParamName, newValue);
            product.setDescription(newValue);
        }

        if (command.isChangeInLocalDateParameterNamed(WCPConstants.startDateParamName, product.getStartDate())) {
            final LocalDate newValue = command.localDateValueOfParameterNamed(WCPConstants.startDateParamName);
            changes.put(WCPConstants.startDateParamName, newValue);
            product.setStartDate(newValue);
        }

        if (command.isChangeInLocalDateParameterNamed(WCPConstants.closeDateParamName, product.getCloseDate())) {
            final LocalDate newValue = command.localDateValueOfParameterNamed(WCPConstants.closeDateParamName);
            changes.put(WCPConstants.closeDateParamName, newValue);
            product.setCloseDate(newValue);
        }

        if (command.isChangeInExternalIdParameterNamed(WCPConstants.externalIdParamName, product.getExternalId())) {
            final String externalIdValue = command.stringValueOfParameterNamed(WCPConstants.externalIdParamName);
            final ExternalId newValue = ExternalIdFactory.produce(externalIdValue);
            changes.put(WCPConstants.externalIdParamName, newValue != null ? newValue.getValue() : null);
            product.setExternalId(newValue);
        }

        // Update embedded details
        if (product.getCurrencyDetails() != null) {
            changes.putAll(product.getCurrencyDetails().update(command));
        }
        if (product.getSettingsDetails() != null) {
            changes.putAll(product.getSettingsDetails().update(command));
        }
        if (product.getTermDetails() != null) {
            changes.putAll(product.getTermDetails().update(command));
        }

        // Update fund if changed
        final Long existingFundId = product.getFund() != null ? product.getFund().getId() : null;
        if (command.isChangeInLongParameterNamed(WCPConstants.fundIdParamName, existingFundId)) {
            final Long fundId = command.longValueOfParameterNamed(WCPConstants.fundIdParamName);
            final Fund fund = findFundByIdIfProvided(fundId);
            product.setFund(fund);
            changes.put(WCPConstants.fundIdParamName, fundId);
        }

        // Update delinquency bucket if changed
        final Long existingDelinquencyBucketId = product.getDelinquencyBucket() != null ? product.getDelinquencyBucket().getId() : null;
        if (command.isChangeInLongParameterNamed(WCPConstants.delinquencyBucketClassificationParamName, existingDelinquencyBucketId)) {
            final Long delinquencyBucketId = command.longValueOfParameterNamed(WCPConstants.delinquencyBucketClassificationParamName);
            final DelinquencyBucket delinquencyBucket = findDelinquencyBucketByIdIfProvided(delinquencyBucketId);
            product.setDelinquencyBucket(delinquencyBucket);
            changes.put(WCPConstants.delinquencyBucketClassificationParamName, delinquencyBucketId);
        }

        // Update payment allocation rules if changed
        if (command.parameterExists(WCPConstants.paymentAllocationParamName)) {
            final List<WCPPaymentAllocationRule> newRules = this.wcpAdvancedPaymentAllocationsJsonParser
                    .assembleWCPPaymentAllocationRules(command);
            if (newRules != null) {
                newRules.forEach(rule -> rule.setWcpProduct(product));
            }
            product.updatePaymentAllocationRules(newRules);
            changes.put(WCPConstants.paymentAllocationParamName, newRules);
        }

        // Update configurable attributes if changed
        if (command.parameterExists(WCPConstants.allowAttributeOverridesParamName)) {
            if (product.getConfigurableAttributes() == null) {
                // Create new configurable attributes if they don't exist
                final WCPConfigurableAttributes configurableAttributes = createConfigurableAttributesFromCommand(command);
                configurableAttributes.setWcpProduct(product);
                product.setConfigurableAttributes(configurableAttributes);
                changes.put(WCPConstants.allowAttributeOverridesParamName, configurableAttributes);
            } else {
                // Update existing configurable attributes
                final Map<String, Object> configChanges = product.getConfigurableAttributes().update(command);
                if (!configChanges.isEmpty()) {
                    changes.put(WCPConstants.allowAttributeOverridesParamName, configChanges);
                }
            }
        }

        return changes;
    }

    private WorkingCapitalLoanProduct createProductFromCommand(final Fund fund, final DelinquencyBucket delinquencyBucket,
            final JsonCommand command, final List<WCPPaymentAllocationRule> paymentAllocationRules) {
        // Details category
        final String name = command.stringValueOfParameterNamed(WCPConstants.nameParamName);
        final String shortName = command.stringValueOfParameterNamed(WCPConstants.shortNameParamName);
        final String description = command.stringValueOfParameterNamed(WCPConstants.descriptionParamName);
        final LocalDate startDate = command.localDateValueOfParameterNamed(WCPConstants.startDateParamName);
        final LocalDate closeDate = command.localDateValueOfParameterNamed(WCPConstants.closeDateParamName);
        final ExternalId externalId = command.parameterExists(WCPConstants.externalIdParamName)
                ? ExternalIdFactory.produce(command.stringValueOfParameterNamed(WCPConstants.externalIdParamName))
                : null;

        // Currency category
        final String currencyCode = command.stringValueOfParameterNamed(WCPConstants.currencyCodeParamName);
        final Integer decimalPlace = command.integerValueOfParameterNamed(WCPConstants.decimalPlaceParamName);
        final Integer currencyInMultiplesOf = command.integerValueOfParameterNamed(WCPConstants.currencyInMultiplesOfParamName);
        final MonetaryCurrency currency = new MonetaryCurrency(currencyCode, decimalPlace, currencyInMultiplesOf);
        final WCPCurrencyDetails currencyDetails = new WCPCurrencyDetails(currency);

        // Settings category
        final String amortizationStr = command.stringValueOfParameterNamed(WCPConstants.amortizationParamName);
        final WCPAmortizationType amortization = WCPAmortizationType.valueOf(amortizationStr);
        final BigDecimal flatPercentageAmount = command.parameterExists(WCPConstants.flatPercentageAmountParamName)
                ? command.bigDecimalValueOfParameterNamed(WCPConstants.flatPercentageAmountParamName)
                : null;
        final Integer npvDayCount = command.integerValueOfParameterNamed(WCPConstants.npvDayCountParamName);
        final WCPSettingsDetails settingsDetails = new WCPSettingsDetails(amortization, flatPercentageAmount, npvDayCount);

        // Term category
        final BigDecimal principalAmountMin = command.parameterExists(WCPConstants.principalAmountMinParamName)
                ? command.bigDecimalValueOfParameterNamed(WCPConstants.principalAmountMinParamName)
                : null;
        final BigDecimal principalAmountDefault = command.bigDecimalValueOfParameterNamed(WCPConstants.principalAmountDefaultParamName);
        final BigDecimal principalAmountMax = command.parameterExists(WCPConstants.principalAmountMaxParamName)
                ? command.bigDecimalValueOfParameterNamed(WCPConstants.principalAmountMaxParamName)
                : null;
        final BigDecimal periodPaymentRateMin = command.parameterExists(WCPConstants.periodPaymentRateMinParamName)
                ? command.bigDecimalValueOfParameterNamed(WCPConstants.periodPaymentRateMinParamName)
                : null;
        final BigDecimal periodPaymentRateDefault = command.bigDecimalValueOfParameterNamed(WCPConstants.periodPaymentRateDefaultParamName);
        final BigDecimal periodPaymentRateMax = command.parameterExists(WCPConstants.periodPaymentRateMaxParamName)
                ? command.bigDecimalValueOfParameterNamed(WCPConstants.periodPaymentRateMaxParamName)
                : null;
        final BigDecimal discountDefault = command.parameterExists(WCPConstants.discountDefaultParamName)
                ? command.bigDecimalValueOfParameterNamed(WCPConstants.discountDefaultParamName)
                : null;
        final Integer periodPaymentFrequency = command.integerValueOfParameterNamed(WCPConstants.periodPaymentFrequencyParamName);
        final String periodPaymentFrequencyTypeStr = command.stringValueOfParameterNamed(WCPConstants.periodPaymentFrequencyTypeParamName);
        final WCPPeriodFrequencyType periodPaymentFrequencyType = WCPPeriodFrequencyType.valueOf(periodPaymentFrequencyTypeStr);
        final WCPTermDetails termDetails = new WCPTermDetails(principalAmountMin, principalAmountDefault, principalAmountMax,
                periodPaymentRateMin, periodPaymentRateDefault, periodPaymentRateMax, discountDefault, periodPaymentFrequency,
                periodPaymentFrequencyType);

        // Configurable attributes
        final WCPConfigurableAttributes configurableAttributes = createConfigurableAttributesFromCommand(command);

        return new WorkingCapitalLoanProduct(name, shortName, externalId, fund, delinquencyBucket, startDate, closeDate, description,
                currencyDetails, settingsDetails, termDetails, paymentAllocationRules, configurableAttributes);
    }

    private WCPConfigurableAttributes createConfigurableAttributesFromCommand(final JsonCommand command) {
        Boolean amortizationType = null;
        Boolean interestType = null;
        Boolean transactionProcessingStrategyCode = null;
        Boolean interestCalculationPeriodType = null;
        Boolean inArrearsTolerance = null;
        Boolean repaymentEvery = null;
        Boolean graceOnPrincipalAndInterestPayment = null;
        Boolean graceOnArrearsAgeing = null;
        // WCP-specific overridable fields
        Boolean flatPercentageAmount = null;
        Boolean delinquencyBucketClassification = null;
        Boolean discountDefault = null;
        Boolean periodPaymentFrequency = null;
        Boolean periodPaymentFrequencyType = null;

        if (command.parameterExists(WCPConstants.allowAttributeOverridesParamName)) {
            final JsonObject allowOverrides = command.parsedJson().getAsJsonObject()
                    .getAsJsonObject(WCPConstants.allowAttributeOverridesParamName);
            if (allowOverrides != null && !allowOverrides.isJsonNull()) {
                if (allowOverrides.has(WCPConstants.amortizationTypeParamName)
                        && !allowOverrides.get(WCPConstants.amortizationTypeParamName).isJsonNull()) {
                    amortizationType = allowOverrides.get(WCPConstants.amortizationTypeParamName).getAsBoolean();
                }
                if (allowOverrides.has(WCPConstants.interestTypeParamName)
                        && !allowOverrides.get(WCPConstants.interestTypeParamName).isJsonNull()) {
                    interestType = allowOverrides.get(WCPConstants.interestTypeParamName).getAsBoolean();
                }
                if (allowOverrides.has(WCPConstants.transactionProcessingStrategyCodeParamName)
                        && !allowOverrides.get(WCPConstants.transactionProcessingStrategyCodeParamName).isJsonNull()) {
                    transactionProcessingStrategyCode = allowOverrides.get(WCPConstants.transactionProcessingStrategyCodeParamName)
                            .getAsBoolean();
                }
                if (allowOverrides.has(WCPConstants.interestCalculationPeriodTypeParamName)
                        && !allowOverrides.get(WCPConstants.interestCalculationPeriodTypeParamName).isJsonNull()) {
                    interestCalculationPeriodType = allowOverrides.get(WCPConstants.interestCalculationPeriodTypeParamName).getAsBoolean();
                }
                if (allowOverrides.has(WCPConstants.inArrearsToleranceParamName)
                        && !allowOverrides.get(WCPConstants.inArrearsToleranceParamName).isJsonNull()) {
                    inArrearsTolerance = allowOverrides.get(WCPConstants.inArrearsToleranceParamName).getAsBoolean();
                }
                if (allowOverrides.has(WCPConstants.repaymentEveryParamName)
                        && !allowOverrides.get(WCPConstants.repaymentEveryParamName).isJsonNull()) {
                    repaymentEvery = allowOverrides.get(WCPConstants.repaymentEveryParamName).getAsBoolean();
                }
                if (allowOverrides.has(WCPConstants.graceOnPrincipalAndInterestPaymentParamName)
                        && !allowOverrides.get(WCPConstants.graceOnPrincipalAndInterestPaymentParamName).isJsonNull()) {
                    graceOnPrincipalAndInterestPayment = allowOverrides.get(WCPConstants.graceOnPrincipalAndInterestPaymentParamName)
                            .getAsBoolean();
                }
                if (allowOverrides.has(WCPConstants.graceOnArrearsAgeingParamName)
                        && !allowOverrides.get(WCPConstants.graceOnArrearsAgeingParamName).isJsonNull()) {
                    graceOnArrearsAgeing = allowOverrides.get(WCPConstants.graceOnArrearsAgeingParamName).getAsBoolean();
                }
                // WCP-specific overridable fields
                if (allowOverrides.has(WCPConstants.flatPercentageAmountOverridableParamName)
                        && !allowOverrides.get(WCPConstants.flatPercentageAmountOverridableParamName).isJsonNull()) {
                    flatPercentageAmount = allowOverrides.get(WCPConstants.flatPercentageAmountOverridableParamName).getAsBoolean();
                }
                if (allowOverrides.has(WCPConstants.delinquencyBucketClassificationOverridableParamName)
                        && !allowOverrides.get(WCPConstants.delinquencyBucketClassificationOverridableParamName).isJsonNull()) {
                    delinquencyBucketClassification = allowOverrides.get(WCPConstants.delinquencyBucketClassificationOverridableParamName)
                            .getAsBoolean();
                }
                if (allowOverrides.has(WCPConstants.discountDefaultOverridableParamName)
                        && !allowOverrides.get(WCPConstants.discountDefaultOverridableParamName).isJsonNull()) {
                    discountDefault = allowOverrides.get(WCPConstants.discountDefaultOverridableParamName).getAsBoolean();
                }
                if (allowOverrides.has(WCPConstants.periodPaymentFrequencyOverridableParamName)
                        && !allowOverrides.get(WCPConstants.periodPaymentFrequencyOverridableParamName).isJsonNull()) {
                    periodPaymentFrequency = allowOverrides.get(WCPConstants.periodPaymentFrequencyOverridableParamName).getAsBoolean();
                }
                if (allowOverrides.has(WCPConstants.periodPaymentFrequencyTypeOverridableParamName)
                        && !allowOverrides.get(WCPConstants.periodPaymentFrequencyTypeOverridableParamName).isJsonNull()) {
                    periodPaymentFrequencyType = allowOverrides.get(WCPConstants.periodPaymentFrequencyTypeOverridableParamName)
                            .getAsBoolean();
                }
            }
        }

        final WCPConfigurableAttributes configurableAttributes = new WCPConfigurableAttributes();
        configurableAttributes.setAmortizationType(amortizationType);
        configurableAttributes.setInterestType(interestType);
        configurableAttributes.setTransactionProcessingStrategyCode(transactionProcessingStrategyCode);
        configurableAttributes.setInterestCalculationPeriodType(interestCalculationPeriodType);
        configurableAttributes.setInArrearsTolerance(inArrearsTolerance);
        configurableAttributes.setRepaymentEvery(repaymentEvery);
        configurableAttributes.setGraceOnPrincipalAndInterestPayment(graceOnPrincipalAndInterestPayment);
        configurableAttributes.setGraceOnArrearsAgeing(graceOnArrearsAgeing);
        // WCP-specific overridable fields
        configurableAttributes.setFlatPercentageAmount(flatPercentageAmount);
        configurableAttributes.setDelinquencyBucketClassification(delinquencyBucketClassification);
        configurableAttributes.setDiscountDefault(discountDefault);
        configurableAttributes.setPeriodPaymentFrequency(periodPaymentFrequency);
        configurableAttributes.setPeriodPaymentFrequencyType(periodPaymentFrequencyType);
        return configurableAttributes;
    }

    private Fund findFundByIdIfProvided(final Long fundId) {
        if (fundId == null) {
            return null;
        }
        return this.fundRepository.findById(fundId).orElseThrow(() -> new FundNotFoundException(fundId));
    }

    private DelinquencyBucket findDelinquencyBucketByIdIfProvided(final Long delinquencyBucketId) {
        if (delinquencyBucketId == null) {
            return null;
        }
        return this.delinquencyBucketRepository.findById(delinquencyBucketId)
                .orElseThrow(() -> DelinquencyBucketNotFoundException.notFound(delinquencyBucketId));
    }

}
