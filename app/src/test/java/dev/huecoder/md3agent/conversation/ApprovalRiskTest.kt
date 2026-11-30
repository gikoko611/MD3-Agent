package dev.huecoder.md3agent.conversation

import dev.huecoder.md3agent.tools.ReadScreenTool
import dev.huecoder.md3agent.tools.system.RunCommandTool
import dev.huecoder.md3agent.tools.system.StopCommandTool
import dev.huecoder.md3agent.tools.phone.PhoneActionTool
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ApprovalRiskTest {
    @Test
    fun `system actions always require global confirmation`() {
        assertTrue(ApprovalRisk.requiresSystemConfirmation(RunCommandTool.NAME))
        assertTrue(ApprovalRisk.requiresSystemConfirmation(StopCommandTool.NAME))
        assertTrue(ApprovalRisk.requiresSystemConfirmation(PhoneActionTool.NAME))
        assertTrue(ApprovalRisk.requiresSystemConfirmation(ReadScreenTool.NAME))
    }

    @Test
    fun `ordinary non-system tools do not require global system confirmation`() {
        assertFalse(ApprovalRisk.requiresSystemConfirmation("web_search"))
        assertFalse(ApprovalRisk.requiresSystemConfirmation("read_file"))
    }
}
