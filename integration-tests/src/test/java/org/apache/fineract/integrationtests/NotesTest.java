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
package org.apache.fineract.integrationtests;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.path.json.JsonPath;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import org.apache.fineract.client.models.NoteData;
import org.apache.fineract.client.models.PostResourceTypeResourceIdNotesResponse;
import org.apache.fineract.integrationtests.common.ClientHelper;
import org.apache.fineract.integrationtests.common.CollateralManagementHelper;
import org.apache.fineract.integrationtests.common.GroupHelper;
import org.apache.fineract.integrationtests.common.NotesHelper;
import org.apache.fineract.integrationtests.common.Utils;
import org.apache.fineract.integrationtests.common.loans.LoanApplicationTestBuilder;
import org.apache.fineract.integrationtests.common.loans.LoanProductTestBuilder;
import org.apache.fineract.integrationtests.common.loans.LoanTestLifecycleExtension;
import org.apache.fineract.integrationtests.common.loans.LoanTransactionHelper;
import org.apache.fineract.integrationtests.common.savings.SavingsAccountHelper;
import org.apache.fineract.integrationtests.common.savings.SavingsProductHelper;
import org.apache.fineract.integrationtests.common.savings.SavingsStatusChecker;
import org.apache.fineract.integrationtests.common.shares.ShareAccountHelper;
import org.apache.fineract.integrationtests.common.shares.ShareAccountTransactionHelper;
import org.apache.fineract.integrationtests.common.shares.ShareProductHelper;
import org.apache.fineract.integrationtests.common.shares.ShareProductTransactionHelper;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@SuppressWarnings({ "rawtypes" })
@ExtendWith(LoanTestLifecycleExtension.class)
public class NotesTest {

    private ResponseSpecification responseSpec;
    private RequestSpecification requestSpec;
    private ResponseSpecification responseSpec404;
    private LoanTransactionHelper loanTransactionHelper;
    private SavingsProductHelper savingsProductHelper;
    private SavingsAccountHelper savingsAccountHelper;

    @BeforeEach
    public void setup() {
        Utils.initializeRESTAssured();
        this.requestSpec = new RequestSpecBuilder().setContentType(ContentType.JSON).build();
        this.requestSpec.header("Authorization", "Basic " + Utils.loginIntoServerAndGetBase64EncodedAuthenticationKey());
        this.responseSpec = new ResponseSpecBuilder().expectStatusCode(200).build();
        this.responseSpec404 = new ResponseSpecBuilder().expectStatusCode(404).build();
        this.loanTransactionHelper = new LoanTransactionHelper(this.requestSpec, this.responseSpec);
        this.savingsProductHelper = new SavingsProductHelper();
        this.savingsAccountHelper = new SavingsAccountHelper(this.requestSpec, this.responseSpec);
    }

    @Test
    public void testCreateClientNote() {
        String noteText = "this is a test note";

        Integer clientId = ClientHelper.createClient(requestSpec, responseSpec);
        Assertions.assertNotNull(clientId);

        String request = "{\"note\": \"" + noteText + "\"}";
        Integer noteId = NotesHelper.createClientNote(requestSpec, responseSpec, clientId, request);
        Assertions.assertNotNull(noteId);

        String receivedNoteText = NotesHelper.getClientNote(requestSpec, responseSpec, clientId, noteId);
        Assertions.assertEquals(noteText, receivedNoteText);
    }

    @Test
    public void testUpdateClientNote() {
        String noteText = "this is a test note";

        Integer clientId = ClientHelper.createClient(requestSpec, responseSpec);
        Assertions.assertNotNull(clientId);

        String request = "{\"note\": \"" + noteText + "\"}";
        Integer noteId = NotesHelper.createClientNote(requestSpec, responseSpec, clientId, request);
        Assertions.assertNotNull(noteId);

        String receivedNoteText = NotesHelper.getClientNote(requestSpec, responseSpec, clientId, noteId);
        Assertions.assertEquals(noteText, receivedNoteText);

        String updatedNoteText = "this is an updated test note";

        String updateRequest = "{\"note\": \"" + updatedNoteText + "\"}";
        NotesHelper.updateClientNote(requestSpec, responseSpec, clientId, noteId, updateRequest);

        receivedNoteText = NotesHelper.getClientNote(requestSpec, responseSpec, clientId, noteId);
        Assertions.assertEquals(updatedNoteText, receivedNoteText);
    }

