# MSBS Systems Engineering — Collaborative Implementation To-Do List

Use this checklist as our step-by-step working roadmap.
**Sequencing Rule:** We will finish **Phase 1 (Gate 1 / `BL1`)** completely before moving on to Phase 2 coil and power amplifier tender specifications.
**Methodology & Q&A Reference:** See [`01_SEMP/SE_Methodology_and_FAQ.md`](01_SEMP/SE_Methodology_and_FAQ.md) for the rationale behind every step below.

---

## Phase 0 — Tooling & GitHub Setup (COMPLETE)
- [x] **0.1 GitHub Connection:** Created branch `se/design` cleanly off `master` with folder `Systems_Engineering/` inside `ICL_MSBS_GitHub` (outside OneDrive to prevent multi-PC `.git` conflicts) and removed duplicate starter files from OneDrive.
- [x] **0.2 Check Editable Diagrams:** Confirmed `03_PBS_and_Architecture/MSBS_PBS_Template.drawio` renders cleanly in draw.io Desktop.
- [x] **0.3 Tidy References:** Moved `NASA_Expanded_SE_Handbook_Vol1.pdf` and `Vol2.pdf` into OneDrive `21-0 Systems Engineering/00_References/` (not duplicated in Git).
- [x] **0.4 Persistent Context, Unified Updater & Readable Exports:** Added `README.md`, merged `SE_Methodology_and_FAQ.md`, and built `tools/se_update.py` (full SE audit + `SE_Health_Report.md` + automated Word `.docx` sync).

---

## Phase 1 — Gate 1: Concept & Requirements Lock (`BL1 — Functional Baseline`)
*(Strict NASA cascade: Governance -> ConOps & MOEs -> Tier 1 PBS & External/N² Flows -> SYS- MOPs & Completeness Sweep -> Risks, Safety & TPM Targets -> Gate 1 Review)*

- [ ] **1.1 Finalize `SEMP_Template.md` (Process, Data Mgmt & Conventions — NO TPM numbers locked yet):**
  - [ ] Fill in supervisor, lab technician, and Masters student names/roles.
  - [ ] Confirm Gate 1-4 tabletop review format and sign-off criteria.
  - [ ] Lock single readable-export tool choice: keep **automated Word `.docx` in OneDrive** OR switch completely to **Google Docs + Google Sheets** (never both).
- [ ] **1.2 Complete `ConOps_Template.md` (Stakeholders, MOEs, Modes & Context):**
  - [ ] Fill in Stakeholder Register (`STK-01`..`STK-05`), Needs/Goals/Objectives (NGOs), and **Measures of Effectiveness (`MOE-01`..`MOE-04`)**.
  - [ ] Define the parametric wind-tunnel sizing envelope (**1 m baseline** vs. smaller fallback tunnel if budget-constrained) and shared-tunnel operating constraints.
  - [ ] Finalize Operational Modes (Idle, Startup/BIT, Levitation, Wind-On Static, Future Dynamic envelope, Cooldown) and all **10 Emergency/Fault Scenarios (`FLT-01`..`FLT-10`)**.
  - [ ] Draw the System Context / Black-Box diagram in draw.io (treating Magnetic + Power Circuit cleanly as a block and showing **100% of External Interfaces**).
- [ ] **1.3 Lock Tier 0/1 `PBS`, Functional Allocation & Phase 1 Interfaces (`03_` & `05_`):**
  - [ ] Confirm Tier 1 Physical PBS boundaries in `PBS_Register.csv` & `MSBS_PBS_Template.drawio` (`COIL`, `PWR_AMP`, narrow `PC` interacting with `CTL` & loosely `WT` only; decide whether general electrical breakers/RCDs/isolators/capacitors get standalone `PBS-11` `ELEC` or Tier 2 under `PBS-03`; confirm standalone `PBS-09 SAF` and `Test Model / Core` placement).
  - [ ] Complete the lightweight Functional Flow (`F-01`..`F-08`) and Function-to-PBS Allocation Table (`PBS_and_Architecture_Template.md`).
  - [ ] Build the draw.io Signal, Power, Thermal & Physical Flow diagram (evolving `MSBS Architecture.png`).
  - [ ] Complete **External Interfaces** in `Interface_Register.csv` and the **Tier 1 Internal N² Connectivity Matrix** in `N2_Interface_Matrix_Template.csv` (detailed internal pinouts/ICDs wait until Phase 2).
- [ ] **1.4 Populate Top-Level System Requirements (`SYS-###` & `SAF-###`) in `Requirements_and_Verification_Matrix.csv`:**
  - [ ] Delete the 3 `[EXAMPLE]` rows and run the **5-Step Completeness Pathway** (`SE_Methodology_and_FAQ.md` §5): ConOps modes -> quantified **MOPs** (Threshold & Goal) -> all 6 crosscutting categories (lab environments, safety, HSI, upgradeability to CMOS/neuromorphic & dynamic tests, Buy-only/PXIe/no-chiller constraints, UK/Imperial standards) -> External Interfaces.
  - [ ] Run `python tools/se_update.py --accept-links` to initialize SHA-256 hashes and verify `SE_Health_Report.md`.
