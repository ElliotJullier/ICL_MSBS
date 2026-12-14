# Test Procedure & As-Run Verification Report — Template

> **Procedure ID:** `PROC-###` | **Test Stage:** `[Stage 0 / 1 / 2 / 3]` | **Type:** `[Verification / Validation]`  
> **Status:** `DRAFT / APPROVED (Gate 3) / COMPLETED (PASS / FAIL)` | **Date Executed:** `YYYY-MM-DD`

---

## 1. Objective & Linked Requirements / MOEs
- **Test Objective:** *(1–2 sentences)*
- **Linked RVM / ConOps IDs:** *(List exact `SYS-###`, `SUB-###`, `IF-###`, `SAF-###`, `MOE-###` IDs)*

## 2. Test Configuration & Deviations from Operational Rig
- **Hardware Under Test (PBS IDs & Serial/Rev):**
- **Software / Firmware / LabVIEW RT Git Commit or Tag:**
- **Differences from Final Wind-Tunnel Configuration:** *(e.g., benchtop 2-coil EDU, dummy inductive load, wind-off)*

## 3. Equipment, Instrumentation & Enabling Fixtures
| Item | Model / Asset ID | Range & Accuracy | Calibration Valid Until |
| :--- | :--- | :--- | :--- |
| | | | |

## 4. Pre-Test Safety & Readiness Checklist
- [ ] Area clear of loose ferromagnetic objects; stray B-field warning signage posted.
- [ ] Hardware E-stop and amp inhibit tested; thermal/flow/leak interlocks active.
- [ ] Mechanical model catch-net / test-section window protection installed.
- [ ] Ambient lab temp/conditions recorded.

## 5. Step-by-Step Procedure & Explicit Pass/Fail Criteria
| Step | Action / Stimulus | Expected Observation / Measurement | Pass / Fail Criterion (with Tolerance) | As-Run Value | P / F |
| :---: | :--- | :--- | :--- | :--- | :---: |
| 1 | | | | | |
| 2 | | | | | |

## 6. As-Run Data, Plots & Uncertainty Analysis
- **Raw Data File Path(s):** *(Link to OneDrive/lab data folder & analysis script commit)*
- **Summary Plots / Key Findings:**
- **Measurement Uncertainty Summary:**

## 7. Procedure Redlines & Discrepancies / Anomalies
- **Redlines made during execution:** *(Any step modified on the fly — note why)*
- **Discrepancy / Nonconformance Summary:** *(Root cause, corrective action, retest date, or waiver ref)*

## 8. Sign-Off
- **Executed By:** ___________________ **Date:** ___________
- **Reviewed / Accepted By (if Gate-critical):** ___________________ **Final Outcome:** `[ ] PASS  [ ] FAIL  [ ] WAIVED`
- **RVM Updated?** `[ ] Yes — Evidence_Link & Status updated in Requirements_and_Verification_Matrix.csv`

*Source: `ICL_MSBS_GitHub/Systems_Engineering/08_Verification_and_Validation/Test_Procedure_and_Report_Template.md` (branch `se/design`).*
