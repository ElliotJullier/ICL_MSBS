# MSBS Systems Engineering — Project Home & Persistent Context

> **Start Here (Humans & Future AI Chats):** This file (`ICL_MSBS_GitHub/Systems_Engineering/README.md`) is the single entry point for the Imperial College London Magnetic Suspension and Balance System (MSBS) Systems Engineering workspace. Reading this file + [`TODO_ROADMAP.md`](TODO_ROADMAP.md) + [`CHANGELOG.md`](CHANGELOG.md) + [`SE_Health_Report.md`](SE_Health_Report.md) gives full context to resume work in any new session without losing prior decisions.
>
> **Current Branch:** `se/design` (branched cleanly from `master`)
> **Current Phase:** `Phase 0 Complete -> Starting Phase 1 (Gate 1: BL1 Functional Baseline)`
> **Rule of Order:** Complete **Phase 1 (Gate 1)** completely *before* finalizing Phase 2 coil and power amplifier tender specifications.
> **Where Methodology Questions & Answers Live:** [`01_SEMP/SE_Methodology_and_FAQ.md`](01_SEMP/SE_Methodology_and_FAQ.md)

---

## 1. Zero-Duplication Storage Layout (Multi-PC Hygiene)

Because this PhD is worked on across **multiple PCs**, Git metadata (`.git`) is kept **strictly outside OneDrive**, and no `.md` or `.csv` source files are duplicated between GitHub and OneDrive:

| Location | Role | Exact Contents |
| :--- | :--- | :--- |
| **`ICL_MSBS_GitHub/Systems_Engineering/`** *(Branch: `se/design`, from `master`)* | **Single Source of Truth (Git-Tracked)** | All `.md` documents, `.csv` registers, `.drawio` diagrams, `SE_Health_Report.md`, `CHANGELOG.md`, `TODO_ROADMAP.md`, and `tools/`. |
| **OneDrive: `21-0 Systems Engineering/00_References/`** | **Static Reference PDFs (Not in Git)** | `NASA_Expanded_SE_Handbook_Vol1.pdf` and `Vol2.pdf` (read-only static PDFs; never duplicated in Git). |
| **OneDrive: `21-0 Systems Engineering/Word_Copies/`** | **Auto-Published Readable Snapshots** | Cleanly styled Microsoft Word (`.docx`) copies regenerated in one command by `python tools/se_update.py` (one-way mirror from Git `.md`; stale `.docx` files auto-pruned). *Single-tool rule: we will use EITHER Word exports OR Google Docs/Sheets — never both.* |
| **OneDrive: `21-1` through `21-9`** | **Read-Only Engineering & Procurement Files** | CAD, COMSOL `.mph`, MATLAB outputs, datasheets, tenders. **AI agents must treat `21 Design and Procurement` outside `21-0 Systems Engineering` as strictly READ-ONLY unless explicitly instructed otherwise.** |

---

## 2. Folder Map (Git Source of Truth)

| Path | Purpose | Key Files |
| :--- | :--- | :--- |
| **`README.md`** *(this file)* | Persistent project context & onboarding | Read first in any new chat |
| **`TODO_ROADMAP.md`** | Step-by-step collaborative execution checklist | Phases 0 through 4 |
| **`CHANGELOG.md`** | Chronological record of all updates | Updated on every change session |
| **`SE_Health_Report.md`** | Auto-generated master SE audit report | Requirements, SHA-256 links, PBS/Code checks, Function->PBS, N²/Interface checks, Safety & TPM coverage |
| **`01_SEMP/`** | SEMP, Methodology FAQ (incl. RVM rules), TPMs | `SEMP_Template.md`, **`SE_Methodology_and_FAQ.md`**, `TPM_Tracker_Template.csv` |
| **`02_ConOps_and_Stakeholders/`** | Stakeholders, NGOs, MOEs, operational & fault scenarios | `ConOps_Template.md` |
| **`03_PBS_and_Architecture/`** | Physical PBS (authoritative codes), Functional Allocation, Diagrams | `PBS_Register.csv`, `PBS_and_Architecture_Template.md`, `MSBS_PBS_Template.drawio` |
| **`04_Requirements_and_RVM/`** | Requirements & Verification Matrix (single source of truth) | `Requirements_and_Verification_Matrix.csv` *(usage rules live in `SE_Methodology_and_FAQ.md`)* |
| **`05_Interfaces/`** | External & internal interfaces, N² matrix, 1-page ICDs | `N2_Interface_Matrix_Template.csv`, `Interface_Register.csv`, `ICD_Sheet_Template.md` |
| **`06_Decisions_and_Trades/`** | Lightweight justification log & 1-page trade studies | `Engineering_Decision_Log.csv`, `Trade_Study_Template.md` |
| **`07_Risks_and_Safety/`** | Technical/Facility Risks (Tab A) & Runtime Hazards/Faults (Tab B) | `Risk_Register_Template.csv`, `Safety_and_Fault_Management_Template.csv` |
| **`08_Verification_and_Validation/`** | V&V Plan, test procedures/reports, commissioning SOP | `VV_Plan_Template.md`, `Test_Procedure_and_Report_Template.md`, `Commissioning_and_SOP_Template.md` |
| **`09_Gate_Reviews/`** | Gate 1-4 checklists & post-BL2 change control log | `Gate_Review_Checklist_Template.md`, `Engineering_Change_Log.csv` |
| **`tools/`** | Unified automation scripts | **`se_update.py`** (one-command full audit + `SE_Health_Report.md` + Word sync), `export_docx.py` |

