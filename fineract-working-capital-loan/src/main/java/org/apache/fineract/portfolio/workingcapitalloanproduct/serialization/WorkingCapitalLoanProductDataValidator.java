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
package org.apache.fineract.portfolio.workingcapitalloanproduct.serialization;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.apache.fineract.infrastructure.core.api.JsonCommand;
import org.apache.fineract.infrastructure.core.data.ApiParameterError;
import org.apache.fineract.infrastructure.core.data.DataValidatorBuilder;
import org.apache.fineract.infrastructure.core.domain.ExternalId;
import org.apache.fineract.infrastructure.core.exception.InvalidJsonException;
import org.apache.fineract.infrastructure.core.exception.PlatformApiDataValidationException;
import org.apache.fineract.infrastructure.core.serialization.FromJsonHelper;
import org.apache.fineract.infrastructure.core.service.DateUtils;
import org.apache.fineract.infrastructure.core.service.ExternalIdFactory;
import org.apache.fineract.infrastructure.core.service.MathUtil;
import org.apache.fineract.portfolio.workingcapitalloanproduct.WCPConstants;
import org.apache.fineract.portfolio.workingcapitalloanproduct.domain.WCPAdvancedPaymentAllocationsJsonParser;
import org.apache.fineract.portfolio.workingcapitalloanproduct.domain.WCPAdvancedPaymentAllocationsValidator;
import org.apache.fineract.portfolio.workingcapitalloanproduct.domain.WCPAmortizationType;
import org.apache.fineract.portfolio.workingcapitalloanproduct.domain.WCPPaymentAllocationRule;
import org.apache.fineract.portfolio.workingcapitalloanproduct.domain.WCPPeriodFrequencyType;
import org.apache.fineract.portfolio.workingcapitalloanproduct.exception.WorkingCapitalLoanProductDuplicateExternalIdException;
import org.apache.fineract.portfolio.workingcapitalloanproduct.exception.WorkingCapitalLoanProductDuplicateNameException;
import org.apache.fineract.portfolio.workingcapitalloanproduct.exception.WorkingCapitalLoanProductDuplicateShortNameException;
import org.apache.fineract.portfolio.workingcapitalloanproduct.repository.WorkingCapitalLoanProductRepository;
import org.springframework.stereotype.Component;

/**
 * Validator for Working Capital Loan Product data.
 */
@Component
@RequiredArgsConstructor
public class WorkingCapitalLoanProductDataValidator {

    private final FromJsonHelper fromApiJsonHelper;
    private final WorkingCapitalLoanProductRepository repository;
    private final WCPAdvancedPaymentAllocationsJsonParser wcpAdvancedPaymentAllocationsJsonParser;
    private final WCPAdvancedPaymentAllocationsValidator wcpAdvancedPaymentAllocationsValidator;

    /**
     * The parameters supported for this command.
     */
    private static final Set<String> SUPPORTED_PARAMETERS = new HashSet<>(Arrays.asList("locale", "dateFormat", WCPConstants.nameParamName,
            WCPConstants.shortNameParamName, WCPConstants.descriptionParamName, WCPConstants.fundIdParamName,
            WCPConstants.startDateParamName, WCPConstants.closeDateParamName, WCPConstants.externalIdParamName,
            WCPConstants.currencyCodeParamName, WCPConstants.decimalPlaceParamName, WCPConstants.currencyInMultiplesOfParamName,
            WCPConstants.amortizationParamName, WCPConstants.flatPercentageAmountParamName,
            WCPConstants.delinquencyBucketClassificationParamName, WCPConstants.npvDayCountParamName,
            WCPConstants.paymentAllocationParamName, WCPConstants.principalAmountMinParamName, WCPConstants.principalAmountDefaultParamName,
            WCPConstants.principalAmountMaxParamName, WCPConstants.periodPaymentRateMinParamName,
            WCPConstants.periodPaymentRateDefaultParamName, WCPConstants.periodPaymentRateMaxParamName,
            WCPConstants.discountDefaultParamName, WCPConstants.periodPaymentFrequencyParamName,
            WCPConstants.periodPaymentFrequencyTypeParamName, WCPConstants.allowAttributeOverridesParamName));

