"""
Clear Discord application slash commands for this app.

Keeps the Activity Primary Entry Point command (type 4, usually `/launch`) so
Discord can still launch the Activity. Deletes every other global command.

Usage:
  From repo with env loaded (prod example):
    set -a && . ../scripts/.env && . ../scripts/src/.env && set +a
    python scripts/deletecommands.py

Optional:
  DISCORD_GUILD_ID=...     also clears guild-scoped commands (except entry point)
  DELETE_ENTRY_POINT=1     also delete the Activity `/launch` entry point

Note: Activity OAuth still needs the `applications.commands` scope for User
Install / morning DMs. Clearing command definitions does not remove that scope.
"""

from __future__ import annotations

import os
import sys
import time

import requests
from dotenv import find_dotenv, load_dotenv

load_dotenv(find_dotenv(usecwd=True))
load_dotenv(os.path.join(os.path.dirname(__file__), "..", "..", "scripts", ".env"))
load_dotenv(os.path.join(os.path.dirname(__file__), "..", "..", "scripts", "src", ".env"))
load_dotenv(os.path.join(os.path.dirname(__file__), "..", ".env"), override=False)

APP_ID = os.getenv("VITE_DISCORD_CLIENT_ID") or os.getenv("DISCORD_CLIENT_ID")
BOT_TOKEN = os.getenv("BOT_TOKEN") or os.getenv("BOT_ACCESS_KEY")
GUILD_ID = os.getenv("DISCORD_GUILD_ID")
DELETE_ENTRY_POINT = os.getenv("DELETE_ENTRY_POINT", "").strip() in ("1", "true", "yes")

# Discord application command type for Activity Primary Entry Point.
ENTRY_POINT_TYPE = 4


def _headers():
    return {"Authorization": f"Bot {BOT_TOKEN}"}


def _request(method, url, **kwargs):
    """HTTP helper that waits out Discord 429 responses."""
    while True:
        r = requests.request(method, url, headers=_headers(), timeout=30, **kwargs)
        if r.status_code != 429:
            return r
        wait = float(r.json().get("retry_after", 2)) + 0.25
        print(f"rate limited; sleeping {wait:.2f}s")
        time.sleep(wait)


def list_commands(url: str):
    r = _request("GET", url)
    r.raise_for_status()
    data = r.json()
    if not isinstance(data, list):
        raise SystemExit(f"Unexpected list response: {data}")
    return data


def clear_commands(url: str, label: str):
    existing = list_commands(url)
    print(f"{label}: {len(existing)} command(s) before clear")
    for cmd in existing:
        print(f"  - /{cmd.get('name')} type={cmd.get('type')} ({cmd.get('id')})")

    for cmd in existing:
        if cmd.get("type") == ENTRY_POINT_TYPE and not DELETE_ENTRY_POINT:
            print(f"keeping Activity entry point /{cmd.get('name')}")
            continue
        cid = cmd["id"]
        name = cmd.get("name")
        r = _request("DELETE", f"{url}/{cid}")
        if r.status_code not in (200, 204):
            raise SystemExit(f"Delete /{name} failed ({r.status_code}): {r.text}")
        print(f"deleted /{name}")
        time.sleep(1.0)

    remaining = list_commands(url)
    print(f"{label}: {len(remaining)} command(s) after clear")
    for cmd in remaining:
        print(f"  - /{cmd.get('name')} type={cmd.get('type')} ({cmd.get('id')})")


def main():
    if not APP_ID:
        raise SystemExit("Set VITE_DISCORD_CLIENT_ID (application / client id)")
    if not BOT_TOKEN:
        raise SystemExit("Set BOT_TOKEN or BOT_ACCESS_KEY")

    print(f"Application id: {APP_ID}")
    global_url = f"https://discord.com/api/v10/applications/{APP_ID}/commands"
    clear_commands(global_url, "Global")

    if GUILD_ID:
        guild_url = (
            f"https://discord.com/api/v10/applications/{APP_ID}"
            f"/guilds/{GUILD_ID}/commands"
        )
        clear_commands(guild_url, f"Guild {GUILD_ID}")
    else:
        print("No DISCORD_GUILD_ID set; skipped guild-scoped command clear.")

    return 0


if __name__ == "__main__":
    sys.exit(main())
