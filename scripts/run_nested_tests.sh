#!/usr/bin/env bash
set -euo pipefail

./gradlew :app:testDebugUnitTest \
  --tests 'me.rerere.rikkahub.subagent.SubAgentNestedDepthTest' \
  --tests 'me.rerere.rikkahub.subagent.SubAgentRegistryTest' \
  --tests 'me.rerere.rikkahub.subagent.SubAgentToolsEncodeRunTest' \
  --tests 'me.rerere.rikkahub.subagent.SubAgentProfileResolverTest' \
  --console=plain
