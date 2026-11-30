# GI Agent: Plugins and Skills

This guide describes the plugin and skill support available in the `port/armeabi-v7a-gi-agent` branch.

## 1. Connect a plugin (MCP server)

GI Agent uses the Model Context Protocol (MCP) for remote plugins. The Android client currently supports **Streamable HTTP** servers.

1. Open **Settings → Plugins & MCP servers**.
2. Tap **Add server**.
3. Enter a display name and the server's Streamable HTTP endpoint, for example `https://your-host.example/mcp`.
4. Add a bearer token in the token field, or configure extra HTTP headers if the server requires them.
5. Tap **Test**. A successful test discovers the tools exposed by that server.
6. Save and enable the server. Its tools appear in **Settings → Tools**.
7. Set each tool to **Ask** or **Auto**. New MCP tools default to **Ask**; keep that setting until you trust the server and understand the action each tool performs.

Some servers require OAuth. When the server advertises the supported OAuth flow, use **Sign in** in its server settings and complete the browser authorization.

### What can connect?

Any remote MCP service that implements the supported Streamable HTTP transport and exposes MCP tools can potentially connect. Examples of useful server categories include:

- GitHub: repositories, issues, pull requests and code operations.
- Files / cloud storage: search and read files from services that expose MCP.
- Web search and research: search, fetch and summarize sources.
- Databases: query approved database connections.
- Productivity: task, calendar and project-management services.

The exact operations depend on the MCP server you choose and its permissions. GI Agent does not bundle or endorse a specific third-party server.

**Not supported by this Android build:** launching arbitrary local MCP `stdio` processes directly inside the app. A local service must expose a reachable HTTP MCP endpoint (for example, through a separately managed bridge) before GI Agent can connect to it.

## 2. Import a skill

Open **Settings → Skills → Add skill**. Supported import methods:

- **Local file:** choose a standalone `SKILL.md` or a `.zip` archive using Android's file picker.
- **GitHub:** paste a repository link, a folder link, a direct file link, or `owner/repository`.
- **Direct URL:** paste a raw `SKILL.md` URL or a direct `.zip` URL.

A skill's `SKILL.md` must begin with YAML frontmatter containing a valid lowercase, hyphenated `name` and a non-empty `description`:

```markdown
---
name: example-skill
description: Explains how to complete a particular task.
---

# Instructions

Write the task instructions here.
```

For a ZIP containing one skill, put `SKILL.md` at the archive root or inside the top-level skill folder. A ZIP may also contain multiple skill folders, each with its own `SKILL.md`. Supporting text files can be included and referenced by relative path in the instructions.

Current import limits are 25 MiB compressed, 1 MiB per extracted file, 300 files per skill and 40 MiB total extracted content. Unsafe paths such as `../` are rejected. The app only installs skills with valid frontmatter.

After import, enable the skill in **Settings → Skills**. The assistant can load its instructions when a request matches the description, or use the `use_skill` tool to read the full instructions and supporting files. Skills are instructions, not executable plugins: they do not gain new capabilities unless they call tools already available to the assistant.

## 3. Security notes

- Treat third-party MCP servers and skills as untrusted.
- Use least-privilege tokens and only grant repository or service permissions the selected server needs.
- Keep new MCP tools on **Ask** until reviewed.
- Do not paste API keys into a skill file. Put credentials in the MCP server's token/header settings.
- A skill's instructions do not override the app's tool permissions or approval prompts.
