# GI Agent: Browser search and downloads on Android

The GI Agent port already contains the building blocks for browser and file tasks. This is not a separate Chrome remote-debugging/CDP integration: the agent combines its web tools with Android Accessibility phone control, Termux shell access, and the file tools.

## What is already implemented

| Tool | Capability |
|---|---|
| `web_search` | Search the web and return result titles, URLs and snippets. The default backend is DuckDuckGo HTML; SearXNG, Brave API and custom JSON search APIs are configurable. |
| `read_webpage` | Fetch and extract readable page text. It is not a full JavaScript browser. |
| `phone_screen` | Read the current phone screen through Android Accessibility. |
| `phone_action` | Open apps, tap, type, scroll, swipe and navigate Chrome or another installed app. |
| `run_command` | Run shell commands in the selected shell mode, including Termux when enabled. |
| `list_files`, `send_files` | Find files on the phone and attach/show them in the chat when the file scope allows access. |

## Search with Google in Chrome

The built-in `web_search` tool does not use Google by default. It uses DuckDuckGo unless another configured backend is selected. If the user specifically asks for Google, the agent can use `phone_action` to open Chrome, navigate to `https://www.google.com`, enter the query and inspect the results using `phone_screen`.

Phone control requires the user to enable GI Agent's Accessibility service in Android Settings. `phone_action` is Ask-by-default; the user approves the actions before they run.

## Download a file

There are two existing paths:

1. **Chrome download:** ask the agent to use Chrome, open the selected download page and tap its Download link. Chrome manages the download. The user may need to approve Android's download prompt.
2. **Direct HTTP download through Termux:** enable Termux as the shell mode and grant Termux storage access. After `termux-setup-storage` has been run in Termux, the agent can use a command such as:

   ```sh
   mkdir -p ~/storage/downloads
   wget -c -O ~/storage/downloads/model.glb 'https://example.org/model.glb'
   ```

   Replace the example URL and filename with the verified download. Do not run an unknown executable or install an APK merely because a search result recommends it.

To let the app list or send files from the phone's Download folder, set its file scope to shared storage and grant the requested Android file access permission. The app's `list_files` and `send_files` tools then use the shared-storage scope. The app does not silently bypass Android permissions.

## Example requests

- "Open Chrome, search Google for a free Three.js character model in GLB format, compare the results and show me the source links. Don't download until I choose one."
- "Download this verified GLB URL to my Downloads folder using Termux, then show me the saved file."
- "Find the file I just downloaded and attach it in this chat."

## Important limits

- Accessibility automation interacts with the visible Android UI; Chrome must be installed and the user must enable the Accessibility service.
- Search results and downloaded files are untrusted. Check the domain, license, file type and file size before opening or using them.
- A login, CAPTCHA, permission dialog or other protected step may require the user to take over.
- A web page fetched by `read_webpage` may not expose content rendered only by JavaScript. Use Chrome phone control for interactive pages.
- Termux and shared-storage access are optional and require their own setup and permissions.
- The current implementation has no dedicated browser CDP session or cookie-aware background download API. Chrome UI downloads and direct Termux HTTP downloads are supported through the existing tools.