    @Test
    public void testDeleteClientNote() {
        String noteText = "this is a test note";

        Integer clientId = ClientHelper.createClient(requestSpec, responseSpec);
        Assertions.assertNotNull(clientId);

        String request = "{\"note\": \"" + noteText + "\"}";
        Integer noteId = NotesHelper.createClientNote(requestSpec, responseSpec, clientId, request);
        Assertions.assertNotNull(noteId);

        String receivedNoteText = NotesHelper.getClientNote(requestSpec, responseSpec, clientId, noteId);
        Assertions.assertEquals(noteText, receivedNoteText);

        NotesHelper.deleteClientNote(requestSpec, responseSpec, clientId, noteId);

        NotesHelper.getClientNote(requestSpec, responseSpec404, clientId, noteId);
    }

    @Test
    public void testCreateGroupNote() {
        String noteText = "this is a test group note";

        Integer groupId = GroupHelper.createGroup(requestSpec, responseSpec);
        Assertions.assertNotNull(groupId);

        String request = "{\"note\": \"" + noteText + "\"}";
        Integer noteId = NotesHelper.createGroupNote(requestSpec, responseSpec, groupId, request);
        Assertions.assertNotNull(noteId);

        String receivedNoteText = NotesHelper.getGroupNote(requestSpec, responseSpec, groupId, noteId);
        Assertions.assertEquals(noteText, receivedNoteText);
    }

    @Test
    public void testUpdateGroupNote() {
        String noteText = "this is a test group note";

        Integer groupId = GroupHelper.createGroup(requestSpec, responseSpec);
        Assertions.assertNotNull(groupId);

        String request = "{\"note\": \"" + noteText + "\"}";
        Integer noteId = NotesHelper.createGroupNote(requestSpec, responseSpec, groupId, request);
        Assertions.assertNotNull(noteId);

        String receivedNoteText = NotesHelper.getGroupNote(requestSpec, responseSpec, groupId, noteId);
        Assertions.assertEquals(noteText, receivedNoteText);

        String updatedNoteText = "this is an updated test group note";

        String updateRequest = "{\"note\": \"" + updatedNoteText + "\"}";
        NotesHelper.updateGroupNote(requestSpec, responseSpec, groupId, noteId, updateRequest);

        receivedNoteText = NotesHelper.getGroupNote(requestSpec, responseSpec, groupId, noteId);
        Assertions.assertEquals(updatedNoteText, receivedNoteText);
    }

    @Test
    public void testDeleteGroupNote() {
        String noteText = "this is a test group note";

        Integer groupId = GroupHelper.createGroup(requestSpec, responseSpec);
        Assertions.assertNotNull(groupId);

        String request = "{\"note\": \"" + noteText + "\"}";
        Integer noteId = NotesHelper.createGroupNote(requestSpec, responseSpec, groupId, request);
        Assertions.assertNotNull(noteId);

        String receivedNoteText = NotesHelper.getGroupNote(requestSpec, responseSpec, groupId, noteId);
        Assertions.assertEquals(noteText, receivedNoteText);

        NotesHelper.deleteGroupNote(requestSpec, responseSpec, groupId, noteId);

        NotesHelper.getGroupNote(requestSpec, responseSpec404, groupId, noteId);
    }

    @Test
    public void testCreateLoanNote() {
        String noteText = "this is a test loan note";

        final Integer clientID = ClientHelper.createClient(this.requestSpec, this.responseSpec, "01 January 2012");
        final Integer loanProductID = this.loanTransactionHelper.getLoanProductId(new LoanProductTestBuilder().build(null));
        final Integer loanId = applyForLoanApplication(clientID, loanProductID);
        Assertions.assertNotNull(loanId);

        String request = "{\"note\": \"" + noteText + "\"}";
        Integer noteId = NotesHelper.createLoanNote(requestSpec, responseSpec, loanId, request);
        Assertions.assertNotNull(noteId);

        String receivedNoteText = NotesHelper.getLoanNote(requestSpec, responseSpec, loanId, noteId);
        Assertions.assertEquals(noteText, receivedNoteText);

    }

