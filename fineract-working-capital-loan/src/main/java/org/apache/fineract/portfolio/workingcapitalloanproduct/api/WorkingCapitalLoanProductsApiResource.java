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
package org.apache.fineract.portfolio.workingcapitalloanproduct.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.UriInfo;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.apache.fineract.commands.domain.CommandWrapper;
import org.apache.fineract.commands.service.CommandWrapperBuilder;
import org.apache.fineract.commands.service.PortfolioCommandSourceWritePlatformService;
import org.apache.fineract.infrastructure.core.api.ApiRequestParameterHelper;
import org.apache.fineract.infrastructure.core.data.CommandProcessingResult;
import org.apache.fineract.infrastructure.core.domain.ExternalId;
import org.apache.fineract.infrastructure.core.serialization.ApiRequestJsonSerializationSettings;
import org.apache.fineract.infrastructure.core.serialization.DefaultToApiJsonSerializer;
import org.apache.fineract.infrastructure.core.service.ExternalIdFactory;
import org.apache.fineract.infrastructure.security.service.PlatformSecurityContext;
import org.apache.fineract.portfolio.workingcapitalloanproduct.WCPConstants;
import org.apache.fineract.portfolio.workingcapitalloanproduct.data.WorkingCapitalLoanProductData;
import org.apache.fineract.portfolio.workingcapitalloanproduct.exception.WorkingCapitalLoanProductNotFoundException;
import org.apache.fineract.portfolio.workingcapitalloanproduct.service.WorkingCapitalLoanProductReadPlatformService;
import org.springframework.stereotype.Component;

@Path("/v1/workingcapitalloanproducts")
@Component
@Tag(name = "Working Capital Loan Products", description = "A Working Capital Loan Product is a template that is used when creating a Working Capital loan. This is a separate product type from standard loan products.")
@RequiredArgsConstructor
public class WorkingCapitalLoanProductsApiResource {

    private static final Set<String> WCP_PRODUCT_DATA_PARAMETERS = new HashSet<>(Arrays.asList("id", "name", "shortName", "description",
            "fundId", "fundName", "startDate", "closeDate", "externalId", "currency", "amortization", "flatPercentageAmount",
            "delinquencyBucketClassificationId", "delinquencyBucketClassificationName", "npvDayCount", "paymentAllocation",
            "principalAmountMin", "principalAmountDefault", "principalAmountMax", "periodPaymentRateMin", "periodPaymentRateDefault",
            "periodPaymentRateMax", "discountDefault", "periodPaymentFrequency", "periodPaymentFrequencyType", "allowAttributeOverrides",
            "fundOptions", "currencyOptions", "amortizationTypeOptions", "periodFrequencyTypeOptions", "paymentAllocationTypeOptions",
            "delinquencyBucketOptions"));

    private static final String RESOURCE_NAME_FOR_PERMISSIONS = WCPConstants.RESOURCE_NAME;

    private final PlatformSecurityContext context;
    private final WorkingCapitalLoanProductReadPlatformService readPlatformService;
    private final DefaultToApiJsonSerializer<WorkingCapitalLoanProductData> toApiJsonSerializer;
    private final ApiRequestParameterHelper apiRequestParameterHelper;
    private final PortfolioCommandSourceWritePlatformService commandsSourceWritePlatformService;

