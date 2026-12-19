#!/usr/bin/env python3
"""Layanan notifikasi tiruan untuk pengujian lokal (hanya library standar Python).

  python3 mock-notification/server.py        # http://localhost:9090

  GET /notifications/EVT-42  -> 200 {"eventId":"EVT-42","status":"QUEUED"}
  GET /notifications/EVT-43  -> 200 {"eventId":"EVT-43"}          (tanpa field status)
  GET /notifications/EVT-44  -> 200 {"eventId":"EVT-44","status":"SENT"}
  lainnya                    -> 404
"""
import json
from http.server import BaseHTTPRequestHandler, HTTPServer

RESPONSES = {
    "EVT-42": {"eventId": "EVT-42", "status": "QUEUED"},
    "EVT-43": {"eventId": "EVT-43"},
    "EVT-44": {"eventId": "EVT-44", "status": "SENT"},
}
PREFIX = "/notifications/"


class Handler(BaseHTTPRequestHandler):
    def _send(self, code, body):
        payload = json.dumps(body).encode()
        self.send_response(code)
        self.send_header("Content-Type", "application/json")
        self.send_header("Content-Length", str(len(payload)))
        self.end_headers()
        self.wfile.write(payload)

    def do_GET(self):
        if self.path.startswith(PREFIX):
            body = RESPONSES.get(self.path[len(PREFIX):])
            if body is not None:
                return self._send(200, body)
        self._send(404, {"error": "not found"})


if __name__ == "__main__":
    print("Mock notification service di http://localhost:9090")
    HTTPServer(("0.0.0.0", 9090), Handler).serve_forever()
