# Verification & Validation (V&V) Plan — MSBS

> **Document Status:** `DRAFT / TEMPLATE (v0.1)` — *Baseline at Gate 2; update procedures before Gate 3.*  
> **Single Source of Truth Rule:** This document defines the **V&V strategy, test campaign sequence, facilities, and enabling rigs**. Individual requirement pass/fail tracking lives ONLY in `04_Requirements_and_RVM/Requirements_and_Verification_Matrix.csv` (linked via `Procedure_ID`)—never duplicate the full requirement table here.

---

## 1. V&V Philosophy & Responsibility Split
- **Verification ("Built Right"):** Proving every `shall` requirement in the RVM is met via `Test (T)`, `Analysis (A)`, `Inspection (I)`, or `Demonstration (D)`.
- **Validation ("Right Product for PhD Science"):** Proving the integrated MSBS satisfies `ConOps` operational scenarios and `MOE-###` targets in the wind tunnel.
- **Verification Ownership Split (Buy-Only Acquisition):**
  - **Supplier-Verified (Tendered Hardware — Coils/Yokes, Power Amps, opt. WT Section):** Supplier executes factory acceptance tests against tender specifications and delivers calibration/test certificates. Researcher audits certificates + performs incoming inspection in the lab.
  - **In-House Verified (COTS, Interfaces, Control Software, Integrated System):** Researcher executes bench, subsystem, and integrated verification tests.
- **Single-Unit ("Protoflight") Guardrails:** Because there is only one full-scale MSBS rig, test envelopes must verify design margins safely without over-stressing coil insulation, amplifiers, or wind-tunnel windows.

---

## 2. Bottom-Up Integration & Verification Campaign Sequence

### Stage 0 — Early Risk Reduction (Benchtop 2-Coil Prototype — `PBS-10.1`)
- **Objective:** De-risk before full-scale hardware arrives/is finalized.
- **Scope:** Validate COMSOL electromagnetic force/field predictions against 2-coil measurements; exercise NI LabVIEW RT DAQ speeds & closed-loop control laws with 1D laser sensor; verify limited amplifier dynamics (20 V / 20 A class).
- **Procedures:** `PROC-001` (COMSOL Model Validation), `PROC-002` (Benchtop Control & DAQ Timing).

### Stage 1 — Factory Verification & Incoming Acceptance (Component Level)
- **Scope:** Audit supplier factory test reports for Coils/Yokes (`PBS-02`) and Power Amplifiers (`PBS-03`); perform incoming inspection and bench check of COTS items (PXIe cards, line CCDs, cooling pump/sensors, safety relays).
- **Procedures:** `PROC-101` (Coils/Yokes Incoming & Spec Audit), `PROC-102` (Power Amp Bench/Dummy-Load Check), `PROC-103` (Position Sensor Bench Accuracy & Refresh Rate), `PROC-104` (Cooling Loop Flow/Leak/Pressure Test).

### Stage 2 — Subsystem Integration & Dry-Bench Verification (No Wind)
- **Scope:** Integrate Safety Interlocks (`PBS-09`), PXIe RT Control (`PBS-06`), Power Amps (`PBS-03`), Cooling (`PBS-04`), Coils (`PBS-02`), and Sensors (`PBS-05`).
- **Key Tests:**
  - `PROC-201`: Hardware Safety Interlock, Watchdog & Emergency Dump Verification (verified *before* full power!).
  - `PROC-202`: EMI/EMC Co-existence Check (position sensor noise floor with 10x amplifiers energized).
  - `PROC-203`: Thermal Soak & Structural Drift Verification (at rated duty cycle; verify coil temp & optical mount drift).
  - `PROC-204`: Zero-Wind Levitation, Step Response & Stability Margin Test.
  - `PROC-205`: Static 5/6-DOF Force & Moment Calibration (using `PBS-10.2` dead-weight / load-cell fixture).

### Stage 3 — Wind-Tunnel Integration & End-to-End Validation (Wind-On)
- **Scope:** Install into Wind Tunnel Working Section (`PBS-07`); execute full `ConOps` operational scenarios and off-nominal fault drills.
- **Key Validation Tests:**
  - `PROC-301`: Wind-On Benchmark Model Validation *(e.g., sphere / reference bluff body drag & lift vs. established literature & uncertainty budget — closes `MOE-01`, `MOE-02`)*.
  - `PROC-302`: Off-Nominal / Fault-Recovery Drills *(safe model arrest/catch, tracking-error trip, simulated processing lag trip)*.
  - `PROC-303`: Solo-Operator ConOps Turnaround & Repeatability Demonstration *(closes `MOE-03`)*.

---

## 3. Enabling Products & Calibrated Test Equipment Required
*(Cross-reference `PBS-10` and `ENAB-###` requirements in the RVM.)*
- [ ] Benchtop 2-coil prototype (`PBS-10.1`)
- [ ] Non-ferromagnetic static calibration fixture & calibrated masses/load cells (`PBS-10.2`)
- [ ] Model injection & retrieval jig (`PBS-10.3`)
- [ ] Lab instruments (3-axis Gaussmeter, oscilloscope, current probes, thermal camera, micrometer translation stage, power-quality analyser) + calibration due dates.

---

## 4. Discrepancy & Nonconformance Handling
1. **Stop-Test Rule:** If any safety trip triggers unexpectedly or hardware exceeds safe current/temp limits, halt test immediately and enter Safe State (`Mode 7`).
2. **Logging:** Record discrepancies in the As-Run Report section of `Test_Procedure_and_Report_Template.md` and link in the RVM `Discrepancy_Ref` column.
3. **Disposition:** Fix & Retest (preferred), Modify Design (`Engineering_Change_Log.csv`), or Formal Waiver (approved by supervisor if MOE/safety is uncompromised).

*Source: `ICL_MSBS_GitHub/Systems_Engineering/08_Verification_and_Validation/VV_Plan_Template.md` (branch `se/design`).*