---

## 3. Mandatory Session Hygiene & Reporting Rules (For Human + AI Continuity)

Every time changes are made to this Systems Engineering workspace:
1. **Consistency Check:** Verify that `README.md`, `01_SEMP/SEMP_Template.md`, `TODO_ROADMAP.md`, and `CHANGELOG.md` remain mutually consistent with the rest of the project.
2. **One-Command Refresh:** Run `python tools/se_update.py` (which runs all cross-file audits, regenerates `SE_Health_Report.md`, and refreshes all styled Word `.docx` copies in OneDrive `Word_Copies/` while pruning stale files).
3. **Explicit File Change Report:** In every chat reply after making edits, explicitly list **every document created, modified, or deleted** (at minimum updating `TODO_ROADMAP.md` and `CHANGELOG.md` whenever scope/status changes).

---

## 4. Persistent Technical & Project Context

### 4.1 Project Objective & Tailoring Philosophy
- **Researcher:** Elliot Jullier (PhD, Imperial College London).
- **Goal:** Design, procure, build, integrate, verify, validate, and commission a 6-DOF **Magnetic Suspension and Balance System (MSBS)** for wind-tunnel aerodynamic testing.
- **Methodology Basis:** Lightweight, low-overhead tailoring of *Expanded Guidance for NASA Systems Engineering* (`NASA/SP-2016-6105-SUPPL`, Vol. 1, Chapters 3-6), integrating the V-Cycle (Ch. 4 & Ch. 5) with streamlined Ch. 6 crosscutting processes.
- **Stripped vs. Kept:** NASA space-flight bureaucracy (EVM, JCL, TRL boards, space radiation/vacuum/launch vibration) is stripped. Lab-relevant MSBS environments are kept: **EMI/EMC, stray magnetic fields, I^2R thermal heating & calibration drift, aerodynamic/structural vibration, optical ambient/glare, 10-15 t floor loading & rigging, and deterministic hardware safety/fault management.**
- **Primary Purpose for PhD:** Prevent forgotten requirements/interfaces, enforce rigorous V&V, and preserve a low-friction audit trail justifying every design choice in the thesis and viva.

### 4.2 Current MSBS Technical State & Constraints
- **Magnetic Circuit & Modeling:**
  - Baseline architecture (`MSBS Architecture.png`): **10x electromagnet coils** (`PBS-02` / `COIL`) with iron cores/yokes, cooling, and **10x power amplifier channels** (`PBS-03` / `PWR_AMP`).
  - Active electromagnetic modeling in **COMSOL 6.4** and **MATLAB** (`msbs_requirement_tool`, `MagCalc_And_FieldPlot`).
- **Wind Tunnel Sizing (Parametric Requirement):**
  - Baseline **1 m working section**, kept **parametric** to evaluate a smaller tunnel if budget-constrained.
  - Note: Wind tunnel may be **shared with other users** — any MSBS-to-tunnel PC/control interface must remain loosely coupled / non-invasive.