    @Test
    public void testCreateSavingsNote() {
        final String noteText = "this is a test Savings note";
        final String testDate = "01 January 2012";

        final Integer clientID = ClientHelper.createClient(this.requestSpec, this.responseSpec, testDate);
        // Savings Account
        final String savingsProductJSON = this.savingsProductHelper.withInterestCompoundingPeriodTypeAsDaily()
                .withInterestPostingPeriodTypeAsDaily().withInterestCalculationPeriodTypeAsDailyBalance().build();
        final Integer savingsProductId = SavingsProductHelper.createSavingsProduct(savingsProductJSON, requestSpec, responseSpec);
        final Integer savingsId = this.savingsAccountHelper.applyForSavingsApplicationOnDate(clientID, savingsProductId, "INDIVIDUAL",
                testDate);
        Assertions.assertNotNull(savingsId);

        // Notes
        final String payload = "{\"note\": \"" + noteText + "\"}";
        final PostResourceTypeResourceIdNotesResponse postNoteResponse = NotesHelper.createSavingsNote(requestSpec, responseSpec, savingsId,
                payload);
        Assertions.assertNotNull(postNoteResponse);
        Assertions.assertNotNull(postNoteResponse.getResourceId());

        NoteData getNoteResponse = NotesHelper.retrieveSavingsNote(requestSpec, responseSpec, savingsId,
                Math.toIntExact(postNoteResponse.getResourceId()));
        Assertions.assertNotNull(getNoteResponse);
        Assertions.assertEquals(noteText, getNoteResponse.getNote());
    }

    private Integer applyForLoanApplication(final Integer clientID, final Integer loanProductID) {
        List<HashMap> collaterals = new ArrayList<>();
        final Integer collateralId = CollateralManagementHelper.createCollateralProduct(this.requestSpec, this.responseSpec);
        Assertions.assertNotNull(collateralId);
        final Integer clientCollateralId = CollateralManagementHelper.createClientCollateral(this.requestSpec, this.responseSpec,
                clientID.toString(), collateralId);
        Assertions.assertNotNull(clientCollateralId);
        addCollaterals(collaterals, clientCollateralId, BigDecimal.valueOf(1));

        final String loanApplication = new LoanApplicationTestBuilder().withPrincipal("5000").withLoanTermFrequency("5")
                .withLoanTermFrequencyAsMonths().withNumberOfRepayments("5").withRepaymentEveryAfter("1")
                .withRepaymentFrequencyTypeAsMonths().withInterestRatePerPeriod("2").withExpectedDisbursementDate("04 April 2012")
                .withCollaterals(collaterals).withSubmittedOnDate("02 April 2012")
                .build(clientID.toString(), loanProductID.toString(), null);
        return this.loanTransactionHelper.getLoanId(loanApplication);
    }

    private void addCollaterals(List<HashMap> collaterals, Integer collateralId, BigDecimal quantity) {
        collaterals.add(collaterals(collateralId, quantity));
    }

    private HashMap<String, String> collaterals(Integer collateralId, BigDecimal quantity) {
        HashMap<String, String> collateral = new HashMap<String, String>(2);
        collateral.put("clientCollateralId", collateralId.toString());
        collateral.put("quantity", quantity.toString());
        return collateral;
    }

    @Test
    public void testUpdateLoanNote() {
        String noteText = "this is a test loan note";

        final Integer clientID = ClientHelper.createClient(this.requestSpec, this.responseSpec, "01 January 2012");
        final Integer loanProductID = this.loanTransactionHelper.getLoanProductId(new LoanProductTestBuilder().build(null));
        final Integer loanId = applyForLoanApplication(clientID, loanProductID);
        Assertions.assertNotNull(loanId);

        String request = "{\"note\": \"" + noteText + "\"}";
        Integer noteId = NotesHelper.createLoanNote(requestSpec, responseSpec, loanId, request);
        Assertions.assertNotNull(noteId);

        String receivedNoteText = NotesHelper.getLoanNote(requestSpec, responseSpec, loanId, noteId);
        Assertions.assertEquals(noteText, receivedNoteText);

        String updatedNoteText = "this is an updated test loan note";

        String updateRequest = "{\"note\": \"" + updatedNoteText + "\"}";
        NotesHelper.updateLoanNote(requestSpec, responseSpec, loanId, noteId, updateRequest);

        receivedNoteText = NotesHelper.getLoanNote(requestSpec, responseSpec, loanId, noteId);
        Assertions.assertEquals(updatedNoteText, receivedNoteText);
    }

    @Test
    public void testDeleteLoanNote() {
        String noteText = "this is a test loan note";

        final Integer clientID = ClientHelper.createClient(this.requestSpec, this.responseSpec, "01 January 2012");
        final Integer loanProductID = this.loanTransactionHelper.getLoanProductId(new LoanProductTestBuilder().build(null));
        final Integer loanId = applyForLoanApplication(clientID, loanProductID);
        Assertions.assertNotNull(loanId);

        String request = "{\"note\": \"" + noteText + "\"}";
        Integer noteId = NotesHelper.createLoanNote(requestSpec, responseSpec, loanId, request);
        Assertions.assertNotNull(noteId);

        String receivedNoteText = NotesHelper.getLoanNote(requestSpec, responseSpec, loanId, noteId);
        Assertions.assertEquals(noteText, receivedNoteText);

        NotesHelper.deleteLoanNote(requestSpec, responseSpec, loanId, noteId);

        NotesHelper.getLoanNote(requestSpec, responseSpec404, loanId, noteId);
    }

