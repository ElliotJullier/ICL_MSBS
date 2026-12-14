# Product Breakdown Structure (PBS) & System Architecture

> **LARGE NOTE — HOW & WHEN TO CHANGE THIS PRELIMINARY PBS:**
> 1. **What this currently is:** A *preliminary Tier 0 / Tier 1 skeleton* aligned with your existing design folders (`21-1`..`21-8`) and `MSBS Architecture.png`. It is intentionally kept at Tier 1 for Phase 1 so we do not lock unfinished sub-assemblies too early.
> 2. **When to update it:**
>    - **Before Gate 1 (`BL1`):** Complete the Pre-Allocation Readiness Checklist below and lock Tier 1 boundaries & `Subsystem_Code`s.
>    - **During Gate 2 (`BL2`, rolling per subsystem):** Expand each Tier 1 box down to **Tier 2 / Tier 3** until every leaf node is a discrete **Buy** item (Tendered package or Approved Supplier COTS part).
>    - **After Gate 2:** Any structural addition/removal of a PBS node requires an entry in `09_Gate_Reviews/Engineering_Change_Log.csv` and a re-run of `python tools/se_update.py`.
> 3. **Golden Rule:** Keep `PBS_Register.csv`, `MSBS_PBS_Template.drawio`, and `05_Interfaces/N2_Interface_Matrix_Template.csv` using the **exact same `PBS_ID` and `Subsystem_Code` values**.

---

## 0. Pre-Allocation SE Setup & PBS Completeness TODO (Complete Before Requirements Allocation!)

Before digging into top-level `SYS-###` and `SUB-###` allocation (Step 1.4), verify and resolve these structural PBS questions in Step 1.3:

- [ ] **Check 1 — Supporting Frame (`PBS-01` / `FRAME`) Interfaces with `COIL`, `SENS` & `WT`:** Confirm `PBS-01` owns structural mounting and alignment across the coils, sensors, and working section — AND explicitly decide whether the **position-sensing optical bench (`PBS-05`) must be mechanically/thermally decoupled** from the coil support frame to prevent vibration & thermal calibration drift.
- [ ] **Check 2 — Integration-Heavy Electrical Distribution (`PBS-11` / `ELEC`):** Confirm exact boundary between `PBS-11` (`ELEC`: 3-phase isolator, MCBs/MCCBs, Type-B RCDs, contactors, reactive-power capacitor bank, EMC filters, cable segregation, star earthing), `PBS-03` (`PWR_AMP`: pure 10x amplifier tender package), `PBS-09` (`SAF`: hardwired interlock/E-stop logic), and `EXT` (Imperial Estates upstream switchgear).
- [ ] **Check 3 — Should Test Model & Permanent Magnet Core (`MODEL`) Split Out of `PBS-07` (`WT`)?** Because the wind tunnel is a shared facility (and working section may be tendered), decide whether the **Test Model + Permanent Magnet Core** should become its own Tier 1 node (`PBS-12` / `MODEL`) to cleanly track its magnetic, optical, aerodynamic, and capture-jig interfaces.
- [ ] **Check 4 — Optical Illumination / Backlighting & Ambient Shrouding:** Confirm these live explicitly as Tier 2 leaves inside `PBS-05` (`SENS`) so their power, heat, and mechanical frame mounting are not forgotten.
- [ ] **Check 5 — Physical Model Catch / Arrestor & Window Protection:** Assign a single unambiguous Tier 1 owner (`PBS-07` `WT` vs. `PBS-09` `SAF`) for the passive arrestor protecting glass windows and tunnel walls on loss of control.
- [ ] **Check 6 — EMI/EMC Shielding & Cable Routing Segregation:** Confirm ownership split between `PBS-11` (`ELEC` — cable specs, shielding, star ground) and `PBS-01` (`FRAME` — segregated trays/brackets keeping 100 kW PWM feeds away from line-CCD/DAQ signals).
- [ ] **Check 7 — Operator PC (`PBS-08` / `PC`) Narrow Scope:** Confirm `PC` interfaces ONLY with `CTL` (`PBS-06`), optionally/loosely (read-only) with shared `WT` (`PBS-07`), and Operator (`EXT`), with zero safety-critical dependencies.

---

## 1. Preliminary Tier 0 / Tier 1 Product Breakdown Structure (PBS)

*(Editable draw.io diagram provided in `MSBS_PBS_Template.drawio` — open directly in draw.io Desktop; update to add `PBS-11 ELEC` when locking Step 1.3.)*