    public void validateForCreate(final String json) {
        if (StringUtils.isBlank(json)) {
            throw new InvalidJsonException();
        }

        final Type typeOfMap = new TypeToken<Map<String, Object>>() {}.getType();
        this.fromApiJsonHelper.checkForUnsupportedParameters(typeOfMap, json, SUPPORTED_PARAMETERS);

        final List<ApiParameterError> dataValidationErrors = new ArrayList<>();
        final DataValidatorBuilder baseDataValidator = new DataValidatorBuilder(dataValidationErrors).resource(WCPConstants.RESOURCE_NAME);

        final JsonElement element = this.fromApiJsonHelper.parse(json);

        // Validate dates
        validateInputDates(element, baseDataValidator);

        // Validate Details category
        final String name = validateDetailsFields(element, baseDataValidator, true);
        final String shortName = this.fromApiJsonHelper.extractStringNamed(WCPConstants.shortNameParamName, element);

        // Validate Currency category
        validateCurrencyFields(element, baseDataValidator, true);

        // Validate Settings category
        validateSettingsFields(element, baseDataValidator, true);

        // Validate payment allocation
        if (this.fromApiJsonHelper.parameterExists(WCPConstants.paymentAllocationParamName, element)) {
            final JsonCommand command = JsonCommand.fromJsonElement(null, element, this.fromApiJsonHelper);
            final List<WCPPaymentAllocationRule> allocationRules = this.wcpAdvancedPaymentAllocationsJsonParser
                    .assembleWCPPaymentAllocationRules(command);
            if (allocationRules != null && !allocationRules.isEmpty()) {
                this.wcpAdvancedPaymentAllocationsValidator.checkGroupingOfAllocationRules(allocationRules);
            }
        }

        // Validate Term category
        final BigDecimal principalAmountDefault = validateTermFields(element, baseDataValidator, true);

        // Validate min/max ranges
        validateMinMaxRanges(element, baseDataValidator, principalAmountDefault);

        // Validate configurable attributes if present
        if (this.fromApiJsonHelper.parameterExists(WCPConstants.allowAttributeOverridesParamName, element)) {
            validateConfigurableAttributes(element, baseDataValidator);
        }

        // Throw validation errors if any exist
        throwExceptionIfValidationWarningsExist(dataValidationErrors);

        // Check for duplicates
        final String externalIdValue = this.fromApiJsonHelper.extractStringNamed(WCPConstants.externalIdParamName, element);
        if (externalIdValue != null && !externalIdValue.isBlank()) {
            final ExternalId externalId = ExternalIdFactory.produce(externalIdValue);
            if (this.repository.existsByExternalId(externalId)) {
                throw new WorkingCapitalLoanProductDuplicateExternalIdException(externalIdValue);
            }
        }

        if (this.repository.existsByName(name)) {
            throw new WorkingCapitalLoanProductDuplicateNameException(name);
        }

        if (this.repository.existsByShortName(shortName)) {
            throw new WorkingCapitalLoanProductDuplicateShortNameException(shortName);
        }
    }

    public void validateForUpdate(final String json) {
        if (StringUtils.isBlank(json)) {
            throw new InvalidJsonException();
        }

        final Type typeOfMap = new TypeToken<Map<String, Object>>() {}.getType();
        this.fromApiJsonHelper.checkForUnsupportedParameters(typeOfMap, json, SUPPORTED_PARAMETERS);

        final List<ApiParameterError> dataValidationErrors = new ArrayList<>();
        final DataValidatorBuilder baseDataValidator = new DataValidatorBuilder(dataValidationErrors).resource(WCPConstants.RESOURCE_NAME);

        final JsonElement element = this.fromApiJsonHelper.parse(json);

        // Validate dates
        validateInputDates(element, baseDataValidator);

        // Validate only fields that are present in the request (partial update support)
        validateDetailsFields(element, baseDataValidator, false);

        validateCurrencyFields(element, baseDataValidator, false);

        validateSettingsFields(element, baseDataValidator, false);

        // Validate payment allocation if present
        if (this.fromApiJsonHelper.parameterExists(WCPConstants.paymentAllocationParamName, element)) {
            final JsonCommand command = JsonCommand.fromJsonElement(null, element, this.fromApiJsonHelper);
            final List<WCPPaymentAllocationRule> allocationRules = this.wcpAdvancedPaymentAllocationsJsonParser
                    .assembleWCPPaymentAllocationRules(command);
            if (allocationRules != null && !allocationRules.isEmpty()) {
                this.wcpAdvancedPaymentAllocationsValidator.checkGroupingOfAllocationRules(allocationRules);
            }
        }

        // Validate Term fields if present
        final BigDecimal principalAmountDefault = validateTermFields(element, baseDataValidator, false);

        // Validate configurable attributes if present
        if (this.fromApiJsonHelper.parameterExists(WCPConstants.allowAttributeOverridesParamName, element)) {
            validateConfigurableAttributes(element, baseDataValidator);
        }

        // Validate min/max constraints if present
        validateMinMaxRanges(element, baseDataValidator, principalAmountDefault);

        throwExceptionIfValidationWarningsExist(dataValidationErrors);
    }

