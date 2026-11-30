/*******************************************************************************
 * Copyright (c) 2026 Contributors to the Eclipse Foundation
 *
 * See the NOTICE file(s) distributed with this work for additional
 * information regarding copyright ownership.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Apache License, Version 2.0 which is available at
 * https://www.apache.org/licenses/LICENSE-2.0.
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS, WITHOUT
 * WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the
 * License for the specific language governing permissions and limitations
 * under the License.
 *
 * SPDX-License-Identifier: Apache-2.0
 ******************************************************************************/

package org.eclipse.tractusx.bpdm.pool.api.v7.model

/**
 * Holds the value bounds the version 7 Pool API declares in its OpenAPI specification.
 */
object PoolConstraintsV7 {
    const val TEXT_MAX_LENGTH = 255
    const val LEGAL_FORM_NAME_MAX_LENGTH = 4000
    const val LEGAL_FORM_ABBREVIATIONS_MAX_LENGTH = 1000
    const val LANGUAGE_CODE_MAX_LENGTH = 10
    const val COUNTRY_CODE_MAX_LENGTH = 2
    const val SEARCH_LEGAL_NAME_MIN_LENGTH = 3
    const val IDENTIFIERS_MAX_SIZE = 100

    const val COUNTRY_CODE_PATTERN = "^[A-Z]{2}\$"
    const val BPN_PATTERN = "^BPN[LSA][0-9A-Z]{12}\$"
    const val BPNL_PATTERN = "^BPNL[0-9A-Z]{12}\$"
    const val BPNS_PATTERN = "^BPNS[0-9A-Z]{12}\$"
    const val BPNA_PATTERN = "^BPNA[0-9A-Z]{12}\$"
}
