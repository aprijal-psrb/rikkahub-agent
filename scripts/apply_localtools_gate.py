#!/usr/bin/env python3
"""Apply the nested-dispatch gate to LocalTools.getTools.

Keeps the change in one place so the CI workflow stays valid YAML (no heredocs).
Idempotent: exits 0 if the gate is already present.
"""
from pathlib import Path
import sys

PATH = Path("app/src/main/java/me/rerere/rikkahub/data/ai/tools/LocalTools.kt")
ANCHOR_START = "        if (options.contains(LocalToolOption.SubAgents)) {"
ANCHOR_END = "            tools.add(me.rerere.rikkahub.subagent.subagentListTool(subAgentRegistry))"

GATE = (
    "        if (options.contains(LocalToolOption.SubAgents)) {\n"
    "            // ChatService tells us the calling conversation; registry lookup tells us\n"
    "            // its sub-agent depth. Depth-1 runs do not receive dispatch at all.\n"
    "            val callerDepth = invocationContext.callerConversationId\n"
    "                ?.let { subAgentEngine.subAgentDepthOfConversation(it) }\n"
    "            if (callerDepth == null || callerDepth == 0) {\n"
    "                tools.add(\n"
    "                    me.rerere.rikkahub.subagent.subagentDispatchTool(\n"
    "                        subAgentEngine,\n"
    "                        invocationContext,\n"
    "                        settingsStore.settingsFlow.value.subAgents,\n"
    "                    )\n"
    "                )\n"
    "            }\n"
)


def main() -> int:
    src = PATH.read_text(encoding="utf-8")
    if "val callerDepth = invocationContext.callerConversationId" in src:
        print("gate already present")
        return 0
    start = src.find(ANCHOR_START)
    end = src.find(ANCHOR_END, start) if start != -1 else -1
    if start == -1 or end == -1:
        print("anchors not found", file=sys.stderr)
        return 1
    block = src[start:end]
    if "subagentDispatchTool" not in block:
        print("anchor block does not contain subagentDispatchTool", file=sys.stderr)
        return 1
    PATH.write_text(src[:start] + GATE + src[end:], encoding="utf-8")
    print("gate applied")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