    private void validateConfigurableAttributes(final JsonElement element, final DataValidatorBuilder baseDataValidator) {
        if (this.fromApiJsonHelper.parameterExists(WCPConstants.allowAttributeOverridesParamName, element)) {
            final JsonObject allowOverrides = element.getAsJsonObject().getAsJsonObject(WCPConstants.allowAttributeOverridesParamName);
            if (allowOverrides != null && !allowOverrides.isJsonNull()) {
                final Set<String> supportedAttributes = getSupportedConfigurableAttributes();

                // Check for unsupported parameters
                this.fromApiJsonHelper.checkForUnsupportedNestedParameters(WCPConstants.allowAttributeOverridesParamName, allowOverrides,
                        supportedAttributes);

                // Validate boolean values
                for (final String attribute : supportedAttributes) {
                    if (this.fromApiJsonHelper.parameterExists(attribute, allowOverrides)) {
                        final Boolean attributeValue = this.fromApiJsonHelper.extractBooleanNamed(attribute, allowOverrides);
                        baseDataValidator.reset().parameter(WCPConstants.allowAttributeOverridesParamName).value(attributeValue).notNull()
                                .validateForBooleanValue();
                    }
                }
            }
        }
    }

    private Set<String> getSupportedConfigurableAttributes() {
        // Validate supported configurable attributes (same as LoanProduct + WCP-specific)
        final Set<String> supportedAttributes = new HashSet<>();
        supportedAttributes.add(WCPConstants.amortizationTypeParamName);
        supportedAttributes.add(WCPConstants.interestTypeParamName);
        supportedAttributes.add(WCPConstants.transactionProcessingStrategyCodeParamName);
        supportedAttributes.add(WCPConstants.interestCalculationPeriodTypeParamName);
        supportedAttributes.add(WCPConstants.inArrearsToleranceParamName);
        supportedAttributes.add(WCPConstants.repaymentEveryParamName);
        supportedAttributes.add(WCPConstants.graceOnPrincipalAndInterestPaymentParamName);
        supportedAttributes.add(WCPConstants.graceOnArrearsAgeingParamName);
        // WCP-specific overridable fields
        supportedAttributes.add(WCPConstants.flatPercentageAmountOverridableParamName);
        supportedAttributes.add(WCPConstants.delinquencyBucketClassificationOverridableParamName);
        supportedAttributes.add(WCPConstants.discountDefaultOverridableParamName);
        supportedAttributes.add(WCPConstants.periodPaymentFrequencyOverridableParamName);
        supportedAttributes.add(WCPConstants.periodPaymentFrequencyTypeOverridableParamName);
        return supportedAttributes;
    }

    private String validateDetailsFields(final JsonElement element, final DataValidatorBuilder baseDataValidator, final boolean required) {
        final String name;
        if (required || this.fromApiJsonHelper.parameterExists(WCPConstants.nameParamName, element)) {
            name = this.fromApiJsonHelper.extractStringNamed(WCPConstants.nameParamName, element);
            baseDataValidator.reset().parameter(WCPConstants.nameParamName).value(name).notBlank().notExceedingLengthOf(100);
        } else {
            name = null;
        }

        if (required || this.fromApiJsonHelper.parameterExists(WCPConstants.shortNameParamName, element)) {
            final String shortName = this.fromApiJsonHelper.extractStringNamed(WCPConstants.shortNameParamName, element);
            baseDataValidator.reset().parameter(WCPConstants.shortNameParamName).value(shortName).notBlank().notExceedingLengthOf(4);
        }

        if (this.fromApiJsonHelper.parameterExists(WCPConstants.descriptionParamName, element)) {
            final String description = this.fromApiJsonHelper.extractStringNamed(WCPConstants.descriptionParamName, element);
            baseDataValidator.reset().parameter(WCPConstants.descriptionParamName).value(description).notExceedingLengthOf(500);
        }

        if (this.fromApiJsonHelper.parameterExists(WCPConstants.fundIdParamName, element)) {
            final Long fundId = this.fromApiJsonHelper.extractLongNamed(WCPConstants.fundIdParamName, element);
            baseDataValidator.reset().parameter(WCPConstants.fundIdParamName).value(fundId).ignoreIfNull().integerGreaterThanZero();
        }

        return name;
    }

