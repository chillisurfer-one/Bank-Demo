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

package org.apache.fineract.portfolio.client.data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * Data object for Client Performance metrics.
 */
public final class ClientPerformanceData implements Serializable {

    private final Integer activeLoans;
    private final BigDecimal totalOutstandingBalance;

    // Constructor is private to force use of the static 'instance' method (Fineract style)
    private ClientPerformanceData(final Integer activeLoans, final BigDecimal totalOutstandingBalance) {
        this.activeLoans = activeLoans;
        this.totalOutstandingBalance = totalOutstandingBalance;
    }

    public static ClientPerformanceData instance(final Integer activeLoans, final BigDecimal totalOutstandingBalance) {
        return new ClientPerformanceData(activeLoans, totalOutstandingBalance);
    }

    // Getters for Spring to convert this to JSON
    public Integer getActiveLoans() {
        return activeLoans;
    }

    public BigDecimal getTotalOutstandingBalance() {
        return totalOutstandingBalance;
    }
}
