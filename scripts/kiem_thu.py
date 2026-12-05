"""Chạy các request của collection TH1 và lưu kết quả HTTP thực tế."""
import json, re, csv, sys
from pathlib import Path
from datetime import datetime
from urllib.request import Request, urlopen
from urllib.error import HTTPError, URLError

root = Path(__file__).resolve().parent.parent
collection = json.loads((root / "postman/TH1.postman_collection.json").read_text(encoding="utf-8"))
variables = {v["key"]: v["value"] for v in collection["variable"]}
results = []
for item in collection["item"]:
    req = item["request"]
    url = req["url"]
    for key, value in variables.items():
        url = url.replace("{{" + key + "}}", str(value))
    scripts = " ".join(line for event in item.get("event", []) if event["listen"] == "test" for line in event["script"]["exec"])
    expected = int(re.search(r"status\((\d+)\)", scripts).group(1))
    body = req.get("body", {}).get("raw")
    headers = {h["key"]: h["value"] for h in req.get("header", [])}
    status, response = None, ""
    if "{{id}}" in req["url"] and not variables["id"]:
        response = "Bỏ qua: chưa lấy được ID vận động viên."
    else:
        try:
            with urlopen(Request(url, data=body.encode("utf-8") if body else None, headers=headers, method=req["method"]), timeout=10) as res:
                status, response = res.status, res.read().decode("utf-8", errors="replace")
        except HTTPError as ex:
            status, response = ex.code, ex.read().decode("utf-8", errors="replace")
        except (URLError, TimeoutError, OSError) as ex:
            response = str(ex)
    if item["name"].startswith("04 ") and status == 201:
        try: variables["id"] = str(json.loads(response)["id"])
        except (ValueError, KeyError, TypeError): pass
    result = {"test": item["name"], "method": req["method"], "url": url, "expected": expected, "actual": status, "result": "PASS" if status == expected else "FAIL", "response": response}
    results.append(result)
    print(f"{result['test']}: expected={expected}, actual={status}, {result['result']}")
    if status is None and len(results) == 1:
        print("Không kết nối được service. Hãy chạy mvn spring-boot:run trước.")
        break
out = root / "docs/Minh_chung"
out.mkdir(parents=True, exist_ok=True)
(out / "ket_qua_HTTP.json").write_text(json.dumps({"time": datetime.now().astimezone().isoformat(), "results": results}, ensure_ascii=False, indent=2), encoding="utf-8")
with (out / "bang_kiem_thu.csv").open("w", encoding="utf-8-sig", newline="") as f:
    writer = csv.DictWriter(f, fieldnames=["test", "method", "url", "expected", "actual", "result"], extrasaction="ignore")
    writer.writeheader(); writer.writerows(results)
passed = sum(r["result"] == "PASS" for r in results)
print(f"Kết quả: {passed}/{len(collection['item'])}. Tệp lưu tại {out}")
sys.exit(0 if passed == len(collection["item"]) else 1)
