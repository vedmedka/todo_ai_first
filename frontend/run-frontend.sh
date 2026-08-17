#!/bin/sh

set -eu

mkdir -p /app/site

cat >/app/site/index.html <<EOF
<!doctype html>
<html lang="en">
  <head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>AI Todo App Baseline</title>
    <style>
      :root { color-scheme: light; font-family: Arial, sans-serif; }
      body { margin: 2rem; line-height: 1.5; }
      code { background: #f2f2f2; padding: 0.1rem 0.3rem; }
    </style>
  </head>
  <body>
    <h1>AI Todo App Baseline</h1>
    <p>Frontend placeholder for Sprint 0.</p>
    <ul>
      <li>AI provider: <code>${AI_PROVIDER:-mock}</code></li>
      <li>Backend base URL: <code>${BACKEND_BASE_URL:-http://backend:8080}</code></li>
      <li>Expected backend health: <code>${BACKEND_BASE_URL:-http://backend:8080}/actuator/health</code></li>
    </ul>
  </body>
</html>
EOF

echo "Starting frontend baseline on :${PORT:-4200}"
exec python -m http.server "${PORT:-4200}" --directory /app/site
