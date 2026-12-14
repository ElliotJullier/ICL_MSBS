#!/usr/bin/env python3
"""
MSBS Unified Systems Engineering Updater & Health Auditor (tools/se_update.py)

One-command automation script that keeps the lightweight SE framework consistent,
auditable, and readable without manual busywork:
  1. Audits Requirements & Verification Matrix (RVM) + SHA-256 suspect links.
  2. Audits PBS hierarchy & verifies SUB-<CODE>-### IDs match PBS_Register.csv.
  3. Audits Function -> Physical PBS allocation from PBS_and_Architecture_Template.md.
  4. Cross-checks Interface_Register.csv against N2_Interface_Matrix_Template.csv.
  5. Audits Safety Hazard -> SAF-### coverage and TPM -> SYS-### links.
  6. Generates unified root report: SE_Health_Report.md.
  7. Automatically exports all Markdown docs (including SE_Health_Report.md)
     to styled Microsoft Word (.docx) copies and prunes stale .docx files.

Usage (from Systems_Engineering/ directory):
  python tools/se_update.py                  # Full audit + report + Word export
  python tools/se_update.py --update-hashes  # Refresh Content_Hash (keeps suspect flags)
  python tools/se_update.py --accept-links   # Refresh Content_Hash AND sync parent hashes
  python tools/se_update.py --no-docx        # Audit & report only (skip Word export)
  python tools/se_update.py --docx-out PATH  # Override Word export directory
"""

from __future__ import annotations

import argparse
import csv
import hashlib
import re
import sys
from collections import defaultdict
from datetime import datetime
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
RVM_PATH = ROOT / "04_Requirements_and_RVM" / "Requirements_and_Verification_Matrix.csv"
PBS_PATH = ROOT / "03_PBS_and_Architecture" / "PBS_Register.csv"
PBS_ARCH_PATH = ROOT / "03_PBS_and_Architecture" / "PBS_and_Architecture_Template.md"
IF_PATH = ROOT / "05_Interfaces" / "Interface_Register.csv"
N2_PATH = ROOT / "05_Interfaces" / "N2_Interface_Matrix_Template.csv"
DEC_PATH = ROOT / "06_Decisions_and_Trades" / "Engineering_Decision_Log.csv"
SAF_PATH = ROOT / "07_Risks_and_Safety" / "Safety_and_Fault_Management_Template.csv"
TPM_PATH = ROOT / "01_SEMP" / "TPM_Tracker_Template.csv"
REPORT_PATH = ROOT / "SE_Health_Report.md"

DEFAULT_ONEDRIVE_WORD_OUT = Path(
    r"c:\Users\'ej221'\OneDrive - Imperial College London\PhD\21 Design and Procurement\21-0 Systems Engineering\Word_Copies"
)


def read_csv(path: Path) -> tuple[list[str], list[dict[str, str]]]:
    if not path.exists():
        return [], []
    with path.open("r", encoding="utf-8-sig", newline="") as f:
        reader = csv.DictReader(f)
        return list(reader.fieldnames or []), list(reader)


def write_csv(path: Path, fieldnames: list[str], rows: list[dict[str, str]]) -> None:
    with path.open("w", encoding="utf-8", newline="") as f:
        writer = csv.DictWriter(f, fieldnames=fieldnames)
        writer.writeheader()
        writer.writerows(rows)


def split_ids(raw: str) -> list[str]:
    if not raw:
        return []
    parts = [p.strip() for p in raw.replace(";", ",").split(",")]
    return [p for p in parts if p and p.upper() not in {"N/A", "NONE", "-"}]


def compute_req_hash(row: dict[str, str]) -> str:
    payload = "|".join(
        [
            row.get("Requirement_Statement", "").strip(),
            row.get("Threshold", "").strip(),
            row.get("Goal", "").strip(),
            row.get("Unit", "").strip(),
        ]
    )
    return hashlib.sha256(payload.encode("utf-8")).hexdigest()[:8]


def parse_hash_map(raw: str) -> dict[str, str]:
    result: dict[str, str] = {}
    for item in split_ids(raw):
        if ":" in item:
            k, v = item.split(":", 1)
            result[k.strip()] = v.strip()
    return result


def format_hash_map(mapping: dict[str, str]) -> str:
    return "; ".join(f"{k}:{v}" for k, v in sorted(mapping.items()))


