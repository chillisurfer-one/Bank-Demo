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

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;
import java.util.HashMap;
import org.apache.fineract.client.models.PostClientsResponse;
import org.apache.fineract.integrationtests.common.ClientHelper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class ClientPerformanceApiIntegrationTest {

    private RequestSpecification requestSpec;
    private ResponseSpecification responseSpec;

    @BeforeEach
    public void setup() {
        this.requestSpec = new RequestSpecBuilder().setContentType(ContentType.JSON).setBaseUri("https://127.0.0.1") // Match
                                                                                                                     // the
                                                                                                                     // working
                                                                                                                     // curl
                                                                                                                     // IP
                .setPort(8443).setRelaxedHTTPSValidation().build();

        // These headers fix the '400 Bad Request' curl saw
        this.requestSpec.header("Authorization", "Basic bWlmb3M6cGFzc3dvcmQ=");
        this.requestSpec.header("fineract-platform-tenantid", "default");
        this.responseSpec = new ResponseSpecBuilder().expectStatusCode(200).build();
    }

    @Test
    public void testClientPerformanceMetrics() {
        final PostClientsResponse clientResponse = ClientHelper.createClient(ClientHelper.defaultClientCreationRequest());
        final Long clientId = clientResponse.getClientId();

        final String performancePath = "/fineract-provider/api/v1/clients/" + clientId + "/performance";
        final String jsonResponse = given().spec(this.requestSpec).expect().spec(this.responseSpec).when().get(performancePath).andReturn()
                .asString();

        final HashMap<String, Object> performanceData = new Gson().fromJson(jsonResponse,
                new TypeToken<HashMap<String, Object>>() {}.getType());

        assertNotNull(performanceData);
        assertEquals(0, ((Number) performanceData.get("activeLoans")).intValue(), "Should have 0 active loans");
    }
}
