# Concept of Operations (ConOps) & Stakeholder Expectations

> **Document Status:** `DRAFT / TEMPLATE (v0.1)` — *Unfilled blueprint with preliminary MSBS context. Lock at Gate 1 (BL1).*  
> **NASA Ref.:** Vol. 1 §4.1, Appendix S

---

## 1. Purpose & Black-Box System Boundary
> **Tailoring Note:** Because all stakeholders are technical university researchers and lab technicians, this ConOps avoids premature internal design prescriptions while allowing natural top-level grouping (e.g., treating the **Magnetic + Power Circuit** as a high-level functional block alongside sensing, control/DAQ, and the wind-tunnel test section) without dictating internal coil geometry or control algorithms.

- **System Context Diagram:** *(Embed or link draw.io diagram showing MSBS vs. External Entities: Wind Tunnel Facility, Lab 3-Phase Mains Power / Reactive Power Compensation, Cooling Water/Loop Supply, Additional Scientific Instrumentation, Operator, Lab Environment.)*

---

## 2. Stakeholder Register & Expectations
*(List each stakeholder and what they need/constrain — NOT detailed "shall" statements yet.)*

| ID | Stakeholder | Role / Interest | Key Expectations & Constraints |
| :--- | :--- | :--- | :--- |
| `STK-01` | PhD Researcher (Operator) | Primary user & builder | *[e.g., Sting-free 5/6-DOF aerodynamic force/moment measurement; static runs initially, upgradeable to dynamic testing]* |
| `STK-02` | PhD Supervisor(s) | Academic & grant authority | *[e.g., Scientifically defensible calibration/uncertainty; delivery within budget and PhD timeframe; parametric scalability if budget tightens]* |
| `STK-03` | Lab / Wind-Tunnel Staff | Facility custodian | *[e.g., Floor loading within limits for ~10–15 t rig; mains power ~100 kW real / power-factor limits; no damage to tunnel structure/windows]* |
| `STK-04` | Imperial H&S / Electrical Safety | Safety compliance | *[e.g., Safe high-current/inductive handling, stray magnetic field exclusion zones, E-stop, thermal & leak containment]* |
| `STK-05` | Future Lab Researchers | Follow-on users | *[e.g., Documented SOPs, maintainable COTS interfaces, open upgrade path for high-speed CMOS / neuromorphic sensing & dynamic control]* |

---

## 3. Needs, Goals, Objectives (NGOs) & Measures of Effectiveness (MOEs)
- **Singular Need Statement:** *(1 sentence defining the core problem being solved, solution-free.)*
- **Goals:** *(3–5 qualitative high-level outcomes.)*
- **Objectives:** *(Specific, measurable target outcomes linked to each Goal.)*
- **Measures of Effectiveness (MOEs — Validation Criteria):**
  - `MOE-01`: *[e.g., Aerodynamic force/moment measurement accuracy vs. benchmark reference data in wind-on operation]*
  - `MOE-02`: *[e.g., Static positional stability & repeatability across target tunnel velocity envelope]*
  - `MOE-03`: *[e.g., Safe, repeatable solo operation & turnaround time per test run]*
  - `MOE-04`: *[e.g., Architectural extensibility to dynamic testing / future camera upgrades without hardware rebuild]*

---

## 4. Hard Constraints & Parametric Design Space
- **Wind Tunnel Envelope:** Baseline 1 m working section *(parametric sizing check required for smaller tunnel option in case of budget constraint)*.
- **Facility Limits:** Estimated mass ~10–15 tons; estimated real power ~100 kW *(apparent power / power-factor limits and capacitor bank mitigation TBD)*.
- **Cooling Constraint:** Water or Galden liquid cooling **without requiring an external chiller** *(to be confirmed against duty cycle)*.
- **Existing Committed Hardware:** NI PXIe-1095 chassis (timing & sync) + PXIe-8881 Xeon 8-core Controller running LabVIEW RT.
- **Upgrade Path Constraint:** Initial position sensing via line CCDs (static-first), preserving physical/optical/DAQ compatibility for future global-shutter CMOS or neuromorphic cameras and dynamic test cases.

---

## 5. Operational Modes & State Transitions
*(Create a simple state diagram in draw.io or Mermaid covering transitions between the modes below.)*