    @POST
    @Consumes({ MediaType.APPLICATION_JSON })
    @Produces({ MediaType.APPLICATION_JSON })
    @Operation(summary = "Create a Working Capital Loan Product", description = "Creates a new Working Capital Loan Product.\n\n"
            + "Mandatory Fields: name, shortName, currencyCode, decimalPlace, currencyInMultiplesOf, amortization, npvDayCount, "
            + "principalAmountDefault, periodPaymentRateDefault, periodPaymentFrequency, periodPaymentFrequencyType\n\n"
            + "Optional Fields: externalId, fundId, startDate, closeDate, description, flatPercentageAmount (required if amortization=FLAT), "
            + "delinquencyBucketClassification, principalAmountMin, principalAmountMax, periodPaymentRateMin, periodPaymentRateMax, "
            + "discountDefault, paymentAllocation, allowAttributeOverrides")
    @RequestBody(required = true, content = @Content(schema = @Schema(implementation = WorkingCapitalLoanProductsApiResourceSwagger.PostWorkingCapitalLoanProductsRequest.class)))
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = WorkingCapitalLoanProductsApiResourceSwagger.PostWorkingCapitalLoanProductsResponse.class))) })
    public String createWorkingCapitalLoanProduct(@Parameter(hidden = true) final String apiRequestBodyAsJson) {

        final CommandWrapper commandRequest = new CommandWrapperBuilder().createWorkingCapitalLoanProduct().withJson(apiRequestBodyAsJson)
                .build();

        final CommandProcessingResult result = this.commandsSourceWritePlatformService.logCommandSource(commandRequest);

        return this.toApiJsonSerializer.serialize(result);
    }

    @GET
    @Consumes({ MediaType.APPLICATION_JSON })
    @Produces({ MediaType.APPLICATION_JSON })
    @Operation(summary = "List Working Capital Loan Products", description = "Lists all Working Capital Loan Products")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "OK", content = @Content(array = @ArraySchema(schema = @Schema(implementation = WorkingCapitalLoanProductsApiResourceSwagger.GetWorkingCapitalLoanProductsResponse.class)))) })
    public String retrieveAllWorkingCapitalLoanProducts(@Context final UriInfo uriInfo) {

        this.context.authenticatedUser().validateHasReadPermission(RESOURCE_NAME_FOR_PERMISSIONS);
        final ApiRequestJsonSerializationSettings settings = this.apiRequestParameterHelper.process(uriInfo.getQueryParameters());

        final Collection<WorkingCapitalLoanProductData> products = this.readPlatformService.retrieveAllWorkingCapitalLoanProducts();

        return this.toApiJsonSerializer.serialize(settings, products, WCP_PRODUCT_DATA_PARAMETERS);
    }

    @GET
    @Path("template")
    @Consumes({ MediaType.APPLICATION_JSON })
    @Produces({ MediaType.APPLICATION_JSON })
    @Operation(summary = "Retrieve Working Capital Loan Product Details Template", description = "This is a convenience resource. It can be useful when building maintenance user interface screens for client applications. The template data returned consists of any or all of:\n"
            + "\n" + "Field Defaults\n" + "Allowed description Lists\n" + "Example Request:\n" + "\n"
            + "workingcapitalloanproducts/template")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = WorkingCapitalLoanProductsApiResourceSwagger.GetWorkingCapitalLoanProductsTemplateResponse.class))) })
    public String retrieveTemplate(@Context final UriInfo uriInfo) {

        this.context.authenticatedUser().validateHasReadPermission(RESOURCE_NAME_FOR_PERMISSIONS);
        final ApiRequestJsonSerializationSettings settings = this.apiRequestParameterHelper.process(uriInfo.getQueryParameters());

        final WorkingCapitalLoanProductData product = this.readPlatformService.retrieveNewWorkingCapitalLoanProductDetails();

        return this.toApiJsonSerializer.serialize(settings, product, WCP_PRODUCT_DATA_PARAMETERS);
    }

    @GET
    @Path("{productId}")
    @Consumes({ MediaType.APPLICATION_JSON })
    @Produces({ MediaType.APPLICATION_JSON })
    @Operation(summary = "Retrieve a Working Capital Loan Product", description = "Retrieves a Working Capital Loan Product\n\n"
            + "Example Requests:\n" + "\n" + "workingcapitalloanproducts/1\n" + "\n" + "\n" + "workingcapitalloanproducts/1?template=true\n"
            + "\n" + "\n" + "workingcapitalloanproducts/1?fields=name,description,principalAmountDefault")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = WorkingCapitalLoanProductsApiResourceSwagger.GetWorkingCapitalLoanProductsProductIdResponse.class))) })
    public String retrieveWorkingCapitalLoanProductDetails(
            @PathParam("productId") @Parameter(description = "productId") final Long productId, @Context final UriInfo uriInfo) {

        this.context.authenticatedUser().validateHasReadPermission(RESOURCE_NAME_FOR_PERMISSIONS);

        return getWorkingCapitalLoanProductDetails(productId, uriInfo);
    }

    @PUT
    @Path("{productId}")
    @Consumes({ MediaType.APPLICATION_JSON })
    @Produces({ MediaType.APPLICATION_JSON })
    @Operation(summary = "Update a Working Capital Loan Product", description = "Updates a Working Capital Loan Product")
    @RequestBody(required = true, content = @Content(schema = @Schema(implementation = WorkingCapitalLoanProductsApiResourceSwagger.PutWorkingCapitalLoanProductsProductIdRequest.class)))
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = WorkingCapitalLoanProductsApiResourceSwagger.PutWorkingCapitalLoanProductsProductIdResponse.class))) })
    public String updateWorkingCapitalLoanProduct(@PathParam("productId") @Parameter(description = "productId") final Long productId,
            @Parameter(hidden = true) final String apiRequestBodyAsJson) {

        return getUpdateWorkingCapitalLoanProductResult(apiRequestBodyAsJson, productId);
    }

    @DELETE
    @Path("{productId}")
    @Consumes({ MediaType.APPLICATION_JSON })
    @Produces({ MediaType.APPLICATION_JSON })
    @Operation(summary = "Delete a Working Capital Loan Product", description = "Deletes a Working Capital Loan Product if it is not in use")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = WorkingCapitalLoanProductsApiResourceSwagger.DeleteWorkingCapitalLoanProductsProductIdResponse.class))) })
    public String deleteWorkingCapitalLoanProduct(@PathParam("productId") @Parameter(description = "productId") final Long productId) {

        final CommandWrapper commandRequest = new CommandWrapperBuilder().deleteWorkingCapitalLoanProduct(productId).build();

        final CommandProcessingResult result = this.commandsSourceWritePlatformService.logCommandSource(commandRequest);

        return this.toApiJsonSerializer.serialize(result);
    }

    @DELETE
    @Path("external-id/{externalProductId}")
    @Consumes({ MediaType.APPLICATION_JSON })
    @Produces({ MediaType.APPLICATION_JSON })
    @Operation(summary = "Delete a Working Capital Loan Product", description = "Deletes a Working Capital Loan Product by external ID if it is not in use")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = WorkingCapitalLoanProductsApiResourceSwagger.DeleteWorkingCapitalLoanProductsProductIdResponse.class))) })
    public String deleteWorkingCapitalLoanProduct(
            @PathParam("externalProductId") @Parameter(description = "externalProductId") final String externalProductId) {

        final ExternalId externalId = ExternalIdFactory.produce(externalProductId);

        final Long productId = resolveProductId(externalId);
        if (productId == null) {
            throw new WorkingCapitalLoanProductNotFoundException(externalId);
        }

        final CommandWrapper commandRequest = new CommandWrapperBuilder().deleteWorkingCapitalLoanProduct(productId).build();

        final CommandProcessingResult result = this.commandsSourceWritePlatformService.logCommandSource(commandRequest);

        return this.toApiJsonSerializer.serialize(result);
    }

    @GET
    @Path("external-id/{externalProductId}")
    @Consumes({ MediaType.APPLICATION_JSON })
    @Produces({ MediaType.APPLICATION_JSON })
    @Operation(summary = "Retrieve a Working Capital Loan Product", description = "Retrieves a Working Capital Loan Product by external ID\n\n"
            + "Example Requests:\n" + "\n" + "workingcapitalloanproducts/external-id/2075e308-d4a8-44d9-8203-f5a947b8c2f4")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = WorkingCapitalLoanProductsApiResourceSwagger.GetWorkingCapitalLoanProductsProductIdResponse.class))) })
    public String retrieveWorkingCapitalLoanProductDetails(
            @PathParam("externalProductId") @Parameter(description = "externalProductId") final String externalProductId,
            @Context final UriInfo uriInfo) {

        this.context.authenticatedUser().validateHasReadPermission(RESOURCE_NAME_FOR_PERMISSIONS);

        final ExternalId externalId = ExternalIdFactory.produce(externalProductId);

        final Long productId = resolveProductId(externalId);
        if (productId == null) {
            throw new WorkingCapitalLoanProductNotFoundException(externalId);
        }

        return getWorkingCapitalLoanProductDetails(productId, uriInfo);
    }

    @PUT
    @Path("external-id/{externalProductId}")
    @Consumes({ MediaType.APPLICATION_JSON })
    @Produces({ MediaType.APPLICATION_JSON })
    @Operation(summary = "Update a Working Capital Loan Product", description = "Updates a Working Capital Loan Product by external ID")
    @RequestBody(required = true, content = @Content(schema = @Schema(implementation = WorkingCapitalLoanProductsApiResourceSwagger.PutWorkingCapitalLoanProductsProductIdRequest.class)))
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = WorkingCapitalLoanProductsApiResourceSwagger.PutWorkingCapitalLoanProductsProductIdResponse.class))) })
    public String updateWorkingCapitalLoanProduct(
            @PathParam("externalProductId") @Parameter(description = "externalProductId") final String externalProductId,
            @Parameter(hidden = true) final String apiRequestBodyAsJson) {

        final ExternalId externalId = ExternalIdFactory.produce(externalProductId);

        final Long productId = resolveProductId(externalId);

        if (productId == null) {
            throw new WorkingCapitalLoanProductNotFoundException(externalId);
        }

        return getUpdateWorkingCapitalLoanProductResult(apiRequestBodyAsJson, productId);
    }

    private String getUpdateWorkingCapitalLoanProductResult(final String apiRequestBodyAsJson, final Long productId) {
        final CommandWrapper commandRequest = new CommandWrapperBuilder().updateWorkingCapitalLoanProduct(productId)
                .withJson(apiRequestBodyAsJson).build();

        final CommandProcessingResult result = this.commandsSourceWritePlatformService.logCommandSource(commandRequest);

        return this.toApiJsonSerializer.serialize(result);
    }

    private Long resolveProductId(final ExternalId externalProductId) {
        try {
            return readPlatformService.retrieveWorkingCapitalLoanProductByExternalId(externalProductId).getId();
        } catch (Exception e) {
            return null;
        }
    }

    private String getWorkingCapitalLoanProductDetails(final Long productId, final UriInfo uriInfo) {
        final ApiRequestJsonSerializationSettings settings = this.apiRequestParameterHelper.process(uriInfo.getQueryParameters());
        final WorkingCapitalLoanProductData product = this.readPlatformService.retrieveWorkingCapitalLoanProduct(productId);

        return this.toApiJsonSerializer.serialize(settings, product, WCP_PRODUCT_DATA_PARAMETERS);
    }
}
