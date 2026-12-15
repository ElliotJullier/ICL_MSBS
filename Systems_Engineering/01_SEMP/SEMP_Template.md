# Systems Engineering Management Plan (SEMP) — MSBS PhD Project

> **Document Status:** `DRAFT / TEMPLATE (v0.4)` — *Unfilled framework with preliminary context. Review and lock at Gate 1.*
> **Baseline:** Pre-BL1 | **Owner:** Elliot Jullier | **Last Updated:** 2026-12-14
> **Methodology Q&A, RVM Rules & Tailoring Rationale:** See [`SE_Methodology_and_FAQ.md`](SE_Methodology_and_FAQ.md) for full process guidance (PBS depth, physical vs. functional architecture, `PWR_AMP` vs. `ELEC`, `FRAME` decoupling, MOE -> MOP -> TPM cascade, 5-step requirements completeness pathway, and Google Docs/Sheets data management).

---

## 1. Project Overview & System Scope
*(Describe the PhD MSBS objective, parametric sizing strategy [e.g., 1 m baseline wind tunnel with scalability to smaller tunnel if budget-constrained], and what is inside vs. outside project control.)*

- **System of Interest:** Magnetic Suspension and Balance System (MSBS) (~10–15 t, ~100 kW class; parametric).
- **Early Risk-Reduction Asset (Enabling Product):** Benchtop 2-coil MSBS prototype (Masters student project; ~20 V / 20 A lab supply, simple NI chassis, 1D laser distance sensor) used for early simulation validation, DAQ/control testing, and limited amplifier dynamics verification.
- **Acquisition Philosophy:** All hardware is **Buy** (no in-house fabrication or legacy reuse of operational hardware).
  - *Tendered Items (Supplier-Verified to Tender Spec):* Electromagnet Coils & Yokes, Power Amplifiers, and potentially Wind Tunnel Working Section.
  - *Direct Purchase (COTS / Imperial Approved Suppliers):* PXIe controller/DAQ, position sensors, cooling loop hardware, safety interlocks, cabling, PC hardware.

---

## 2. Roles & Stakeholders
*(Fill in names and exact review responsibilities.)*

| Role | Person / Group | Responsibility in SE Process |
| :--- | :--- | :--- |
| **Lead Engineer / PhD Researcher** | Elliot Jullier | Owns SEMP, RVM, architecture, COMSOL/control modeling, procurement specs, integration, V&V, and commissioning. |
| **PhD Supervisor(s) (Technical Authority)** | *[TBD]* | Participates in Gate 1–4 tabletop reviews; approves major scope/budget/descope decisions and tender specifications. |
| **Benchtop Prototype Student** | *[TBD — Masters Student]* | Builds & tests 2-coil benchtop rig; provides model-validation and early control/DAQ test data. |
| **Lab / Wind-Tunnel Technicians & H&S** | *[TBD]* | Reviews facility interfaces (floor load, 100 kW power/reactive power, cooling), electrical safety, and risk assessments. |
| **Tendered Hardware Suppliers** | *[TBD — Coils/Yokes, Power Amps]* | Fabricate and perform factory acceptance / verification testing against tender specification requirements. |

---

## 3. Tailoring Summary (NASA SP-2016-6105-SUPPL Vol. 1)
*(Lightweight Type F / R&T adaptation per NASA Vol. 1 §3.11. Keep updated so thesis/viva can justify methodology.)*