    private void validateCurrencyFields(final JsonElement element, final DataValidatorBuilder baseDataValidator, final boolean required) {
        if (required || this.fromApiJsonHelper.parameterExists(WCPConstants.currencyCodeParamName, element)) {
            final String currencyCode = this.fromApiJsonHelper.extractStringNamed(WCPConstants.currencyCodeParamName, element);
            baseDataValidator.reset().parameter(WCPConstants.currencyCodeParamName).value(currencyCode).notBlank().notExceedingLengthOf(3);
        }

        if (required || this.fromApiJsonHelper.parameterExists(WCPConstants.decimalPlaceParamName, element)) {
            final Integer decimalPlace = this.fromApiJsonHelper.extractIntegerNamed(WCPConstants.decimalPlaceParamName, element,
                    Locale.getDefault());
            baseDataValidator.reset().parameter(WCPConstants.decimalPlaceParamName).value(decimalPlace).notNull().inMinMaxRange(0, 6);
        }

        if (required || this.fromApiJsonHelper.parameterExists(WCPConstants.currencyInMultiplesOfParamName, element)) {
            final Integer currencyInMultiplesOf = this.fromApiJsonHelper.extractIntegerNamed(WCPConstants.currencyInMultiplesOfParamName,
                    element, Locale.getDefault());
            baseDataValidator.reset().parameter(WCPConstants.currencyInMultiplesOfParamName).value(currencyInMultiplesOf).notNull()
                    .integerZeroOrGreater();
        }
    }

    private void validateSettingsFields(final JsonElement element, final DataValidatorBuilder baseDataValidator, final boolean required) {
        final String amortization;
        if (required || this.fromApiJsonHelper.parameterExists(WCPConstants.amortizationParamName, element)) {
            amortization = this.fromApiJsonHelper.extractStringNamed(WCPConstants.amortizationParamName, element);
            baseDataValidator.reset().parameter(WCPConstants.amortizationParamName).value(amortization).notBlank();
            if (amortization != null) {
                try {
                    WCPAmortizationType.valueOf(amortization);
                } catch (final IllegalArgumentException e) {
                    baseDataValidator.reset().parameter(WCPConstants.amortizationParamName).failWithCode("invalid.amortization.type");
                }
            }

            // If FLAT is selected, flatPercentageAmount is mandatory
            if (WCPAmortizationType.FLAT.name().equals(amortization)) {
                final BigDecimal flatPercentageAmount = this.fromApiJsonHelper
                        .extractBigDecimalNamed(WCPConstants.flatPercentageAmountParamName, element, new HashSet<>());
                baseDataValidator.reset().parameter(WCPConstants.flatPercentageAmountParamName).value(flatPercentageAmount).notNull()
                        .zeroOrPositiveAmount();
            }
        }

        if (required || this.fromApiJsonHelper.parameterExists(WCPConstants.npvDayCountParamName, element)) {
            final Integer npvDayCount = this.fromApiJsonHelper.extractIntegerNamed(WCPConstants.npvDayCountParamName, element,
                    Locale.getDefault());
            baseDataValidator.reset().parameter(WCPConstants.npvDayCountParamName).value(npvDayCount).notNull().integerGreaterThanZero();
        }

        if (this.fromApiJsonHelper.parameterExists(WCPConstants.delinquencyBucketClassificationParamName, element)) {
            final Long delinquencyBucketClassificationId = this.fromApiJsonHelper
                    .extractLongNamed(WCPConstants.delinquencyBucketClassificationParamName, element);
            baseDataValidator.reset().parameter(WCPConstants.delinquencyBucketClassificationParamName)
                    .value(delinquencyBucketClassificationId).ignoreIfNull().integerGreaterThanZero();
        }

    }