- [ ] **1.5 Populate Initial Risks, Safety Table & Lock TPM Targets (`07_` & `01_`):**
  - [ ] Score Technical & Facility risks in `Risk_Register_Template.csv` (10-15 t floor load, 100 kW / apparent power kVA, cooling without chiller, amp spec interpretation, COMSOL validation).
  - [ ] Convert every runtime hazard (`HAZ-001`..`HAZ-010`) in `Safety_and_Fault_Management_Template.csv` into a verifiable `SAF-###` requirement in the RVM.
  - [ ] **Derive and lock initial TPM targets & margins** in `01_SEMP/TPM_Tracker_Template.csv` directly from the locked `SYS-###` MOPs and top risks.
- [ ] **1.6 Hold Gate 1 Tabletop Review** with supervisor -> Run `python tools/se_update.py` -> Tag `BL1-Gate1`.

---

## Phase 2 — Rolling Gate 2: Subsystem Design Freeze & Order Release (`BL2 — Buy-to Baseline`)
*(Start ONLY after Phase 1 / Gate 1 is locked. Expand each Tier 1 PBS node to Tier 2/3 Buy-level leaves and lock internal ICDs before tendering/ordering. Tackle highest-lead-time tendered subsystems FIRST!)*

- [ ] **2.1 Benchtop 2-Coil Prototype (`PBS-10.1`) Alignment:**
  - [ ] Define exact verification objectives for the Masters student's 2-coil rig (COMSOL force/field anchor, NI DAQ loop rate, 1D control law, limited amp dynamics) in `VV_Plan_Template.md` (`PROC-001`, `PROC-002`).
- [ ] **2.2 Electromagnet Coils & Yokes (`PBS-02` / `COIL` — Tender Priority):**
  - [ ] Expand `PBS-02` to Tier 2 Buy leaves; review COMSOL outputs and existing tender spec; capture allocated & derived `SUB-COIL-###` requirements in the RVM with `Verification_Owner = Supplier-Tender`.
  - [ ] Freeze internal ICDs (`IF-001` Power Feed, `IF-002` Cooling, Mechanical Frame Mounts, Optical Keep-Outs) before finalizing tender spec.
- [ ] **2.3 Power Amplifiers (`PBS-03` / `PWR_AMP` — Tender Priority):**
  - [ ] Complete Power Amplifier Spec Normalization & Trade Study (`Trade_Study_Template.md`) to translate conflicting manufacturer datasheets (real vs. apparent power, 4-quadrant/inductive slew rate, capacitor bank options) into clean tender specs.
  - [ ] Lock `SUB-PWR_AMP-###` and `IF-001` / `IF-004` / `IF-006` ICDs.
- [ ] **2.4 Cooling System (`PBS-04` / `COOL`):**
  - [ ] Complete Trade Study: Hollow wires vs. Coil box; Water vs. Galden; whether iron cores need cooling; verify no-chiller thermal margin (`TPM-05`).
- [ ] **2.5 Position Sensing (`PBS-05` / `SENS`):**
  - [ ] Complete Trade Study: Line CCDs (initial static) vs. Global-Shutter CMOS, documenting mechanical/optical/DAQ interface rules so future CMOS or neuromorphic upgrades are preserved.
- [ ] **2.6 DAQ & Control Architecture (`PBS-06` / `CTL`):**
  - [ ] Complete Control Architecture Trade Study (leveraging purchased PXIe-1095 + PXIe-8881 + LabVIEW RT + benchtop prototype results) and select remaining NI I/O modules from Imperial Approved Suppliers.
- [ ] **2.7 Wind-Tunnel Working Section, Frame, Electrical Distribution & Safety (`PBS-01`, `PBS-07`, `PBS-09`, `ELEC`):**
  - [ ] Lock 1 m vs. scaled working-section decision, mechanical frame loads, optical windows, breakers/RCDs/isolators, model catch-net, and hardwired safety interlocks (`SAF-###`).
- [ ] **2.8 Complete `VV_Plan_Template.md`** (link every RVM requirement to a `PROC-###` ID) and hold rolling Gate 2 reviews before each tender/PO -> Tag `BL2-<Subsystem>-Order`.

---

## Phase 3 — Gate 3: Integration & Test Readiness (`SIR / TRR`)
- [ ] **3.1 Audit Supplier Factory Verification Certificates** for Coils/Yokes and Power Amplifiers (`PROC-101`, `PROC-102`).
- [ ] **3.2 Incoming Bench Checks** on COTS items (PXIe I/O, line CCDs, cooling loop, safety relays).
- [ ] **3.3 Write & Approve Integration/Test Procedures** (`PROC-201` through `PROC-205`, starting with Hardware Safety Interlocks & E-Stop).
- [ ] **3.4 Complete Imperial Lab H&S Risk Assessment** & hold Gate 3 Review before full-power energizing.

---

## Phase 4 — Gate 4: Commissioning & Validation (`BL3 — As-Built / Operational Baseline`)
- [ ] **4.1 Execute Dry-Bench Verification (`PROC-201`..`PROC-205`):** Safety interlocks, EMI/noise check, thermal soak/drift, zero-wind levitation, 5/6-DOF static force/moment calibration.
- [ ] **4.2 Execute Wind-On Validation (`PROC-301`..`PROC-303`):** Benchmark model validation against literature, fault-recovery drills, solo-operator ConOps check.
- [ ] **4.3 Close RVM (`se_update.py` = 100% Pass/Waived)**, finalize `Commissioning_and_SOP_Template.md` & As-Built config -> Tag `BL3-Commissioned`.
