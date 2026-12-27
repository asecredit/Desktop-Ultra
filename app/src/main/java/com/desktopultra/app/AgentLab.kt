package com.desktopultra.app

/** One row of the Agent Lab. Either it opens a page, or it copies a command. */
data class LabEntry(
    val title: String,
    val subtitle: String,
    val url: String = "",
    val snippet: String = ""
)

/** A titled group of [LabEntry] rows. */
data class LabSection(val title: String, val entries: List<LabEntry>)

/**
 * The "Agent Lab": everything needed to run a **free** AI agent on top of an
 * **MCP** (Model Context Protocol) server — the actual commands, the JSON config
 * for every free client, and the zero-cost stacks that work in 2026.
 *
 * Nothing here costs money by default: open-source MCP servers, free client
 * tiers, and free model providers (Groq / OpenRouter free / Google AI Studio /
 * Ollama local).
 */
object AgentLab {

    /** JSON snippet used by every MCP-capable client. */
    const val CONFIG_SNIPPET: String = """
{
  "mcpServers": {
    "filesystem": {
      "command": "npx",
      "args": ["-y", "@modelcontextprotocol/server-filesystem", "/storage/emulated/0/Download"]
    },
    "fetch": {
      "command": "uvx",
      "args": ["mcp-server-fetch"]
    },
    "memory": {
      "command": "npx",
      "args": ["-y", "@modelcontextprotocol/server-memory"]
    },
    "sequential-thinking": {
      "command": "npx",
      "args": ["-y", "@modelcontextprotocol/server-sequential-thinking"]
    }
  }
}
"""