    private BigDecimal validateTermFields(final JsonElement element, final DataValidatorBuilder baseDataValidator, final boolean required) {
        final BigDecimal principalAmountDefault;
        if (required || this.fromApiJsonHelper.parameterExists(WCPConstants.principalAmountDefaultParamName, element)) {
            principalAmountDefault = this.fromApiJsonHelper.extractBigDecimalNamed(WCPConstants.principalAmountDefaultParamName, element,
                    new HashSet<>());
            baseDataValidator.reset().parameter(WCPConstants.principalAmountDefaultParamName).value(principalAmountDefault).notNull()
                    .positiveAmount();
        } else {
            principalAmountDefault = null;
        }

        if (required || this.fromApiJsonHelper.parameterExists(WCPConstants.periodPaymentRateDefaultParamName, element)) {
            final BigDecimal periodPaymentRateDefault = this.fromApiJsonHelper
                    .extractBigDecimalNamed(WCPConstants.periodPaymentRateDefaultParamName, element, new HashSet<>());
            baseDataValidator.reset().parameter(WCPConstants.periodPaymentRateDefaultParamName).value(periodPaymentRateDefault).notNull()
                    .zeroOrPositiveAmount();
        }

        if (required || this.fromApiJsonHelper.parameterExists(WCPConstants.periodPaymentFrequencyParamName, element)) {
            final Integer periodPaymentFrequency = this.fromApiJsonHelper.extractIntegerNamed(WCPConstants.periodPaymentFrequencyParamName,
                    element, Locale.getDefault());
            baseDataValidator.reset().parameter(WCPConstants.periodPaymentFrequencyParamName).value(periodPaymentFrequency).notNull()
                    .integerGreaterThanZero();
        }

        if (required || this.fromApiJsonHelper.parameterExists(WCPConstants.periodPaymentFrequencyTypeParamName, element)) {
            final String periodPaymentFrequencyType = this.fromApiJsonHelper
                    .extractStringNamed(WCPConstants.periodPaymentFrequencyTypeParamName, element);
            baseDataValidator.reset().parameter(WCPConstants.periodPaymentFrequencyTypeParamName).value(periodPaymentFrequencyType)
                    .notBlank();
            if (periodPaymentFrequencyType != null) {
                try {
                    WCPPeriodFrequencyType.valueOf(periodPaymentFrequencyType);
                } catch (final IllegalArgumentException e) {
                    baseDataValidator.reset().parameter(WCPConstants.periodPaymentFrequencyTypeParamName)
                            .failWithCode("invalid.period.frequency.type");
                }
            }
        }

        if (this.fromApiJsonHelper.parameterExists(WCPConstants.discountDefaultParamName, element)) {
            final BigDecimal discountDefault = this.fromApiJsonHelper.extractBigDecimalNamed(WCPConstants.discountDefaultParamName, element,
                    new HashSet<>());
            baseDataValidator.reset().parameter(WCPConstants.discountDefaultParamName).value(discountDefault).ignoreIfNull()
                    .zeroOrPositiveAmount();
        }

        return principalAmountDefault;
    }

