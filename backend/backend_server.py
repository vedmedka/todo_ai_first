import json
import os
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer


AI_PROVIDER = os.environ.get("AI_PROVIDER", "mock")
DB_HOST = os.environ.get("DB_HOST", "postgres")
DB_PORT = os.environ.get("DB_PORT", "5432")
POSTGRES_DB = os.environ.get("POSTGRES_DB", "todo")
POSTGRES_USER = os.environ.get("POSTGRES_USER", "todo")
PORT = int(os.environ.get("PORT", "8080"))


class Handler(BaseHTTPRequestHandler):
    def _write_json(self, payload, status=200):
        body = json.dumps(payload).encode("utf-8")
        self.send_response(status)
        self.send_header("Content-Type", "application/json")
        self.send_header("Content-Length", str(len(body)))
        self.end_headers()
        self.wfile.write(body)

    def do_GET(self):
        if self.path == "/actuator/health":
            self._write_json({"status": "UP", "aiProvider": AI_PROVIDER})
            return

        if self.path == "/api/ai/provider":
            self._write_json(
                {
                    "provider": AI_PROVIDER,
                    "database": {
                        "host": DB_HOST,
                        "port": DB_PORT,
                        "name": POSTGRES_DB,
                        "user": POSTGRES_USER,
                    },
                }
            )
            return

        self._write_json(
            {
                "name": "todo-backend-baseline",
                "message": "Sprint 0 container placeholder",
                "health": "/actuator/health",
            }
        )

    def log_message(self, format, *args):
        return


ThreadingHTTPServer(("0.0.0.0", PORT), Handler).serve_forever()
