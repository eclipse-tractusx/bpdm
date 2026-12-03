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

package org.eclipse.tractusx.bpdm.orchestrator.model.raw.task

/**
 * The processing state a task write leaves a golden record task or relation task in.
 */
sealed class TaskChangeAspect(val logName: String) {
    class Queued(step: TaskStep) : TaskChangeAspect("queued for $step")
    class Reserved(step: TaskStep) : TaskChangeAspect("reserved for $step")
    data object Succeeded : TaskChangeAspect("succeeded")
    class Failed(step: TaskStep) : TaskChangeAspect("failed in $step")
    data object TimedOut : TaskChangeAspect("timed out")
    data object Aborted : TaskChangeAspect("aborted")
}