    @Test
    public void testCreateLoanTransactionNote() {
        String noteText = "this is a test loan transaction note";

        final Integer clientID = ClientHelper.createClient(this.requestSpec, this.responseSpec, "01 January 2012");
        final Integer loanProductID = this.loanTransactionHelper.getLoanProductId(new LoanProductTestBuilder().build(null));
        final Integer loanId = applyForLoanApplication(clientID, loanProductID);
        Assertions.assertNotNull(loanId);

        this.loanTransactionHelper.approveLoan("02 April 2012", loanId);
        String loanDetails = this.loanTransactionHelper.getLoanDetails(this.requestSpec, this.responseSpec, loanId);
        this.loanTransactionHelper.disburseLoanWithNetDisbursalAmount("02 April 2012", loanId,
                JsonPath.from(loanDetails).get("netDisbursalAmount").toString());
        HashMap repayment = this.loanTransactionHelper.makeRepayment("02 April 2012", 100.0f, loanId);
        Integer loanTransactionId = (Integer) repayment.get("resourceId");
        Assertions.assertNotNull(loanTransactionId);

        String request = "{\"note\": \"" + noteText + "\"}";
        Integer noteId = NotesHelper.createLoanTransactionNote(requestSpec, responseSpec, loanTransactionId, request);
        Assertions.assertNotNull(noteId);

        String receivedNoteText = NotesHelper.getLoanTransactionNote(requestSpec, responseSpec, loanTransactionId, noteId);
        Assertions.assertEquals(noteText, receivedNoteText);
    }

    @Test
    public void testUpdateLoanTransactionNote() {
        String noteText = "this is a test loan transaction note";

        final Integer clientID = ClientHelper.createClient(this.requestSpec, this.responseSpec, "01 January 2012");
        final Integer loanProductID = this.loanTransactionHelper.getLoanProductId(new LoanProductTestBuilder().build(null));
        final Integer loanId = applyForLoanApplication(clientID, loanProductID);
        Assertions.assertNotNull(loanId);

        this.loanTransactionHelper.approveLoan("02 April 2012", loanId);
        String loanDetails = this.loanTransactionHelper.getLoanDetails(this.requestSpec, this.responseSpec, loanId);
        this.loanTransactionHelper.disburseLoanWithNetDisbursalAmount("02 April 2012", loanId,
                JsonPath.from(loanDetails).get("netDisbursalAmount").toString());
        HashMap repayment = this.loanTransactionHelper.makeRepayment("02 April 2012", 100.0f, loanId);
        Integer loanTransactionId = (Integer) repayment.get("resourceId");
        Assertions.assertNotNull(loanTransactionId);

        String request = "{\"note\": \"" + noteText + "\"}";
        Integer noteId = NotesHelper.createLoanTransactionNote(requestSpec, responseSpec, loanTransactionId, request);
        Assertions.assertNotNull(noteId);

        String receivedNoteText = NotesHelper.getLoanTransactionNote(requestSpec, responseSpec, loanTransactionId, noteId);
        Assertions.assertEquals(noteText, receivedNoteText);

        String updatedNoteText = "this is an updated test loan transaction note";

        String updateRequest = "{\"note\": \"" + updatedNoteText + "\"}";
        NotesHelper.updateLoanTransactionNote(requestSpec, responseSpec, loanTransactionId, noteId, updateRequest);

        receivedNoteText = NotesHelper.getLoanTransactionNote(requestSpec, responseSpec, loanTransactionId, noteId);
        Assertions.assertEquals(updatedNoteText, receivedNoteText);

    }

