"""Offline HTTP smoke test; does not establish live RANDOM.ORG connectivity."""
from __future__ import annotations
import http.server
import subprocess
import threading
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]

class Handler(http.server.BaseHTTPRequestHandler):
    def do_GET(self) -> None:
        if self.path != '/test-hex':
            self.send_error(404)
            return
        body = b'ba 98 76 54 32 10 fe dc 01 23 45 67 89 ab cd ef\n'
        self.send_response(200)
        self.send_header('Content-Type', 'text/plain')
        self.send_header('Content-Length', str(len(body)))
        self.end_headers()
        self.wfile.write(body)

    def log_message(self, fmt: str, *args: object) -> None:
        pass

server = http.server.ThreadingHTTPServer(('127.0.0.1', 0), Handler)
thread = threading.Thread(target=server.serve_forever, daemon=True)
thread.start()
url = f'http://127.0.0.1:{server.server_address[1]}/test-hex'
try:
    printer = subprocess.run(['java', '-cp', str(ROOT / 'build/sketches'), 'RandomHexPrinter', url],
                             text=True, capture_output=True, timeout=8, check=True)
    assert printer.stdout.strip() == 'ba 98 76 54 32 10 fe dc 01 23 45 67 89 ab cd ef', printer.stdout
    print('PASS: RandomHexPrinter fetched the test endpoint and printed its hex response.')
    streamer = subprocess.run(['java', '-cp', str(ROOT / 'build/sketches'), 'RawRandomHexStreamer', url, '2'],
                              text=True, capture_output=True, timeout=8, check=True)
    assert streamer.stdout.splitlines() == ['ba9876543210fedc0123456789abcdef'] * 2, streamer.stdout
    print('PASS: RawRandomHexStreamer fetched twice, removed whitespace, and exited in test mode.')
    print('NOTE: Test endpoint is local synthetic bytes; RANDOM.ORG was NOT contacted.')
finally:
    server.shutdown()
