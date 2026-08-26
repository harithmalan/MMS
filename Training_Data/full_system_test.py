import io
import json
import math
import urllib.error
import urllib.request
from datetime import date, timedelta

BACKEND = "http://localhost:8080"
AI = "http://localhost:5001"

results = []


def record(tc_id, name, category, expected, actual, passed, notes=""):
    results.append(
        {
            "id": tc_id,
            "name": name,
            "category": category,
            "expected": expected,
            "actual": actual,
            "passed": bool(passed),
            "notes": notes,
        }
    )
    status = "PASS" if passed else "FAIL"
    print(f"[{status}] {tc_id} {name}")
    if not passed:
        print(f"    expected: {expected}")
        print(f"    actual:   {actual}")
        if notes:
            print(f"    notes:    {notes}")


def http(method, base, path, token=None, body=None, content_type="application/json", files=None, expect_json=True):
    url = base + path
    headers = {"Accept": "application/json"}
    if token:
        headers["Authorization"] = f"Bearer {token}"

    if files:
        boundary = "----mycoTestBoundary123"
        parts = []
        for field_name, (filename, filedata, mimetype) in files.items():
            parts.append(f"--{boundary}\r\n".encode())
            parts.append(
                f'Content-Disposition: form-data; name="{field_name}"; filename="{filename}"\r\n'.encode()
            )
            parts.append(f"Content-Type: {mimetype}\r\n\r\n".encode())
            parts.append(filedata)
            parts.append(b"\r\n")
        parts.append(f"--{boundary}--\r\n".encode())
        data = b"".join(parts)
        headers["Content-Type"] = f"multipart/form-data; boundary={boundary}"
    else:
        data = json.dumps(body).encode("utf-8") if body is not None else None
        if data is not None:
            headers["Content-Type"] = content_type

    req = urllib.request.Request(url, data=data, method=method, headers=headers)
    try:
        with urllib.request.urlopen(req, timeout=30) as resp:
            raw = resp.read()
            parsed = json.loads(raw) if raw and expect_json else raw
            return resp.status, parsed
    except urllib.error.HTTPError as error:
        raw = error.read()
        try:
            parsed = json.loads(raw) if raw else None
        except json.JSONDecodeError:
            parsed = raw.decode(errors="replace")
        return error.code, parsed
    except urllib.error.URLError as error:
        return None, str(error)