    @Test
    public void testDeleteLoanTransactionNote() {
        String noteText = "this is a test loan transaction note";

        final Integer clientID = ClientHelper.createClient(this.requestSpec, this.responseSpec, "01 January 2012");
        final Integer loanProductID = this.loanTransactionHelper.getLoanProductId(new LoanProductTestBuilder().build(null));
        final Integer loanId = applyForLoanApplication(clientID, loanProductID);
        Assertions.assertNotNull(loanId);

        this.loanTransactionHelper.approveLoan("02 April 2012", loanId);
        String loanDetails = this.loanTransactionHelper.getLoanDetails(this.requestSpec, this.responseSpec, loanId);
        this.loanTransactionHelper.disburseLoanWithNetDisbursalAmount("02 April 2012", loanId,
                JsonPath.from(loanDetails).get("netDisbursalAmount").toString());
        HashMap repayment = this.loanTransactionHelper.makeRepayment("02 April 2012", 100.0f, loanId);
        Integer loanTransactionId = (Integer) repayment.get("resourceId");
        Assertions.assertNotNull(loanTransactionId);

        String request = "{\"note\": \"" + noteText + "\"}";
        Integer noteId = NotesHelper.createLoanTransactionNote(requestSpec, responseSpec, loanTransactionId, request);
        Assertions.assertNotNull(noteId);

        String receivedNoteText = NotesHelper.getLoanTransactionNote(requestSpec, responseSpec, loanTransactionId, noteId);
        Assertions.assertEquals(noteText, receivedNoteText);

        NotesHelper.deleteLoanTransactionNote(requestSpec, responseSpec, loanTransactionId, noteId);

        NotesHelper.getLoanTransactionNote(requestSpec, responseSpec404, loanTransactionId, noteId);
    }

    @Test
    public void testCreateSavingsTransactionNote() {
        final String noteText = "this is a test savings transaction note";
        final String testDate = "01 January 2012";

        final Integer clientId = ClientHelper.createClient(this.requestSpec, this.responseSpec, testDate);
        Assertions.assertNotNull(clientId);

        final String savingsProductJSON = this.savingsProductHelper.withInterestCompoundingPeriodTypeAsDaily()
                .withInterestPostingPeriodTypeAsDaily().withInterestCalculationPeriodTypeAsDailyBalance().build();
        final Integer savingsProductId = SavingsProductHelper.createSavingsProduct(savingsProductJSON, requestSpec, responseSpec);
        final Integer savingsId = this.savingsAccountHelper.applyForSavingsApplicationOnDate(clientId, savingsProductId, "INDIVIDUAL",
                testDate);
        Assertions.assertNotNull(savingsId);

        HashMap savingsStatusHashMap = this.savingsAccountHelper.approveSavingsOnDate(savingsId, testDate);
        SavingsStatusChecker.verifySavingsIsApproved(savingsStatusHashMap);

        savingsStatusHashMap = this.savingsAccountHelper.activateSavings(savingsId, "01 March 2013");
        SavingsStatusChecker.verifySavingsIsActive(savingsStatusHashMap);

        Integer depositTransactionId = (Integer) this.savingsAccountHelper.depositToSavingsAccount(savingsId, "500", "01 March 2013",
                "resourceId");
        Assertions.assertNotNull(depositTransactionId);

        final String payload = "{\"note\": \"" + noteText + "\"}";
        final PostResourceTypeResourceIdNotesResponse postNoteResponse = NotesHelper.createSavingsTransactionNote(requestSpec, responseSpec,
                depositTransactionId, payload);
        Assertions.assertNotNull(postNoteResponse);
        Assertions.assertNotNull(postNoteResponse.getResourceId());

        NoteData getNoteResponse = NotesHelper.retrieveSavingsTransactionNote(requestSpec, responseSpec, depositTransactionId,
                Math.toIntExact(postNoteResponse.getResourceId()));
        Assertions.assertNotNull(getNoteResponse);
        Assertions.assertEquals(noteText, getNoteResponse.getNote());
    }

    @Test
    public void testUpdateSavingsTransactionNote() {
        final String noteText = "this is a test savings transaction note";
        final String testDate = "01 January 2012";

        final Integer clientId = ClientHelper.createClient(this.requestSpec, this.responseSpec, testDate);
        Assertions.assertNotNull(clientId);

        final String savingsProductJSON = this.savingsProductHelper.withInterestCompoundingPeriodTypeAsDaily()
                .withInterestPostingPeriodTypeAsDaily().withInterestCalculationPeriodTypeAsDailyBalance().build();
        final Integer savingsProductId = SavingsProductHelper.createSavingsProduct(savingsProductJSON, requestSpec, responseSpec);
        final Integer savingsId = this.savingsAccountHelper.applyForSavingsApplicationOnDate(clientId, savingsProductId, "INDIVIDUAL",
                testDate);
        Assertions.assertNotNull(savingsId);

        HashMap savingsStatusHashMap = this.savingsAccountHelper.approveSavingsOnDate(savingsId, testDate);
        SavingsStatusChecker.verifySavingsIsApproved(savingsStatusHashMap);

        savingsStatusHashMap = this.savingsAccountHelper.activateSavings(savingsId, "01 March 2013");
        SavingsStatusChecker.verifySavingsIsActive(savingsStatusHashMap);

        Integer depositTransactionId = (Integer) this.savingsAccountHelper.depositToSavingsAccount(savingsId, "500", "01 March 2013",
                "resourceId");
        Assertions.assertNotNull(depositTransactionId);

        final String payload = "{\"note\": \"" + noteText + "\"}";
        final PostResourceTypeResourceIdNotesResponse postNoteResponse = NotesHelper.createSavingsTransactionNote(requestSpec, responseSpec,
                depositTransactionId, payload);
        Assertions.assertNotNull(postNoteResponse);
        Integer noteId = Math.toIntExact(postNoteResponse.getResourceId());
        Assertions.assertNotNull(noteId);

        NoteData getNoteResponse = NotesHelper.retrieveSavingsTransactionNote(requestSpec, responseSpec, depositTransactionId, noteId);
        Assertions.assertEquals(noteText, getNoteResponse.getNote());

        final String updatedNoteText = "this is an updated savings transaction note";
        final String updatePayload = "{\"note\": \"" + updatedNoteText + "\"}";
        NotesHelper.updateSavingsTransactionNote(requestSpec, responseSpec, depositTransactionId, noteId, updatePayload);

        getNoteResponse = NotesHelper.retrieveSavingsTransactionNote(requestSpec, responseSpec, depositTransactionId, noteId);
        Assertions.assertEquals(updatedNoteText, getNoteResponse.getNote());
    }