* **PBS-00 (`SYS`): Complete MSBS System**
  * **PBS-01 (`FRAME`): Mechanical Support, Frame & Structural Mounts** *(maps to `21-1 CAD`; ~10–15 t load-bearing frame, floor load spreader, coil/WT/cooling mounts, and decoupled optical sensor mounts)*
  * **PBS-02 (`COIL`): Electromagnet Coils & Yokes (10x)** *(maps to `21-2 EM Coils`; 10x coils, iron cores/yokes — **Buy via Tender**, supplier-verified)*
  * **PBS-03 (`PWR_AMP`): Power Amplifiers (10x)** *(maps to `21-3 Power Amplifiers`; 10x amplifier channels — **Buy via Tender**, pure amplifier package)*
  * **PBS-04 (`COOL`): Cooling System** *(maps to `21-4 Cooling System`; water or Galden loop, no chiller, hollow-wire vs. coil-box distribution, core cooling TBD — **Buy / COTS**)*
  * **PBS-05 (`SENS`): State Estimation / Position Sensing** *(maps to `21-5 State Estimation`; initial line CCDs + backlighting/optics/shrouding; extensible to global-shutter CMOS / future neuromorphic — **Buy / COTS**)*
  * **PBS-06 (`CTL`): DAQ & Real-Time Control System** *(maps to `21-6 DAQ and Control System`; **Purchased:** NI PXIe-1095 + PXIe-8881 + LabVIEW RT; owns real-time DAQ, timing/sync, closed-loop control, hardware watchdog)*
  * **PBS-07 (`WT`): Wind-Tunnel Working Section & Test Model** *(maps to `21-7 WT Working Section`; 1 m baseline or parametric scaled section, shared tunnel, optical windows, model + permanent magnet core [split to `PBS-12 MODEL`?], catch/liner — **Buy / Potential Tender**)*
  * **PBS-08 (`PC`): Operator PC & Host Software** *(maps to `21-8 PC Hardware`; non-RT HMI, host logging; interacts cleanly with `CTL` (`PBS-06`), optionally/loosely with shared `WT` (`PBS-07`), and Operator — **Buy / COTS**)*
  * **PBS-09 (`SAF`): Safety & Interlock Subsystem** *(hardwired E-stop chain, thermal/flow/leak/watchdog interlocks, inductive energy dump logic, independent of PC & RT OS — **Buy / COTS**)*
  * **PBS-10 (`ENAB`): Enabling Products (Non-Operational Support Assets)**
    * `PBS-10.1` (`ENAB-EDU`): **Benchtop 2-Coil EDU Prototype** *(Masters student rig: 2 coils, ~20 V/20 A PSU, simple NI chassis, 1D laser sensor — early simulation, DAQ & control verification)*
    * `PBS-10.2` (`ENAB-CAL`): **Static Force/Moment Calibration Rig** *(non-ferromagnetic dead-weight / load-cell fixture)*
    * `PBS-10.3` (`ENAB-JIG`): **Model Injection, Capture & Alignment Jigs**
  * **PBS-11 (`ELEC`): Electrical Power Distribution, Grounding & Conditioning** *(integration-heavy balance-of-plant: 3-phase isolator, MCBs/MCCBs, Type-B RCDs, contactors, reactive-power capacitor bank, high-current cabling/busbars, EMC filters, HV/LV segregation, star-point earthing — **Buy / Approved Supplier / Electrical Contractor**)*

---

## 2. Functional Architecture & Logical Decomposition (NASA Vol. 1 §4.3)

*(Physical PBS = nouns above; Functional Architecture = verbs below. `tools/se_update.py` automatically audits this table so no function is left without a physical owner and no operational Tier 1 subsystem lacks a justified function.)*

| Func ID | System Function | Allocated PBS Node(s) | Key Inputs (Energy / Data / Material) | Key Outputs |
| :--- | :--- | :--- | :--- | :--- |
| `F-01` | Sense & estimate model pose | `PBS-05` (+ `PBS-06` sync) | Optical light/model silhouette, trigger clock | 6-DOF pose estimate, frame validity flag |
| `F-02` | Execute closed-loop stabilization | `PBS-06` | Pose estimate, current feedback, setpoints | 10x current/voltage commands, watchdog pulse |
| `F-03` | Amplify coil drive power | `PBS-03` | 10x commands, conditioned 3-phase power, safety enable | 10x controlled coil currents, amp fault/current feedback |
| `F-04` | Generate controlled magnetic field | `PBS-02` | 10x coil currents, coolant flow | 3D B-field & gradients on model (`PBS-07`), waste heat |
| `F-05` | Remove coil/system waste heat | `PBS-04` | Waste heat from `PBS-02` (and `PBS-03`?) | Cooled fluid return, temp/flow health signals |
| `F-06` | Support geometry, house flow & arrest model | `PBS-01`, `PBS-07` | Tunnel airflow, magnetic wrench, coil/frame reaction loads | Aligned structural support, aero loads, optical access |
| `F-07` | Enforce hardware safety & safe state | `PBS-09` | E-stop, thermal/flow/leak/watchdog trips | Hardwired amp inhibit, contactor trip, energy dump, tunnel stop |
| `F-08` | Operator control & data archival | `PBS-08`, `PBS-06` | Operator commands, DAQ telemetry, optional read-only WT status | Logged dataset, live health telemetry |
| `F-09` | Distribute, protect, condition & earth electrical power | `PBS-11` | Lab 3-phase mains (~100 kW / kVA), building earth, safety trip | Protected/conditioned power feeds, reactive-power correction, star earthing, EMC filtering |

---

## 3. System Signal, Power & Physical Flow Diagram

- Every **box** on the flow diagram is a `PBS_ID` from `PBS_Register.csv`.
- Every **arrow** between two boxes gets an `IF-###` code in `05_Interfaces/Interface_Register.csv` (and a cell in `N2_Interface_Matrix_Template.csv`, cross-checked automatically by `tools/se_update.py`).
- Every **interface requirement** (`IF-###` row in the RVM) carries both an `Allocated_PBS_ID` (single owner) *and* an `Interface_ID` (connecting link between the two nodes).
