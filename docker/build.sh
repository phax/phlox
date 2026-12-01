#!/bin/bash
#
# Copyright (C) 2026 Philip Helger (www.helger.com)
# philip[at]helger[dot]com
#
# Licensed under the Apache License, Version 2.0 (the "License");
# you may not use this file except in compliance with the License.
# You may obtain a copy of the License at
#
#         http://www.apache.org/licenses/LICENSE-2.0
#
# Unless required by applicable law or agreed to in writing, software
# distributed under the License is distributed on an "AS IS" BASIS,
# WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
# See the License for the specific language governing permissions and
# limitations under the License.
#

# Builds the Docker image of the command line client. Run it from this directory.
# Builds the image of $version for amd64 and arm64 and pushes it with the tags $version and latest.
# The Dockerfile downloads the shaded JAR of $version from the GitHub release - a local build is never used.

# Usage: build.sh [version]
#   version  The released version to build - default: 0.6.1
if [ $# -gt 1 ]; then
  echo "Usage: $0 [version]" >&2
  exit 2
fi
version=${1:-0.6.1}

#echo Docker login
#echo "$DOCKER_TOKEN" | docker login -u "$DOCKER_USER" --password-stdin

set -e

echo Starting buildx
docker buildx rm phlox || true
docker buildx create --name phlox --driver docker-container

docker buildx build --builder phlox --platform=linux/amd64,linux/arm64 --push --pull --build-arg VERSION=$version -t phelger/phlox:$version -t phelger/phlox:latest -f ../phlox-cli/Dockerfile ../phlox-cli