    @Test
    public void testDeleteSavingsTransactionNote() {
        final String noteText = "this is a test savings transaction note";
        final String testDate = "01 January 2012";

        final Integer clientId = ClientHelper.createClient(this.requestSpec, this.responseSpec, testDate);
        Assertions.assertNotNull(clientId);

        final String savingsProductJSON = this.savingsProductHelper.withInterestCompoundingPeriodTypeAsDaily()
                .withInterestPostingPeriodTypeAsDaily().withInterestCalculationPeriodTypeAsDailyBalance().build();
        final Integer savingsProductId = SavingsProductHelper.createSavingsProduct(savingsProductJSON, requestSpec, responseSpec);
        final Integer savingsId = this.savingsAccountHelper.applyForSavingsApplicationOnDate(clientId, savingsProductId, "INDIVIDUAL",
                testDate);
        Assertions.assertNotNull(savingsId);

        HashMap savingsStatusHashMap = this.savingsAccountHelper.approveSavingsOnDate(savingsId, testDate);
        SavingsStatusChecker.verifySavingsIsApproved(savingsStatusHashMap);

        savingsStatusHashMap = this.savingsAccountHelper.activateSavings(savingsId, "01 March 2013");
        SavingsStatusChecker.verifySavingsIsActive(savingsStatusHashMap);

        Integer depositTransactionId = (Integer) this.savingsAccountHelper.depositToSavingsAccount(savingsId, "500", "01 March 2013",
                "resourceId");
        Assertions.assertNotNull(depositTransactionId);

        final String payload = "{\"note\": \"" + noteText + "\"}";
        final PostResourceTypeResourceIdNotesResponse postNoteResponse = NotesHelper.createSavingsTransactionNote(requestSpec, responseSpec,
                depositTransactionId, payload);
        Assertions.assertNotNull(postNoteResponse);
        Integer noteId = Math.toIntExact(postNoteResponse.getResourceId());
        Assertions.assertNotNull(noteId);

        NoteData getNoteResponse = NotesHelper.retrieveSavingsTransactionNote(requestSpec, responseSpec, depositTransactionId, noteId);
        Assertions.assertEquals(noteText, getNoteResponse.getNote());

        NotesHelper.deleteSavingsTransactionNote(requestSpec, responseSpec, depositTransactionId, noteId);

        NotesHelper.retrieveSavingsTransactionNote(requestSpec, responseSpec404, depositTransactionId, noteId);
    }

