#!/usr/bin/env python3
"""Consolidated COMSOL batch solver log parser for ICL_MSBS v1.0.0.

Replaces duplicated per-campaign log parsers (v5-v12) with a single CLI utility
that extracts DOF counts, peak RAM, and Newton iteration trajectories into CSV.
"""
from pathlib import Path
import argparse
import csv
import re

NEWTON_RE = re.compile(
    r"^\s*(\d+)\s+([0-9.eE+-]+)\s+([0-9.eE+-]+)\s+([0-9.eE+-]+)\s+([0-9.eE+-]+)"
    r"\s+\d+\s+\d+\s+\d+(?:\s+([0-9.eE+-]+))?",
    re.MULTILINE,
)


def parse_log(log_path: Path) -> tuple[dict, list[dict]]:
    text = log_path.read_text(encoding="utf-8-sig", errors="replace")
    run_id = log_path.stem.removesuffix("_live")
    mag_block = text.split("<---- Stationary Solver 2")[-1] if "Stationary Solver 2" in text else text

    dofs = re.findall(r"Number of degrees of freedom solved for:\s*(\d+)", mag_block)
    ram = re.findall(r"Physical memory:\s*([0-9.]+)\s*GB", mag_block)
    secs = re.findall(r"Total time:\s*(\d+)\s*s", text)

    history = []
    for m in NEWTON_RE.finditer(mag_block):
        history.append({
            "run": run_id,
            "row": int(m.group(1)),
            "SolEst": float(m.group(2)),
            "ResEst": float(m.group(3)),
            "damping": float(m.group(4)),
            "stepsize": float(m.group(5)),
            "LinErr": float(m.group(6)) if m.group(6) else None,
        })

    if "Out of memory during LU factorization" in text:
        outcome = "LU_MEMORY_LIMIT"
    elif "Maximum number of Newton iterations reached" in text:
        outcome = "NEWTON_ROW_LIMIT"
    elif "not all linear solver conditions are fulfilled" in text:
        outcome = "LINEAR_SOLVER_STALL"
    elif secs:
        outcome = "ACCEPTED"
    else:
        outcome = "INCOMPLETE_OR_INTERRUPTED"

    last = history[-1] if history else {}
    summary = {
        "run": run_id,
        "outcome": outcome,
        "magnetic_dofs": int(dofs[-1]) if dofs else None,
        "total_seconds": int(secs[-1]) if secs else None,
        "peak_ram_GB": float(ram[-1]) if ram else None,
        "last_row": last.get("row"),
        "final_ResEst": last.get("ResEst"),
        "final_damping": last.get("damping"),
        "final_LinErr": last.get("LinErr"),
    }
    return summary, history


def main() -> None:
    ap = argparse.ArgumentParser(description="Summarize COMSOL *_live.log files into CSV.")
    ap.add_argument("export_dir", type=Path, help="Folder containing *_live.log files")
    args = ap.parse_args()

    summaries, all_rows = [], []
    for log_file in sorted(args.export_dir.glob("*_live.log")):
        s, h = parse_log(log_file)
        summaries.append(s)
        all_rows.extend(h)

    if summaries:
        with (args.export_dir / "summary_runs.csv").open("w", newline="", encoding="utf-8") as f:
            w = csv.DictWriter(f, fieldnames=list(summaries[0].keys()))
            w.writeheader()
            w.writerows(summaries)
    if all_rows:
        with (args.export_dir / "summary_newton_trace.csv").open("w", newline="", encoding="utf-8") as f:
            w = csv.DictWriter(f, fieldnames=list(all_rows[0].keys()))
            w.writeheader()
            w.writerows(all_rows)


if __name__ == "__main__":
    main()