- **Facility Scale (Mass & Electrical Power):**
  - Estimated total rig mass: **10-15 tonnes** (floor-loading & rigging constraint).
  - Estimated real electrical power: **~100 kW** (apparent power / kVA may be higher due to inductive coil loads; investigating **capacitor bank / power-factor correction**, plus breakers/RCDs/3-phase isolation).
- **Power Amplifiers (`PWR_AMP`):**
  - Market survey exists; manufacturer specs vary widely and require a normalized trade study before tender lock.
- **Cooling System (`COOL`):**
  - Candidate coolants: **Water or Galden**, targeting **no chiller required**.
  - Candidate geometries: **hollow conductors** vs. **coolant passed through the coil box**; iron core cooling undecided.
- **DAQ & Real-Time Control Hardware (`CTL` — Committed / Purchased):**
  - Purchased: **NI PXIe-1095** chassis (timing & sync) + **NI PXIe-8881** Xeon 8-Core Controller + **LabVIEW RT** (handles real-time acquisition and closed-loop control).
  - Remaining I/O modules and **control architecture** not yet finalized.
- **Operator PC (`PC` — `PBS-08`):**
  - Narrowly scoped host HMI/logging workstation interacting cleanly with `CTL` (`PBS-06`) and (optionally/loosely, due to shared tunnel) `WT` (`PBS-07`), plus human operator (`EXT`).
- **Position Sensing (`SENS`):**
  - Initial concept: **Line CCDs** (cheap, fast refresh, static-first testing).
  - Alternative evaluated: **High-speed global-shutter CMOS**.
  - Future option: **Neuromorphic cameras** (too expensive/experimental now, **but mechanical/optical/DAQ interfaces must preserve a clean upgrade path for CMOS, neuromorphic, and dynamic testing**).
- **Benchtop Prototype (`PBS-10.1` — Enabling Product):**
  - **Masters student** rig (~2 coils, ~20 V / 20 A PSU, simple NI chassis, 1D laser distance meter) for early COMSOL validation, DAQ speeds, control methodology, and limited power-amp dynamics testing.
- **Critical Fault Modes:** Power cut, overheat, short circuit, model tracking error, data processing lag (inside control loop), general loss of model control, cooling flow/leak loss, sensor occlusion/glare, single-channel amp trip cross-inhibit, and E-stop/stray B-field safety.

### 4.3 Acquisition & Gate-to-Baseline Strategy
- **Strictly "Buy" (No Make, No Reuse):** Coils/Yokes, Power Amplifiers (and potentially WT working section) go to **tender** with supplier verification (`Verification_Owner = Supplier-Tender`); all other items purchased online via **Imperial College Approved Suppliers**.
- **Gate 1** -> `BL1` (Functional Baseline, system-wide) | **Gate 2** -> `BL2` (Buy-to Baseline, rolling per subsystem before tender/PO) | **Gate 3** -> Integration/Test Readiness | **Gate 4** -> `BL3` (As-Built / Operational Baseline).

---

## 5. Single Command to Keep Everything Synced

Run from `ICL_MSBS_GitHub/Systems_Engineering/`:

```powershell
# Run full SE audit (requirements, SHA-256 hashes, PBS codes, Function->PBS, N2/Interfaces, Safety, TPMs),
# regenerate SE_Health_Report.md, AND update all Word (.docx) copies in OneDrive (pruning stale files):
python tools/se_update.py

# After editing requirements (updates Content_Hash while keeping suspect links flagged for review):
python tools/se_update.py --update-hashes

# After reviewing flagged suspect child links (syncs Parent_Hashes_At_Link):
python tools/se_update.py --accept-links

# Audit & report only (skip Word export):
python tools/se_update.py --no-docx
```

---

## 6. Open Decisions Pending Quick Confirmation (Phase 1.1–1.3)

1. **General Electrical Distribution (Breakers, RCDs, Isolators, Capacitor Bank):** Separate Tier 1 `PBS-11` (`ELEC`) so `PBS-03` (`PWR_AMP`) stays a 100% pure Amplifier Tender package, OR nest under `PBS-03` at Tier 2? *(Recommendation in `SE_Methodology_and_FAQ.md` §3.)*
2. **Single Readable Output Tool (No Both!):** Keep **automated Word `.docx` export to OneDrive** (offline, instant via `se_update.py`) OR switch completely to **Google Docs + Google Sheets** (removing `export_docx.py` and `Word_Copies/`)? *(Comparison in `SE_Methodology_and_FAQ.md` §7.)*