1. **Mode 0 — Powered Off / Isolated (Safe):** Mains isolated, capacitors discharged, coils de-energized, mechanical lock/support in place.
2. **Mode 1 — Standby / Pre-Run Checkout:** PXIe controller, sensors, and cooling active; power amps inhibited; interlock & sensor health checks pass.
3. **Mode 2 — Calibration Mode:** Static force/moment calibration (dead-weight / known load rig) and optical position sensor calibration.
4. **Mode 3 — Model Injection / Magnetic Capture:** Operator inserts model via injection/capture jig; closed-loop controller ramps currents to achieve stable zero-wind levitation.
5. **Mode 4 — Steady Levitation (Wind-Off):** Model held stably in test section; zero-wind tare/bias recorded.
6. **Mode 5 — Wind-On Experimental Run (Static / Future Dynamic):** Tunnel brought to target speed; MSBS holds model (or executes future dynamic trajectory) while logging coil currents, positions, and external scientific instrumentation.
7. **Mode 6 — Controlled Shutdown / Model Retrieval:** Tunnel stopped; model captured by retrieval jig; currents ramped down safely; cooling post-run soak completed.
8. **Mode 7 — Fault / Emergency Safe State:** Automated or manual safe shutdown triggered by any fault condition below.

---

## 6. Nominal Operational Scenarios (Step-by-Step Timelines)
- **Scenario A — Pre-Run Startup & Alignment Check:** *[Checklist of operator + system steps and expected duration]*
- **Scenario B — Calibration Campaign:** *[Optical + magnetic force/current calibration sequence]*
- **Scenario C — Standard Wind-On Static Test Run:** *[Model insertion → capture → tare → wind-on sweep → wind-off → retrieval]*
- **Scenario D — Future Dynamic Test Run (Placeholder for Extensibility):** *[How dynamic excitation/tracking fits the same architecture]*

---

## 7. Off-Nominal, Fault & Emergency Modes (Critical MSBS Focus)
*(Every scenario here must map to `07_Risks_and_Safety/Safety_and_Fault_Management_Template.csv` and spawn verifiable `SAF-###` requirements.)*

| Fault ID | Fault / Emergency Scenario | Expected System / Operator Response (Safe State) |
| :--- | :--- | :--- |
| `FLT-01` | **Mains Power Cut** | *[e.g., Controlled inductive energy dump via freewheeling/snubber path; UPS backup for PXIe/logging?; model caught safely by mechanical catch-net/liner]* |
| `FLT-02` | **Coil / Yoke / Coolant Overheat** | *[e.g., Warning threshold → controlled ramp-down; hard thermal trip → amp inhibit + cooling remains active]* |
| `FLT-03` | **Electrical Short Circuit (Coil / Cable / Amp)** | *[e.g., Fast overcurrent/fuse/breaker protection; immediate inhibit of all 10 amp channels to prevent asymmetric kick]* |
| `FLT-04` | **Model Tracking Error (Out-of-Envelope Excursion)** | *[e.g., Software/RT limit trigger → safe ramp-down or catch sequence before wall impact]* |
| `FLT-05` | **Data Processing / Control Loop Lag (Missed RT Deadline)** | *[e.g., Hardware/FPGA watchdog on PXIe trips amp enable line within X ms if loop jitter exceeds threshold]* |
| `FLT-06` | **General Loss of Model Control / Instability** | *[e.g., Divergent oscillation detection → immediate amp inhibit + wind-tunnel emergency stop interlock + physical arrestor]* |
| `FLT-07` | **Cooling Flow Loss or Coolant Leak** *(suggested addition)* | *[e.g., Flow-switch & leak-tray sensor interlock inhibits amps before dry-coil thermal runaway or electrical short]* |
| `FLT-08` | **Position Sensor Occlusion / Illumination Loss / Glare** *(suggested addition)* | *[e.g., Invalid-frame / saturated-pixel detector triggers immediate fault before garbage position drives amps to rail]* |
| `FLT-09` | **Power Amplifier Saturation or Single-Channel Trip** *(suggested addition)* | *[e.g., If 1 of 10 channels trips, cross-trip all channels to avoid unopposed lateral magnetic slam]* |
| `FLT-10` | **Manual E-Stop Activation / Interlock Door Open** *(suggested addition)* | *[e.g., Hardwired safety relay drops amp enables independent of LabVIEW RT software]* |

---

## 8. Human-System Integration (HSI) & Lifecycle Support
- **Operator Ergonomics & Setup:** *[Can 1 person safely insert/retrieve the model and run experiments?]*
- **Access & Maintenance:** *[Optical window cleaning, sensor realignment, coolant top-up/flush, lifting/rigging for 10–15 t installation]*
- **Decommissioning / Handover:** *[Safe discharge, disassembly, and documentation handover at end of PhD]*

*Source: `ICL_MSBS_GitHub/Systems_Engineering/02_ConOps_and_Stakeholders/ConOps_Template.md` (branch `se/design`).*
