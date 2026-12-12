package me.rerere.rikkahub.subagent

import kotlinx.coroutines.Job
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pins one bounded nesting level: interactive -> depth 0 -> depth 1 leaf.
 * Pure guard/registry/encoding tests; no ChatService or Android APIs are touched.
 */
class SubAgentNestedDepthTest {

    private fun run(
        id: String,
        parentChatId: String? = null,
        parentRunId: String? = null,
        depth: Int = 0,
        status: SubAgentStatus = SubAgentStatus.RUNNING,
    ) = SubAgentRun(
        id = id,
        parentChatId = parentChatId,
        parentRunId = parentRunId,
        depth = depth,
        parentAssistantId = "asst-1",
        label = "label-$id",
        task = "task",
        modelId = null,
        tools = null,
        runInBackground = false,
        timeoutSeconds = SubAgentDefaults.DEFAULT_TIMEOUT_SECONDS,
        maxTrips = SubAgentDefaults.DEFAULT_MAX_TRIPS,
        status = status,
        startedAtMs = 1L,
    )

    @Test fun `interactive and depth zero callers may dispatch`() {
        assertTrue(subAgentDispatchAllowed(depth = null, sealed = false))
        assertTrue(subAgentDispatchAllowed(depth = 0, sealed = false))
    }

    @Test fun `depth one and sealed callers may not dispatch`() {
        assertFalse(subAgentDispatchAllowed(depth = 1, sealed = false))
        assertFalse(subAgentDispatchAllowed(depth = 2, sealed = false))
        assertFalse(subAgentDispatchAllowed(depth = null, sealed = true))
        assertFalse(subAgentDispatchAllowed(depth = 0, sealed = true))
    }

    @Test fun `registry finds running caller and counts only its active child`() {
        val registry = SubAgentRegistry()
        val parent = run(id = "parent", parentChatId = "child-chat", depth = 0)
        val child = run(id = "child", parentChatId = "grandchild-chat", parentRunId = "parent", depth = 1)
        registry.addPending(parent, Job())
        registry.addPending(child, Job())

        assertEquals(parent, registry.findByConversationId("child-chat"))
        assertEquals(child, registry.childRunOf("grandchild-chat"))
        assertEquals(1, registry.activeCountForParentRun("parent"))
        assertEquals(0, registry.activeCountForParentRun("child"))
    }

    @Test fun `terminal caller is not treated as active`() {
        val registry = SubAgentRegistry()
        registry.addPending(run(id = "done", parentChatId = "chat", depth = 0, status = SubAgentStatus.SUCCEEDED))
        assertNull(registry.findByConversationId("chat"))
    }

    @Test fun `encodeRun exposes depth and parent run`() {
        val child = run(id = "child", parentRunId = "parent", depth = 1)
        val json = encodeRun(child)
        assertEquals("parent", json["parent_run_id"]?.toString()?.trim('"'))
        assertEquals(1, json["depth"]?.toString()?.toInt())
    }

    @Test fun `encodeRun exposes depth zero without a parent run`() {
        val json = encodeRun(run(id = "root-child", depth = 0))
        assertEquals(0, json["depth"]?.toString()?.toInt())
        assertFalse(json.containsKey("parent_run_id"))
    }
}
