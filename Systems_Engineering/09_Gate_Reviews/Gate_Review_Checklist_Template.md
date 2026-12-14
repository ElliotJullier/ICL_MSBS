# Gate Review Checklists (Gates 1–4)

> Use each checklist for a concise 30–60 min tabletop review with your supervisor(s) / lab staff before locking the corresponding Technical Baseline.

---

## Gate 1 — Concept & Requirements Lock (`SRR / SDR` → Locks **BL1: Functional Baseline**)
- [ ] `SEMP_Template.md` tailored and agreed.
- [ ] `ConOps_Template.md` complete: stakeholders, MOEs, parametric tunnel bounds (1 m vs. scaled), and all emergency/fault modes (`FLT-01`..`FLT-10`) agreed.
- [ ] Tier 0 & Tier 1 `PBS_Register.csv` and `MSBS_PBS_Template.drawio` locked.
- [ ] System-level `SYS-###` requirements populated in `Requirements_and_Verification_Matrix.csv` with rationale and verification methods; `python tools/se_update.py` passes with 0 errors and `SE_Health_Report.md` is reviewed.
- [ ] Initial `Risk_Register_Template.csv` and `Safety_and_Fault_Management_Template.csv` populated.
- [ ] **Action:** Tag Git commit `BL1-Gate1` and log review notes/actions below.

---

## Gate 2 — Design Freeze / Order Release (`PDR + CDR` → Locks **BL2: Build-to / Buy-to Baseline**)
*(Can be executed **per subsystem** prior to issuing a tender or placing a purchase order!)*
- [ ] Subsystem PBS expanded to Buy-level leaf items (`Tender` vs. `Approved Supplier / COTS`).
- [ ] All allocated & derived `SUB-###`, `IF-###`, and `SAF-###` requirements for this subsystem have **zero open TBDs/TBRs**.
- [ ] Major trade studies logged in `Engineering_Decision_Log.csv` (e.g., coil/yoke design, power amp spec alignment, cooling choice, sensor choice, control architecture).
- [ ] All critical interfaces frozen in `Interface_Register.csv` and 1-page `ICD` sheets (mechanical, power/apparent power, cooling, signal/timing, optical keep-outs).
- [ ] Tender specifications explicitly state supplier-owned verification tests (`Verification_Owner = Supplier-Tender`) and required factory test certificates.
- [ ] Key TPMs (`TPM_Tracker_Template.csv`) show positive margins (force/torque, power/kVA, thermal, mass/floor load, budget £).
- [ ] `VV_Plan_Template.md` drafted and benchtop prototype (`PBS-10.1`) risk-reduction results reviewed (where applicable).
- [ ] **Action:** Tag Git commit `BL2-<Subsystem>-Order` (e.g., `BL2-Coils-Order`). Any post-Gate-2 change goes in `Engineering_Change_Log.csv`.

---

## Gate 3 — Integration & Test Readiness (`SIR / TRR` → Authorizes Energized Integration / Tunnel Testing)
- [ ] Delivered hardware inspected against purchase/tender specs; supplier factory verification certificates audited and archived.
- [ ] Pre-mating interface checks passed (pinouts, grounding, cooling leak/pressure test, CAD/mechanical fit).
- [ ] Hardware safety interlocks, E-stop, watchdog, and inductive energy dump verified (`PROC-201`) **prior to full-power tests**.
- [ ] Approved `PROC-###` test procedures and calibrated test equipment/enabling rigs (`PBS-10.2`, `PBS-10.3`) ready.
- [ ] University H&S risk assessment signed off for lab/wind-tunnel operation.

---

## Gate 4 — Commissioning & Operational Readiness (`SAR / ORR` → Locks **BL3: As-Built / Operational Baseline**)
- [ ] 100% of RVM requirements marked `PASS` (or formally `WAIVED` with supervisor concurrence) with `Evidence_Link` populated.
- [ ] Wind-on benchmark validation (`PROC-301`) meets `MOE-###` targets.
- [ ] All test discrepancies closed; all hardware/wiring/code redlines folded into final As-Built configuration (`Commissioning_and_SOP_Template.md`).
- [ ] Operating & Emergency Shutdown SOPs finalized and reviewed with lab staff.
- [ ] **Action:** Tag Git commit `BL3-Commissioned`.

*Source: `ICL_MSBS_GitHub/Systems_Engineering/09_Gate_Reviews/Gate_Review_Checklist_Template.md` (branch `se/design`).*
