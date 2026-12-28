#!/usr/bin/env bash
# Posts a short build message. Does nothing when DISCORD_WEBHOOK_URL is not set.
#   notify-discord.sh <title> <details> [url]
set -euo pipefail
[ -n "${DISCORD_WEBHOOK_URL:-}" ] || exit 0
jq -n --arg title "$1" --arg details "$2" --arg url "${3:-}" \
  '{embeds: [{title: $title, description: ($details + (if $url != "" then "\n" + $url else "" end))}]}' |
  curl -sS --fail -X POST -H "Content-Type: application/json" -d @- "$DISCORD_WEBHOOK_URL"