    val sections: List<LabSection> = listOf(

        LabSection(
            "MCP servers · free & open source",
            listOf(
                LabEntry(
                    "Filesystem server",
                    "Read / write files in one folder — the starter MCP server",
                    "https://github.com/modelcontextprotocol/servers/tree/main/src/filesystem",
                    "npx -y @modelcontextprotocol/server-filesystem ~/project"
                ),
                LabEntry(
                    "Git server",
                    "Let the agent read history, diff and commit",
                    "https://github.com/modelcontextprotocol/servers/tree/main/src/git",
                    "uvx mcp-server-git --repository ~/project"
                ),
                LabEntry(
                    "Fetch server",
                    "Fetch any URL and convert it to clean markdown for the model",
                    "https://github.com/modelcontextprotocol/servers/tree/main/src/fetch",
                    "uvx mcp-server-fetch"
                ),
                LabEntry(
                    "Memory (knowledge graph)",
                    "Persistent memory across chats — no database needed",
                    "https://github.com/modelcontextprotocol/servers/tree/main/src/memory",
                    "npx -y @modelcontextprotocol/server-memory"
                ),
                LabEntry(
                    "Sequential thinking",
                    "Structured step-by-step reasoning tool",
                    "https://github.com/modelcontextprotocol/servers/tree/main/src/sequentialthinking",
                    "npx -y @modelcontextprotocol/server-sequential-thinking"
                ),
                LabEntry(
                    "SQLite server",
                    "Query a local database in natural language",
                    "https://github.com/modelcontextprotocol/servers/tree/main/src/sqlite",
                    "uvx mcp-server-sqlite --db-path ./data.db"
                ),
                LabEntry(
                    "Brave Search",
                    "Web search for the agent (free API key)",
                    "https://github.com/modelcontextprotocol/servers/tree/main/src/brave-search",
                    "npx -y @modelcontextprotocol/server-brave-search"
                ),
                LabEntry(
                    "Puppeteer / browser",
                    "Drive a headless browser: click, type, screenshot",
                    "https://github.com/modelcontextprotocol/servers/tree/main/src/puppeteer",
                    "npx -y @modelcontextprotocol/server-puppeteer"
                ),
                LabEntry(
                    "GitHub server",
                    "Issues, PRs, code search (personal access token)",
                    "https://github.com/modelcontextprotocol/servers/tree/main/src/github",
                    "npx -y @modelcontextprotocol/server-github"
                ),
                LabEntry(
                    "Notion server",
                    "Read and update Notion pages from the agent",
                    "https://github.com/makenotion/notion-mcp-server",
                    "npx -y @notionhq/notion-mcp-server"
                ),
                LabEntry(
                    "Postgres server",
                    "Schema-aware SQL for a Postgres database",
                    "https://github.com/modelcontextprotocol/servers/tree/main/src/postgres",
                    "npx -y @modelcontextprotocol/server-postgres postgresql://localhost/db"
                ),
                LabEntry(
                    "Smithery · MCP registry",
                    "Hundreds of ready MCP servers, one-click install",
                    "https://smithery.ai"
                ),
                LabEntry(
                    "awesome-mcp-servers",
                    "The community list of every MCP server",
                    "https://github.com/punkpeye/awesome-mcp-servers"
                )
            )
        ),

        LabSection(
            "Connect MCP to a free agent",
            listOf(
                LabEntry(
                    "Claude Desktop (free tier)",
                    "Settings → Developer → Edit Config · paste the JSON below",
                    "https://modelcontextprotocol.io/quickstart/user",
                    CONFIG_SNIPPET
                ),
                LabEntry(
                    "Cline (VS Code, free)",
                    "MCP Servers panel → Configure → paste the JSON",
                    "https://docs.cline.bot/mcp/configuring-mcp-servers",
                    CONFIG_SNIPPET
                ),
                LabEntry(
                    "Cursor",
                    "Create ~/.cursor/mcp.json with this JSON",
                    "https://docs.cursor.com/context/model-context-protocol",
                    CONFIG_SNIPPET
                ),
                LabEntry(
                    "Windsurf",
                    "~/.codeium/windsurf/mcp_config.json",
                    "https://docs.windsurf.com/windsurf/cascade/mcp",
                    CONFIG_SNIPPET
                ),
                LabEntry(
                    "VS Code + Copilot",
                    "Workspace file: .vscode/mcp.json",
                    "https://code.visualstudio.com/docs/copilot/chat/mcp-servers",
                    CONFIG_SNIPPET
                ),
                LabEntry(
                    "Continue.dev",
                    "config.json → mcpServers (works with Ollama)",
                    "https://docs.continue.dev/customize/deep-dive/mcp",
                    CONFIG_SNIPPET
                ),
                LabEntry(
                    "n8n (self-hosted, unlimited)",
                    "Use the MCP Server Trigger + MCP Client Tool nodes",
                    "https://docs.n8n.io/integrations/builtin/core-nodes/n8n-nodes-langchain.mcptrigger/",
                    CONFIG_SNIPPET
                ),
                LabEntry(
                    "Dify",
                    "Tools → MCP → add server URL or stdio config",
                    "https://docs.dify.ai/plugins/tool-plugins/mcp",
                    CONFIG_SNIPPET
                ),
                LabEntry(
                    "OpenHands",
                    "~/.openhands/mcp.json",
                    "https://docs.all-hands.dev/usage/mcp",
                    CONFIG_SNIPPET
                ),
                LabEntry(
                    "Ollama (local models)",
                    "Free local models to back any MCP client",
                    "https://ollama.com"
                )
            )
        ),

        LabSection(
            "Zero-cost agent stacks (step by step)",
            listOf(
                LabEntry(
                    "Ollama + Continue (fully offline)",
                    "Install Ollama → pull qwen3-coder → Continue picks it up",
                    "https://docs.continue.dev/guides/ollama"
                ),
                LabEntry(
                    "Cline + free model keys",
                    "Groq, Gemini and OpenRouter free models work out of the box",
                    "https://docs.cline.bot/provider-config/openrouter"
                ),
                LabEntry(
                    "n8n Community (unlimited runs)",
                    "docker run -it --rm -p 5678:5678 n8nio/n8n",
                    "https://docs.n8n.io/hosting/installation/docker/",
                    "docker run -it --rm -p 5678:5678 n8nio/n8n"
                ),
                LabEntry(
                    "Dify Cloud sandbox",
                    "200 credits, 5 apps — enough to build a real agent",
                    "https://cloud.dify.ai"
                ),
                LabEntry(
                    "Langflow (MIT, self-host)",
                    "Visual agent builder that can expose flows as MCP",
                    "https://www.langflow.org"
                ),
                LabEntry(
                    "Flowise",
                    "Drag-and-drop LLM apps and agents",
                    "https://flowiseai.com"
                ),
                LabEntry(
                    "AgentGPT",
                    "Browser-only autonomous agent, no install",
                    "https://agentgpt.reworkd.ai"
                ),
                LabEntry(
                    "Manus (300 free credits/day)",
                    "Cloud agent that finishes multi-step tasks",
                    "https://manus.im"
                ),
                LabEntry(
                    "Groq free API",
                    "Very fast free tier for open models",
                    "https://console.groq.com/keys"
                ),
                LabEntry(
                    "OpenRouter free models",
                    "One key, many free models (:free suffix)",
                    "https://openrouter.ai/models?max_price=0"
                ),
                LabEntry(
                    "Google AI Studio key",
                    "Gemini free tier for your own agents",
                    "https://aistudio.google.com/apikey"
                )
            )
        ),

        LabSection(
            "Guides & documentation",
            listOf(
                LabEntry("MCP home", "Spec, SDKs and the official servers", "https://modelcontextprotocol.io"),
                LabEntry("MCP quickstart", "Server + client in 10 minutes", "https://modelcontextprotocol.io/quickstart/server"),
                LabEntry("MCP specification", "The protocol itself", "https://modelcontextprotocol.io/specification"),
                LabEntry("Anthropic: MCP explained", "Why tool-use needs a standard", "https://www.anthropic.com/news/model-context-protocol"),
                LabEntry("MCP servers repo", "Reference implementations", "https://github.com/modelcontextprotocol/servers"),
                LabEntry("Prompt engineering guide", "Prompting basics that agents depend on", "https://www.promptingguide.ai"),
                LabEntry("OpenAI function calling", "The other half of tool use", "https://platform.openai.com/docs/guides/function-calling"),
                LabEntry("LangChain MCP adapters", "Use MCP tools inside LangChain/LangGraph", "https://github.com/langchain-ai/langchain-mcp-adapters")
            )
        )
    )

    fun count(): Int = sections.sumOf { it.entries.size }

    /** Flat list used by the search screen. */
    fun all(): List<Pair<LabSection, LabEntry>> {
        val out = ArrayList<Pair<LabSection, LabEntry>>()
        sections.forEach { section -> section.entries.forEach { out.add(section to it) } }
        return out
    }
}