    @Test
    public void testCreateShareAccountNote() {
        final String noteText = "this is a test share account note";
        final String testDate = "01 January 2012";

        final Integer clientId = ClientHelper.createClient(this.requestSpec, this.responseSpec, testDate);
        Assertions.assertNotNull(clientId);

        Integer savingsAccountId = SavingsAccountHelper.openSavingsAccount(requestSpec, responseSpec, clientId, "1000");
        Assertions.assertNotNull(savingsAccountId);

        ShareProductHelper shareProductHelper = new ShareProductHelper();
        final Integer shareProductId = ShareProductTransactionHelper.createShareProduct(shareProductHelper.build(), requestSpec,
                responseSpec);
        Assertions.assertNotNull(shareProductId);

        String shareAccountJson = new ShareAccountHelper().withClientId(String.valueOf(clientId))
                .withProductId(String.valueOf(shareProductId)).withSavingsAccountId(String.valueOf(savingsAccountId))
                .withSubmittedDate(testDate).withApplicationDate(testDate).withRequestedShares("25").build();
        final Integer shareAccountId = ShareAccountTransactionHelper.createShareAccount(shareAccountJson, requestSpec, responseSpec);
        Assertions.assertNotNull(shareAccountId);

        final String payload = "{\"note\": \"" + noteText + "\"}";
        final PostResourceTypeResourceIdNotesResponse postNoteResponse = NotesHelper.createShareAccountNote(requestSpec, responseSpec,
                shareAccountId, payload);
        Assertions.assertNotNull(postNoteResponse);
        Assertions.assertNotNull(postNoteResponse.getResourceId());

        NoteData getNoteResponse = NotesHelper.retrieveShareAccountNote(requestSpec, responseSpec, shareAccountId,
                Math.toIntExact(postNoteResponse.getResourceId()));
        Assertions.assertNotNull(getNoteResponse);
        Assertions.assertEquals(noteText, getNoteResponse.getNote());
    }

    @Test
    public void testUpdateShareAccountNote() {
        final String noteText = "this is a test share account note";
        final String testDate = "01 January 2012";

        final Integer clientId = ClientHelper.createClient(this.requestSpec, this.responseSpec, testDate);
        Assertions.assertNotNull(clientId);

        Integer savingsAccountId = SavingsAccountHelper.openSavingsAccount(requestSpec, responseSpec, clientId, "1000");
        Assertions.assertNotNull(savingsAccountId);

        ShareProductHelper shareProductHelper = new ShareProductHelper();
        final Integer shareProductId = ShareProductTransactionHelper.createShareProduct(shareProductHelper.build(), requestSpec,
                responseSpec);
        Assertions.assertNotNull(shareProductId);

        String shareAccountJson = new ShareAccountHelper().withClientId(String.valueOf(clientId))
                .withProductId(String.valueOf(shareProductId)).withSavingsAccountId(String.valueOf(savingsAccountId))
                .withSubmittedDate(testDate).withApplicationDate(testDate).withRequestedShares("25").build();
        final Integer shareAccountId = ShareAccountTransactionHelper.createShareAccount(shareAccountJson, requestSpec, responseSpec);
        Assertions.assertNotNull(shareAccountId);

        final String payload = "{\"note\": \"" + noteText + "\"}";
        final PostResourceTypeResourceIdNotesResponse postNoteResponse = NotesHelper.createShareAccountNote(requestSpec, responseSpec,
                shareAccountId, payload);
        Assertions.assertNotNull(postNoteResponse);
        Integer noteId = Math.toIntExact(postNoteResponse.getResourceId());
        Assertions.assertNotNull(noteId);

        NoteData getNoteResponse = NotesHelper.retrieveShareAccountNote(requestSpec, responseSpec, shareAccountId, noteId);
        Assertions.assertEquals(noteText, getNoteResponse.getNote());

        final String updatedNoteText = "this is an updated share account note";
        final String updatePayload = "{\"note\": \"" + updatedNoteText + "\"}";
        NotesHelper.updateShareAccountNote(requestSpec, responseSpec, shareAccountId, noteId, updatePayload);

        getNoteResponse = NotesHelper.retrieveShareAccountNote(requestSpec, responseSpec, shareAccountId, noteId);
        Assertions.assertEquals(updatedNoteText, getNoteResponse.getNote());
    }

    @Test
    public void testDeleteShareAccountNote() {
        final String noteText = "this is a test share account note";
        final String testDate = "01 January 2012";

        final Integer clientId = ClientHelper.createClient(this.requestSpec, this.responseSpec, testDate);
        Assertions.assertNotNull(clientId);

        Integer savingsAccountId = SavingsAccountHelper.openSavingsAccount(requestSpec, responseSpec, clientId, "1000");
        Assertions.assertNotNull(savingsAccountId);

        ShareProductHelper shareProductHelper = new ShareProductHelper();
        final Integer shareProductId = ShareProductTransactionHelper.createShareProduct(shareProductHelper.build(), requestSpec,
                responseSpec);
        Assertions.assertNotNull(shareProductId);

        String shareAccountJson = new ShareAccountHelper().withClientId(String.valueOf(clientId))
                .withProductId(String.valueOf(shareProductId)).withSavingsAccountId(String.valueOf(savingsAccountId))
                .withSubmittedDate(testDate).withApplicationDate(testDate).withRequestedShares("25").build();
        final Integer shareAccountId = ShareAccountTransactionHelper.createShareAccount(shareAccountJson, requestSpec, responseSpec);
        Assertions.assertNotNull(shareAccountId);

        final String payload = "{\"note\": \"" + noteText + "\"}";
        final PostResourceTypeResourceIdNotesResponse postNoteResponse = NotesHelper.createShareAccountNote(requestSpec, responseSpec,
                shareAccountId, payload);
        Assertions.assertNotNull(postNoteResponse);
        Integer noteId = Math.toIntExact(postNoteResponse.getResourceId());
        Assertions.assertNotNull(noteId);

        NoteData getNoteResponse = NotesHelper.retrieveShareAccountNote(requestSpec, responseSpec, shareAccountId, noteId);
        Assertions.assertEquals(noteText, getNoteResponse.getNote());

        NotesHelper.deleteShareAccountNote(requestSpec, responseSpec, shareAccountId, noteId);

        NotesHelper.retrieveShareAccountNote(requestSpec, responseSpec404, shareAccountId, noteId);
    }