def extract_pbs_prefix(header_label: str) -> str:
    label = header_label.strip()
    if label.upper().startswith("EXT"):
        return "EXT"
    m = re.match(r"^(PBS-\d+(?:\.\d+)?)", label)
    return m.group(1) if m else label


def parse_function_allocation_table(md_path: Path) -> list[tuple[str, str, list[str]]]:
    """Parse | `F-01` | Function | `PBS-05` (+ `PBS-06`) | ... | rows from PBS_and_Architecture_Template.md."""
    if not md_path.exists():
        return []
    results: list[tuple[str, str, list[str]]] = []
    for line in md_path.read_text(encoding="utf-8-sig").splitlines():
        s = line.strip()
        if not s.startswith("|"):
            continue
        cells = [c.strip() for c in s.strip("|").split("|")]
        if len(cells) < 3:
            continue
        fid = cells[0].strip("` ")
        if not re.fullmatch(r"F-\d+", fid):
            continue
        fname = cells[1]
        pbs_refs = sorted(set(re.findall(r"PBS-\d+(?:\.\d+)?", cells[2])))
        results.append((fid, fname, pbs_refs))
    return results


def parse_n2_matrix(n2_path: Path) -> list[tuple[str, str, str]]:
    """Return list of non-empty off-diagonal (source_pbs, target_pbs, description) tuples."""
    if not n2_path.exists():
        return []
    interactions: list[tuple[str, str, str]] = []
    with n2_path.open("r", encoding="utf-8-sig", newline="") as f:
        rows = list(csv.reader(f))
    if len(rows) < 2:
        return []
    col_ids = [extract_pbs_prefix(c) for c in rows[0][1:]]
    for row in rows[1:]:
        if not row:
            continue
        src = extract_pbs_prefix(row[0])
        for idx, cell in enumerate(row[1:]):
            if idx >= len(col_ids):
                break
            tgt = col_ids[idx]
            val = cell.strip()
            if src == tgt or not val:
                continue
            interactions.append((src, tgt, val))
    return interactions


def resolve_docx_out(override: Path | None) -> Path:
    if override:
        return override
    if DEFAULT_ONEDRIVE_WORD_OUT.parent.exists():
        return DEFAULT_ONEDRIVE_WORD_OUT
    return ROOT / "docx_exports"


