# Product Breakdown Structure (PBS) & System Architecture

> [!IMPORTANT]
> **LARGE NOTE — HOW & WHEN TO CHANGE THIS PRELIMINARY PBS:**
> 1. **What this currently is:** A *preliminary Tier 0 / Tier 1 skeleton* aligned directly with your existing design folders (`21-1` through `21-8`) and `MSBS Architecture.png`. It is intentionally simple so we don't lock in unfinished sub-assemblies too early.
> 2. **When to update it:**
>    - **Before Gate 1 (`BL1`):** Confirm Tier 1 boundaries (e.g., whether Safety Interlocks lives inside DAQ/Control or as its own subsystem, and whether the Test Model / Magnetic Core sits inside WT Working Section or its own Tier 1 node).
>    - **During Gate 2 (`BL2`, rolling per subsystem):** Expand each Tier 1 box down to **Tier 2 / Tier 3** until every leaf node is a discrete **Buy** item (either a Tendered package or an Online/COTS part number).
>    - **After Gate 2:** Any structural addition/removal of a PBS node requires an entry in `09_Gate_Reviews/Engineering_Change_Log.csv` and a re-run of `tools/se_update.py`.
> 3. **Golden Rule:** Keep `PBS_Register.csv`, `MSBS_PBS_Template.drawio`, and `05_Interfaces/N2_Interface_Matrix_Template.csv` using the **exact same `PBS_ID` codes**.

---

## 1. Preliminary Tier 0 / Tier 1 Product Breakdown Structure (PBS)

*(Editable draw.io diagram provided in `MSBS_PBS_Template.drawio` — open directly in draw.io Desktop.)*

* **PBS-00: Complete MSBS System**
  * **PBS-01: Mechanical Support, Frame & Integration Hardware** *(maps to `21-1 CAD`; structural support for ~10–15 t rig, alignment mounts, floor load spreader)*
  * **PBS-02: Electromagnet Coils & Yokes** *(maps to `21-2 EM Coils`; 10x coils, iron cores/yokes — **Buy via Tender**, supplier-verified)*
  * **PBS-03: Power Amplifiers & Power Conditioning** *(maps to `21-3 Power Amplifiers`; 10x amp channels, potential reactive power/capacitor bank — **Buy via Tender**)*
  * **PBS-04: Cooling System** *(maps to `21-4 Cooling System`; water or Galden loop, no chiller, hollow-wire vs. coil-box distribution — **Buy / COTS**)*
  * **PBS-05: State Estimation / Position Sensing** *(maps to `21-5 State Estimation`; initial line CCDs + optics/illumination + processing; extensible to global-shutter CMOS / future neuromorphic — **Buy / COTS**)*
  * **PBS-06: DAQ & Real-Time Control System** *(maps to `21-6 DAQ and Control System`; **Purchased:** NI PXIe-1095 + PXIe-8881 + LabVIEW RT; I/O cards, control software, hardware watchdog)*
  * **PBS-07: Wind-Tunnel Working Section & Test Model** *(maps to `21-7 WT Working Section`; 1 m baseline or parametric scaled section, optical windows, model + permanent magnet core, model catch/liner — **Buy / Potential Tender**)*
  * **PBS-08: Operator PC & Software (`PC`)** *(maps to `21-8 PC Hardware` / `21-0.9 Software`; non-RT HMI, host logging, interacts cleanly with `CTL` (`PBS-06`), optionally/loosely with shared `WT` (`PBS-07`), and Operator — **Buy / COTS**)*
  * **PBS-09: Safety & Interlock Subsystem** *(cross-cutting hardware E-stop chain, thermal/flow/leak interlocks, inductive energy dump — *confirm at Gate 1 if standalone or inside PBS-03/06*)*
  * **PBS-10: Enabling Products (Non-Operational Support Assets)**
    * `PBS-10.1`: **Benchtop 2-Coil EDU Prototype** *(Masters student rig: 2 coils, ~20 V/20 A PSU, simple NI chassis, 1D laser sensor — used for early simulation, DAQ & control verification)*
    * `PBS-10.2`: **Static Force/Moment Calibration Rig** *(non-ferromagnetic dead-weight / load-cell fixture)*
    * `PBS-10.3`: **Model Injection, Capture & Alignment Jigs**
    * `PBS-10.4`: **Lifting, Rigging & Lab Test Equipment** *(Gaussmeter, thermal camera, oscilloscope, dummy loads)*

---

## 2. Functional Architecture & Logical Decomposition (NASA Vol. 1 §4.3)
*(Keep lightweight — no full NASA Appendix F exhaustive state-machine unless a subsystem needs it. Focus on clear functional chains so no data/power link is missed.)*

- [ ] **Functional Flow Block Diagram (FFBD) — High Level:** *(Insert draw.io / Mermaid diagram showing core functions: Sense Model Pose → Estimate 6-DOF State → Compute Control Currents → Drive Coil Currents → Generate Magnetic Wrench → Reject Heat → Monitor Faults/Interlocks → Log Scientific Data.)*
- [ ] **Function-to-PBS Allocation Table:**

| Func ID | System Function | Allocated PBS Node(s) | Key Inputs (Energy / Data / Material) | Key Outputs |
| :--- | :--- | :--- | :--- | :--- |
| `F-01` | Sense & estimate model pose | `PBS-05` (+ `PBS-06` sync) | Optical light/model silhouette, trigger clock | 6-DOF pose estimate, frame validity flag |
| `F-02` | Execute closed-loop stabilization | `PBS-06` | Pose estimate, current feedback, setpoints | 10x current/voltage commands, watchdog pulse |
| `F-03` | Amplify & condition coil power | `PBS-03` | 10x commands, 3-phase mains, safety enable | 10x coil currents, amp fault/current feedback |
| `F-04` | Generate controlled magnetic field | `PBS-02` | 10x coil currents, coolant flow | 3D B-field & gradients on model (`PBS-07`), waste heat |
| `F-05` | Remove coil/system waste heat | `PBS-04` | Waste heat from `PBS-02` (and `PBS-03`?) | Cooled fluid return, temp/flow health signals |
| `F-06` | House flow & arrest model | `PBS-07`, `PBS-01` | Tunnel airflow, magnetic wrench, coil reaction loads | Aerodynamic loads on model, optical access |
| `F-07` | Enforce hardware safety & safe state | `PBS-09` | E-stop, thermal/flow/leak/watchdog trips | Hardwired amp inhibit, tunnel stop, energy dump |
| `F-08` | Operator control & data archival | `PBS-08`, `PBS-06` | Operator commands, DAQ streams, external instruments | Logged dataset, live health telemetry |

---

## 3. System Signal, Power & Physical Flow Diagram
*(How this connects to `05_Interfaces/` and `04_Requirements_and_RVM/`:)*
- Every **box** on the flow diagram is a `PBS_ID` from `PBS_Register.csv`.
- Every **arrow** between two boxes gets an `IF-###` code in `05_Interfaces/Interface_Register.csv` (and a cell in the $N^2$ matrix).
- Every **interface requirement** (`IF-###` row in the RVM) carries both an `Allocated_PBS_ID` (owner) *and* an `Interface_ID` (the connecting link between the two nodes), so "sideways" flow is 100% traceable without breaking the vertical PBS tree!

- [ ] *(Link or embed draw.io Signal / Power / Physical Flow diagram here — evolving from `MSBS Architecture.png`.)*