| NASA Process | Tailoring Decision | How Implemented Here |
| :--- | :--- | :--- |
| **Ch. 4 System Design (4.1–4.4)** | **Kept (Lightweight)** | ConOps (`02_`), PBS & Flow Diagrams (`03_`), RVM (`04_`), Decision Log (`06_`). |
| **Ch. 5 Product Realization (5.1–5.5)** | **Kept (Buy + Protoflight)** | Supplier tender verification + incoming COTS inspection + bottom-up bench-to-tunnel V&V (`08_`). |
| **6.1 Technical Planning** | **Merged into SEMP** | Single living SEMP + lead-time/procurement schedule; no EVM/CAMs/JCL. |
| **6.2 Requirements Mgmt** | **Kept (CSV + Python)** | `Requirements_and_Verification_Matrix.csv` + `tools/se_update.py` SHA-256 suspect-link & health checks. |
| **6.3 Interface Mgmt** | **Kept (Combined IRD/ICD)** | N² matrix + Interface Register + 1-page ICD sheets (`05_`). |
| **6.4 Technical Risk Mgmt** | **Scaled** | Focus on Technical & Facility/Lab risks + separate runtime Safety/Fault table (`07_`). |
| **6.5–6.6 Config & Data Mgmt** | **Scaled (Git + Baselines)** | Git/GitHub version control, 3 explicit baselines tied to Gates, simple Change Log (`09_`). |
| **6.7 Technical Assessment** | **Scaled** | 4–6 Key TPMs (`TPM_Tracker_Template.csv`) + 4 tabletop Gate reviews. |
| **6.8 Decision Analysis** | **Kept (Low-Friction)** | Lightweight `Engineering_Decision_Log.csv` + 1-page Trade Studies for major choices (`06_`). |
| **Space-Specific Environments** | **Stripped** | Replaced with MSBS lab environments (EMI/EMC, stray B-fields, I²R thermal, vibration, optical, lifting/floor loads). |

---

## 4. Lifecycle Gates & Technical Baselines (Directly Tied)

Baselines are **directly locked at Gates** so there is never ambiguity about what is frozen:

| Gate | NASA Equivalent | Baseline Locked | Meaning / What Freezes | Rolling Allowed? |
| :--- | :--- | :--- | :--- | :--- |
| **Gate 1: Concept & Req Lock** | SRR / SDR | **BL1 — Functional Baseline** | ConOps, MOEs, System Requirements (`SYS-`), Top-level PBS, and parametric sizing envelope are agreed. | No (system-wide) |
| **Gate 2: Design Freeze / Order Release** | PDR + CDR | **BL2 — Build-to / Buy-to Baseline** | Subsystem specs, derived requirements, ICDs, tender specs, and safety controls are locked **before placing orders or releasing tenders**. | **Yes — per subsystem** (e.g., Coils/Amps can hit Gate 2 before Position Sensors) |
| **Gate 3: Integration & Test Readiness** | SIR / TRR | *(Test Readiness Check)* | Hardware delivered & factory/bench-checked; safety interlocks verified; integration & test procedures approved before energizing full rig. | Per test phase |
| **Gate 4: Commissioning & Ops Readiness** | SAR / ORR | **BL3 — As-Built / Operational Baseline** | All V&V closed (or waived), calibration complete, redlines folded into final CAD/wiring/code, SOPs ready for PhD experiments. | No (system-wide) |

---

## 5. Requirements, Traceability & Hash Verification Rules
- **Authoritative Subsystem Code Table:** Maintained in a single place: `03_PBS_and_Architecture/PBS_Register.csv` (paired `PBS_ID` + `Subsystem_Code` — never duplicated manually across documents).
  - `PBS_ID` (`PBS-01`..`PBS-11`, expanding to `PBS-02.1` etc. in Phase 2) is used in diagrams, N² matrices, and the RVM `Allocated_PBS_ID` column.
  - `Subsystem_Code` (`FRAME`, `COIL`, `PWR_AMP`, `COOL`, `SENS`, `CTL`, `WT`, `PC`, `SAF`, `ENAB`, `ELEC` — confirm final Tier 1 set at Gate 1) is used in requirement IDs for instant human readability.
