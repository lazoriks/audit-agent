package com.lazoriks.auditagent.mcp;

import com.lazoriks.auditagent.tools.AuditTools;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Phase 4 - expose the audit tools over the Model Context Protocol.
 * Any MCP client (e.g. Claude Desktop, or another agent) can now discover and call
 * getPolicyRule / getEmployee / findSimilarClaims, reusing the exact same tools the
 * in-process agent uses.
 */
@Configuration
public class McpToolConfig {

    @Bean
    public ToolCallbackProvider auditToolCallbacks(AuditTools auditTools) {
        return MethodToolCallbackProvider.builder()
                .toolObjects(auditTools)
                .build();
    }
}