    private void validateMinMaxRanges(final JsonElement element, final DataValidatorBuilder baseDataValidator,
            final BigDecimal principalAmountDefault) {
        final BigDecimal principalAmountMin = this.fromApiJsonHelper.parameterExists(WCPConstants.principalAmountMinParamName, element)
                ? this.fromApiJsonHelper.extractBigDecimalNamed(WCPConstants.principalAmountMinParamName, element, new HashSet<>())
                : null;
        final BigDecimal principalAmountMax = this.fromApiJsonHelper.parameterExists(WCPConstants.principalAmountMaxParamName, element)
                ? this.fromApiJsonHelper.extractBigDecimalNamed(WCPConstants.principalAmountMaxParamName, element, new HashSet<>())
                : null;

        // Validate min/max values if provided (as per LoanProduct logic)
        if (principalAmountMin != null) {
            baseDataValidator.reset().parameter(WCPConstants.principalAmountMinParamName).value(principalAmountMin).ignoreIfNull()
                    .positiveAmount();
        }
        if (principalAmountMax != null) {
            baseDataValidator.reset().parameter(WCPConstants.principalAmountMaxParamName).value(principalAmountMax).ignoreIfNull()
                    .positiveAmount();
        }

        if (principalAmountMin != null && principalAmountMax != null) {
            if (MathUtil.isGreaterThan(principalAmountMin, principalAmountMax)) {
                baseDataValidator.reset().parameter(WCPConstants.principalAmountMinParamName)
                        .failWithCode("must.be.less.than.or.equal.to.max");
            }
        }
        if (principalAmountDefault != null && principalAmountMin != null) {
            if (MathUtil.isLessThan(principalAmountDefault, principalAmountMin)) {
                baseDataValidator.reset().parameter(WCPConstants.principalAmountDefaultParamName)
                        .failWithCode("must.be.greater.than.or.equal.to.min");
            }
        }
        if (principalAmountDefault != null && principalAmountMax != null) {
            if (MathUtil.isGreaterThan(principalAmountDefault, principalAmountMax)) {
                baseDataValidator.reset().parameter(WCPConstants.principalAmountDefaultParamName)
                        .failWithCode("must.be.less.than.or.equal.to.max");
            }
        }

        final BigDecimal periodPaymentRateMin = this.fromApiJsonHelper.parameterExists(WCPConstants.periodPaymentRateMinParamName, element)
                ? this.fromApiJsonHelper.extractBigDecimalNamed(WCPConstants.periodPaymentRateMinParamName, element, new HashSet<>())
                : null;
        final BigDecimal periodPaymentRateMax = this.fromApiJsonHelper.parameterExists(WCPConstants.periodPaymentRateMaxParamName, element)
                ? this.fromApiJsonHelper.extractBigDecimalNamed(WCPConstants.periodPaymentRateMaxParamName, element, new HashSet<>())
                : null;
        final BigDecimal periodPaymentRateDefault = this.fromApiJsonHelper
                .parameterExists(WCPConstants.periodPaymentRateDefaultParamName, element)
                        ? this.fromApiJsonHelper.extractBigDecimalNamed(WCPConstants.periodPaymentRateDefaultParamName, element,
                                new HashSet<>())
                        : null;

        // Validate min/max values if provided (as per LoanProduct logic for interest rates)
        if (periodPaymentRateMin != null) {
            baseDataValidator.reset().parameter(WCPConstants.periodPaymentRateMinParamName).value(periodPaymentRateMin).ignoreIfNull()
                    .zeroOrPositiveAmount();
        }
        if (periodPaymentRateMax != null) {
            baseDataValidator.reset().parameter(WCPConstants.periodPaymentRateMaxParamName).value(periodPaymentRateMax).ignoreIfNull()
                    .zeroOrPositiveAmount();
        }

        if (periodPaymentRateMin != null && periodPaymentRateMax != null) {
            if (MathUtil.isGreaterThan(periodPaymentRateMin, periodPaymentRateMax)) {
                baseDataValidator.reset().parameter(WCPConstants.periodPaymentRateMinParamName)
                        .failWithCode("must.be.less.than.or.equal.to.max");
            }
        }
        if (periodPaymentRateDefault != null && periodPaymentRateMin != null) {
            if (MathUtil.isLessThan(periodPaymentRateDefault, periodPaymentRateMin)) {
                baseDataValidator.reset().parameter(WCPConstants.periodPaymentRateDefaultParamName)
                        .failWithCode("must.be.greater.than.or.equal.to.min");
            }
        }
        if (periodPaymentRateDefault != null && periodPaymentRateMax != null) {
            if (MathUtil.isGreaterThan(periodPaymentRateDefault, periodPaymentRateMax)) {
                baseDataValidator.reset().parameter(WCPConstants.periodPaymentRateDefaultParamName)
                        .failWithCode("must.be.less.than.or.equal.to.max");
            }
        }
    }

    private void validateInputDates(final JsonElement element, final DataValidatorBuilder baseDataValidator) {
        if (this.fromApiJsonHelper.parameterExists(WCPConstants.startDateParamName, element)
                && this.fromApiJsonHelper.parameterExists(WCPConstants.closeDateParamName, element)) {
            final LocalDate startDate = this.fromApiJsonHelper.extractLocalDateNamed(WCPConstants.startDateParamName, element);
            final LocalDate closeDate = this.fromApiJsonHelper.extractLocalDateNamed(WCPConstants.closeDateParamName, element);
            if (closeDate != null && DateUtils.isBefore(closeDate, startDate)) {
                baseDataValidator.reset().parameter(WCPConstants.closeDateParamName).failWithCode("must.be.after.startDate",
                        closeDate.toString(), startDate.toString());
            }
        }
    }

    private void throwExceptionIfValidationWarningsExist(final List<ApiParameterError> dataValidationErrors) {
        if (!dataValidationErrors.isEmpty()) {
            throw new PlatformApiDataValidationException(dataValidationErrors);
        }
    }

}