- **Requirement ID Naming Convention:**
  - `STK-###` Stakeholder Expectation / Need (in `ConOps`)
  - `MOE-###` Measure of Effectiveness (Validation target, in `ConOps`)
  - `SYS-###` System-Level Requirement (includes quantitative MOPs)
  - `SUB-<CODE>-###` Subsystem Requirement (e.g., `SUB-COIL-001`, `SUB-PWR_AMP-001`, `SUB-ELEC-001`, `SUB-COOL-001`, `SUB-SENS-001`, `SUB-CTL-001`, `SUB-WT-001`, `SUB-PC-001`, `SUB-FRAME-001`)
  - `IF-###` Interface Requirement (linked to `Interface_Register.csv`)
  - `SAF-###` Safety / Fault Management Requirement (linked to `Safety_and_Fault_Management_Template.csv`)
  - `ENAB-###` Enabling Product Requirement (e.g., benchtop prototype, calibration rig)
- **Bidirectional Traceability, Suspect Links & Health Audit:** Maintained in `04_Requirements_and_RVM/Requirements_and_Verification_Matrix.csv` and audited via the unified command `python tools/se_update.py` (which writes `SE_Health_Report.md`).
- **TBD / TBR Policy:** All `TBD` (To Be Determined) and `TBR` (To Be Resolved) items must be closed before Gate 2 for the affected subsystem.

---

## 6. Configuration & Data Management Rules
- **Single Source of Truth (GitHub, outside OneDrive):** All version-controlled `.md`, `.csv`, `.drawio`, `google_workspace_map.json`, and `tools/se_update.py` files live exclusively in `ICL_MSBS_GitHub/Systems_Engineering/` (branch `se/design`, branched cleanly from `master`). Keeping `.git` outside OneDrive eliminates multi-PC sync conflicts, and no editable `.md`/`.csv` duplicates are kept in OneDrive.
- **Google Docs & Google Sheets Publishing Policy (Major Data Management Rule — Word Removed):**
  - *Single-Tool Policy:* This project uses **Google Docs + Google Sheets ONLY** for human-readable review, commenting, and spreadsheet filtering (Microsoft Word `.docx` exports are NOT maintained, enforcing zero duplication).
  - *Tabbed Structure (2 Files Total):* All Markdown documents publish as tabs inside **1 Master Google Doc** (`ICL MSBS — Systems Engineering Handbook`), and all 9 CSV registers publish as tabs inside **1 Master Google Sheet** (`ICL MSBS — Systems Engineering Registers`). Exact IDs and deep-link tab URLs are tracked in `google_workspace_map.json` and hyperlinked from BOTH `Systems_Engineering/README.md` (GitHub) and OneDrive `21-0 Systems Engineering/*.url` shortcuts.
  - *Sync & Comment-Preservation Rule (Avoiding Split-Brain Mistakes):* Run `python tools/se_update.py` to audit Git registers & regenerate `SE_Health_Report.md`, then sync modified Markdown tabs and CSV sheets to Google Docs/Sheets via Antigravity's `gdocs`/`gsheets` plugins using `google_workspace_map.json`. `gdocs mutate sync --tab` uses 3-way merge to preserve supervisor comments; any approved edits or comments made in Google Docs/Sheets are pulled back into Git before baseline tagging so Git and Google Workspace never diverge.
- **Large Static Binaries (OneDrive Only):** Static reference PDFs (`NASA_Expanded_SE_Handbook_Vol1.pdf`, `Vol2.pdf` in OneDrive `21-0 Systems Engineering/00_References/`) and heavy design binaries (COMSOL `.mph`, CAD, raw DAQ dumps in `21-1`..`21-8`) are never committed to Git and are referenced by filename/version.
- **Changelog, Consistency, SE-Only Commit/Push & Reporting Hygiene:** After every substantive change session: (1) verify consistency across `README.md`, `SEMP_Template.md`, `TODO_ROADMAP.md`, and `CHANGELOG.md`; (2) run `python tools/se_update.py` and sync modified tabs to Google Docs/Sheets; (3) inspect `git status` and stage **only SE-specific paths** (`Systems_Engineering/`), leaving any parallel `COMSOL/` or `MatLab/` edits untouched/unstaged; (4) commit on `se/design` and push to `origin/se/design`; and (5) explicitly report every created, modified, or deleted file.
- **Baseline Tagging:** Use Git tags (`BL1-Gate1`, `BL2-Coils-Order`, `BL2-Amps-Order`, `BL3-Commissioned`).
- **Change Control:** Free iteration *before* Gate 2; once a subsystem passes Gate 2 (`BL2`), any spec/interface/hardware modification or redline must be logged in `09_Gate_Reviews/Engineering_Change_Log.csv`.

