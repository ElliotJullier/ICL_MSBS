# Systems Engineering Methodology Guide & Project FAQ

> **Purpose:** Permanent home for all Systems Engineering methodology explanations, RVM usage rules, NASA tailoring rationale, naming conventions, automation practices, and design-process Q&As for the MSBS PhD project. Whenever we clarify a process question in chat, the answer is recorded here so it is never lost across sessions.
>
> **Linked From:** [`README.md`](../README.md) and [`SEMP_Template.md`](SEMP_Template.md)
> **Reference Basis:** *Expanded Guidance for NASA Systems Engineering* (`NASA/SP-2016-6105-SUPPL`, Vol. 1, Chapters 3-6)
> **Last Updated:** 2026-12-14

---

## Table of Contents
1. [Phase 1 PBS Depth vs. Phase 2 Evolution](#1-phase-1-pbs-depth-vs-phase-2-evolution)
2. [Functional PBS vs. Physical PBS (NASA Guidelines & Best Practices)](#2-functional-pbs-vs-physical-pbs-nasa-guidelines--best-practices)
3. [Subsystem Naming Convention, `PWR_AMP` vs. `ELEC`, and `PC` Scope](#3-subsystem-naming-convention-pwr_amp-vs-elec-and-pc-scope)
4. [MOEs -> MOPs -> TPMs Ordering & Ensuring Complete TPM Coverage](#4-moes---mops---tpms-ordering--ensuring-complete-tpm-coverage)
5. [The Complete Pathway to Requirements Completeness & Where Interfaces Fit](#5-the-complete-pathway-to-requirements-completeness--where-interfaces-fit)
6. [RVM Rules, Automated Health Checks & Preventing "Shelfware"](#6-rvm-rules-automated-health-checks--preventing-shelfware)
7. [Readable Exports: Word (`.docx`) vs. Google Docs & Sheets (Single-Tool Rule)](#7-readable-exports-word-docx-vs-google-docs--sheets-single-tool-rule)
8. [Summary of Earlier Framework Q&As (Preserved for Continuity)](#8-summary-of-earlier-framework-qas-preserved-for-continuity)

---

## 1. Phase 1 PBS Depth vs. Phase 2 Evolution

**Question:** *Are we keeping the Phase 1 PBS to only 1 level down, or fleshing it out completely — and will this change in Phase 2 / pre-Gate 2?*

**Answer:** **Keep Phase 1 (Gate 1 / `BL1`) at Tier 0 and Tier 1**, and **flesh it out recursively to Tier 2/3 in Phase 2 (rolling Gate 2 / `BL2`)**.

| Lifecycle Stage | PBS Depth | What You Define | Why This Is Best Practice |
| :--- | :--- | :--- | :--- |
| **Phase 1 (Gate 1 / `BL1`)** | **Tier 0** (Complete MSBS) + **Tier 1** (Major Subsystems `PBS-01`..`PBS-10`), plus only Tier 2 enabling items already active (`PBS-10.1` Benchtop Prototype). | Subsystem boundaries, ownership, high-level acquisition type (Tender vs. COTS), and Tier 1 N² interactions. | Avoids locking into premature design choices (e.g., hollow wires vs. coil box, CCD vs. CMOS, specific NI I/O cards) before top-level system requirements are frozen. |
| **Phase 2 (Rolling Gate 2 / `BL2`)** | **Tier 2 / Tier 3 Buy-Level Leaves** (expanded per subsystem just before its order/tender freeze). | Discrete procurable items, e.g., `PBS-02.1` Axial Coils, `PBS-02.2` Side/Drag Coils, `PBS-02.3` Iron Cores/Yokes; `PBS-06.1` PXIe-1095, `PBS-06.2` PXIe-8881, `PBS-06.3` I/O Modules. | In a **Buy-only** project, NASA Vol. 1 §4.3 stops decomposition as soon as every leaf node is a discrete item you can **specify, tender/buy, and verify** cleanly. |
| **Phase 3-4 (Gate 3-4 / `BL3`)** | **Frozen As-Built Tree** (matching final part/serial numbers). | Minor redlines logged in `Engineering_Change_Log.csv`. | Gives exact configuration traceability for commissioning and thesis justification. |

---

## 2. Functional PBS vs. Physical PBS (NASA Guidelines & Best Practices)

**Question:** *In what way are we implementing functional PBS vs. physical PBS, and how is this typically done within NASA guidelines or general best practices?*

**Answer:** Per **NASA Vol. 1 §4.3 (Logical Decomposition) and §6.1 / Fig. 6.1-4 & 6.1-5 ("Common Error 1: Functions Without Products")**, there is **no "Functional PBS"** — the **PBS is strictly physical (product-based)**, while **Functions live in a separate Logical/Functional view** allocated *onto* the physical PBS.

1. **Physical View — Product Breakdown Structure (`PBS_Register.csv` & `MSBS_PBS_Template.drawio`):**
   - Contains **nouns** (tangible hardware, software, and enabling products you buy, mount, wire, cool, or run).
2. **Functional / Logical View — Functional Architecture (`03_PBS_and_Architecture/PBS_and_Architecture_Template.md` §2):**
   - Contains **verbs** (what the system must *do*, independent of vendor hardware): 8 top-level functions (`F-01`..`F-08`).
3. **The Bridge — Function-to-PBS Allocation Table (`PBS_and_Architecture_Template.md` §2):**
   - Explicitly allocates each `F-##` function to one or more physical `PBS_ID`s — and `tools/se_update.py` automatically checks that every function has a valid PBS owner and every operational Tier 1 PBS node performs at least one justified function.
   - Whenever Function A (on `PBS-05`) passes data/energy to Function B (on `PBS-06`), crossing the PBS boundary **proves an interface (`IF-003`) must exist**.

---

## 3. Subsystem Naming Convention, `PWR_AMP` vs. `ELEC`, and `PC` Scope

### 3.1 Paired Naming Convention & Single Authoritative Location
- **Authoritative Code Table:** **`03_PBS_and_Architecture/PBS_Register.csv`** (single source of truth for both `PBS_ID` and `Subsystem_Code`).
- **Naming Rules:** **`01_SEMP/SEMP_Template.md` §5** points directly to `PBS_Register.csv` (no duplicate tables).
- **`PBS_ID` (`PBS-01`..`PBS-10`):** Numeric & hierarchical (mirrors existing `21-1`..`21-8` folders and expands cleanly to `PBS-02.1`, `PBS-02.2` in Phase 2).
- **`Subsystem_Code` (`COIL`, `PWR_AMP`, etc.):** Human-readable mnemonic used inside requirement IDs (`SUB-COIL-001`, `SUB-PWR_AMP-001`), automatically cross-checked against `PBS_Register.csv` by `tools/se_update.py`.

| `PBS_ID` | `Subsystem_Code` | Subsystem Name | Mirrors Folder | Example Req ID |
| :--- | :--- | :--- | :--- | :--- |
| `PBS-00` | `SYS` | Complete MSBS System | `21 Design and Procurement` | `SYS-001` |
| `PBS-01` | `FRAME` | Mechanical Support & Frame | `21-1 CAD` | `SUB-FRAME-001` |
| `PBS-02` | `COIL` | Electromagnet Coils & Yokes (10x) | `21-2 EM Coils` | `SUB-COIL-001` |
| `PBS-03` | `PWR_AMP` | Power Amplifiers (10x) | `21-3 Power Amplifiers` | `SUB-PWR_AMP-001` |
| `PBS-04` | `COOL` | Cooling System | `21-4 Cooling System` | `SUB-COOL-001` |
| `PBS-05` | `SENS` | State Estimation / Position Sensing | `21-5 State Estimation` | `SUB-SENS-001` |
| `PBS-06` | `CTL` | DAQ & Real-Time Control System (PXIe) | `21-6 DAQ and Control System` | `SUB-CTL-001` |
| `PBS-07` | `WT` | WT Working Section & Test Model | `21-7 WT Working Section` | `SUB-WT-001` |
| `PBS-08` | `PC` | Operator PC & Host Software | `21-8 PC Hardware` | `SUB-PC-001` |
| `PBS-09` | `SAF` | Safety & Interlock Subsystem | *(Confirm at Gate 1)* | `SAF-001` |
| `PBS-10` | `ENAB` | Enabling Products (Benchtop EDU, Cal Rig, Jigs) | `N/A` | `ENAB-001` |
| `PBS-11` | `ELEC` | Electrical Power Distribution, Grounding & Conditioning | *(Confirm at Gate 1)* | `SUB-ELEC-001` |
| *(Evaluate at 1.3)* `PBS-12` | `MODEL` | *Test Model & Permanent Magnet Core (split from `WT`?)* | *(Confirm at Gate 1)* | `SUB-MODEL-001` |

### 3.2 `PBS-11` (`ELEC`), `PBS-01` (`FRAME`), and Potentially Missing Subsystems
- **Why `PBS-11` (`ELEC`) Is Valuable Even Though It Feels Integration-Heavy:**
  - `PBS-11` (`ELEC`) owns the real "balance-of-plant" hardware that otherwise falls through the cracks between the Power Amplifier vendor (`PBS-03` / `PWR_AMP`), Safety Interlocks (`PBS-09` / `SAF`), and Imperial Estates (`EXT`): **3-phase main isolator, MCBs/MCCBs, Type-B RCDs (essential for DC/PWM amplifiers), contactors, reactive-power capacitor bank, high-current cabling/busbars, EMC filters, HV/LV cable segregation, and star-point earthing/bonding.**
  - Keeping `ELEC` separate keeps `PBS-03` (`PWR_AMP`) a 100% pure **Power Amplifier Tender Package** while forcing you to budget, procure, and verify all integration-heavy electrical glue before Gate 2!
- **Supporting Frame (`PBS-01` / `FRAME`) Interfacing with `COIL`, `SENS`, and `WT`:**
  - Already exists as **`PBS-01` (`FRAME`)** (`21-1 CAD`). It structurally supports the ~10–15 t coil assembly (`COIL`), aligns/supports the working section (`WT`), carries cooling manifolds (`COOL`) and E-stop mounts (`SAF`), and spreads loads to the lab floor (`EXT`).
  - **Key MSBS Design Check (logged in `PBS_and_Architecture_Template.md` §0):** Explicitly decide whether the **position-sensing optical bench (`PBS-05` / `SENS`) must be mechanically & thermally decoupled** from the vibrating/heating coil frame so coil thermal expansion and electromagnetic vibration do not corrupt position measurements!
- **Are Any Other Subsystems Missing? (Pre-Allocation Checklist in `PBS_and_Architecture_Template.md` §0):**
  1. **Test Model & Permanent Magnet Core (`MODEL`):** Currently inside `PBS-07` (`WT`). Because the wind tunnel is shared (and working section may be tendered), evaluate splitting `MODEL` into its own Tier 1 node (`PBS-12`) at Step 1.3 so its magnetic, optical, aerodynamic, and capture-jig interfaces are cleanly tracked.
  2. **Optical Backlighting / Illumination & Ambient Shrouding:** Confirm Tier 2 ownership under `PBS-05` (`SENS`) so power, thermal, and frame clearance aren't forgotten.
  3. **Physical Model Catch / Arrestor & Optical Window Protection:** Confirm single Tier 1 owner (`PBS-07` vs. `PBS-09`) before allocating `SAF-` requirements.
  4. **EMI/EMC Shielding & Segregated Cable Trays:** Confirm split between `PBS-11` (`ELEC` — cable/shield specs & earthing) and `PBS-01` (`FRAME` — tray/bracket mounting).

### 3.3 Scope of `PBS-08` (`PC` — Operator PC & Host Software)
**Question:** *Since the PXIe-8881 controller handles real-time acquisition/control and the wind tunnel may be shared with other users, should `PC` interact with `CTL` and `WT` only?*

**Answer:** **Yes — that is clean SE boundary discipline.**
- The **PXIe-1095 / PXIe-8881 (`PBS-06` / `CTL`)** owns all deterministic real-time DAQ, sensor timing/sync, closed-loop control, and external scientific instrument triggering.
- **`PBS-08` (`PC`)** is strictly the non-real-time **Operator Workstation / HMI / Archival Host**, interfacing ONLY with:
  1. `PBS-06` (`CTL`) — sending setpoints/configs and receiving logged telemetry/status over Ethernet;
  2. `PBS-07` (`WT`) — **optional, loosely coupled / read-only** tunnel telemetry (speed/temperature/pressure) so shared wind-tunnel users are never impacted by MSBS software; and
  3. `EXT` (Operator) — human display, keyboard/mouse, and test logging.
- Hardwired safety trips (`PBS-09` / `SAF`) NEVER depend on the Operator PC.

---

## 4. MOEs -> MOPs -> TPMs Ordering & Ensuring Complete TPM Coverage

Per **NASA Vol. 1 §6.7.2 & Fig. 6.7-4**, metrics cascade strictly in order:

```text
Stakeholder Needs & NGOs (ConOps, Step 1.2)
        |
        v
   1. MOEs  (Measures of Effectiveness -- Operational / Scientific Success -> VALIDATION)
        |
        v
   2. MOPs  (Measures of Performance -- Key Quantitative SYS- Requirements -> VERIFICATION, Step 1.4)
        |
        v
   3. TPMs  (Technical Performance Measures -- 5-7 Highest-Risk MOPs/Resource Budgets
             tracked over time with margin profiles -> RISK CONTROL, Step 1.5)
```

To guarantee complete technical coverage without bloat, pick **1 TPM per system-breaking bottleneck**:
1. `TPM-01`: Peak 6-DOF Magnetic Force/Torque Margin (%)
2. `TPM-02`: Total Continuous Real Electrical Power (kW)
3. `TPM-03`: Peak Apparent Power / Power Factor (kVA)
4. `TPM-04`: Total Assembly Mass / Floor Load (tonnes)
5. `TPM-05`: Peak Coil Winding Temp Rise without Chiller (degC)
6. `TPM-06`: Closed-Loop Total Latency / Phase Margin (ms / deg)
7. `TPM-07`: Total Estimated Procurement Cost (GBP, incl. parametric 1 m vs. scaled check)

---

## 5. The Complete Pathway to Requirements Completeness & Where Interfaces Fit

Run this **5-step structured sweep** (NASA Vol. 1 §4.2.2, Fig. 4.2-3, §6.3.2) during Step 1.4:

1. **Step A — Operational & Functional Sweep:** Walk every ConOps mode (`Off/LOTO`, `Startup/BIT`, `Zero-Wind Levitation`, `Wind-On Static`, `Future Dynamic Envelope`, `Cooldown`) + all 10 Fault Modes (`FLT-01`..`FLT-10`) -> every required behavior becomes a Functional/Operational requirement.
2. **Step B — Performance Quantification Sweep (MOPs):** For every function, ask 5 questions (setting Threshold & Goal): *Magnitude/Capacity? Accuracy/Resolution/Drift? Speed/Bandwidth/Latency? Duration/Duty Cycle? Parametric Scaling (1 m vs. smaller tunnel)?*
3. **Step C — 6 Crosscutting Categories Sweep (NASA Fig. 4.2-3, Tailored for MSBS):**
   - *Lab Environments:* EMI/EMC, stray B-fields (ICNIRP), I²R heating & optical drift, aero/floor vibration, ambient light/dust, 10-15 t floor load & doorway rigging clearances.
   - *Safety & Fault Management:* Every hazard (`HAZ-001`..`HAZ-010`) MUST spawn a verifiable `SAF-###` requirement independent of LabVIEW RT / PC software.
   - *Human Systems Integration (HSI):* Solo-operator usability, safe model insertion/retrieval, physical catch-net/liner, clear status beacons, LOTO.
   - *"-ilities" & Upgradeability:* Maintainability, reliability, and **extensibility** (mechanical, optical, and PXIe sync headroom preserved for future global-shutter CMOS, neuromorphic cameras, and dynamic testing).
   - *Design & Procurement Constraints:* Buy-only; integrate purchased NI PXIe-1095/8881 + LabVIEW RT; cooling without chiller; ~100 kW real power cap; Imperial Approved Suppliers for COTS.
   - *Standards & Compliance:* UK electrical/RCD compliance, BS/IEC E-stop category, Imperial Lab H&S Risk Assessment & COSHH (if using Galden).
4. **Step D — Interfaces Split (Phase 1 vs. Phase 2):**
   - **Phase 1 (Gate 1 / `BL1`):** Lock **100% of External Interfaces** (`EXT <-> MSBS`: mains, floor, shared wind tunnel, cooling ambient/water, operator, external instruments) + the **Tier 1 Internal N² Connectivity Matrix** (identifying *which* subsystems exchange Power, Data, Thermal, Mechanical, Optical, or Safety flows).
   - **Phase 2 (Rolling Gate 2 / `BL2`):** Convert every touching N² cell into quantified **Internal Interface Requirements (`IF-###`)** and **1-page ICDs** *before* tendering or ordering the connected subsystems.
5. **Step E — 6 NASA Validation Checks (§4.2.1.2.4):** Confirm each requirement is *Unambiguous ("shall")*, *Quantifiable/Verifiable*, *Necessary/Traceable*, *Singular*, *Feasible/Consistent*, and *Design-Agnostic* (at `SYS-` level), then run `python tools/se_update.py`.

---

## 6. RVM Rules, Automated Health Checks & Preventing "Shelfware"

*(Merged from the former `04_Requirements_and_RVM/README.md` so all SE process guidance lives in one place.)*

### 6.1 RVM Single-Source-of-Truth & Zero Duplication with V&V Plan
- **`04_Requirements_and_RVM/Requirements_and_Verification_Matrix.csv` (`RVM`)** owns the **what** and **closure status**: every requirement statement, its verification method (`Test`/`Analysis`/`Inspection`/`Demonstration`), who verifies it (`Self` vs. `Supplier-Tender`), its `Procedure_ID` pointer, SHA-256 content/parent hashes, and `Pass/Fail/Waived` status.
- **`08_Verification_and_Validation/`** owns the **how**: test sequencing, benchtop EDU validation plan, lab setup, step-by-step procedures (`PROC-###`), and as-run reports. Never copy-paste requirement tables into the V&V Plan — reference `Req_ID`s only.
- **Initial Example Rows:** The RVM currently starts with 3 clearly marked `[EXAMPLE]` rows (`SYS-001`, `SUB-COIL-001` with `Verification_Owner = Supplier-Tender`, and derived `IF-001`). Delete and replace these during Step 1.4.

### 6.2 One-Command Master Updater (`tools/se_update.py`) & `SE_Health_Report.md`
Instead of manually checking spreadsheets and formatting Word docs, run **one command**:

```powershell
python tools/se_update.py
```

In ~15 seconds, `tools/se_update.py` automatically:
1. **Audits the RVM & SHA-256 Hashes:** Flags broken parents, orphan requirements, content-hash drift, **SUSPECT child links** (when a parent requirement changes), missing PBS/Interface/Decision links, open `TBD`/`TBR`s, and missing V&V fields.
2. **Validates PBS & Subsystem Codes:** Verifies `PBS_Register.csv` hierarchy and checks that every `SUB-<CODE>-###` ID matches the official `Subsystem_Code` of its `Allocated_PBS_ID`.
3. **Checks Function -> Physical PBS Allocation:** Parses the Function-to-PBS table in `PBS_and_Architecture_Template.md` to catch **unallocated functions** ("functions without products") and **operational Tier 1 PBS nodes with no allocated function**.
4. **Cross-Checks Interfaces & N² Matrix:** Compares `Interface_Register.csv` against `N2_Interface_Matrix_Template.csv` to flag N² interactions that are missing an `IF-###` entry (and vice versa), plus missing linked requirements/ICDs.
5. **Checks Safety & TPM Coverage:** Verifies every runtime hazard (`HAZ-###`) links to a real `SAF-###` requirement in the RVM, and every `TPM-##` links to a real `SYS-` requirement.
6. **Writes `SE_Health_Report.md`:** Produces one clean, timestamped dashboard report right at the root of `Systems_Engineering/` in under 1 second.
7. **Google Docs & Google Sheets Sync:** Inside Antigravity, ask the assistant to sync updated tabs to the Master Google Doc (`ICL MSBS — Systems Engineering Handbook`) and Master Google Sheet (`ICL MSBS — Systems Engineering Registers`) using `google_workspace_map.json` (preserving supervisor comments via 3-way merge).

### 6.3 How We Ensure This Never Becomes "Shelfware"
Systems engineering becomes shelfware when maintenance takes more effort than value gained. Four guardrails prevent that here:
1. **Zero Manual Formatting or Cross-Checking:** You never hunt for broken IDs or format tables by hand — `python tools/se_update.py` checks all 6 SE domains in <1 second and Google Docs/Sheets auto-fits tables and syncs tabs cleanly.
2. **Run Only at Natural Checkpoints (Not Daily Bureaucracy):** Run `se_update.py` and sync Google Workspace at the end of an SE working session, before supervisor meetings, or before releasing a tender/PO — never as a daily chore.
3. **AI-Assisted Log Hygiene:** At the end of any work session, the AI checks `git diff`, verifies consistency across `README.md`, `SEMP_Template.md`, `TODO_ROADMAP.md`, and `CHANGELOG.md`, syncs Google Docs/Sheets, and lists every updated file automatically.
4. **Direct Payoff for Procurement & Thesis:** Every file serves an immediate PhD output — `PBS-02` / `PBS-03` filters become your Coil & Power Amp tender specs, `SE_Health_Report.md` becomes your Gate review dashboard, and `Engineering_Decision_Log.csv` writes your thesis methodology & justification chapters.

---

## 7. Google Docs & Google Sheets Integration (Single-Tool Architecture — Word Removed)

**Decision Locked:** Use **Google Docs + Google Sheets ONLY** as the human-readable & collaborative layer (Microsoft Word `.docx` export and OneDrive `Word_Copies/` have been completely removed to enforce minimum duplication).

### How It Integrates Across GitHub, OneDrive & Google Workspace
1. **Git (`ICL_MSBS_GitHub/Systems_Engineering/`) = Version-Controlled Master:** All `.md`, `.csv`, `.drawio`, `google_workspace_map.json`, and `tools/se_update.py` live in Git (branch `se/design` off `master`) so hashes, diffs, and `se_update.py` stay fast and reliable.
2. **2 Clean Google Workspace Files (Tabbed — Zero Drive Clutter):**
   - **1 Master Tabbed Google Doc** (`ICL MSBS — Systems Engineering Handbook`) holding every `.md` document as a cleanly formatted, deep-linkable tab (synced via `gdocs mutate sync --tab`, preserving supervisor comments via 3-way merge).
   - **1 Master Tabbed Google Sheet** (`ICL MSBS — Systems Engineering Registers`) holding all 9 `.csv` matrices (`RVM`, `PBS`, `N2_Matrix`, `Interfaces`, `Decisions`, `Risks`, `Safety_Faults`, `TPMs`, `Change_Log`) as clean tabs for filtering, sorting, and live viewing.
3. **Hyperlinks in BOTH GitHub & OneDrive (Zero Content Duplication):**
   - **GitHub:** Every document and CSV in `Systems_Engineering/README.md` has its direct clickable Google Doc Tab or Google Sheet Tab URL (backed by `google_workspace_map.json`).
   - **OneDrive (`21-0 Systems Engineering/`):** Holds ONLY `00_References/` (static NASA PDFs), `WHERE_ARE_THE_MASTER_FILES.txt`, and **2 clickable `.url` shortcuts** (`MSBS_SE_Handbook_GoogleDoc.url` and `MSBS_SE_Registers_GoogleSheet.url`) so you can open everything in 1 click from any PC!

---

## 8. Summary of Earlier Framework Q&As (Preserved for Continuity)

- **Allocated vs. Derived Requirements:** *Allocated* passes a parent requirement down (directly, via a **budget split**, or **budget split + margin**, e.g., +25% coil force margin above drag). *Derived* creates a new requirement caused by a design choice (e.g., copper coils derive cooling; inductive coils derive voltage headroom & energy dump).
- **Tab A (`Risk_Register_Template.csv`) vs. Tab B (`Safety_and_Fault_Management_Template.csv`):** Tab A tracks project/technical/facility uncertainties (floor rating, power/kVA, no-chiller feasibility, amp specs). Tab B tracks live runtime physical hazards/faults (`FLT-01`..`FLT-10`) and forces each hazard to generate a verifiable `SAF-###` requirement.
- **Sideways Interface Flow vs. Vertical PBS Tree:** Every `IF-###` requirement has both an `Allocated_PBS_ID` (single subsystem owner) and an `Interface_ID` linking `Source_PBS_ID` <-> `Target_PBS_ID` in `Interface_Register.csv`.
