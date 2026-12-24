/*
 * Copyright (c) 2026 Contributors to the Eclipse Foundation
 *
 * See the NOTICE file(s) distributed with this work for additional
 * information regarding copyright ownership.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Apache License, Version 2.0 which is available at
 * https://www.apache.org/licenses/LICENSE-2.0.
 *
 * SPDX-License-Identifier: Apache-2.0
 */

package org.eclipse.tractusx.bpdm.gate.service.operation.sharingstate

import mu.KotlinLogging

private const val MAX_ERROR_LENGTH = 255
private const val TRUNCATION_MARKER = "..."
private val logger = KotlinLogging.logger { }

internal fun String.truncateSharingErrorMessage(): String {
    // PostgreSQL counts characters, whereas String.length counts UTF-16 code units.
    val characters = codePointCount(0, length)
    if (characters <= MAX_ERROR_LENGTH) return this

    logger.warn { "Truncating sharing_error_message from $characters to $MAX_ERROR_LENGTH characters" }
    logger.debug { "Full sharing error message: $this" }
    val end = offsetByCodePoints(0, MAX_ERROR_LENGTH - TRUNCATION_MARKER.length)
    return substring(0, end) + TRUNCATION_MARKER
}