    @Test
    public void testUpdateSavingsNote() {
        final String noteText = "this is a test savings note";
        final String testDate = "01 January 2012";

        final Integer clientId = ClientHelper.createClient(this.requestSpec, this.responseSpec, testDate);
        Assertions.assertNotNull(clientId);

        final String savingsProductJSON = this.savingsProductHelper.withInterestCompoundingPeriodTypeAsDaily()
                .withInterestPostingPeriodTypeAsDaily().withInterestCalculationPeriodTypeAsDailyBalance().build();
        final Integer savingsProductId = SavingsProductHelper.createSavingsProduct(savingsProductJSON, requestSpec, responseSpec);
        final Integer savingsId = this.savingsAccountHelper.applyForSavingsApplicationOnDate(clientId, savingsProductId, "INDIVIDUAL",
                testDate);
        Assertions.assertNotNull(savingsId);

        final String payload = "{\"note\": \"" + noteText + "\"}";
        final PostResourceTypeResourceIdNotesResponse postNoteResponse = NotesHelper.createSavingsNote(requestSpec, responseSpec, savingsId,
                payload);
        Assertions.assertNotNull(postNoteResponse);
        Integer noteId = Math.toIntExact(postNoteResponse.getResourceId());
        Assertions.assertNotNull(noteId);

        NoteData getNoteResponse = NotesHelper.retrieveSavingsNote(requestSpec, responseSpec, savingsId, noteId);
        Assertions.assertEquals(noteText, getNoteResponse.getNote());

        final String updatedNoteText = "this is an updated savings note";
        final String updatePayload = "{\"note\": \"" + updatedNoteText + "\"}";
        NotesHelper.updateSavingsNote(requestSpec, responseSpec, savingsId, noteId, updatePayload);

        getNoteResponse = NotesHelper.retrieveSavingsNote(requestSpec, responseSpec, savingsId, noteId);
        Assertions.assertEquals(updatedNoteText, getNoteResponse.getNote());
    }

    @Test
    public void testDeleteSavingsNote() {
        final String noteText = "this is a test savings note";
        final String testDate = "01 January 2012";

        final Integer clientId = ClientHelper.createClient(this.requestSpec, this.responseSpec, testDate);
        Assertions.assertNotNull(clientId);

        final String savingsProductJSON = this.savingsProductHelper.withInterestCompoundingPeriodTypeAsDaily()
                .withInterestPostingPeriodTypeAsDaily().withInterestCalculationPeriodTypeAsDailyBalance().build();
        final Integer savingsProductId = SavingsProductHelper.createSavingsProduct(savingsProductJSON, requestSpec, responseSpec);
        final Integer savingsId = this.savingsAccountHelper.applyForSavingsApplicationOnDate(clientId, savingsProductId, "INDIVIDUAL",
                testDate);
        Assertions.assertNotNull(savingsId);

        final String payload = "{\"note\": \"" + noteText + "\"}";
        final PostResourceTypeResourceIdNotesResponse postNoteResponse = NotesHelper.createSavingsNote(requestSpec, responseSpec, savingsId,
                payload);
        Assertions.assertNotNull(postNoteResponse);
        Integer noteId = Math.toIntExact(postNoteResponse.getResourceId());
        Assertions.assertNotNull(noteId);

        NoteData getNoteResponse = NotesHelper.retrieveSavingsNote(requestSpec, responseSpec, savingsId, noteId);
        Assertions.assertEquals(noteText, getNoteResponse.getNote());

        NotesHelper.deleteSavingsNote(requestSpec, responseSpec, savingsId, noteId);

        NotesHelper.retrieveSavingsNote(requestSpec, responseSpec404, savingsId, noteId);
    }

}
