package com.desktopultra.app

/**
 * The built-in AI library — "world of AI tools, agents and resources".
 *
 * Every link a developer / creator needs in 2026: chat assistants, coding agents,
 * agent frameworks, automation, image / video / audio generation, writing and
 * research, model APIs and local runtimes, vector stores and RAG, MCP tooling,
 * prompt libraries, learning resources and WordPress AI plugins.
 *
 * Seeded into the bookmarks on first run and browsable / searchable from
 * drawer → "AI tools & agents".
 */
object AiTools {

    val categories: List<Pair<String, List<DevTool>>> = listOf(

        // ------------------------------------------------------------------ 1
        "Chat assistants" to listOf(
            DevTool("ChatGPT", "https://chatgpt.com"),
            DevTool("Claude", "https://claude.ai"),
            DevTool("Google Gemini", "https://gemini.google.com"),
            DevTool("Microsoft Copilot", "https://copilot.microsoft.com"),
            DevTool("Perplexity", "https://www.perplexity.ai"),
            DevTool("Grok (xAI)", "https://grok.com"),
            DevTool("Mistral Le Chat", "https://chat.mistral.ai"),
            DevTool("DeepSeek", "https://chat.deepseek.com"),
            DevTool("Qwen Chat", "https://chat.qwen.ai"),
            DevTool("Kimi", "https://kimi.moonshot.cn"),
            DevTool("Poe (many models)", "https://poe.com"),
            DevTool("HuggingChat", "https://huggingface.co/chat"),
            DevTool("Meta AI", "https://www.meta.ai"),
            DevTool("You.com", "https://you.com")
        ),

        // ------------------------------------------------------------------ 2
        "Coding agents & IDE" to listOf(
            DevTool("GitHub Copilot", "https://github.com/features/copilot"),
            DevTool("Cursor", "https://cursor.com"),
            DevTool("Windsurf", "https://windsurf.com"),
            DevTool("Claude Code", "https://www.anthropic.com/claude-code"),
            DevTool("OpenAI Codex", "https://openai.com/codex"),
            DevTool("Google Jules", "https://jules.google"),
            DevTool("Devin", "https://devin.ai"),
            DevTool("Replit Agent", "https://replit.com"),
            DevTool("Bolt.new", "https://bolt.new"),
            DevTool("v0 by Vercel", "https://v0.dev"),
            DevTool("Lovable", "https://lovable.dev"),
            DevTool("Firebase Studio", "https://firebase.studio"),
            DevTool("Cline (VS Code)", "https://cline.bot"),
            DevTool("Continue.dev", "https://www.continue.dev"),
            DevTool("Aider", "https://aider.chat"),
            DevTool("OpenHands", "https://github.com/All-Hands-AI/OpenHands"),
            DevTool("Tabnine", "https://www.tabnine.com"),
            DevTool("Sourcegraph Cody", "https://sourcegraph.com/cody"),
            DevTool("Zed editor", "https://zed.dev"),
            DevTool("Trae", "https://www.trae.ai")
        ),

        // ------------------------------------------------------------------ 3
        "Agent frameworks" to listOf(
            DevTool("LangChain", "https://www.langchain.com"),
            DevTool("LangGraph", "https://langchain-ai.github.io/langgraph/"),
            DevTool("LlamaIndex", "https://www.llamaindex.ai"),
            DevTool("CrewAI", "https://www.crewai.com"),
            DevTool("AutoGen (Microsoft)", "https://microsoft.github.io/autogen/"),
            DevTool("Semantic Kernel", "https://learn.microsoft.com/semantic-kernel/"),
            DevTool("Haystack (deepset)", "https://haystack.deepset.ai"),
            DevTool("Pydantic AI", "https://ai.pydantic.dev"),
            DevTool("OpenAI Agents SDK", "https://openai.github.io/openai-agents-python/"),
            DevTool("Google ADK", "https://google.github.io/adk-docs/"),
            DevTool("Mastra", "https://mastra.ai"),
            DevTool("Agno", "https://www.agno.com"),
            DevTool("Dify", "https://dify.ai"),
            DevTool("Flowise", "https://flowiseai.com"),
            DevTool("Langflow", "https://www.langflow.org"),
            DevTool("n8n", "https://n8n.io")
        ),

        // ------------------------------------------------------------------ 4
        "Automation & no-code agents" to listOf(
            DevTool("Zapier AI", "https://zapier.com/ai"),
            DevTool("Make", "https://www.make.com"),
            DevTool("Gumloop", "https://www.gumloop.com"),
            DevTool("Relevance AI", "https://relevanceai.com"),
            DevTool("Lindy", "https://www.lindy.ai"),
            DevTool("Activepieces", "https://www.activepieces.com"),
            DevTool("Windmill", "https://www.windmill.dev"),
            DevTool("Pipedream", "https://pipedream.com"),
            DevTool("Composio (tool auth for agents)", "https://composio.dev"),
            DevTool("Superagent", "https://www.superagent.sh"),
            DevTool("Browse AI", "https://www.browse.ai"),
            DevTool("Apify", "https://apify.com")
        ),

        // ------------------------------------------------------------------ 5
        "Image generation & editing" to listOf(
            DevTool("Midjourney", "https://www.midjourney.com"),
            DevTool("Stability AI", "https://stability.ai"),
            DevTool("FLUX (Black Forest Labs)", "https://blackforestlabs.ai"),
            DevTool("Leonardo AI", "https://leonardo.ai"),
            DevTool("Ideogram", "https://ideogram.ai"),
            DevTool("Playground", "https://playground.com"),
            DevTool("Adobe Firefly", "https://firefly.adobe.com"),
            DevTool("Canva Magic Studio", "https://www.canva.com/magic-studio/"),
            DevTool("Recraft", "https://www.recraft.ai"),
            DevTool("Krea", "https://www.krea.ai"),
            DevTool("Freepik AI", "https://www.freepik.com/ai"),
            DevTool("Clipdrop", "https://clipdrop.co"),
            DevTool("remove.bg", "https://www.remove.bg"),
            DevTool("Upscayl (open source)", "https://upscayl.org"),
            DevTool("Civitai (models)", "https://civitai.com")
        ),

        // ------------------------------------------------------------------ 6
        "Video & avatars" to listOf(
            DevTool("Runway", "https://runwayml.com"),
            DevTool("Pika", "https://pika.art"),
            DevTool("Luma Dream Machine", "https://lumalabs.ai/dream-machine"),
            DevTool("Kling AI", "https://klingai.com"),
            DevTool("OpenAI Sora", "https://openai.com/sora"),
            DevTool("Google Veo (Flow)", "https://labs.google/flow"),
            DevTool("HeyGen", "https://www.heygen.com"),
            DevTool("Synthesia", "https://www.synthesia.io"),
            DevTool("D-ID", "https://www.d-id.com"),
            DevTool("Descript", "https://www.descript.com"),
            DevTool("OpusClip", "https://www.opus.pro"),
            DevTool("CapCut AI", "https://www.capcut.com"),
            DevTool("InVideo AI", "https://invideo.io")
        ),

        // ------------------------------------------------------------------ 7
        "Audio, voice & music" to listOf(
            DevTool("ElevenLabs", "https://elevenlabs.io"),
            DevTool("Suno", "https://suno.com"),
            DevTool("Udio", "https://www.udio.com"),
            DevTool("Murf AI", "https://murf.ai"),
            DevTool("PlayHT", "https://play.ht"),
            DevTool("OpenAI Whisper", "https://github.com/openai/whisper"),
            DevTool("AssemblyAI", "https://www.assemblyai.com"),
            DevTool("Deepgram", "https://deepgram.com"),
            DevTool("Speechify", "https://speechify.com"),
            DevTool("Adobe Podcast", "https://podcast.adobe.com"),
            DevTool("LALAL.AI (stems)", "https://www.lalal.ai"),
            DevTool("Vocal Remover", "https://vocalremover.org")
        ),

        // ------------------------------------------------------------------ 8
        "Writing & research" to listOf(
            DevTool("Notion AI", "https://www.notion.com/product/ai"),
            DevTool("Jasper", "https://www.jasper.ai"),
            DevTool("Copy.ai", "https://www.copy.ai"),
            DevTool("Grammarly", "https://www.grammarly.com"),
            DevTool("QuillBot", "https://quillbot.com"),
            DevTool("Elicit (research)", "https://elicit.com"),
            DevTool("Consensus", "https://consensus.app"),
            DevTool("SciSpace", "https://typeset.io"),
            DevTool("ChatPDF", "https://www.chatpdf.com"),
            DevTool("NotebookLM", "https://notebooklm.google.com"),
            DevTool("Otter.ai", "https://otter.ai"),
            DevTool("Fireflies.ai", "https://fireflies.ai"),
            DevTool("Mem", "https://get.mem.ai")
        ),

        // ------------------------------------------------------------------ 9
        "Tokens, APIs & model hubs" to listOf(
            DevTool("OpenAI Platform", "https://platform.openai.com"),
            DevTool("Anthropic API", "https://www.anthropic.com/api"),
            DevTool("Google AI Studio", "https://aistudio.google.com"),
            DevTool("Vertex AI", "https://cloud.google.com/vertex-ai"),
            DevTool("Azure AI Foundry", "https://ai.azure.com"),
            DevTool("AWS Bedrock", "https://aws.amazon.com/bedrock/"),
            DevTool("Hugging Face", "https://huggingface.co"),
            DevTool("Replicate", "https://replicate.com"),
            DevTool("Together AI", "https://www.together.ai"),
            DevTool("Groq Cloud", "https://console.groq.com"),
            DevTool("Fireworks AI", "https://fireworks.ai"),
            DevTool("OpenRouter", "https://openrouter.ai"),
            DevTool("Cohere", "https://cohere.com"),
            DevTool("Mistral AI", "https://mistral.ai"),
            DevTool("Together / model list", "https://www.together.ai/models"),
            DevTool("PromptLayer", "https://www.promptlayer.com"),
            DevTool("Helicone (LLM observability)", "https://www.helicone.ai"),
            DevTool("LangSmith", "https://www.langsmith.com"),
            DevTool("Weights & Biases", "https://wandb.ai")
        ),

        // ----------------------------------------------------------------- 10
        "Local models (offline)" to listOf(
            DevTool("Ollama", "https://ollama.com"),
            DevTool("LM Studio", "https://lmstudio.ai"),
            DevTool("llama.cpp", "https://github.com/ggml-org/llama.cpp"),
            DevTool("vLLM", "https://docs.vllm.ai"),
            DevTool("LocalAI", "https://localai.io"),
            DevTool("Jan (desktop AI)", "https://jan.ai"),
            DevTool("GPT4All", "https://www.nomic.ai/gpt4all"),
            DevTool("Text generation web UI", "https://github.com/oobabooga/text-generation-webui"),
            DevTool("MLC LLM (mobile)", "https://llm.mlc.ai"),
            DevTool("Msty (desktop chat)", "https://msty.app")
        ),

        // ----------------------------------------------------------------- 11
        "RAG, vectors & memory" to listOf(
            DevTool("Pinecone", "https://www.pinecone.io"),
            DevTool("Weaviate", "https://weaviate.io"),
            DevTool("Qdrant", "https://qdrant.tech"),
            DevTool("Chroma", "https://www.trychroma.com"),
            DevTool("Milvus", "https://milvus.io"),
            DevTool("pgvector", "https://github.com/pgvector/pgvector"),
            DevTool("Supabase Vector", "https://supabase.com/docs/guides/ai"),
            DevTool("MongoDB Atlas Vector Search", "https://www.mongodb.com/products/platform/atlas-vector-search"),
            DevTool("Unstructured (doc parsing)", "https://unstructured.io"),
            DevTool("Mem0 (agent memory)", "https://mem0.ai"),
            DevTool("Zep", "https://www.getzep.com"),
            DevTool("Ragas (RAG eval)", "https://docs.ragas.io")
        ),

        // ----------------------------------------------------------------- 12
        "MCP & agent tooling" to listOf(
            DevTool("Model Context Protocol", "https://modelcontextprotocol.io"),
            DevTool("MCP servers (official)", "https://github.com/modelcontextprotocol/servers"),
            DevTool("MCP spec & SDKs", "https://modelcontextprotocol.io/docs"),
            DevTool("Smithery (MCP registry)", "https://smithery.ai"),
            DevTool("Firecrawl (agent scraping)", "https://www.firecrawl.dev"),
            DevTool("Browserbase", "https://www.browserbase.com"),
            DevTool("Tavily (search API for AI)", "https://tavily.com"),
            DevTool("Exa (semantic search)", "https://exa.ai"),
            DevTool("Serper (Google SERP API)", "https://serper.dev"),
            DevTool("E2B (agent sandboxes)", "https://e2b.dev"),
            DevTool("Daytona", "https://www.daytona.io"),
            DevTool("OpenAI function calling", "https://platform.openai.com/docs/guides/function-calling")
        ),

        // ----------------------------------------------------------------- 13
        "Prompts & learning" to listOf(
            DevTool("Prompt Engineering Guide", "https://www.promptingguide.ai"),
            DevTool("Learn Prompting", "https://learnprompting.org"),
            DevTool("OpenAI Cookbook", "https://cookbook.openai.com"),
            DevTool("Anthropic prompt library", "https://docs.anthropic.com/en/prompt-library/library"),
            DevTool("Google prompting guide", "https://ai.google.dev/gemini-api/docs/prompting-strategies"),
            DevTool("Anthropic docs (Claude API)", "https://docs.anthropic.com"),
            DevTool("OpenAI docs", "https://platform.openai.com/docs"),
            DevTool("DeepLearning.AI courses", "https://www.deeplearning.ai/short-courses/"),
            DevTool("Hugging Face Course", "https://huggingface.co/learn"),
            DevTool("fast.ai", "https://www.fast.ai"),
            DevTool("Kaggle Learn", "https://www.kaggle.com/learn"),
            DevTool("Papers with Code", "https://paperswithcode.com"),
            DevTool("arXiv cs.AI", "https://arxiv.org/list/cs.AI/recent"),
            DevTool("Simon Willison's blog", "https://simonwillison.net"),
            DevTool("Latent Space (podcast)", "https://www.latent.space"),
            DevTool("Ben's Bites (newsletter)", "https://www.bensbites.com"),
            DevTool("The Rundown AI", "https://www.therundown.ai"),
            DevTool("AI Tool Directory", "https://theresanaiforthat.com")
        ),

        // ----------------------------------------------------------------- 14
        "Free AI video (free tiers)" to listOf(
            DevTool("Google Flow (50 credits/day)", "https://labs.google/flow"),
            DevTool("Dreamina / Seedance (120 credits/day)", "https://dreamina.capcut.com"),
            DevTool("PixVerse (60 + 30/day)", "https://app.pixverse.ai"),
            DevTool("Krea Video (100 units/day)", "https://www.krea.ai"),
            DevTool("Kling AI", "https://klingai.com"),
            DevTool("Hailuo / MiniMax", "https://hailuoai.video"),
            DevTool("Pika", "https://pika.art"),
            DevTool("Runway (125 credits)", "https://runwayml.com"),
            DevTool("Wan 2.2 (open source, unlimited)", "https://github.com/Wan-Video/Wan2.2"),
            DevTool("LTX Studio", "https://ltx.studio"),
            DevTool("Vidu", "https://www.vidu.com"),
            DevTool("Clipchamp (1080p free)", "https://clipchamp.com"),
            DevTool("YouTube Create", "https://www.youtube.com/create"),
            DevTool("Google Vids", "https://vids.google.com"),
            DevTool("HeyGen (3 videos/month)", "https://www.heygen.com"),
            DevTool("Meta AI Vibes", "https://www.meta.ai")
        ),

        // ----------------------------------------------------------------- 15
        "Free AI agents" to listOf(
            DevTool("Manus (300 credits/day)", "https://manus.im"),
            DevTool("Flowith", "https://flowith.io"),
            DevTool("AgentGPT", "https://agentgpt.reworkd.ai"),
            DevTool("GenSpark", "https://www.genspark.ai"),
            DevTool("Coze (ByteDance)", "https://www.coze.com"),
            DevTool("Dify (200 credits sandbox)", "https://dify.ai"),
            DevTool("n8n (self-host = unlimited)", "https://n8n.io"),
            DevTool("Make (1,000 ops/month)", "https://www.make.com"),
            DevTool("Activepieces", "https://www.activepieces.com"),
            DevTool("Zapier Agents", "https://zapier.com/agents"),
            DevTool("CrewAI (open source)", "https://www.crewai.com"),
            DevTool("Langflow (MIT, self-host)", "https://www.langflow.org"),
            DevTool("OpenHands", "https://github.com/All-Hands-AI/OpenHands"),
            DevTool("ChatGPT Deep Research", "https://chatgpt.com"),
            DevTool("Perplexity", "https://www.perplexity.ai"),
            DevTool("Botpress", "https://botpress.com")
        ),

        // ----------------------------------------------------------------- 16
        "AI for WordPress" to listOf(
            DevTool("Jetpack AI Assistant", "https://jetpack.com/ai/"),
            DevTool("Elementor AI", "https://elementor.com/features/ai/"),
            DevTool("Rank Math Content AI", "https://rankmath.com/content-ai/"),
            DevTool("AIOSEO", "https://aioseo.com"),
            DevTool("Bertha AI", "https://bertha.ai"),
            DevTool("GetGenie", "https://getgenie.ai"),
            DevTool("Kadence AI", "https://www.kadencewp.com/kadence-ai/"),
            DevTool("WordPress AI plugins", "https://wordpress.org/plugins/tags/ai/"),
            DevTool("OpenAI plugin for WP", "https://wordpress.org/plugins/ai-engine/"),
            DevTool("WP AI block (Gutenberg)", "https://wordpress.org/plugins/ai/")
        )
    )

    /** Bump when categories are added so existing installs re-seed the new ones. */
    const val CATALOG_VERSION = 2

    /** Total number of links in the library. */
    fun count(): Int = categories.sumOf { it.second.size }

    /** Adds every link to the bookmark store (idempotent). */
    fun seedBookmarks() {
        val all = ArrayList<Bookmark>(count())
        categories.forEach { entry ->
            entry.second.forEach { tool -> all.add(Bookmark(tool.name, tool.url)) }
        }
        BookmarkStore.addAll(all)
    }
}
