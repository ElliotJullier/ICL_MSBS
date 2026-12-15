# Systems Engineering Changelog

All notable changes to the MSBS Systems Engineering baseline, templates, requirements, interfaces, and decisions are logged here (newest first).

---

## [v0.4.1 — Standing SE-Only Commit & Push Policy] - 2026-12-15
### Changed
- Verified `se/design` (`master..HEAD`) contains strictly `.gitignore`, `README.md`, and `Systems_Engineering/*` with zero COMSOL or MATLAB files mixed in (`MatLab/msbs_requirement_tool/research/` left untouched/unstaged).
- Codified the standing **SE-Only Git Commit & Push Rule** in `README.md` §3 and `01_SEMP/SEMP_Template.md` §6 so every change session automatically stages only SE-specific files, commits on `se/design`, and pushes to `origin/se/design` without touching parallel COMSOL/MATLAB work.

---

## [v0.4.0 — Google Docs & Sheets Single-Tool Switch, `PBS-11` (`ELEC`), & Pre-Allocation Checklist] - 2026-12-14
### Added
- Created **1 Master Tabbed Google Doc** (`ICL MSBS — Systems Engineering Handbook`, 14 tabs) and **1 Master Tabbed Google Sheet** (`ICL MSBS — Systems Engineering Registers`, 9 formatted tabs), mapped in `google_workspace_map.json` and hyperlinked from both GitHub (`Systems_Engineering/README.md`) and OneDrive (`MSBS_SE_Handbook_GoogleDoc.url`, `MSBS_SE_Registers_GoogleSheet.url`).
- Added **`PBS-11` (`ELEC` — Electrical Power Distribution, Grounding & Conditioning)** to `PBS_Register.csv`, `PBS_and_Architecture_Template.md` (with function `F-09`), `N2_Interface_Matrix_Template.csv`, and `Interface_Register.csv` (`IF-006` routed `EXT -> PBS-11`).
- Added **Phase 0.5 & 7-Item Pre-Allocation PBS Completeness Checklist** to `TODO_ROADMAP.md` and `03_PBS_and_Architecture/PBS_and_Architecture_Template.md` §0 (`FRAME` optical decoupling for `SENS`, `ELEC` boundaries, evaluating `PBS-12` `MODEL` split from shared `WT`, backlighting under `SENS`, catch-net owner, EMI cable segregation, narrow `PC` scope).

### Changed
- Updated `01_SEMP/SEMP_Template.md` (§5 & §6), `01_SEMP/SE_Methodology_and_FAQ.md` (§3 & §7), `Systems_Engineering/README.md`, `tools/se_update.py`, `.gitignore`, and OneDrive `WHERE_ARE_THE_MASTER_FILES.txt` to enforce the **Google Docs + Sheets ONLY** data-management policy.

### Removed (Enforcing Single-Tool / Zero-Duplication Rule)
- Removed `tools/export_docx.py` from GitHub and removed `Word_Copies/` from OneDrive `21-0 Systems Engineering/`.

---

## [v0.3.0 — Re-branched off `master`, Zero Duplication, Unified `se_update.py` & Health Report] - 2026-12-14
### Changed
- Re-branched `se/design` cleanly directly off `master` (`f4012c9`) instead of `comsol/dev`.
- Merged `04_Requirements_and_RVM/README.md` into `01_SEMP/SE_Methodology_and_FAQ.md`.
- Updated `PBS-03` code to `PWR_AMP` and narrowed `PBS-08` (`PC`) scope to `CTL` + optional read-only `WT` + Operator.
- Built unified `tools/se_update.py` + root `SE_Health_Report.md`, replacing `tools/se_audit.py` and `Traceability_Status_Report.md`.
- Removed duplicate starter folders from OneDrive `21-0 Systems Engineering/` (keeping `00_References/` PDFs intact) and removed dead `00_References/` from GitHub.

---

## [v0.2.0 — GitHub Branch, Persistent Context & Methodology FAQ] - 2026-12-14
### Added
- Created `Systems_Engineering/` inside `ICL_MSBS_GitHub` on branch `se/design`, added persistent context `README.md` and `SE_Methodology_and_FAQ.md`, and fixed `MOEs -> MOPs -> TPMs` sequencing in `TODO_ROADMAP.md`.

---

## [v0.1.0 — Framework Setup] - 2026-12-14
### Added
- Created initial lightweight NASA-tailored PhD Systems Engineering folder structure, templates, CSV registers, and `TODO_ROADMAP.md`.