def main() -> int:
    parser = argparse.ArgumentParser(description="Unified MSBS SE Auditor, Report Generator & Word Exporter.")
    parser.add_argument("--update-hashes", action="store_true", help="Refresh Content_Hash in RVM CSV.")
    parser.add_argument("--accept-links", action="store_true", help="Refresh Content_Hash AND sync Parent_Hashes_At_Link.")
    parser.add_argument("--no-docx", action="store_true", help="Skip exporting Markdown files to Word (.docx).")
    parser.add_argument("--docx-out", type=Path, default=None, help="Custom output folder for Word (.docx) exports.")
    args = parser.parse_args()

    # Load all registers
    rvm_fields, rvm_rows = read_csv(RVM_PATH)
    if not rvm_fields:
        print(f"ERROR: Could not read {RVM_PATH}", file=sys.stderr)
        return 1

    _, pbs_rows = read_csv(PBS_PATH)
    _, if_rows = read_csv(IF_PATH)
    _, dec_rows = read_csv(DEC_PATH)
    _, saf_rows = read_csv(SAF_PATH)
    _, tpm_rows = read_csv(TPM_PATH)

    # Buckets by domain
    errors: dict[str, list[str]] = defaultdict(list)
    warnings: dict[str, list[str]] = defaultdict(list)
    suspect_links: list[str] = []

    # ------------------------------------------------------------------
    # 1. PBS & Subsystem Code Audit
    # ------------------------------------------------------------------
    pbs_by_id: dict[str, dict[str, str]] = {}
    code_by_pbs: dict[str, str] = {}
    seen_codes: set[str] = set()
    operational_tier1_pbs: set[str] = set()

    for r in pbs_rows:
        pid = r.get("PBS_ID", "").strip()
        code = r.get("Subsystem_Code", "").strip()
        tier = r.get("Tier", "").strip()
        if not pid:
            continue
        if pid in pbs_by_id:
            errors["PBS"].append(f"Duplicate `PBS_ID`: `{pid}`.")
        pbs_by_id[pid] = r
        if not code:
            warnings["PBS"].append(f"`{pid}` is missing a `Subsystem_Code` in `PBS_Register.csv`.")
        else:
            if code in seen_codes:
                errors["PBS"].append(f"Duplicate `Subsystem_Code`: `{code}`.")
            seen_codes.add(code)
            code_by_pbs[pid] = code
        if tier == "1" and code != "ENAB":
            operational_tier1_pbs.add(pid)

    for pid, r in pbs_by_id.items():
        parent = r.get("Parent_PBS_ID", "").strip()
        if parent and parent not in pbs_by_id:
            errors["PBS"].append(f"`{pid}` references unknown `Parent_PBS_ID`: `{parent}`.")

    valid_pbs = set(pbs_by_id.keys())
    valid_if = {r["Interface_ID"].strip() for r in if_rows if r.get("Interface_ID")}
    valid_dec = {r["Decision_ID"].strip() for r in dec_rows if r.get("Decision_ID")}

    # ------------------------------------------------------------------
    # 2. Requirements & SHA-256 Bidirectional Traceability Audit
    # ------------------------------------------------------------------
    computed_hashes: dict[str, str] = {}
    req_by_id: dict[str, dict[str, str]] = {}

    for row in rvm_rows:
        rid = row.get("Req_ID", "").strip()
        if not rid:
            continue
        if rid in req_by_id:
            errors["RVM"].append(f"Duplicate `Req_ID`: `{rid}`.")
        req_by_id[rid] = row
        computed_hashes[rid] = compute_req_hash(row)

    modified_csv = False
    if args.update_hashes or args.accept_links:
        for row in rvm_rows:
            rid = row.get("Req_ID", "").strip()
            if not rid:
                continue
            new_h = computed_hashes[rid]
            if row.get("Content_Hash", "").strip() != new_h:
                row["Content_Hash"] = new_h
                modified_csv = True

    if args.accept_links:
        for row in rvm_rows:
            rid = row.get("Req_ID", "").strip()
            if not rid:
                continue
            parent_ids = split_ids(row.get("Parent_IDs", ""))
            synced = {pid: computed_hashes[pid] for pid in parent_ids if pid in computed_hashes}
            new_str = format_hash_map(synced)
            if row.get("Parent_Hashes_At_Link", "").strip() != new_str:
                row["Parent_Hashes_At_Link"] = new_str
                modified_csv = True

    if modified_csv:
        write_csv(RVM_PATH, rvm_fields, rvm_rows)

    children_map: dict[str, list[str]] = defaultdict(list)
    for row in rvm_rows:
        rid = row.get("Req_ID", "").strip()
        status = row.get("Status", "").strip().lower()
        if not rid or status == "obsolete":
            continue

        level = row.get("Level", "").strip()
        pbs_id = row.get("Allocated_PBS_ID", "").strip()
        if_id = row.get("Interface_ID", "").strip()
        dec_id = row.get("Decision_ID", "").strip()
        parents = split_ids(row.get("Parent_IDs", ""))

        # Content hash check
        stored_hash = row.get("Content_Hash", "").strip()
        live_hash = computed_hashes[rid]
        if not stored_hash:
            warnings["RVM"].append(f"`{rid}` has no `Content_Hash` yet (run with `--update-hashes`).")
        elif stored_hash != live_hash:
            warnings["RVM"].append(
                f"`{rid}` text changed since last hash update (`{stored_hash}` -> `{live_hash}`; run `--update-hashes`)."
            )

        # PBS & Subsystem_Code convention check
        if not pbs_id:
            errors["RVM"].append(f"`{rid}` is missing `Allocated_PBS_ID`.")
        elif pbs_id not in valid_pbs:
            errors["RVM"].append(f"`{rid}` references unknown `Allocated_PBS_ID`: `{pbs_id}`.")
        else:
            m_sub = re.match(r"^SUB-([A-Z0-9_]+)-\d+$", rid)
            expected_code = code_by_pbs.get(pbs_id, "")
            if m_sub and expected_code and m_sub.group(1) != expected_code:
                errors["PBS"].append(
                    f"`{rid}` uses code `{m_sub.group(1)}`, but its `Allocated_PBS_ID` (`{pbs_id}`) "
                    f"has official code `{expected_code}` in `PBS_Register.csv`."
                )

        # Interface & Decision links
        if if_id and if_id not in valid_if:
            errors["RVM"].append(f"`{rid}` references unknown `Interface_ID`: `{if_id}`.")
        for did in split_ids(dec_id):
            if valid_dec and did not in valid_dec:
                warnings["RVM"].append(f"`{rid}` references unknown `Decision_ID`: `{did}`.")

        # Parent traceability & SHA-256 suspect links
        recorded_parent_hashes = parse_hash_map(row.get("Parent_Hashes_At_Link", ""))
        if not parents and level.lower() not in {"stakeholder", "moe"}:
            warnings["RVM"].append(f"`{rid}` ({level}) has no `Parent_IDs` (orphan check).")

        for pid in parents:
            if pid.startswith(("STK-", "MOE-", "HAZ-")):
                continue
            if pid not in req_by_id:
                errors["RVM"].append(f"`{rid}` references missing parent `{pid}`.")
            else:
                children_map[pid].append(rid)
                expected_h = computed_hashes[pid]
                linked_h = recorded_parent_hashes.get(pid, "")
                if not linked_h:
                    suspect_links.append(
                        f"`{rid}` -> parent `{pid}` has no recorded parent hash (run `--accept-links` after review)."
                    )
                elif linked_h != expected_h:
                    suspect_links.append(
                        f"**SUSPECT:** `{rid}` linked to `{pid}` at hash `{linked_h}`, "
                        f"but `{pid}` is now `{expected_h}` -- review `{rid}` and its test!"
                    )

        # Verification fields & TBDs
        if not row.get("Verification_Method", "").strip():
            warnings["RVM"].append(f"`{rid}` is missing `Verification_Method`.")
        if not row.get("Verification_Owner", "").strip():
            warnings["RVM"].append(f"`{rid}` is missing `Verification_Owner`.")
        if row.get("TBD_TBR", "").strip().upper() in {"TBD", "TBR"}:
            warnings["RVM"].append(f"`{rid}` has open `{row.get('TBD_TBR').strip()}` flag.")

    for rid, r in req_by_id.items():
        if (
            r.get("Level", "").strip().lower() == "system"
            and r.get("Status", "").strip().lower() != "obsolete"
            and not children_map.get(rid)
        ):
            warnings["RVM"].append(f"System req `{rid}` has no allocated/derived child requirements yet.")

    # ------------------------------------------------------------------
    # 3. Function -> Physical PBS Allocation Audit
    # ------------------------------------------------------------------
    func_allocs = parse_function_allocation_table(PBS_ARCH_PATH)
    allocated_pbs_nodes: set[str] = set()
    if not func_allocs:
        warnings["Func->PBS"].append("No Function-to-PBS allocation rows (`F-##`) found in `PBS_and_Architecture_Template.md`.")
    for fid, fname, pbs_refs in func_allocs:
        if not pbs_refs:
            errors["Func->PBS"].append(f"Function `{fid}` ({fname}) is NOT allocated to any physical `PBS_ID`!")
        for p in pbs_refs:
            if p not in valid_pbs:
                errors["Func->PBS"].append(f"Function `{fid}` references unknown `{p}`.")
            else:
                allocated_pbs_nodes.add(p)

    unmapped_tier1 = sorted(operational_tier1_pbs - allocated_pbs_nodes)
    for p in unmapped_tier1:
        warnings["Func->PBS"].append(
            f"Operational Tier 1 node `{p}` ({pbs_by_id[p].get('Name','')}) has no allocated function (`F-##`) yet."
        )

    # ------------------------------------------------------------------
    # 4. Interfaces & N2 Matrix Cross-Check
    # ------------------------------------------------------------------
    reg_pairs_undirected: set[tuple[str, str]] = set()
    for r in if_rows:
        iid = r.get("Interface_ID", "").strip()
        src = r.get("Source_PBS_ID", "").strip()
        tgt = r.get("Target_PBS_ID", "").strip()
        if not iid:
            continue
        if src != "EXT" and src not in valid_pbs:
            errors["Interfaces"].append(f"`{iid}` has invalid `Source_PBS_ID`: `{src}`.")
        if tgt != "EXT" and tgt not in valid_pbs:
            errors["Interfaces"].append(f"`{iid}` has invalid `Target_PBS_ID`: `{tgt}`.")
        reg_pairs_undirected.add(tuple(sorted((src, tgt))))

        linked_reqs = split_ids(r.get("Linked_Req_IDs", ""))
        if not linked_reqs or any(x.upper() == "TBD" for x in linked_reqs):
            warnings["Interfaces"].append(f"`{iid}` ({r.get('Name','')}) has open/TBD `Linked_Req_IDs`.")
        else:
            for lreq in linked_reqs:
                if lreq not in req_by_id:
                    errors["Interfaces"].append(f"`{iid}` references missing requirement `{lreq}`.")

    n2_interactions = parse_n2_matrix(N2_PATH)
    n2_pairs_undirected: dict[tuple[str, str], list[str]] = defaultdict(list)
    for src, tgt, desc in n2_interactions:
        n2_pairs_undirected[tuple(sorted((src, tgt)))].append(f"{src} -> {tgt}: {desc}")

    missing_if_pairs = sorted(set(n2_pairs_undirected.keys()) - reg_pairs_undirected)
    for pair in missing_if_pairs:
        flows = "; ".join(n2_pairs_undirected[pair])
        warnings["Interfaces"].append(
            f"N² interaction `{pair[0]} <-> {pair[1]}` has no `IF-###` entry in `Interface_Register.csv` yet ({flows})."
        )

    # ------------------------------------------------------------------
    # 5. Safety Hazard -> SAF-### Coverage Audit
    # ------------------------------------------------------------------
    for r in saf_rows:
        hid = r.get("HAZ_ID", "").strip()
        sreq = r.get("Derived_Safety_Req_ID", "").strip()
        if not hid:
            continue
        if not sreq or "TBD" in sreq.upper():
            warnings["Safety"].append(f"Hazard `{hid}` ({r.get('Hazard_or_Failure_Mode','')}) has open `{sreq or 'empty'}` (close in Step 1.5).")
        else:
            for sid in split_ids(sreq):
                if sid not in req_by_id:
                    errors["Safety"].append(f"Hazard `{hid}` references missing RVM requirement `{sid}`.")

    # ------------------------------------------------------------------
    # 6. TPM -> SYS-### Link & Margin Alert Audit
    # ------------------------------------------------------------------
    for r in tpm_rows:
        tid = r.get("TPM_ID", "").strip()
        lreq = r.get("Linked_Req_ID", "").strip()
        alert = r.get("Alert_Status", "").strip()
        if not tid:
            continue
        if not lreq or "TBD" in lreq.upper():
            warnings["TPMs"].append(f"`{tid}` ({r.get('Parameter_Name','')}) is not yet linked to a `SYS-###` MOP (lock in Step 1.5).")
        elif lreq not in req_by_id:
            errors["TPMs"].append(f"`{tid}` references missing RVM requirement `{lreq}`.")
        if alert.lower() in {"red", "yellow", "amber"}:
            warnings["TPMs"].append(f"`{tid}` ({r.get('Parameter_Name','')}) margin alert is **{alert}**.")

    # ------------------------------------------------------------------
    # Build Unified SE_Health_Report.md
    # ------------------------------------------------------------------
    domains = ["RVM", "PBS", "Func->PBS", "Interfaces", "Safety", "TPMs"]
    total_errors = sum(len(errors[d]) for d in domains)
    total_warnings = sum(len(warnings[d]) for d in domains)

    by_ver = defaultdict(int)
    by_owner = defaultdict(int)
    for r in req_by_id.values():
        by_ver[r.get("Verification_Result", "Unknown").strip() or "Unset"] += 1
        by_owner[r.get("Verification_Owner", "Unknown").strip() or "Unset"] += 1

    now = datetime.now().strftime("%Y-%m-%d %H:%M")
    lines = [
        "# MSBS Systems Engineering Health & Traceability Report",
        "",
        f"> **Auto-generated by `tools/se_update.py`** on `{now}` — *Do not hand-edit; update the source CSVs/Markdown and re-run `python tools/se_update.py`.*",
        "",
        "## 1. Executive Health Dashboard",
        "",
        "| Domain | Checked Items | Errors | Suspect Links | Open Warnings / TODOs |",
        "| :--- | :--- | :--- | :--- | :--- |",
        f"| **Requirements & RVM** | {len(req_by_id)} reqs | {len(errors['RVM'])} | {len(suspect_links)} | {len(warnings['RVM'])} |",
        f"| **PBS & Subsystem Codes** | {len(pbs_by_id)} nodes | {len(errors['PBS'])} | - | {len(warnings['PBS'])} |",
        f"| **Function -> Physical PBS** | {len(func_allocs)} functions | {len(errors['Func->PBS'])} | - | {len(warnings['Func->PBS'])} |",
        f"| **Interfaces & N² Matrix** | {len(if_rows)} IFs / {len(n2_pairs_undirected)} N² pairs | {len(errors['Interfaces'])} | - | {len(warnings['Interfaces'])} |",
        f"| **Safety & Fault Coverage** | {len(saf_rows)} hazards | {len(errors['Safety'])} | - | {len(warnings['Safety'])} |",
        f"| **TPMs & Margin Alerts** | {len(tpm_rows)} TPMs | {len(errors['TPMs'])} | - | {len(warnings['TPMs'])} |",
        f"| **TOTAL** | - | **{total_errors}** | **{len(suspect_links)}** | **{total_warnings}** |",
        "",
        "### Verification Breakdown",
    ]
    for k, v in sorted(by_ver.items()):
        lines.append(f"- **Status — {k}:** {v}")
    for k, v in sorted(by_owner.items()):
        lines.append(f"- **Owner — {k}:** {v}")

    lines.extend([
        "",
        "## 2. Requirements Bidirectional Traceability (Parent -> Children)",
        "",
        "| Req ID | Level | PBS Owner (Code) | Interface | Parent(s) | Direct Children | Hash | V&V Status |",
        "| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |",
    ])
    for rid, r in req_by_id.items():
        pbs_id = r.get("Allocated_PBS_ID", "")
        code = code_by_pbs.get(pbs_id, "?")
        kids = ", ".join(children_map.get(rid, [])) or "*(leaf)*"
        lines.append(
            f"| `{rid}` | {r.get('Level','')} | `{pbs_id}` (`{code}`) | "
            f"{r.get('Interface_ID','') or '-'} | {r.get('Parent_IDs','') or '-'} | "
            f"{kids} | `{computed_hashes[rid]}` | {r.get('Verification_Result','')} |"
        )

    lines.extend([
        "",
        "## 3. Function -> Physical PBS Allocation Summary",
        "",
        "| Func ID | System Function | Allocated Physical PBS Node(s) | Status |",
        "| :--- | :--- | :--- | :--- |",
    ])
    for fid, fname, pbs_refs in func_allocs:
        mapped = ", ".join(f"`{p}` ({code_by_pbs.get(p, '?')})" for p in pbs_refs) or "**UNALLOCATED**"
        status_str = "OK" if pbs_refs and all(p in valid_pbs for p in pbs_refs) else "ERROR"
        lines.append(f"| `{fid}` | {fname} | {mapped} | {status_str} |")

    lines.extend(["", "## 4. Errors (Must Fix Before Gate Lock)"])
    any_err = False
    for d in domains:
        for e in errors[d]:
            lines.append(f"- [ ] **[{d}]** {e}")
            any_err = True
    if not any_err:
        lines.append("- None. All structural links, codes, and IDs are valid.")

    lines.extend(["", "## 5. Suspect Links (SHA-256 Parent Change Check)"])
    if suspect_links:
        for s in suspect_links:
            lines.append(f"- [ ] {s}")
    else:
        lines.append("- None (all parent-child links are synced).")

    lines.extend(["", "## 6. Open Warnings & Phase 1/2 Completeness TODOs"])
    any_warn = False
    for d in domains:
        if warnings[d]:
            lines.append(f"### {d} ({len(warnings[d])})")
            for w in warnings[d]:
                lines.append(f"- [ ] {w}")
            any_warn = True
    if not any_warn:
        lines.append("- None.")

    lines.append("")
    REPORT_PATH.write_text("\n".join(lines), encoding="utf-8")

    print(f"SE Health Report written -> {REPORT_PATH.name}")
    print(f"  Errors: {total_errors} | Suspect Links: {len(suspect_links)} | Warnings/TODOs: {total_warnings}")
    if modified_csv:
        print("  Updated SHA-256 hashes in Requirements_and_Verification_Matrix.csv")

    # ------------------------------------------------------------------
    # 7. Auto-Export Word (.docx) Copies with Stale-File Pruning
    # ------------------------------------------------------------------
    if not args.no_docx:
        sys.path.insert(0, str(ROOT / "tools"))
        from export_docx import export_markdown_to_docx  # noqa: E402

        docx_out = resolve_docx_out(args.docx_out)
        print(f"Syncing formatted Word (.docx) copies -> {docx_out} ...")
        exported = export_markdown_to_docx(docx_out, prune=True)
        print(f"  Synced {len(exported)} Word document(s) (stale .docx files pruned).")

    return 1 if total_errors else 0


if __name__ == "__main__":
    raise SystemExit(main())
