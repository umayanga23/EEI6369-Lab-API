"""Exercise the built API container against the disposable CI PostgreSQL database."""

import json
import time
from datetime import datetime, timedelta
from urllib.error import HTTPError, URLError
from urllib.request import Request, urlopen

BASE_URL = "http://127.0.0.1:8080"


def request(method, path, payload=None):
    data = None if payload is None else json.dumps(payload).encode()
    headers = {} if payload is None else {"Content-Type": "application/json"}
    req = Request(BASE_URL + path, data=data, headers=headers, method=method)
    try:
        response = urlopen(req, timeout=5)
    except HTTPError as error:
        response = error
    with response:
        body = response.read()
        return response.status, response.headers, json.loads(body) if body else None


def check(condition, message):
    if not condition:
        raise RuntimeError(message)


def main():
    deadline = time.monotonic() + 90
    while True:
        try:
            status, _, health = request("GET", "/actuator/health")
            if status == 200 and health.get("status") == "UP":
                check(health["components"]["db"]["status"] == "UP", "Database is unhealthy")
                break
        except (URLError, TimeoutError, ConnectionError):
            pass
        if time.monotonic() >= deadline:
            raise RuntimeError("API did not become healthy within 90 seconds")
        time.sleep(2)

    original = {"title": "CI record", "description": "PostgreSQL smoke test"}
    status, headers, created = request("POST", "/api/records", original)
    check(status == 201, f"Create returned {status}: {created}")
    record_path = f"/api/records/{created['id']}"
    check(headers.get("Location", "").endswith(record_path), "Incorrect create Location")
    check(created["title"] == original["title"] and created.get("createdAt"), "Invalid create JSON")

    status, _, record = request("GET", record_path)
    check(status == 200 and record.get("id") == created["id"]
          and all(record.get(field) == value for field, value in original.items()),
          f"Created record did not persist: {status}, {record}")
    # PostgreSQL stores timestamps at microsecond precision; Instant can include nanoseconds.
    created_at = datetime.fromisoformat(created["createdAt"])
    stored_at = datetime.fromisoformat(record["createdAt"])
    check(abs(stored_at - created_at) <= timedelta(microseconds=1), "Creation time did not persist")
    status, _, records = request("GET", "/api/records")
    check(status == 200 and any(item["id"] == created["id"] for item in records), "List omitted record")

    updated = {"title": "Updated CI record", "description": "Updated description"}
    status, _, record = request("PUT", record_path, updated)
    check(status == 200 and record["title"] == updated["title"], "Update failed")
    status, _, record = request("GET", record_path)
    check(status == 200 and record["description"] == updated["description"], "Update did not persist")

    status, _, error = request("POST", "/api/records", {"title": " ", "description": "Invalid"})
    check(status == 400 and error.get("status") == 400, "Validation did not return a 400 problem")

    status, _, body = request("DELETE", record_path)
    check(status == 204 and body is None, "Delete failed")
    status, _, error = request("GET", record_path)
    check(status == 404 and error.get("status") == 404, "Deleted record did not return a 404 problem")
    print("PASS: database health, JSON serialization, CRUD persistence, validation, and 404 handling")


if __name__ == "__main__":
    main()
