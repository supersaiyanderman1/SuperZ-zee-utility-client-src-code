#!/usr/bin/env python3
"""Post the newest SuperZ GitHub release to a Discord webhook.

Used by .github/workflows/discord-release.yml on:
  - release published (automatic)
  - workflow_dispatch (the "Run workflow" button in GitHub Actions)

Configuration (environment variables):
  GITHUB_REPOSITORY   owner/repo (set automatically in GitHub Actions)
  DISCORD_WEBHOOK_URL Discord webhook URL (required, store as a repo secret)
  DISCORD_INVITE      Optional invite link included in the embed
  GITHUB_TOKEN        Optional, avoids GitHub API rate limits

Run with --dry-run to print the payload without posting to Discord.
"""

import json
import os
import sys
import urllib.request

REPO = os.environ.get("GITHUB_REPOSITORY", "supersaiyanderman1/SuperZ-zee-utility-client-src-code")
WEBHOOK = os.environ.get("DISCORD_WEBHOOK_URL", "")
INVITE = os.environ.get("DISCORD_INVITE", "https://discord.gg/PEYMHKbZVV")
TOKEN = os.environ.get("GITHUB_TOKEN", "")
DRY_RUN = "--dry-run" in sys.argv


def latest_release():
    url = f"https://api.github.com/repos/{REPO}/releases/latest"
    headers = {
        "User-Agent": "SuperZ-release-announcer/1.0",
        "Accept": "application/vnd.github+json",
    }
    if TOKEN:
        headers["Authorization"] = f"Bearer {TOKEN}"
    request = urllib.request.Request(url, headers=headers)
    with urllib.request.urlopen(request, timeout=20) as response:
        return json.load(response)


def build_payload(release):
    tag = release.get("tag_name", "unknown")
    name = release.get("name") or tag
    release_url = release.get("html_url", f"https://github.com/{REPO}/releases")
    body = (release.get("body") or "").strip()
    if len(body) > 900:
        body = body[:900] + "…"

    fields = []
    assets = release.get("assets") or []
    jar_links = "\n".join(
        f"[{asset['name']}]({asset['browser_download_url']})"
        for asset in assets[:5]
    )
    if jar_links:
        fields.append({"name": "Download", "value": jar_links, "inline": False})
    fields.append({
        "name": "Source",
        "value": f"[View repository](https://github.com/{REPO})",
        "inline": True,
    })
    if INVITE:
        fields.append({
            "name": "Discord",
            "value": f"[Join the server]({INVITE})",
            "inline": True,
        })

    embed = {
        "title": f"SuperZ new release — {tag}",
        "url": release_url,
        "description": body or "A new SuperZ build just dropped.",
        "color": 0xFF6A00,
        "fields": fields,
        "footer": {"text": "SuperZ release announcer"},
        "timestamp": release.get("published_at"),
    }
    return {"content": "🔥 **New SuperZ release!**", "embeds": [embed]}


def main():
    release = latest_release()
    payload = build_payload(release)

    if DRY_RUN:
        print(json.dumps(payload, indent=2, ensure_ascii=False))
        print(f"\nLatest release: {release.get('tag_name')} — {release.get('html_url')}")
        return

    if not WEBHOOK:
        print("DISCORD_WEBHOOK_URL is not configured; skipping Discord post.")
        return

    request = urllib.request.Request(
        WEBHOOK,
        data=json.dumps(payload, ensure_ascii=False).encode("utf-8"),
        headers={"Content-Type": "application/json", "User-Agent": "SuperZ-release-announcer/1.0"},
        method="POST",
    )
    with urllib.request.urlopen(request, timeout=20) as response:
        print(f"Posted {release.get('tag_name')} to Discord (HTTP {response.status}).")


if __name__ == "__main__":
    main()
