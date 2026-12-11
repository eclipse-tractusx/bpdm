#!/usr/bin/env bash
################################################################################
# Copyright (c) 2026 Contributors to the Eclipse Foundation
#
# See the NOTICE file(s) distributed with this work for additional
# information regarding copyright ownership.
#
# This program and the accompanying materials are made available under the
# terms of the Apache License, Version 2.0 which is available at
# https://www.apache.org/licenses/LICENSE-2.0.
#
# Unless required by applicable law or agreed to in writing, software
# distributed under the License is distributed on an "AS IS" BASIS, WITHOUT
# WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the
# License for the specific language governing permissions and limitations
# under the License.
#
# SPDX-License-Identifier: Apache-2.0
################################################################################

# Checks that the pushed release tag marks a commit that may be released:
# the tag is annotated, the commit is on main or a release branch, and the
# chart and system tests that ran on that commit's push passed.
# Expects a full-history checkout, GITHUB_REF_NAME, GITHUB_SHA, GITHUB_REPOSITORY and GH_TOKEN.
set -euo pipefail

fail() {
  echo "::error::$1"
  exit 1
}

if [[ "$(git cat-file -t "refs/tags/$GITHUB_REF_NAME")" != "tag" ]]; then
  fail "$GITHUB_REF_NAME is a lightweight tag; create it with 'git tag -a'"
fi

on_release_line=false
for branch in $(git branch -r --format='%(refname:short)' | grep -E '^origin/(main|release/.+)$'); do
  if git merge-base --is-ancestor "$GITHUB_SHA" "$branch"; then
    on_release_line=true
    break
  fi
done
if [[ "$on_release_line" != "true" ]]; then
  fail "$GITHUB_SHA is on neither main nor a release branch"
fi

# The chart and system tests run inside app-test-images.yaml, so its push run carries their result.
workflow=app-test-images.yaml
conclusion=$(gh run list --repo "$GITHUB_REPOSITORY" --workflow "$workflow" --commit "$GITHUB_SHA" --event push \
  --limit 1 --json conclusion --jq '.[0].conclusion // "missing"')
if [[ "$conclusion" != "success" ]]; then
  fail "$workflow on $GITHUB_SHA: $conclusion. Wait for or fix the run, then re-run this workflow."
fi