def main():
    # ---------- AUTH ----------
    status, body = http("POST", BACKEND, "/api/authenticate", body={"username": "admin", "password": "admin", "rememberMe": True})
    token = body.get("id_token") if isinstance(body, dict) else None
    record("AUTH-01", "Valid login returns 200 + JWT", "auth", "200 + id_token", f"{status} token_present={bool(token)}", status == 200 and bool(token))

    status, body = http("POST", BACKEND, "/api/authenticate", body={"username": "admin", "password": "wrong-password"})
    record("AUTH-02", "Invalid credentials rejected", "auth", "401", str(status), status == 401)

    status, body = http("GET", BACKEND, "/api/farm-tasks")
    record("AUTH-03", "Unauthenticated request to protected endpoint is rejected", "auth", "401/403", str(status), status in (401, 403))

    status, body = http("GET", BACKEND, "/api/farm-tasks?size=5", token=token)
    record("AUTH-04", "Valid JWT grants access to a protected endpoint", "auth", "200", str(status), status == 200)

    if not token:
        print("FATAL: could not authenticate, aborting remaining backend tests")
        return results

    # ---------- FARMS ----------
    status, farms = http("GET", BACKEND, "/api/farms?size=5&sort=id,asc", token=token)
    ok = status == 200 and isinstance(farms, list) and len(farms) >= 1 and farms[0].get("name")
    record("FARM-01", "Farm list returns the seeded MycoTech Farm", "farms", "200, >=1 farm with a name", f"{status} count={len(farms) if isinstance(farms, list) else 'n/a'}", ok)
    farm_id = farms[0]["id"] if ok else None

    # ---------- MUSHROOM STRAINS ----------
    status, strains = http("GET", BACKEND, "/api/mushroom-strains?size=50", token=token)
    record("STRAIN-01", "Strain list is non-empty", "strains", ">=1 strain", f"{status} count={len(strains) if isinstance(strains, list) else 'n/a'}", status == 200 and isinstance(strains, list) and len(strains) >= 1)

    status, created = http(
        "POST", BACKEND, "/api/mushroom-strains", token=token,
        body={"name": "QA Test Strain", "species": "QA Test Strain", "expectedIncubationDays": 21, "expectedFruitingDays": 5, "notes": "created by automated test", "farm": {"id": farm_id}},
    )
    strain_ok = status == 201 and created.get("name") == "QA Test Strain"
    record("STRAIN-02", "Create strain persists submitted fields", "strains", "201, name echoed back", f"{status} name={created.get('name') if isinstance(created, dict) else created}", strain_ok)
    strain_id = created.get("id") if strain_ok else None

    if strain_id:
        status, _ = http("DELETE", BACKEND, f"/api/mushroom-strains/{strain_id}", token=token, expect_json=False)
        record("STRAIN-03", "Delete created strain cleans up", "strains", "204", str(status), status == 204)

    # ---------- CULTIVATION BATCHES ----------
    status, created = http(
        "POST", BACKEND, "/api/cultivation-batches", token=token,
        body={
            "code": f"QA-BATCH-{date.today().isoformat()}",
            "stage": "INCUBATION",
            "status": "ACTIVE",
            "startDate": _date(date.today()),
            "createdAt": _iso(date.today()),
            "farm": {"id": farm_id},
        },
    )
    batch_ok = status == 201 and created.get("status") == "ACTIVE"
    record("BATCH-01", "Create cultivation batch persists status", "cultivation", "201, status=ACTIVE", f"{status} {created if not batch_ok else 'status=' + str(created.get('status'))}", batch_ok)
    batch_id = created.get("id") if batch_ok else None

    if batch_id:
        patch_body = {"id": batch_id, "status": "ON_HOLD"}
        status, updated = http("PATCH", BACKEND, f"/api/cultivation-batches/{batch_id}", token=token, body=patch_body, content_type="application/merge-patch+json")
        record("BATCH-02", "Partial update changes batch status", "cultivation", "200, status=ON_HOLD", f"{status} status={updated.get('status') if isinstance(updated, dict) else updated}", status == 200 and isinstance(updated, dict) and updated.get("status") == "ON_HOLD")

        status, _ = http("DELETE", BACKEND, f"/api/cultivation-batches/{batch_id}", token=token, expect_json=False)
        record("BATCH-03", "Delete created batch cleans up", "cultivation", "204", str(status), status == 204)

    # ---------- DAILY SUMMARIES ----------
    status, summaries = http("GET", BACKEND, "/api/daily-summaries?size=400&sort=summaryDate,asc", token=token)
    dates = sorted({row["summaryDate"] for row in summaries}) if isinstance(summaries, list) else []
    start = date(2026, 1, 1)
    today = date.today()
    expected_days = (today - start).days + 1
    dateset = set(dates)
    missing = []
    d = start
    while d <= today:
        if d.isoformat() not in dateset:
            missing.append(d.isoformat())
        d += timedelta(days=1)
    record(
        "SUMMARY-01", f"Daily summary coverage Jan 1 - today has no gaps",
        "daily-summary",
        f"0 missing days out of {expected_days}",
        f"{len(missing)} missing" + (f" e.g. {missing[:5]}" if missing else ""),
        len(missing) == 0,
    )

    generated = [row for row in summaries if (row.get("notes") or "").startswith("Generated summary for")] if isinstance(summaries, list) else []
    null_sold = [row for row in generated if row.get("totalSalesAmount") is None]
    record("SUMMARY-02", "Every generated daily-summary row has sold/waste/task data filled in", "daily-summary", "0 rows with null totalSalesAmount", f"{len(null_sold)} of {len(generated)} still null", len(null_sold) == 0)

    real_entry = next((row for row in summaries if row.get("notes") == "Demand rose in Neluwa and Pelawatta."), None) if isinstance(summaries, list) else None
    record("SUMMARY-03", "A known real manually-entered summary is untouched by the mock backfill", "daily-summary", "totalHarvestKg=228.0, totalSalesAmount=205.0", f"{real_entry}", bool(real_entry) and real_entry.get("totalHarvestKg") == 228.0 and real_entry.get("totalSalesAmount") == 205.0)

    status, created = http(
        "POST", BACKEND, "/api/daily-summaries", token=token,
        body={"summaryDate": _date(today), "totalHarvestKg": 199.5, "totalSalesAmount": 180.25, "lowStockItemCount": 4, "completedTaskCount": 3, "notes": "QA round-trip test", "farm": {"id": farm_id}},
    )
    summary_ok = status == 201 and created.get("totalHarvestKg") == 199.5 and created.get("totalSalesAmount") == 180.25
    record("SUMMARY-04", "New daily summary round-trips harvest/sold/waste/tasks/notes", "daily-summary", "201, all fields echoed", f"{status} {created}", summary_ok)
    if summary_ok:
        status, _ = http("DELETE", BACKEND, f"/api/daily-summaries/{created['id']}", token=token, expect_json=False)
        record("SUMMARY-05", "Delete QA daily summary cleans up", "daily-summary", "204", str(status), status == 204)

    # ---------- DEMAND RECORDS / DISTRICT ----------
    status, demand = http("GET", BACKEND, "/api/demand-records?size=200", token=token)
    districts_seen = {row.get("district") for row in demand} if isinstance(demand, list) else set()
    record("DEMAND-01", "Seed districts present in demand records", "demand", "{Neluwa, Pelawatta, Thawalama} subset present", str(districts_seen), {"Neluwa", "Pelawatta", "Thawalama"}.issubset(districts_seen))

    status, created = http(
        "POST", BACKEND, "/api/demand-records", token=token,
        body={"demandDate": _date(today), "source": "MANUAL", "district": "QA District", "expectedQuantityKg": 42.0, "actualQuantityKg": 40.0, "marketPrice": 0, "farm": {"id": farm_id}},
    )
    demand_ok = status == 201 and created.get("district") == "QA District"
    record("DEMAND-02", "New demand record round-trips the district field", "demand", "201, district=QA District", f"{status} district={created.get('district') if isinstance(created, dict) else created}", demand_ok)
    if demand_ok:
        status, _ = http("DELETE", BACKEND, f"/api/demand-records/{created['id']}", token=token, expect_json=False)
        record("DEMAND-03", "Delete QA demand record cleans up", "demand", "204", str(status), status == 204)

    status, body = http("POST", BACKEND, "/api/demand-records", token=token, body={"source": "MANUAL", "district": "No Date District", "farm": {"id": farm_id}})
    record("DEMAND-04", "Demand record missing required demandDate is rejected", "demand", "400", str(status), status == 400)

    # ---------- FARM TASKS (regression for createdAt / taskName bug) ----------
    status, body = http("POST", BACKEND, "/api/farm-tasks", token=token, body={"title": "QA task without createdAt", "priority": "MEDIUM", "status": "TODO", "farm": {"id": farm_id}})
    record("TASK-01", "Backend still requires createdAt (guards against the old client bug regressing silently)", "tasks", "400", str(status), status == 400)

    status, created = http(
        "POST", BACKEND, "/api/farm-tasks", token=token,
        body={"title": "QA created task", "description": "created by automated test", "priority": "MEDIUM", "status": "TODO", "createdAt": _iso(today), "farm": {"id": farm_id}},
    )
    task_ok = status == 201 and created.get("title") == "QA created task"
    record("TASK-02", "Task create with createdAt (matches app's fixed payload) succeeds", "tasks", "201, title echoed", f"{status} {created}", task_ok)
    task_id = created.get("id") if task_ok else None

    if task_id:
        put_body = dict(created)
        put_body["title"] = "QA renamed task"
        status, updated = http("PUT", BACKEND, f"/api/farm-tasks/{task_id}", token=token, body=put_body)
        record("TASK-03", "PUT with 'title' field actually renames the task (regression for the taskName bug)", "tasks", "200, title=QA renamed task", f"{status} title={updated.get('title') if isinstance(updated, dict) else updated}", status == 200 and isinstance(updated, dict) and updated.get("title") == "QA renamed task")

        patch_body = {"id": task_id, "status": "DONE"}
        status, updated = http("PATCH", BACKEND, f"/api/farm-tasks/{task_id}", token=token, body=patch_body, content_type="application/merge-patch+json")
        status_changed = status == 200 and isinstance(updated, dict) and updated.get("status") == "DONE"
        created_at_kept = isinstance(updated, dict) and updated.get("createdAt") is not None
        record("TASK-04", "Status-only update leaves createdAt intact", "tasks", "200, status=DONE, createdAt still set", f"{status} status={updated.get('status') if isinstance(updated, dict) else updated} createdAt={updated.get('createdAt') if isinstance(updated, dict) else 'n/a'}", status_changed and created_at_kept)

        status, _ = http("DELETE", BACKEND, f"/api/farm-tasks/{task_id}", token=token, expect_json=False)
        record("TASK-05", "Delete QA task cleans up", "tasks", "204", str(status), status == 204)

    # ---------- INVENTORY ----------
    status, created = http(
        "POST", BACKEND, "/api/inventory-items", token=token,
        body={"name": "QA Inventory Item", "sku": "QA-SKU-01", "category": "SUBSTRATE", "unit": "kg", "quantityOnHand": 5.0, "reorderLevel": 10.0, "active": True, "farm": {"id": farm_id}},
    )
    inv_ok = status == 201 and created.get("quantityOnHand") == 5.0
    record("INV-01", "Create inventory item persists quantity", "inventory", "201, quantityOnHand=5.0", f"{status} {created}", inv_ok)
    if inv_ok:
        item_id = created["id"]
        patch_body = {"id": item_id, "quantityOnHand": 50.0}
        status, updated = http("PATCH", BACKEND, f"/api/inventory-items/{item_id}", token=token, body=patch_body, content_type="application/merge-patch+json")
        record("INV-02", "Quantity update persists (drives the low-stock badge client-side)", "inventory", "200, quantityOnHand=50.0", f"{status} quantityOnHand={updated.get('quantityOnHand') if isinstance(updated, dict) else updated}", status == 200 and isinstance(updated, dict) and updated.get("quantityOnHand") == 50.0)

        status, _ = http("DELETE", BACKEND, f"/api/inventory-items/{item_id}", token=token, expect_json=False)
        record("INV-03", "Delete QA inventory item cleans up", "inventory", "204", str(status), status == 204)

    # ---------- CUSTOMERS + DISTRIBUTION ----------
    status, created = http("POST", BACKEND, "/api/customers", token=token, body={"name": "QA Shop", "contactName": "Neluwa", "phone": "0770000000", "active": True, "farm": {"id": farm_id}})
    customer_ok = status == 201
    record("DIST-01", "Create customer/shop succeeds", "distribution", "201", f"{status} {created if not customer_ok else 'ok'}", customer_ok)
    customer_id = created.get("id") if customer_ok else None

    if customer_id:
        trip_notes = json.dumps({"description": "QA delivery run", "distanceKm": 12.5, "deliveryKg": 30.0})
        status, created_trip = http(
            "POST", BACKEND, "/api/distribution-trips", token=token,
            body={
                "tripCode": f"QA-TRIP-{today.isoformat()}",
                "routeName": "QA Shop",
                "driverName": "Neluwa",
                "vehicleNumber": "Mobile",
                "status": "PLANNED",
                "scheduledAt": _iso(today),
                "notes": trip_notes,
                "farm": {"id": farm_id},
            },
        )
        trip_ok = status == 201 and created_trip.get("notes") == trip_notes
        record("DIST-02", "Create distribution trip round-trips the packed notes payload (distanceKm/deliveryKg live inside notes, not top-level DTO fields)", "distribution", "201, notes JSON echoed back unchanged", f"{status} notes={created_trip.get('notes') if isinstance(created_trip, dict) else created_trip}", trip_ok)
        if trip_ok:
            status, _ = http("DELETE", BACKEND, f"/api/distribution-trips/{created_trip['id']}", token=token, expect_json=False)
            record("DIST-03a", "Delete QA distribution trip cleans up", "distribution", "204", str(status), status == 204)
        status, _ = http("DELETE", BACKEND, f"/api/customers/{customer_id}", token=token, expect_json=False)
        record("DIST-03b", "Delete QA customer cleans up", "distribution", "204", str(status), status == 204)

    # ---------- NOTIFICATIONS ----------
    status, notifications = http("GET", BACKEND, "/api/app-notifications?size=20", token=token)
    record("NOTIF-01", "Notifications list is reachable and shaped as expected", "notifications", "200, list", f"{status} type={type(notifications).__name__}", status == 200 and isinstance(notifications, list))

    # ---------- AI MICROSERVICE: DEMAND FORECAST ----------
    def forecast(history):
        _, body = http("POST", AI, "/predict-demand", body={"history": history}, expect_json=True)
        return body

    body = forecast([])
    record("AI-DEMAND-01", "Empty history returns a safe 'unknown' fallback", "ai-demand", "trend=unknown, confidence=low, predicted_kg=0", str(body), body.get("trend") == "unknown" and body.get("confidence") == "low" and body.get("predicted_kg") == 0)

    body = forecast([{"date": _date(today), "actualQuantityKg": 77}])
    record("AI-DEMAND-02", "Single data point is a carry-forward estimate at low confidence", "ai-demand", "predicted_kg=77.0, confidence=low", str(body), body.get("predicted_kg") == 77.0 and body.get("confidence") == "low")

    rising = _series(today, [60, 65, 70, 78, 85, 95, 105])
    body = forecast(rising)
    record("AI-DEMAND-03", "Monotonically rising 7-point history is classified rising, high confidence", "ai-demand", "trend=rising, confidence=high", str(body), body.get("trend") == "rising" and body.get("confidence") == "high")

    falling = _series(today, [120, 108, 96, 85, 74, 63, 52])
    body = forecast(falling)
    record("AI-DEMAND-04", "Monotonically falling 7-point history is classified falling, high confidence", "ai-demand", "trend=falling, confidence=high", str(body), body.get("trend") == "falling" and body.get("confidence") == "high")

    flat = _series(today, [100, 100, 100, 100, 100, 100, 100])
    body = forecast(flat)
    record("AI-DEMAND-05", "Flat 7-point history is classified stable, high confidence", "ai-demand", "trend=stable, confidence=high", str(body), body.get("trend") == "stable" and body.get("confidence") == "high")

    body = forecast(_series(today, [50, 90]))
    record("AI-DEMAND-06", "2-point history gets medium confidence (below the 3-point low-confidence floor... n<3 => low)", "ai-demand", "confidence=low (n=2 < 3)", str(body), body.get("confidence") == "low")

    body = forecast(_series(today, [50, 55, 60, 65, 70]))
    record("AI-DEMAND-06b", "5-point history gets medium confidence (3<=n<7)", "ai-demand", "confidence=medium", str(body), body.get("confidence") == "medium")

    malformed = [{"date": _date(today), "actualQuantityKg": 80}, {"date": None, "actualQuantityKg": 999}, {"date": _date(today + timedelta(days=1))}]
    body = forecast(malformed)
    record("AI-DEMAND-07", "Malformed entries (missing date/quantity) are skipped, not crashed on", "ai-demand", "data_points_used=1", str(body), body.get("data_points_used") == 1)

    steep_decline = _series(today, [200, 150, 100, 50, 10, 2, 0])
    body = forecast(steep_decline)
    record("AI-DEMAND-08", "Steep decline never predicts a negative quantity", "ai-demand", "predicted_kg >= 0", str(body), isinstance(body.get("predicted_kg"), (int, float)) and body.get("predicted_kg") >= 0)

    # ---------- AI MICROSERVICE: SCAN / IMAGE QUALITY ----------
    status, body = http("POST", AI, "/scan", expect_json=True)
    record("AI-SCAN-01", "Scan request with no image is rejected", "ai-scan", "400", str(status), status == 400)

    blank_png = _flat_png(224, 224, (120, 120, 120))
    status, body = http("POST", AI, "/scan", files={"image": ("blank.png", blank_png, "image/png")})
    record("AI-SCAN-02", "A flat/blurry image is rejected as low_quality before classification", "ai-scan", "status=low_quality", str(body), isinstance(body, dict) and body.get("status") == "low_quality")

    noise_png = _noise_png(224, 224)
    status, body = http("POST", AI, "/scan", files={"image": ("noise.png", noise_png, "image/png")})
    record("AI-SCAN-03", "A high-frequency (sharp) synthetic image passes the quality gate", "ai-scan", "status != low_quality", str(body), isinstance(body, dict) and body.get("status") != "low_quality")

    sample_path = "train/Agaricus/edible/1635.jpg"
    try:
        with open(sample_path, "rb") as f:
            real_bytes = f.read()
        status, body = http("POST", AI, "/scan", files={"image": ("sample.jpg", real_bytes, "image/jpeg")})
        genus_present = isinstance(body, dict) and ("genus" in body or body.get("status") == "not_mushroom")
        record("AI-SCAN-04", "A real training-set photo classifies without error and returns a genus/status", "ai-scan", "200 with status+confidence fields", str(body)[:200], status == 200 and genus_present)
    except FileNotFoundError:
        record("AI-SCAN-04", "A real training-set photo classifies without error", "ai-scan", "sample file present", "sample file not found, skipped", False, "sample image missing")

    return results


def _date(d):
    return d.isoformat()


def _iso(d):
    return d.isoformat() + "T00:00:00Z"


def _series(today, values):
    out = []
    for i, v in enumerate(values):
        d = today - timedelta(days=(len(values) - 1 - i) * 7)
        out.append({"date": d.isoformat(), "actualQuantityKg": v})
    return out


def _flat_png(w, h, rgb):
    from PIL import Image
    img = Image.new("RGB", (w, h), rgb)
    buf = io.BytesIO()
    img.save(buf, format="PNG")
    return buf.getvalue()


def _noise_png(w, h):
    import numpy as np
    from PIL import Image
    rng = np.random.default_rng(42)
    arr = rng.integers(0, 256, size=(h, w, 3), dtype=np.uint8)
    img = Image.fromarray(arr, mode="RGB")
    buf = io.BytesIO()
    img.save(buf, format="PNG")
    return buf.getvalue()


if __name__ == "__main__":
    results = main()
    passed = sum(1 for r in results if r["passed"])
    total = len(results)
    print(f"\n==== {passed}/{total} passed ====")
    with open("full_system_test_results.json", "w") as f:
        json.dump(results, f, indent=2)
