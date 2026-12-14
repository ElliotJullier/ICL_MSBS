# Systems Engineering Changelog

All notable changes to the MSBS Systems Engineering baseline, templates, requirements, interfaces, and decisions are logged here (newest first).

> **How we keep this effortless:** Because `Systems_Engineering/` is Git-tracked inside `ICL_MSBS_GitHub` (branch `se/design`), at the end of every work session we review modified files, verify consistency across `README.md`, `SEMP_Template.md`, `TODO_ROADMAP.md`, and `CHANGELOG.md`, run `python tools/se_update.py`, and record all changes here.

---

## [v0.3.0 — Re-branched off `master`, Zero Duplication, Unified `se_update.py` & Health Report] - 2026-12-14
### Changed
- Re-branched `se/design` cleanly directly off `master` (`f4012c9`) instead of `comsol/dev`, keeping `Systems_Engineering/` completely independent of COMSOL development commits.
- Merged `04_Requirements_and_RVM/README.md` into `01_SEMP/SE_Methodology_and_FAQ.md` and added full guidance on `PWR_AMP` vs. `ELEC`, narrowed `PC` (`PBS-08`) scope, automated health checks/anti-shelfware practices, and Word vs. Google Docs/Sheets single-tool comparison.
- Updated `01_SEMP/SEMP_Template.md` (§5 & §6) to explicitly document the automated one-way `.md` -> Word `.docx` publishing workflow to OneDrive `Word_Copies/`, the single-tool rule, and session consistency/reporting rules.
- Updated `03_PBS_and_Architecture/PBS_Register.csv` (`PWR` -> `PWR_AMP`, added `ELEC` Gate 1 decision note, narrowed `PC` scope) and `05_Interfaces/N2_Interface_Matrix_Template.csv` (`PC` interacting cleanly with `CTL`, optionally/loosely with shared `WT`, and `EXT` Operator).
- Updated `README.md` (both repo root and `Systems_Engineering/README.md`) and `TODO_ROADMAP.md` to reflect the clean zero-duplication layout and `tools/se_update.py`.

### Added
- Built unified one-command updater [`tools/se_update.py`](tools/se_update.py) combining expanded SE health checks (Requirements/SHA-256, PBS/Subsystem_Code check, Function->PBS allocation audit, N² vs. Interface Register cross-check, Safety hazard->`SAF-` check, TPM->`SYS-` check), unified root report [`SE_Health_Report.md`](SE_Health_Report.md), and automated Word `.docx` export with stale-file pruning.
- Added `WHERE_ARE_THE_MASTER_FILES.txt` signpost in OneDrive `21-0 Systems Engineering/`.

### Removed (Eliminating Duplication)
- Removed dead/duplicated `00_References/` folder, `04_Requirements_and_RVM/README.md`, and `04_Requirements_and_RVM/Traceability_Status_Report.md` from GitHub `Systems_Engineering/` (replaced by OneDrive `00_References/`, merged FAQ, and root `SE_Health_Report.md`).
- Removed old duplicate starter `.md`/`.csv`/`.drawio`/`tools/` copies from OneDrive `21-0 Systems Engineering/` (strictly preserving `00_References/` NASA PDFs and `Word_Copies/`).

---

## [v0.2.0 — GitHub Branch, Persistent Context, Methodology FAQ & Word Export] - 2026-12-14
### Added
- Created `Systems_Engineering/` inside `ICL_MSBS_GitHub` on branch `se/design`.
- Added `README.md` persistent context, `01_SEMP/SE_Methodology_and_FAQ.md`, and `tools/export_docx.py`.
- Fixed Phase 1 `MOEs -> MOPs -> TPMs` sequencing in `TODO_ROADMAP.md` and added `Subsystem_Code` column to `PBS_Register.csv`.

---

## [v0.1.0 — Framework Setup] - 2026-12-14
### Added
- Created initial lightweight NASA-tailored PhD Systems Engineering folder structure, templates, CSV registers, `tools/se_audit.py`, and `TODO_ROADMAP.md`.
