# MSBS Systems Engineering — Project Home & Persistent Context

**Start Here (Humans & Future AI Chats):** This file (`ICL_MSBS_GitHub/Systems_Engineering/README.md`) is the single entry point for the Imperial College London Magnetic Suspension and Balance System (MSBS) Systems Engineering workspace. Reading this file + `TODO_ROADMAP.md` + `CHANGELOG.md` + `SE_Health_Report.md` gives full context to resume work in any new session without losing prior decisions.

- **Master Google Doc (All Prose Docs, Tabbed):** [ICL MSBS — Systems Engineering Handbook](https://docs.google.com/document/d/120eNa_rJOdZZI55TP34qpCwM1xLz4vmnFLTjHHKRiiA/edit)
- **Master Google Sheet (All 9 Registers, Tabbed):** [ICL MSBS — Systems Engineering Registers](https://docs.google.com/spreadsheets/d/1NlnvDPC7JG-6wMLw9MMfdeh5-_m04bSskfsn-6DdBJ0/edit)
- **Current Git Branch:** `se/design` (branched cleanly from `master`)
- **Current Phase:** `Phase 0.5 (Pre-Allocation SE & PBS Setup Sign-Off) -> Phase 1 (Gate 1: BL1 Functional Baseline)`
- **Rule of Order:** Complete **Phase 0.5 & Phase 1 (Gate 1)** completely *before* finalizing Phase 2 coil and power amplifier tender specifications.
- **Where Methodology Questions & Answers Live:** `01_SEMP/SE_Methodology_and_FAQ.md` ([Open in Google Docs](https://docs.google.com/document/d/120eNa_rJOdZZI55TP34qpCwM1xLz4vmnFLTjHHKRiiA/edit?tab=t.ymz4xtepyg8d))

---

## 1. Zero-Duplication Storage Layout (GitHub + Google Workspace + OneDrive)

This project uses **GitHub (`.md`/`.csv`) + Google Docs & Google Sheets ONLY** (Microsoft Word `.docx` exports have been removed to prevent duplication and multi-PC sync clutter):

| Location | Role | Exact Contents |
| :--- | :--- | :--- |
| **`ICL_MSBS_GitHub/Systems_Engineering/`** *(Branch: `se/design`, from `master`)* | **Version-Controlled Master (Git)** | All `.md` docs, `.csv` registers, `.drawio` diagrams, `SE_Health_Report.md`, `google_workspace_map.json`, and `tools/se_update.py`. |
| **Google Workspace (2 Tabbed Master Files)** | **Human-Readable & Collaborative Layer** | 1 Master Tabbed Google Doc ([Handbook](https://docs.google.com/document/d/120eNa_rJOdZZI55TP34qpCwM1xLz4vmnFLTjHHKRiiA/edit)) + 1 Master Tabbed Google Sheet ([Registers](https://docs.google.com/spreadsheets/d/1NlnvDPC7JG-6wMLw9MMfdeh5-_m04bSskfsn-6DdBJ0/edit)). All direct tab links are listed below. |
| **OneDrive: `21-0 Systems Engineering/`** | **Static PDFs + 1-Click Browser Shortcuts** | `00_References/` (`NASA_Expanded_SE_Handbook_Vol1.pdf` & `Vol2.pdf`), `WHERE_ARE_THE_MASTER_FILES.txt`, and 2 `.url` shortcuts to the Master Google Doc and Master Google Sheet. |
| **OneDrive: `21-1` through `21-9`** | **Read-Only Engineering & Procurement Files** | CAD, COMSOL `.mph`, MATLAB outputs, datasheets, tenders. **AI agents must treat `21 Design and Procurement` outside `21-0 Systems Engineering` as strictly READ-ONLY unless explicitly instructed otherwise.** |

---

## 2. Master Document & Register Directory (With Direct Google Links)

### Prose Documents (Master Google Doc Tabs)

| Local Git File | Purpose | Direct Google Doc Tab |
| :--- | :--- | :--- |
| `README.md` | Persistent project context & onboarding | [Home & Context](https://docs.google.com/document/d/120eNa_rJOdZZI55TP34qpCwM1xLz4vmnFLTjHHKRiiA/edit?tab=t.0) |
| `SE_Health_Report.md` | Auto-generated master SE audit dashboard | [SE Health Report](https://docs.google.com/document/d/120eNa_rJOdZZI55TP34qpCwM1xLz4vmnFLTjHHKRiiA/edit?tab=t.k98mbm7eg06j) |
| `TODO_ROADMAP.md` | Collaborative step-by-step roadmap (Phases 0–4) | [TODO Roadmap](https://docs.google.com/document/d/120eNa_rJOdZZI55TP34qpCwM1xLz4vmnFLTjHHKRiiA/edit?tab=t.r7h9jg7dk3s1) |
| `01_SEMP/SEMP_Template.md` | Systems Engineering Management Plan | [SEMP](https://docs.google.com/document/d/120eNa_rJOdZZI55TP34qpCwM1xLz4vmnFLTjHHKRiiA/edit?tab=t.8leidoilvrx) |
| `01_SEMP/SE_Methodology_and_FAQ.md` | Living SE Methodology Guide, RVM Rules & Q&As | [Methodology & FAQ](https://docs.google.com/document/d/120eNa_rJOdZZI55TP34qpCwM1xLz4vmnFLTjHHKRiiA/edit?tab=t.ymz4xtepyg8d) |
| `02_ConOps_and_Stakeholders/ConOps_Template.md` | Stakeholders, NGOs, MOEs, modes & fault scenarios | [ConOps](https://docs.google.com/document/d/120eNa_rJOdZZI55TP34qpCwM1xLz4vmnFLTjHHKRiiA/edit?tab=t.1gkc1em1r2av) |
| `03_PBS_and_Architecture/PBS_and_Architecture_Template.md` | Physical PBS, Pre-Allocation Checklist & Function Allocation | [PBS & Architecture](https://docs.google.com/document/d/120eNa_rJOdZZI55TP34qpCwM1xLz4vmnFLTjHHKRiiA/edit?tab=t.qfbdus4wj3lm) |
| `05_Interfaces/ICD_Sheet_Template.md` | 1-page Interface Control Document template | [ICD Template](https://docs.google.com/document/d/120eNa_rJOdZZI55TP34qpCwM1xLz4vmnFLTjHHKRiiA/edit?tab=t.u4s0ktpa6sgl) |
| `06_Decisions_and_Trades/Trade_Study_Template.md` | 1-page Trade Study template | [Trade Study Template](https://docs.google.com/document/d/120eNa_rJOdZZI55TP34qpCwM1xLz4vmnFLTjHHKRiiA/edit?tab=t.q9zugevek1b3) |
| `08_Verification_and_Validation/VV_Plan_Template.md` | V&V Plan & benchtop prototype validation | [V&V Plan](https://docs.google.com/document/d/120eNa_rJOdZZI55TP34qpCwM1xLz4vmnFLTjHHKRiiA/edit?tab=t.p4felekzucgp) |
| `08_Verification_and_Validation/Test_Procedure_and_Report_Template.md` | Test Procedure & As-Run Report template | [Test Procedure](https://docs.google.com/document/d/120eNa_rJOdZZI55TP34qpCwM1xLz4vmnFLTjHHKRiiA/edit?tab=t.mlz91nui7fwq) |
| `08_Verification_and_Validation/Commissioning_and_SOP_Template.md` | Commissioning & Operating SOP template | [Commissioning SOP](https://docs.google.com/document/d/120eNa_rJOdZZI55TP34qpCwM1xLz4vmnFLTjHHKRiiA/edit?tab=t.qr2fkuxnxc0c) |
| `09_Gate_Reviews/Gate_Review_Checklist_Template.md` | Gate 1–4 tabletop review checklists | [Gate Checklists](https://docs.google.com/document/d/120eNa_rJOdZZI55TP34qpCwM1xLz4vmnFLTjHHKRiiA/edit?tab=t.estntmmx9r5s) |
| `CHANGELOG.md` | Chronological record of all baseline & doc updates | [Changelog](https://docs.google.com/document/d/120eNa_rJOdZZI55TP34qpCwM1xLz4vmnFLTjHHKRiiA/edit?tab=t.r97i9mkkyg1q) |

### Engineering Matrices & Registers (Master Google Sheet Tabs)

| Local Git CSV | Purpose | Direct Google Sheet Tab |
| :--- | :--- | :--- |
| `04_Requirements_and_RVM/Requirements_and_Verification_Matrix.csv` | Requirements & Verification Matrix (SHA-256 linked) | [RVM](https://docs.google.com/spreadsheets/d/1NlnvDPC7JG-6wMLw9MMfdeh5-_m04bSskfsn-6DdBJ0/edit#gid=0) |
| `03_PBS_and_Architecture/PBS_Register.csv` | Authoritative `PBS_ID` & `Subsystem_Code` table | [PBS](https://docs.google.com/spreadsheets/d/1NlnvDPC7JG-6wMLw9MMfdeh5-_m04bSskfsn-6DdBJ0/edit#gid=20962458) |
| `05_Interfaces/N2_Interface_Matrix_Template.csv` | Tier 1 N² subsystem interaction matrix | [N2_Matrix](https://docs.google.com/spreadsheets/d/1NlnvDPC7JG-6wMLw9MMfdeh5-_m04bSskfsn-6DdBJ0/edit#gid=456142288) |
| `05_Interfaces/Interface_Register.csv` | External & internal `IF-###` register | [Interfaces](https://docs.google.com/spreadsheets/d/1NlnvDPC7JG-6wMLw9MMfdeh5-_m04bSskfsn-6DdBJ0/edit#gid=369475084) |
| `06_Decisions_and_Trades/Engineering_Decision_Log.csv` | Lightweight design-justification log | [Decisions](https://docs.google.com/spreadsheets/d/1NlnvDPC7JG-6wMLw9MMfdeh5-_m04bSskfsn-6DdBJ0/edit#gid=945470140) |
| `07_Risks_and_Safety/Risk_Register_Template.csv` | Technical & facility risks (Tab A) | [Risks](https://docs.google.com/spreadsheets/d/1NlnvDPC7JG-6wMLw9MMfdeh5-_m04bSskfsn-6DdBJ0/edit#gid=1987145398) |
| `07_Risks_and_Safety/Safety_and_Fault_Management_Template.csv` | Runtime hazards & fault responses (Tab B) | [Safety_Faults](https://docs.google.com/spreadsheets/d/1NlnvDPC7JG-6wMLw9MMfdeh5-_m04bSskfsn-6DdBJ0/edit#gid=314549276) |
| `01_SEMP/TPM_Tracker_Template.csv` | Technical Performance Measures & margin tracker | [TPMs](https://docs.google.com/spreadsheets/d/1NlnvDPC7JG-6wMLw9MMfdeh5-_m04bSskfsn-6DdBJ0/edit#gid=582196419) |
| `09_Gate_Reviews/Engineering_Change_Log.csv` | Post-BL2 change control log | [Change_Log](https://docs.google.com/spreadsheets/d/1NlnvDPC7JG-6wMLw9MMfdeh5-_m04bSskfsn-6DdBJ0/edit#gid=1461789315) |

*Editable Diagrams (Git):* `03_PBS_and_Architecture/MSBS_PBS_Template.drawio` | *Local Audit Script:* `tools/se_update.py` | *Google ID Map:* `google_workspace_map.json`

---

## 3. Mandatory Session Hygiene & Reporting Rules (For Human + AI Continuity)

Every time changes are made to this Systems Engineering workspace:
1. **Consistency Check:** Verify that `README.md`, `01_SEMP/SEMP_Template.md`, `TODO_ROADMAP.md`, and `CHANGELOG.md` remain mutually consistent with the rest of the project.
2. **Audit & Google Sync:** Run `python tools/se_update.py` locally to refresh `SE_Health_Report.md`, then sync modified Markdown tabs / CSV sheets to Google Docs & Google Sheets via Antigravity (`gdocs` / `gsheets`) using `google_workspace_map.json`.
3. **SE-Only Git Commit & Push (Standing Permission):** Always inspect `git status` first, stage **strictly SE-specific files** (explicit paths under `Systems_Engineering/` — NEVER `git add .` at repo root and NEVER stage `COMSOL/`, `MatLab/`, or other parallel-branch work), commit on branch `se/design`, and **`git push origin se/design`**. Leave any unrelated COMSOL/MATLAB changes completely untouched and unstaged.
4. **Explicit File Change Report:** In every chat reply after making edits, explicitly list **every document created, modified, or deleted** (at minimum updating `TODO_ROADMAP.md` and `CHANGELOG.md` whenever scope/status changes), plus the commit hash pushed to `origin/se/design`.

---

## 4. Persistent Technical & Project Context

### 4.1 Project Objective & Tailoring Philosophy
- **Researcher:** Elliot Jullier (PhD, Imperial College London).
- **Goal:** Design, procure, build, integrate, verify, validate, and commission a 6-DOF **Magnetic Suspension and Balance System (MSBS)** for wind-tunnel aerodynamic testing.
- **Methodology Basis:** Lightweight, low-overhead tailoring of *Expanded Guidance for NASA Systems Engineering* (`NASA/SP-2016-6105-SUPPL`, Vol. 1, Chapters 3–6), integrating the V-Cycle (Ch. 4 & Ch. 5) with streamlined Ch. 6 crosscutting processes.
- **Stripped vs. Kept:** NASA space-flight bureaucracy (EVM, JCL, TRL boards, space radiation/vacuum/launch vibration) is stripped. Lab-relevant MSBS environments are kept: **EMI/EMC, stray magnetic fields, I²R thermal heating & calibration drift, aerodynamic/structural vibration, optical ambient/glare, 10–15 t floor loading & rigging, and deterministic hardware safety/fault management.**

### 4.2 Current MSBS Technical State & Constraints
- **Supporting Frame (`PBS-01` / `FRAME`):** Load-bearing ~10–15 t structural support interfacing with `COIL`, `SENS` (must evaluate optical/vibration/thermal decoupling from coils), `WT`, `COOL` manifolds, `SAF` E-stops, and `EXT` floor spreader.
- **Magnetic Circuit & Modeling (`PBS-02` / `COIL`):** 10x electromagnet coils + iron cores/yokes modeled in COMSOL 6.4 and MATLAB (`msbs_requirement_tool`, `MagCalc_And_FieldPlot`). Tendered supplier-verified package.
- **Power Amplifiers (`PBS-03` / `PWR_AMP`):** 10x amplifier channels (~100 kW real power). Pure tendered supplier-verified package; manufacturer specs require normalization trade study before tender lock.
- **Electrical Power Distribution & Grounding (`PBS-11` / `ELEC`):** Integration-heavy balance-of-plant: 3-phase main isolator, MCBs/MCCBs, Type-B RCDs, contactors, reactive-power capacitor bank, high-current cabling/busbars, EMC filters, HV/LV segregation, and star-point earthing.
- **Cooling System (`PBS-04` / `COOL`):** Water or Galden, explicitly targeting **no chiller required**; hollow wire vs. coil box undecided; iron core cooling undecided.
- **Position Sensing (`PBS-05` / `SENS`):** Initial **Line CCDs** + backlighting/optics (static-first), evaluating high-speed global-shutter CMOS, preserving upgrade path for **neuromorphic cameras** and **dynamic testing**.
- **DAQ & Real-Time Control (`PBS-06` / `CTL` — Purchased):** **NI PXIe-1095** chassis (timing & sync) + **NI PXIe-8881** Xeon 8-Core Controller + **LabVIEW RT**. Owns real-time DAQ and closed-loop control; I/O cards & control law undecided.
- **Wind Tunnel Working Section & Test Model (`PBS-07` / `WT`):** Baseline **1 m working section**, kept **parametric** to evaluate a smaller fallback tunnel if budget-constrained. Shared facility with other users. Confirm at Step 1.3 whether **Test Model + Permanent Magnet Core** splits into `PBS-12` (`MODEL`).
- **Operator PC (`PBS-08` / `PC`):** Narrowly scoped host HMI & archival workstation interacting cleanly with `CTL` (`PBS-06`), optionally/loosely (read-only) with shared `WT` (`PBS-07`), and Operator (`EXT`) only.
- **Safety & Interlocks (`PBS-09` / `SAF`):** Hardwired E-stop, thermal/flow/leak/watchdog interlocks, and inductive energy dump logic independent of PC and RT OS.
- **Benchtop Prototype (`PBS-10.1` / `ENAB-EDU`):** Masters student 2-coil rig (~20 V / 20 A PSU, simple NI chassis, 1D laser sensor) for early COMSOL validation, DAQ speeds, control methodology, and limited power-amp dynamics testing.
- **Procurement & Baselines:** Strictly **Buy** (Coils, Power Amps, potentially WT via Tender with Supplier Verification; rest via Imperial Approved Suppliers). Gates 1–4 directly lock `BL1` (Functional), `BL2` (Buy-to, rolling per subsystem), and `BL3` (As-Built).

---

## 5. Quick Local Audit Commands

Run from `ICL_MSBS_GitHub/Systems_Engineering/`:

```powershell
# Run full local SE audit (RVM/SHA-256, PBS/Codes, Function->PBS, N2/Interfaces, Safety, TPMs)
# and regenerate SE_Health_Report.md in <1 second:
python tools/se_update.py

# Update Content_Hash after editing requirements (keeps suspect links flagged for review):
python tools/se_update.py --update-hashes

# Accept/sync parent->child hashes AFTER reviewing flagged suspect child requirements:
python tools/se_update.py --accept-links
```

*(To push updated tabs to Google Docs & Google Sheets, ask Antigravity to sync using `google_workspace_map.json`.)*
