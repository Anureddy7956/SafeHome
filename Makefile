# ------------------------------------------------------------------
# SafeHome - dev runner
#
#   make dev      -> start the app (Jetty) + a Cloudflare tunnel in ONE terminal.
#                    Prints a public https URL you can open on any device
#                    (phone, tablet, another laptop). Ctrl+C stops both.
#   make run      -> start only the app locally (http://localhost:9090/safehome)
#   make tunnel   -> start only the tunnel (app must already be running)
#   make build    -> build target/safehome.war
#   make clean    -> remove build output
#
# Options:
#   make dev PORT=9191                 use another port
#   make dev TUNNEL_TOKEN=eyJ...       use a NAMED Cloudflare tunnel (fixed
#                                      domain) instead of a random quick-tunnel URL
# ------------------------------------------------------------------

PORT         ?= 9090
CONTEXT      := /safehome
LOCAL_URL    := http://localhost:$(PORT)
LOG_DIR      := target/dev-logs
TUNNEL_TOKEN ?=

MVN          := mvn -q -Djetty.http.port=$(PORT)

.PHONY: dev run tunnel build clean check

check:
	@command -v mvn >/dev/null         || { echo "ERROR: mvn not found (sudo apt install maven)"; exit 1; }
	@command -v java >/dev/null        || { echo "ERROR: java not found"; exit 1; }
	@command -v cloudflared >/dev/null || { echo "ERROR: cloudflared not found - see https://developers.cloudflare.com/cloudflare-one/connections/connect-networks/downloads/"; exit 1; }
	@if ss -ltn 2>/dev/null | grep -q ":$(PORT) "; then \
		echo "ERROR: port $(PORT) is already in use. Try: make dev PORT=9191"; exit 1; fi

build:
	mvn -q package -DskipTests

run:
	$(MVN) jetty:run

tunnel:
ifeq ($(strip $(TUNNEL_TOKEN)),)
	cloudflared tunnel --no-autoupdate --url $(LOCAL_URL)
else
	cloudflared tunnel --no-autoupdate run --token $(TUNNEL_TOKEN)
endif

dev: check
	@mkdir -p $(LOG_DIR)
	@PORT=$(PORT) CONTEXT=$(CONTEXT) LOG_DIR=$(LOG_DIR) TUNNEL_TOKEN="$(TUNNEL_TOKEN)" \
		bash scripts/dev.sh

clean:
	mvn -q clean
