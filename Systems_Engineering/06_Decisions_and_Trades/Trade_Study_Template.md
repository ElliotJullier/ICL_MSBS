# Trade Study Sheet — Template

> **Decision ID:** `DEC-###` *(must match `Engineering_Decision_Log.csv`)*  
> **Title:** *[e.g., Position Sensing Architecture / Coil Cooling Architecture / Control Architecture / Power Amp Selection]*  
> **PBS Element(s):** `PBS-XX` | **Date:** `YYYY-MM-DD` | **Status:** `PROPOSED / DECIDED / SUPERSEDED`

---

## 1. Decision Question & Context
- **Problem to solve:** *(1–2 sentences)*
- **Parent Requirements & Hard Constraints:** *(List `SYS-###` / `SUB-###` IDs, budget limits, facility limits, future upgradeability constraints such as dynamic testing or neuromorphic camera compatibility.)*

## 2. Candidate Alternatives Considered
*(Include pruned/rejected options so future-you and thesis examiners know you evaluated them.)*
1. **Option A:** *[Brief description]*
2. **Option B:** *[Brief description]*
3. **Option C:** *[Brief description — note if deferred as a future upgrade path]*

## 3. Evaluation Criteria, Operational Scales & Selection Rule
- **Mandatory Pass/Fail Gates:** *(Any option failing these is eliminated immediately.)*
- **Weighted Criteria:** *(Define what score 1 vs. 5 actually means quantitatively where possible!)*

| Criterion | Weight (%) | Score 1 (Poor) | Score 3 (Acceptable) | Score 5 (Excellent) |
| :--- | :---: | :--- | :--- | :--- |
| Technical Performance / Margin | | | | |
| Cost (Capital + Support) | | | | |
| Procurement Lead Time / Availability | | | | |
| Integration / Technical Risk | | | | |
| Upgradeability / Future Extensibility | | | | |

## 4. Quantitative / Qualitative Evaluation Matrix
*(Cite COMSOL runs, datasheets, quotes, or benchtop prototype tests.)*

| Criterion (Weight) | Option A | Option B | Option C | Evidence / Source |
| :--- | :---: | :---: | :---: | :--- |
| Criterion 1 (...) | | | | |
| Criterion 2 (...) | | | | |
| **Weighted Total** | | | | |

## 5. Uncertainty & Sensitivity Check
- **Key assumptions / uncertainties:** *(e.g., manufacturer amplifier specs quoted differently, heat transfer coefficient in hollow wire vs. coil box)*
- **Sensitivity test:** *If the most uncertain input shifts by ±20% (or if tunnel size scales down), does the winning option change?*

## 6. Final Decision, Residual Risks & Derived Requirements
- **Selected Option:** *[Option X]*
- **Rationale Summary (Thesis-ready 3–4 sentences):**
- **New Risks Introduced:** *(Log in `07_Risks_and_Safety/`)*
- **New Derived Requirements Created:** *(List `SUB-###` / `IF-###` / `SAF-###` IDs to add to the RVM!)*

*Source: `ICL_MSBS_GitHub/Systems_Engineering/06_Decisions_and_Trades/Trade_Study_Template.md` (branch `se/design`).*