---

## 7. Interface, Risk & Safety Management Rules
- **Interfaces (`05_Interfaces/`):** Every arrow on the System Flow Diagram must correspond to an entry in `N2_Interface_Matrix_Template.csv` and `Interface_Register.csv`. Critical boundaries get a 1-page ICD locked at Gate 2.
- **Technical & Facility Risks (`07_Risks_and_Safety/Risk_Register_Template.csv`):** Tracks *uncertainties that could stop the project from meeting specs or fitting the lab* (reviewed monthly + at Gates).
- **Runtime Safety & Fault Management (`07_Risks_and_Safety/Safety_and_Fault_Management_Template.csv`):** Tracks *physical hazards and operational failure modes* (power cut, overheat, short circuit, tracking error, processing lag, loss of control, etc.) and forces every hazard to spawn a verifiable `SAF-###` requirement.

---

## 8. Technical Assessment (Strict Cascade: MOEs -> MOPs -> TPMs)
*(Per NASA Vol. 1 Fig. 6.7-4, metrics are defined in strict order: MOEs first in ConOps, then quantitative MOPs in the RVM, and finally TPM targets selected from the highest-risk MOPs/budgets before Gate 1 lock. See `SE_Methodology_and_FAQ.md` Section 4.)*

- **1. MOEs** (in `ConOps`) -> Operational/scientific success criteria; drive **Validation** tests.
- **2. MOPs** (in `RVM` as key quantitative `SYS-` performance requirements) -> Engineering limits & tolerances; drive **Verification** tests.
- **3. TPMs** (tracked in `01_SEMP/TPM_Tracker_Template.csv`) -> Selected *after* MOPs are drafted to monitor **margin trends** over time on the 5-7 bottleneck parameters most likely to break the design (force/torque margin, real power, apparent power/PF, total mass/floor load, peak winding temp without chiller, real-time control loop latency, budget GBP).

---

## 9. Procurement & V&V Strategy (Summary)
- **Tendered Items (Coils/Yokes, Power Amps, WT Section):** Supplier is responsible for factory verification of tender-specified requirements (`Verification_Owner = Supplier`), evidenced by factory test certificates; researcher performs incoming inspection and integrated verification in the lab.
- **Online / COTS Items:** Purchased via Imperial Approved Supplier List where possible; verified upon receipt against datasheet/RVM specs before integration.
- **Detailed Test Sequencing:** Owned by `08_Verification_and_Validation/VV_Plan_Template.md`.

---

## 10. High-Level Schedule & Resource Constraints
*(Fill in key PhD milestones, tender closing dates, expected supplier lead times, workshop queues, and wind-tunnel booking constraints.)*

- [ ] Tender spec freeze (Coils/Yokes): *[Date TBD]*
- [ ] Tender spec freeze (Power Amplifiers): *[Date TBD]*
- [ ] Benchtop prototype control/DAQ validation milestone: *[Date TBD]*
- [ ] Wind-tunnel working section decision (1 m vs. scaled): *[Date TBD]*
- [ ] Target Commissioning (Gate 4): *[Date TBD]*

*Source: `ICL_MSBS_GitHub/Systems_Engineering/01_SEMP/SEMP_Template.md` (branch `se/design`).*
